package com.toymall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.toymall.ai.AiIntent;
import com.toymall.ai.AiIntentParser;
import com.toymall.ai.AiIntentParserSupport;
import com.toymall.entity.Cart;
import com.toymall.entity.Category;
import com.toymall.entity.Favorite;
import com.toymall.entity.Order;
import com.toymall.entity.OrderItem;
import com.toymall.entity.Product;
import com.toymall.entity.ProductReview;
import com.toymall.entity.Seller;
import com.toymall.mapper.CartMapper;
import com.toymall.mapper.CategoryMapper;
import com.toymall.mapper.FavoriteMapper;
import com.toymall.mapper.OrderItemMapper;
import com.toymall.mapper.OrderMapper;
import com.toymall.mapper.ProductMapper;
import com.toymall.mapper.ProductReviewMapper;
import com.toymall.mapper.SellerMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * AI 商城引擎：智能搜索 / 商品图像识别（以图搜图）/ 个性化推荐
 * <p>
 * 完全本地实现，不依赖外部大模型即可运行；若配置了兼容 OpenAI 协议的视觉模型
 * （toymall.ai.vision.*），识别图片时会额外调用大模型补充语义描述。
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AiSearchService {

    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;
    private final SellerMapper sellerMapper;
    private final FavoriteMapper favoriteMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductReviewMapper productReviewMapper;
    private final CartMapper cartMapper;
    private final AiIntentParser intentParser;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // ========================= 配置 =========================

    @Value("${toymall.ai.vision.enabled:false}")
    private boolean visionEnabled;

    @Value("${toymall.ai.vision.base-url:https://api.openai.com/v1}")
    private String visionBaseUrl;

    @Value("${toymall.ai.vision.api-key:}")
    private String visionApiKey;

    @Value("${toymall.ai.vision.model:gpt-4o-mini}")
    private String visionModel;

    @Value("${toymall.ai.vision.timeout:15000}")
    private int visionTimeout;

    // ========================= 常量 =========================

    private static final int MAX_IMAGE_RESULT = 12;
    private static final int MAX_SEARCH_RESULT = 40;
    private static final long INDEX_TTL_MS = 60_000L;

    private static final Pattern COLOR_PATTERN = Pattern.compile("白|黑|红|粉|蓝|紫|绿|黄|橙|灰|金|银|青|棕|彩");

    /** 以图搜图时视为"视角/噪音"的词 */
    private static final List<String> NOISE_WORDS = Arrays.asList(
            "角度1", "角度2", "正视图", "侧视图", "多角度", "展示图");

    /** "A & B" 同义组：A 命中时 B 也加分（用户说手办，也能召回积木/盲盒） */
    private static final Map<String, List<String>> SIMILAR_GROUPS = new LinkedHashMap<>();

    static {
        SIMILAR_GROUPS.put("手办", Arrays.asList("盲盒", "模型", "摆件", "大娃", "潮玩"));
        SIMILAR_GROUPS.put("盲盒", Arrays.asList("手办", "大娃", "潮玩"));
        SIMILAR_GROUPS.put("积木", Arrays.asList("拼装", "模型", "乐高"));
        SIMILAR_GROUPS.put("毛绒", Arrays.asList("玩偶", "公仔", "挂件"));
        SIMILAR_GROUPS.put("挂件", Arrays.asList("毛绒", "玩偶"));
        SIMILAR_GROUPS.put("高达", Arrays.asList("机甲", "模型"));
        SIMILAR_GROUPS.put("机甲", Arrays.asList("高达", "机器人"));
        SIMILAR_GROUPS.put("国风", Arrays.asList("古风", "青龙", "白龙", "仙舟"));
        SIMILAR_GROUPS.put("古风", Arrays.asList("国风", "仙舟"));
        SIMILAR_GROUPS.put("粉色", Arrays.asList("樱花粉", "粉"));
        SIMILAR_GROUPS.put("天使", Arrays.asList("翅膀", "翼"));
    }

    // ========================= 内部模型 =========================

    /** 商品索引项 */
    private static class IndexItem {
        Product product;
        String nameLower;
        String descLower;
        String brandLower;
        String catLower;
        List<String> catNames;
        Set<Long> catIdSet;
        Set<String> tokens;
        BigDecimal price;
        int sales;
        double quality;
        String brand;      // 展示用品牌（含商家品牌名兜底）
        String sellerName; // 展示用商家名
        String mainImage;  // 展示用主图
    }

    /** 索引快照（带 TTL，避免每次请求全表扫描） */
    private static class IndexSnapshot {
        long createdAt;
        List<IndexItem> items;
        Map<Long, IndexItem> byId;
        List<Category> categories;
        List<String> brands;
    }

    private volatile IndexSnapshot cache;

    /** 搜索接口出参 */
    public static class SearchOutcome {
        public String query;
        public String summary;
        public List<String> explain;
        public Map<String, Object> intent;
        public List<Map<String, Object>> items;
        public List<Map<String, Object>> suggestions;
        public long total;
    }

    /** 知识条目（供 AI 知识库使用） */
    public static class KnowledgeDoc {
        public Long productId;
        public String title;
        public String brand;
        public String category;
        public java.math.BigDecimal price;
        public String description;
        public String snippet;
        public int salesCount;
        public boolean hot;
        public boolean isNew;
        public boolean recommend;
        public int stock;
        public String image;
    }

    /** 从当前索引生成知识条目（数据库商品 → 可检索的知识文档） */
    public List<KnowledgeDoc> getKnowledgeDocs() {
        IndexSnapshot snap = getIndex();
        List<KnowledgeDoc> docs = new ArrayList<>(snap.items.size());
        for (IndexItem it : snap.items) {
            Product p = it.product;
            KnowledgeDoc d = new KnowledgeDoc();
            d.productId = p.getId();
            d.title = p.getName();
            d.brand = p.getBrand();
            d.category = String.join(" / ", it.catNames);
            d.price = it.price;
            d.description = p.getDescription() == null ? "" : p.getDescription();
            d.salesCount = it.sales;
            d.hot = Boolean.TRUE.equals(p.getIsHot());
            d.isNew = Boolean.TRUE.equals(p.getIsNew());
            d.recommend = Boolean.TRUE.equals(p.getIsRecommend());
            d.stock = p.getStock() == null ? 0 : p.getStock();
            d.image = p.getMainImage() != null ? p.getMainImage() : p.getImage();
            // 知识片段：商品名 + 品牌 + 分类 + 描述
            StringBuilder sb = new StringBuilder();
            sb.append(p.getName());
            if (StringUtils.hasText(d.brand)) sb.append("，品牌「").append(d.brand).append("」");
            if (StringUtils.hasText(d.category)) sb.append("，分类「").append(d.category).append("」");
            if (StringUtils.hasText(d.description)) {
                // 描述进入 LLM 上下文前截断，既控 token 又缩小提示注入面
                String desc = d.description;
                if (desc.length() > 200) desc = desc.substring(0, 200);
                sb.append("。").append(desc);
            }
            sb.append("，售价 ¥").append(d.price.stripTrailingZeros().toPlainString());
            d.snippet = sb.toString();
            docs.add(d);
        }
        return docs;
    }

    /** 当前索引的分类列表 */
    public List<Category> getCategories() {
        return getIndex().categories;
    }

    /** 当前索引的品牌列表 */
    public List<String> getBrands() {
        return getIndex().brands;
    }

    /** 按商品 ID 取索引信息（批量） */
    public Map<Long, Map<String, Object>> getRowsByIds(List<Long> ids) {
        IndexSnapshot snap = getIndex();
        Map<Long, Map<String, Object>> out = new LinkedHashMap<>();
        if (ids == null) return out;
        for (Long id : ids) {
            IndexItem it = snap.byId.get(id);
            if (it == null) continue;
            Map<String, Object> row = toRow(it);
            row.put("reasons", List.of("知识库检索相关"));
            out.put(id, row);
        }
        return out;
    }

    // ========================= 1. AI 智能搜索 =========================

    /**
     * 语义化搜索：意图解析 + 多维度匹配打分 + 匹配原因解释
     */
    public SearchOutcome smartSearch(String query, Long userId) {
        SearchOutcome out = new SearchOutcome();
        String q = query == null ? "" : query.trim();
        out.query = q;

        IndexSnapshot snap = getIndex();
        AiIntent intent = intentParser.parse(q, snap.categories, snap.brands);
        out.summary = intent.getSummary();
        out.explain = intent.getExplain();
        out.intent = intentToMap(intent);

        List<Row> rows = new ArrayList<>();
        for (IndexItem item : snap.items) {
            double score = scoreItem(item, intent);
            if (score > 0) {
                rows.add(new Row(item, score, explainItem(item, intent), highlight(item.product.getName(), intent)));
            }
        }

        boolean fallback = rows.isEmpty();
        if (fallback) {
            for (IndexItem item : snap.items) {
                rows.add(new Row(item, 0.1 + item.quality * 0.4, List.of("热门推荐"),
                        highlight(item.product.getName(), intent)));
            }
            out.summary = StringUtils.hasText(q)
                    ? "未找到与「" + q + "」完全匹配的商品，已为你推荐人气商品"
                    : "为你推荐人气商品";
        }

        // 排序：分数优先；分数接近时按用户要求的排序方式/销量
        // "最便宜"这类价格意图 → 直接按价格升序（弱化分数差异）
        if (intent.isPriceOnly() && "price_asc".equals(intent.getSort())) {
            rows.sort((a, b) -> {
                int c = a.item.price.compareTo(b.item.price);
                return c != 0 ? c : Double.compare(b.score, a.score);
            });
        } else if ("price_asc".equals(intent.getSort()) || "price_desc".equals(intent.getSort())) {
            rows.sort((a, b) -> {
                int c = Double.compare(b.score, a.score);
                if (Math.abs(a.score - b.score) > 0.5) return c;
                return "price_asc".equals(intent.getSort())
                        ? a.item.price.compareTo(b.item.price)
                        : b.item.price.compareTo(a.item.price);
            });
        } else {
            rows.sort((a, b) -> {
                int c = Double.compare(b.score, a.score);
                if (c != 0) return c;
                return Integer.compare(b.item.sales, a.item.sales);
            });
        }

        // 匹配度：基于"绝对分 / 满分参考"，使不同查询之间的匹配度可比
        double reference = computeReferenceScore(intent);
        for (Row r : rows) {
            double ratio = reference > 0 ? r.score / reference : 0;
            r.match = (int) Math.round(Math.max(0, Math.min(1.0, ratio)) * 100);
        }

        out.total = rows.size();
        List<Map<String, Object>> items = new ArrayList<>();
        for (int i = 0; i < Math.min(MAX_SEARCH_RESULT, rows.size()); i++) {
            Row r = rows.get(i);
            Map<String, Object> m = toRow(r.item);
            int match = r.match;
            if (fallback && match > 30) match = 30; // 兜底推荐不冒充"高匹配"
            m.put("match", match);
            m.put("reasons", r.reasons);
            m.put("highlight", r.highlight);
            items.add(m);
        }
        out.items = items;
        out.suggestions = buildSuggestions(intent, q);
        return out;
    }

    private static class Row {
        IndexItem item;
        double score;
        int match;
        List<String> reasons;
        String highlight;

        Row(IndexItem item, double score, List<String> reasons, String highlight) {
            this.item = item;
            this.score = score;
            this.reasons = reasons;
            this.highlight = highlight;
        }
    }

    /** 计算"满分参考分"：命中所有条件时的理论得分，用于把分数换算成百分比匹配度 */
    private double computeReferenceScore(AiIntent intent) {
        double ref = 0;
        if (!intent.getBrands().isEmpty()) ref += 15.0 * intent.getBrands().size();
        if (!intent.getCategoryIds().isEmpty()) {
            ref += 4.0 * Math.min(3, intent.getCategoryIds().size()) + 2.0;
        }
        if (intent.isHasKeywordTerms()) {
            double kwMax = 0;
            for (Map.Entry<String, Double> e : intent.getKeywords().entrySet()) {
                if (e.getKey().length() < 2) continue;
                kwMax += e.getValue() * 2.0;
                if (kwMax >= 12) { kwMax = 12; break; }
            }
            ref += kwMax + 3.0;
        }
        if (intent.getMinPrice() != null || intent.getMaxPrice() != null) ref += 7.5;
        if (intent.isHotIntent()) ref += 2.5;
        if (intent.isNewIntent()) ref += 2.5;
        if (intent.isRecommendIntent()) ref += 2.0;
        if (intent.isCheapIntent() || intent.isPremiumIntent()) ref += 2.0;
        ref += 1.2; // 质量分
        if (ref <= 0) ref = 1.0;
        return ref;
    }

    /** 对单个商品打分（多维度加权） */
    private double scoreItem(IndexItem item, AiIntent intent) {
        double score = 0;

        // ---- 品牌：强约束 ----
        boolean hasBrand = !intent.getBrands().isEmpty();
        if (hasBrand) {
            int brandHit = 0;
            for (String b : intent.getBrands()) {
                String bl = b.toLowerCase(Locale.ROOT);
                if (item.brandLower.contains(bl) || item.nameLower.contains(bl)) brandHit++;
            }
            if (brandHit == 0) return 0;   // 指定了品牌 → 非该品牌直接排除
            score += 15.0 * brandHit;
        }

        // ---- 分类：强约束 ----
        // 说明：数据库里部分商品的 category_id 与品牌/标题不一致（例如高达模型被挂在"城市积木"下），
        // 若分类约束过严会把这些高相关商品全部筛掉。因此这里的策略是：
        //   1) 命中分类 → 大幅加分；
        //   2) 未命中分类 → 只有"同时指定品牌且没有任何关键词可救"时才淘汰，否则仅降权，
        //      由关键词/品牌命中决定最终排序（真正的相关性判断交给关键词分）。
        boolean hasCategory = !intent.getCategoryIds().isEmpty();
        if (hasCategory) {
            Set<Long> wanted = new HashSet<>(intent.getCategoryIds());
            Set<Long> explicit = new HashSet<>(intent.getExplicitCategoryIds());

            boolean inWanted = false;
            double catScore = 0;
            for (Long cid : wanted) {
                if (item.catIdSet.contains(cid)) { inWanted = true; catScore += 3.0; }
            }
            for (Long cid : explicit) {
                if (item.catIdSet.contains(cid)) catScore += 4.0;
            }
            if (inWanted) {
                score += catScore;
            } else {
                // 分类未命中：统一降权保留，是否淘汰交给关键词/品牌判定（见下方）
                score *= 0.5;
            }
        }

        // ---- 关键词：命中的词越多、权重越高，分数越高 ----
        boolean hasKw = intent.isHasKeywordTerms();
        if (hasKw) {
            double kwScore = 0;
            int kwHits = 0;
            for (Map.Entry<String, Double> e : intent.getKeywords().entrySet()) {
                String kw = e.getKey().toLowerCase(Locale.ROOT);
                double w = e.getValue();
                if (kw.isEmpty() || kw.length() < 2) continue;
                double hit = 0;
                String kwAlt = colorAlias(kw);
                if (item.nameLower.equals(kw)) hit = w * 3.2;
                else if (item.nameLower.contains(kw)) hit = w * 2.0;
                else if (kwAlt != null && (item.nameLower.contains(kwAlt) || item.descLower.contains(kwAlt))) hit = w * 1.9;
                else if (item.brandLower.contains(kw)) hit = w * 1.6;
                else if (item.catLower.contains(kw)) hit = w * 1.4;
                else if (item.descLower.contains(kw)) hit = w * 1.0;
                else if (partialTokenHit(item, kw)) hit = w * 0.3;
                else {
                    for (String syn : SIMILAR_GROUPS.getOrDefault(kw, List.of())) {
                        if (item.nameLower.contains(syn) || item.descLower.contains(syn)) { hit = w * 0.5; break; }
                    }
                }
                if (hit > 0) { kwScore += hit; kwHits++; }
            }
            if (kwHits == 0) {
                if (!hasBrand && !hasCategory) return 0;       // 纯关键词且不相关 → 淘汰
                if (AiIntentParserSupport.hasSpecificProductTerm(intent.getKeywords())) return 0; // 具体商品词未命中 → 淘汰
                score *= 0.35;
            } else {
                score += kwScore;
                score += Math.min(2.0, kwHits * 0.5);
            }
        }

        // 没有任何条件（如"便宜"/"推荐"）→ 全量参与排序
        if (!hasBrand && !hasCategory && !hasKw) {
            score += 1.0;
        }

        // ---- 价格预算 ----
        if (intent.getMinPrice() != null || intent.getMaxPrice() != null) {
            BigDecimal p = item.price;
            BigDecimal min = intent.getMinPrice();
            BigDecimal max = intent.getMaxPrice();
            if (intent.isExactPrice() && min != null) {
                double diff = Math.abs(p.doubleValue() - min.doubleValue());
                if (diff <= 1) score += 6;
                else if (diff <= Math.max(1, min.doubleValue() * 0.15)) score += 3;
                else if (diff <= Math.max(1, min.doubleValue() * 0.3)) score += 1;
                else score *= 0.2;
            } else {
                boolean tooLow = min != null && p.compareTo(min) < 0;
                boolean tooHigh = max != null && p.compareTo(max) > 0;
                if (!tooLow && !tooHigh) {
                    score += 6;
                    if (max != null && max.doubleValue() > 0) {
                        score += 1.5 * Math.min(1.0, p.doubleValue() / max.doubleValue());
                    }
                    if (min != null && max != null && max.compareTo(min) > 0) {
                        double mid = (min.doubleValue() + max.doubleValue()) / 2;
                        double dist = Math.abs(p.doubleValue() - mid) / ((max.doubleValue() - min.doubleValue()) / 2);
                        score += 1.5 * (1 - Math.min(1.0, dist));
                    }
                } else if (tooHigh) {
                    double over = p.subtract(max).doubleValue();
                    double ratio = over / Math.max(1, max.doubleValue());
                    score *= Math.max(0.05, 1 - ratio);
                    score -= 0.5;
                } else if (intent.getMaxPrice() == null) {
                    score *= 0.3;
                } else {
                    score -= 0.2;
                }
            }
        }

        // ---- 热度/新品/推荐/性价比/高端偏好 ----
        if (intent.isHotIntent() && Boolean.TRUE.equals(item.product.getIsHot())) score += 2.5;
        if (intent.isNewIntent() && Boolean.TRUE.equals(item.product.getIsNew())) score += 2.5;
        if (intent.isRecommendIntent() && Boolean.TRUE.equals(item.product.getIsRecommend())) score += 2.0;
        if (intent.isCheapIntent()) score += (1.0 - Math.min(1.0, item.price.doubleValue() / 1500.0)) * 2.0;
        if (intent.isPremiumIntent()) score += Math.min(1.0, item.price.doubleValue() / 1500.0) * 2.0;

        // ---- 场景偏好 ----
        if ("gift".equals(intent.getScenario())) {
            boolean giftFriendly = Boolean.TRUE.equals(item.product.getIsRecommend())
                    || Boolean.TRUE.equals(item.product.getIsNew())
                    || item.nameLower.contains("限定") || item.nameLower.contains("粉色")
                    || item.nameLower.contains("礼盒") || item.nameLower.contains("毛绒");
            if (giftFriendly) score += 1.5;
        } else if ("kids".equals(intent.getScenario())) {
            if (item.nameLower.contains("可爱") || item.nameLower.contains("公仔")
                    || item.nameLower.contains("玩偶") || item.nameLower.contains("积木")) {
                score += 1.5;
            }
        }

        // ---- 质量微调 ----
        score += item.quality * 0.6;
        return score;
    }

    private boolean partialTokenHit(IndexItem item, String kw) {
        if (kw.length() < 2) return false;
        for (String tok : item.tokens) {
            if (tok.contains(kw) || kw.contains(tok)) return true;
        }
        return false;
    }

    /** 颜色/风格词别名：「粉色」↔「樱花粉/粉系/粉」，让颜色查询更准 */
    private String colorAlias(String kw) {
        switch (kw) {
            case "粉色": return "粉";
            case "白色": return "白";
            case "黑色": return "黑";
            case "红色": return "红";
            case "蓝色": return "蓝";
            case "绿色": return "绿";
            case "紫色": return "紫";
            case "黄色": return "黄";
            case "金色": return "金";
            case "银色": return "银";
            default: return null;
        }
    }

    /** 生成"为什么推荐这个商品"的原因 */
    private List<String> explainItem(IndexItem item, AiIntent intent) {
        List<String> reasons = new ArrayList<>();
        for (String b : intent.getBrands()) {
            String bl = b.toLowerCase(Locale.ROOT);
            if (item.brandLower.contains(bl) || item.nameLower.contains(bl)) {
                reasons.add("品牌「" + b + "」");
                break;
            }
        }
        if (!intent.getCategoryIds().isEmpty() && !item.catNames.isEmpty()) {
            for (String want : intent.getCategoryNames()) {
                for (String c : item.catNames) {
                    if (c.equals(want) || c.contains(want) || want.contains(c)) {
                        reasons.add("分类「" + c + "」");
                        break;
                    }
                }
                if (!reasons.isEmpty()) break;
            }
        }
        List<String> kwHits = new ArrayList<>();
        if (intent.getKeywords() != null) {
            for (String kw : intent.getKeywords().keySet()) {
                String k = kw.toLowerCase(Locale.ROOT);
                if (k.length() >= 2 && (item.nameLower.contains(k) || item.descLower.contains(k))) kwHits.add(kw);
            }
        }
        if (!kwHits.isEmpty()) {
            reasons.add("命中「" + String.join("、", kwHits.subList(0, Math.min(3, kwHits.size()))) + "」");
        }
        if (intent.getMinPrice() != null || intent.getMaxPrice() != null) {
            if (inBudget(item.price, intent)) {
                reasons.add("¥" + item.price.stripTrailingZeros().toPlainString() + " 在预算内");
            } else {
                reasons.add("超预算 ¥" + item.price.stripTrailingZeros().toPlainString());
            }
        }
        if (intent.isHotIntent() && Boolean.TRUE.equals(item.product.getIsHot())) reasons.add("热销");
        if (intent.isNewIntent() && Boolean.TRUE.equals(item.product.getIsNew())) reasons.add("新品");
        if (intent.isCheapIntent() && item.price.doubleValue() <= 100) reasons.add("高性价比");
        if (intent.isPriceOnly() && intent.getSort() != null && intent.getSort().equals("price_asc")) reasons.add("低价优先");
        if (Boolean.TRUE.equals(item.product.getIsRecommend()) && reasons.size() < 3) reasons.add("精选推荐");
        if (reasons.isEmpty()) reasons.add("人气推荐");
        return reasons.subList(0, Math.min(4, reasons.size()));
    }

    private boolean inBudget(BigDecimal price, AiIntent intent) {
        if (intent.getMinPrice() != null && price.compareTo(intent.getMinPrice()) < 0) return false;
        if (intent.getMaxPrice() != null && price.compareTo(intent.getMaxPrice()) > 0) return false;
        return true;
    }

    /** 高亮：把命中的关键词用 <em> 包起来（返回纯文本片段，前端按 <em> 渲染） */
    private String highlight(String name, AiIntent intent) {
        if (!StringUtils.hasText(name)) return "";
        String safe = escapeHtml(name);
        List<String> words = new ArrayList<>();
        if (intent.getKeywords() != null) words.addAll(intent.getKeywords().keySet());
        words.addAll(intent.getBrands());
        // 长词优先，避免短词先替换破坏长词
        words.sort((a, b) -> Integer.compare(b.length(), a.length()));
        Set<String> used = new LinkedHashSet<>();
        String result = safe;
        for (String w : words) {
            if (w == null || w.length() < 2 || used.contains(w.toLowerCase(Locale.ROOT))) continue;
            String esc = escapeHtml(w);
            // 仅替换纯文本位置，避免破坏已插入的 <em>
            result = replaceOutsideTags(result, esc);
            used.add(w.toLowerCase(Locale.ROOT));
        }
        return result;
    }

    private String replaceOutsideTags(String html, String word) {
        StringBuilder sb = new StringBuilder();
        boolean inTag = false;
        int i = 0;
        int wl = word.length();
        String lowerHtml = html.toLowerCase(Locale.ROOT);
        String lowerWord = word.toLowerCase(Locale.ROOT);
        while (i < html.length()) {
            char ch = html.charAt(i);
            if (ch == '<') inTag = true;
            if (!inTag && i + wl <= html.length() && lowerHtml.substring(i, i + wl).equals(lowerWord)) {
                // 避免重复高亮已包裹文本
                sb.append("<em>").append(html, i, i + wl).append("</em>");
                i += wl;
                continue;
            }
            if (ch == '>') inTag = false;
            sb.append(ch);
            i++;
        }
        return sb.toString();
    }

    private String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    /** 搜索联想词 */
    private List<Map<String, Object>> buildSuggestions(AiIntent intent, String query) {
        LinkedHashSet<String> words = new LinkedHashSet<>();
        if (!intent.getBrands().isEmpty()) {
            for (String b : intent.getBrands()) {
                words.add(b + " 新品");
                words.add(b + " 热销");
            }
        }
        for (String cat : intent.getCategoryNames()) {
            words.add(cat);
            words.add("热门" + cat);
            words.add("平价" + cat);
        }
        if (intent.isHotIntent()) words.add("热门盲盒");
        if (intent.isNewIntent()) words.add("新品手办");
        if (intent.isCheapIntent()) words.add("100元以内礼物");
        if (words.isEmpty() || !StringUtils.hasText(query)) {
            words.add("热门盲盒");
            words.add("国风手办");
            words.add("乐高积木");
            words.add("毛绒玩偶");
            words.add("高达模型");
            words.add("100元以内礼物");
        }
        List<Map<String, Object>> out = new ArrayList<>();
        for (String w : words) {
            if (out.size() >= 6) break;
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("text", w);
            out.add(m);
        }
        return out;
    }

    private Map<String, Object> intentToMap(AiIntent intent) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("categoryIds", intent.getCategoryIds());
        m.put("categoryNames", intent.getCategoryNames());
        m.put("brands", intent.getBrands());
        m.put("keywords", new ArrayList<>(intent.getKeywords().keySet()));
        m.put("minPrice", intent.getMinPrice());
        m.put("maxPrice", intent.getMaxPrice());
        m.put("sort", intent.getSort());
        m.put("hot", intent.isHotIntent());
        m.put("new", intent.isNewIntent());
        m.put("cheap", intent.isCheapIntent());
        m.put("recommend", intent.isRecommendIntent());
        m.put("priceOnly", intent.isPriceOnly());
        m.put("scenario", intent.getScenario());
        return m;
    }

    // ========================= 2. AI 图像识别 / 以图搜图 =========================

    /**
     * 以图搜图：接收图片 base64，识别画面中的品牌/品类/颜色/风格特征并匹配最相似的商品。
     * 若启用视觉大模型，会先获取语义描述补充召回；不可用时自动降级为本地特征识别。
     */
    public boolean isVisionEnabled() {
        return visionEnabled && StringUtils.hasText(visionApiKey);
    }

    public Map<String, Object> recognizeImage(String imageBase64, String filename, String hint) {
        Map<String, Object> result = new LinkedHashMap<>();
        IndexSnapshot snap = getIndex();

        // 1. 图片校验（先按 base64 字符串长度拦截超大输入，避免解码时占满内存）
        String cleanBase64 = stripDataUrl(imageBase64);
        long maxBase64Len = 8L * 1024 * 1024 * 4 / 3 + 4;
        if (cleanBase64.length() > maxBase64Len) {
            result.put("error", "图片过大，请压缩后再试（最大 8MB）");
            result.put("matches", List.of());
            return result;
        }
        byte[] bytes = decodeBase64(cleanBase64.trim());
        if (bytes == null || bytes.length < 100) {
            result.put("error", "图片数据无效，请重新上传");
            result.put("matches", List.of());
            return result;
        }
        if (bytes.length > 8 * 1024 * 1024) {
            result.put("error", "图片过大，请压缩后再试（最大 8MB）");
            result.put("matches", List.of());
            return result;
        }

        // 2. 文件名语义（商品图片文件名往往就是商品标题）
        List<String> fileTerms = extractTermsFromText(filename);

        // 3. 可选：视觉大模型语义描述
        List<String> visionTerms = new ArrayList<>();
        String visionCaption = null;
        boolean visionUsed = false;
        if (visionEnabled && StringUtils.hasText(visionApiKey)) {
            String dataUrl = imageBase64.startsWith("data:") ? imageBase64 : "data:image/jpeg;base64," + cleanBase64;
            visionCaption = callVisionModel(dataUrl, hint);
            if (StringUtils.hasText(visionCaption)) {
                visionUsed = true;
                visionTerms = extractTermsFromText(visionCaption);
            }
        }

        // 4. 汇总识别文本
        StringBuilder queryText = new StringBuilder();
        for (String t : fileTerms) queryText.append(t).append(' ');
        if (StringUtils.hasText(hint)) queryText.append(hint).append(' ');
        for (String t : visionTerms) queryText.append(t).append(' ');

        AiIntent intent = intentParser.parse(queryText.toString().trim(), snap.categories, snap.brands);

        // 颜色特征（软加分）
        String colorSource = (filename == null ? "" : filename) + " " + (hint == null ? "" : hint)
                + " " + (visionCaption == null ? "" : visionCaption);
        Set<String> colors = extractColors(colorSource);

        // 5. 打分
        List<Row> rows = new ArrayList<>();
        for (IndexItem item : snap.items) {
            double score = 0;
            boolean hasSignal = false;

            for (String b : intent.getBrands()) {
                String bl = b.toLowerCase(Locale.ROOT);
                if (item.brandLower.contains(bl) || item.nameLower.contains(bl)) {
                    score += 14;
                    hasSignal = true;
                }
            }
            if (!intent.getCategoryIds().isEmpty()) {
                for (Long cid : intent.getCategoryIds()) {
                    if (item.catIdSet.contains(cid)) {
                        score += 8;
                        hasSignal = true;
                        break;
                    }
                }
            }
            int hitCount = 0;
            double kwScore = 0;
            for (Map.Entry<String, Double> e : intent.getKeywords().entrySet()) {
                String kw = e.getKey().toLowerCase(Locale.ROOT);
                if (kw.length() < 2 || kw.matches("\\d+")) continue;
                double w = e.getValue();
                if (item.nameLower.contains(kw)) { kwScore += w * 2.4; hitCount++; }
                else if (item.brandLower.contains(kw)) { kwScore += w * 1.4; hitCount++; }
                else if (item.descLower.contains(kw)) { kwScore += w * 1.2; hitCount++; }
            }
            if (hitCount > 0) {
                hasSignal = true;
                score += kwScore;
                if (hitCount >= 2) score += 2.0;
                if (hitCount >= 3) score += 2.0;
            }
            if (!colors.isEmpty()) {
                int colorHit = 0;
                for (String c : colors) {
                    if (item.nameLower.contains(c) || item.descLower.contains(c)) colorHit++;
                }
                if (colorHit > 0) { score += 1.5 * colorHit; hasSignal = true; }
            }
            if (!hasSignal) {
                score = 0.15 + item.quality * 0.15;
            } else {
                score += item.quality * 0.5;
            }
            if (score > 0.05) {
                rows.add(new Row(item, score, explainImageMatch(item, intent, colors),
                        highlight(item.product.getName(), intent)));
            }
        }

        rows.sort((a, b) -> Double.compare(b.score, a.score));
        int limit = Math.min(MAX_IMAGE_RESULT, rows.size());
        double max = limit > 0 ? rows.get(0).score : 1.0;
        if (max <= 0) max = 1.0;
        List<Map<String, Object>> matches = new ArrayList<>();
        int hasSignalCount = (int) rows.stream().filter(r -> r.score >= 0.5).count();
        double imageRef = computeImageRef(intent, colors);
        for (int i = 0; i < limit; i++) {
            Row r = rows.get(i);
            Map<String, Object> m = toRow(r.item);
            double ratio = imageRef > 0 ? r.score / imageRef : (max > 0 ? r.score / max : 0);
            int match = (int) Math.round(Math.max(0, Math.min(1.0, ratio)) * 100);
            // 仅靠兜底分（无任何语义信号）的商品，匹配度封顶 30%
            if (r.score < 0.5 && match > 30) match = 30;
            m.put("match", match);
            m.put("reasons", r.reasons);
            m.put("highlight", r.highlight);
            matches.add(m);
        }

        // 6. 识别摘要
        List<String> detected = new ArrayList<>();
        if (!intent.getBrands().isEmpty()) detected.add("品牌: " + String.join("、", intent.getBrands()));
        if (!intent.getCategoryNames().isEmpty()) detected.add("品类: " + String.join("、", intent.getCategoryNames()));
        if (!colors.isEmpty()) detected.add("色系: " + String.join("、", colors));
        List<String> features = new ArrayList<>();
        for (String t : fileTerms) {
            String low = t.toLowerCase(Locale.ROOT);
            if (low.length() >= 2 && !low.matches("\\d+")
                    && !intent.getBrands().toString().toLowerCase(Locale.ROOT).contains(low)
                    && !intent.getCategoryNames().toString().toLowerCase(Locale.ROOT).contains(low)) {
                features.add(t);
            }
        }
        if (!features.isEmpty()) detected.add("特征: " + String.join("、", features.subList(0, Math.min(4, features.size()))));
        if (visionUsed) detected.add("AI描述: " + visionCaption);

        result.put("matches", matches);
        result.put("detected", detected);
        result.put("caption", visionCaption);
        result.put("visionEnabled", visionEnabled && StringUtils.hasText(visionApiKey));
        result.put("visionUsed", visionUsed);
        result.put("count", matches.size());
        return result;
    }

    /** 以图搜图的参考满分 */
    private double computeImageRef(AiIntent intent, Set<String> colors) {
        double ref = 0;
        if (!intent.getBrands().isEmpty()) ref += 14.0 * Math.min(3, intent.getBrands().size());
        if (!intent.getCategoryIds().isEmpty()) ref += 8.0;
        double kwMax = 0;
        for (Map.Entry<String, Double> e : intent.getKeywords().entrySet()) {
            if (e.getKey().length() < 2 || e.getKey().matches("\\d+")) continue;
            kwMax += e.getValue() * 2.0;
            if (kwMax >= 12) { kwMax = 12; break; }
        }
        ref += kwMax;
        if (!colors.isEmpty()) ref += 1.5 * Math.min(3, colors.size());
        ref += 0.65;
        if (ref <= 0) ref = 1.0;
        return ref;
    }

    private List<String> explainImageMatch(IndexItem item, AiIntent intent, Set<String> colors) {
        List<String> reasons = new ArrayList<>();
        for (String b : intent.getBrands()) {
            String bl = b.toLowerCase(Locale.ROOT);
            if (item.brandLower.contains(bl) || item.nameLower.contains(bl)) {
                reasons.add("品牌「" + b + "」");
                break;
            }
        }
        for (String kw : intent.getKeywords().keySet()) {
            String k = kw.toLowerCase(Locale.ROOT);
            if (k.length() >= 2 && (item.nameLower.contains(k) || item.descLower.contains(k))) {
                reasons.add("特征「" + kw + "」");
                if (reasons.size() >= 2) break;
            }
        }
        for (String c : colors) {
            if (item.nameLower.contains(c) || item.descLower.contains(c)) {
                reasons.add("色调「" + c + "」");
                break;
            }
        }
        if (reasons.isEmpty()) reasons.add("外观风格相近");
        return reasons;
    }

    /** 调用兼容 OpenAI 协议的视觉模型生成图片描述（失败不阻断主流程） */
    private String callVisionModel(String imageDataUrl, String hint) {
        try {
            SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
            factory.setConnectTimeout(visionTimeout);
            factory.setReadTimeout(visionTimeout);
            RestTemplate restTemplate = new RestTemplate(factory);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(visionApiKey);

            String prompt = "请用中文简要描述这张图片中的商品：包括品类（如手办、盲盒、积木、毛绒玩偶）、品牌、颜色、风格和主体形象，50字以内，只输出描述文本。"
                    + (StringUtils.hasText(hint) ? " 参考提示：" + hint : "");

            Map<String, Object> imageUrl = new LinkedHashMap<>();
            imageUrl.put("url", imageDataUrl);
            Map<String, Object> imageContent = new LinkedHashMap<>();
            imageContent.put("type", "image_url");
            imageContent.put("image_url", imageUrl);
            Map<String, Object> textContent = new LinkedHashMap<>();
            textContent.put("type", "text");
            textContent.put("text", prompt);

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", visionModel);
            body.put("max_tokens", 200);
            body.put("messages", List.of(Map.of("role", "user", "content", List.of(textContent, imageContent))));

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            String url = visionBaseUrl.endsWith("/") ? visionBaseUrl + "chat/completions" : visionBaseUrl + "/chat/completions";
            String response = restTemplate.postForObject(url, entity, String.class);
            if (response == null) return null;
            JsonNode root = objectMapper.readTree(response);
            JsonNode content = root.path("choices").path(0).path("message").path("content");
            return content.isTextual() ? content.asText().trim() : null;
        } catch (Exception e) {
            log.warn("视觉模型调用失败，已降级为本地识别: {}", e.getMessage());
            return null;
        }
    }

    // ========================= 3. AI 个性化推荐 =========================

    /**
     * 个性化推荐：基于当前商品 / 用户历史行为（收藏、购物车、订单、评价）/ 商品质量综合排序。
     *
     * @param productId 当前商品（详情页场景）
     * @param userId    当前登录用户（可为空，匿名走热门与精选）
     * @param limit     返回数量
     * @param mode      模式：all / home / detail
     */
    public Map<String, Object> recommend(Long productId, Long userId, int limit, String mode) {
        int size = Math.max(1, Math.min(limit <= 0 ? 8 : limit, 40));
        IndexSnapshot snap = getIndex();

        Map<Long, Double> itemScores = new HashMap<>();
        for (IndexItem it : snap.items) {
            itemScores.put(it.product.getId(), 1.0 + it.quality * 1.5);
        }

        List<String> reasons = new ArrayList<>();
        boolean personalized = false;
        IndexItem seed = productId != null ? snap.byId.get(productId) : null;

        // 1) 与当前商品相似
        if (seed != null) {
            personalized = true;
            reasons.add("与当前商品相似");
            for (IndexItem it : snap.items) {
                if (it.product.getId().equals(seed.product.getId())) continue;
                double sim = contentSimilarity(seed, it);
                if (sim > 0) itemScores.merge(it.product.getId(), sim, Double::sum);
            }
        }

        // 2) 用户行为画像
        if (userId != null) {
            UserProfile profile = buildUserProfile(userId, snap);
            boolean hasBehavior = !profile.favoriteProducts.isEmpty() || !profile.cartProducts.isEmpty()
                    || !profile.orderedProducts.isEmpty() || !profile.categories.isEmpty()
                    || !profile.brands.isEmpty();
            if (hasBehavior) {
                personalized = true;
                reasons.add("根据你的收藏、购物车与购买记录");
                for (IndexItem it : snap.items) {
                    Long pid = it.product.getId();
                    boolean owned = profile.favoriteProducts.contains(pid)
                            || profile.cartProducts.contains(pid) || profile.orderedProducts.contains(pid);
                    if (owned) {
                        itemScores.put(pid, itemScores.get(pid) * 0.15); // 已拥有/已加购 → 降低重复推荐
                        continue;
                    }
                    double p = 0;
                    for (Map.Entry<Long, Double> ce : profile.categories.entrySet()) {
                        if (it.catIdSet.contains(ce.getKey())) p += ce.getValue() * 1.8;
                    }
                    for (Map.Entry<String, Double> be : profile.brands.entrySet()) {
                        if (it.brandLower.contains(be.getKey())) p += be.getValue() * 1.5;
                    }
                    for (IndexItem seedItem : profile.seeds) {
                        p += contentSimilarity(seedItem, it) * 0.8;
                    }
                    if (p > 0) itemScores.merge(pid, p, Double::sum);
                }
            }
        }

        if (!personalized) reasons.add("热销与编辑精选");

        List<Row> rows = new ArrayList<>();
        for (IndexItem it : snap.items) {
            Long pid = it.product.getId();
            if (seed != null && pid.equals(seed.product.getId())) continue;
            double s = itemScores.getOrDefault(pid, 0.0);
            if (s <= 0.5) continue;
            rows.add(new Row(it, s, buildRecommendReasons(it, seed), highlight(it.product.getName(), new AiIntent())));
        }
        rows.sort((a, b) -> Double.compare(b.score, a.score));

        int top = Math.min(size, rows.size());
        double max = top > 0 ? rows.get(0).score : 1.0;
        if (max <= 0) max = 1.0;
        List<Map<String, Object>> items = new ArrayList<>();
        for (int i = 0; i < top; i++) {
            Row r = rows.get(i);
            Map<String, Object> m = toRow(r.item);
            m.put("match", (int) Math.round((r.score / max) * 100));
            m.put("reasons", r.reasons);
            items.add(m);
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("reason", String.join(" · ", reasons));
        out.put("reasons", reasons);
        out.put("personalized", personalized);
        out.put("mode", mode == null ? "all" : mode);
        out.put("total", items.size());
        return out;
    }

    private List<String> buildRecommendReasons(IndexItem it, IndexItem seed) {
        List<String> reasons = new ArrayList<>();
        if (seed != null) {
            boolean sameBrand = !seed.brandLower.isEmpty() && seed.brandLower.equals(it.brandLower);
            boolean sameCat = seed.product.getCategoryId() != null
                    && seed.product.getCategoryId().equals(it.product.getCategoryId());
            if (sameBrand) reasons.add("同品牌「" + it.product.getBrand() + "」");
            if (sameCat) reasons.add("同类热门");
            if (reasons.isEmpty()) reasons.add("风格相近");
        }
        if (Boolean.TRUE.equals(it.product.getIsHot())) reasons.add("热销");
        if (Boolean.TRUE.equals(it.product.getIsNew())) reasons.add("新品");
        if (Boolean.TRUE.equals(it.product.getIsRecommend()) && reasons.size() < 3) reasons.add("精选推荐");
        if (reasons.isEmpty()) reasons.add("人气推荐");
        return reasons.subList(0, Math.min(3, reasons.size()));
    }

    /** 商品内容相似度（同分类/同品牌/token 重合/价位接近） */
    private double contentSimilarity(IndexItem a, IndexItem b) {
        double sim = 0;
        if (a.product.getCategoryId() != null && a.product.getCategoryId().equals(b.product.getCategoryId())) sim += 3.0;
        if (!a.brandLower.isEmpty() && a.brandLower.equals(b.brandLower)) sim += 3.5;
        if (!a.tokens.isEmpty() && !b.tokens.isEmpty()) {
            int inter = 0;
            for (String t : a.tokens) if (b.tokens.contains(t)) inter++;
            double jaccard = (double) inter / (a.tokens.size() + b.tokens.size() - inter);
            sim += jaccard * 4.0;
        }
        if (a.price != null && b.price != null && a.price.doubleValue() > 0 && b.price.doubleValue() > 0) {
            double hi = Math.max(a.price.doubleValue(), b.price.doubleValue());
            double ratio = Math.min(a.price.doubleValue(), b.price.doubleValue()) / hi;
            sim += ratio * 0.6;
        }
        return sim;
    }

    /** 用户画像：分类偏好、品牌偏好、行为商品集合 */
    private UserProfile buildUserProfile(Long userId, IndexSnapshot snap) {
        UserProfile p = new UserProfile();
        Map<Long, Double> catWeights = new HashMap<>();
        Map<String, Double> brandWeights = new HashMap<>();
        try {
            // 收藏（2.0）
            for (Favorite f : favoriteMapper.selectList(new LambdaQueryWrapper<Favorite>().eq(Favorite::getUserId, userId))) {
                if (f.getProductId() == null) continue;
                p.favoriteProducts.add(f.getProductId());
                addPreference(snap, f.getProductId(), 2.0, catWeights, brandWeights, p);
            }
            // 购物车（1.6）
            for (Cart c : cartMapper.selectList(new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, userId))) {
                if (c.getProductId() == null) continue;
                p.cartProducts.add(c.getProductId());
                addPreference(snap, c.getProductId(), 1.6, catWeights, brandWeights, p);
            }
            // 订单（2.4）
            List<Order> orders = orderMapper.selectList(new LambdaQueryWrapper<Order>().eq(Order::getUserId, userId));
            if (!orders.isEmpty()) {
                Set<Long> orderIds = orders.stream().map(Order::getId).collect(Collectors.toSet());
                for (OrderItem oi : orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>().in(OrderItem::getOrderId, orderIds))) {
                    if (oi.getProductId() == null) continue;
                    p.orderedProducts.add(oi.getProductId());
                    addPreference(snap, oi.getProductId(), 2.4, catWeights, brandWeights, p);
                }
            }
            // 评价（好评 1.2 / 差评 0.4）
            for (ProductReview r : productReviewMapper.selectList(new LambdaQueryWrapper<ProductReview>().eq(ProductReview::getUserId, userId))) {
                if (r.getProductId() == null) continue;
                double w = r.getRating() != null && r.getRating() >= 4 ? 1.2 : 0.4;
                addPreference(snap, r.getProductId(), w, catWeights, brandWeights, p);
            }
        } catch (Exception e) {
            log.warn("构建用户画像失败", e);
        }

        double maxCat = catWeights.values().stream().max(Double::compare).orElse(1.0);
        catWeights.forEach((k, v) -> p.categories.put(k, v / maxCat));
        double maxBrand = brandWeights.values().stream().max(Double::compare).orElse(1.0);
        brandWeights.forEach((k, v) -> p.brands.put(k, v / maxBrand));
        // 相似度种子最多 10 个
        p.seeds = p.seeds.size() > 10 ? p.seeds.subList(0, 10) : p.seeds;
        return p;
    }

    private void addPreference(IndexSnapshot snap, Long productId, double weight,
                               Map<Long, Double> catWeights, Map<String, Double> brandWeights, UserProfile p) {
        IndexItem it = snap.byId.get(productId);
        if (it == null) return;
        if (it.product.getCategoryId() != null) catWeights.merge(it.product.getCategoryId(), weight, Double::sum);
        if (!it.brandLower.isEmpty()) brandWeights.merge(it.brandLower, weight, Double::sum);
        p.seeds.add(it);
    }

    private static class UserProfile {
        Set<Long> favoriteProducts = new HashSet<>();
        Set<Long> cartProducts = new HashSet<>();
        Set<Long> orderedProducts = new HashSet<>();
        Map<Long, Double> categories = new HashMap<>();
        Map<String, Double> brands = new HashMap<>();
        List<IndexItem> seeds = new ArrayList<>();
    }

    /**
     * 商品详情页"猜你喜欢 / 搭配推荐"：结合当前商品与登录用户的偏好。
     * 当存在登录用户时，会优先推荐用户偏好的分类/品牌，且排除当前商品。
     */
    public Map<String, Object> getRelatedForDetail(Long productId, Long userId, int limit) {
        return recommend(productId, userId, limit, "detail");
    }

    /**
     * 获取指定用户的个性化推荐（按用户 ID 拉取画像），用于首页"猜你喜欢"。
     */
    public Map<String, Object> recommendForUser(Long userId, int limit) {
        return recommend(null, userId, limit, "home");
    }

    // ========================= 索引构建（带缓存） =========================

    private IndexSnapshot getIndex() {
        IndexSnapshot snap = cache;
        if (snap != null && System.currentTimeMillis() - snap.createdAt < INDEX_TTL_MS) {
            return snap;
        }
        synchronized (this) {
            if (cache != null && System.currentTimeMillis() - cache.createdAt < INDEX_TTL_MS) {
                return cache;
            }
            IndexSnapshot built = buildIndex();
            cache = built;
            return built;
        }
    }

    /** 商品增删改后调用，立即失效索引缓存 */
    public void evictIndex() {
        cache = null;
    }

    private IndexSnapshot buildIndex() {
        IndexSnapshot snap = new IndexSnapshot();
        snap.createdAt = System.currentTimeMillis();

        List<Product> products = productMapper.selectList(
                new LambdaQueryWrapper<Product>().eq(Product::getStatus, true));
        List<Category> categories = allCategories();
        Map<Long, Category> categoryMap = categories.stream()
                .collect(Collectors.toMap(Category::getId, c -> c, (a, b) -> a));
        Map<Long, Seller> sellerMap = new HashMap<>();
        try {
            for (Seller s : sellerMapper.selectList(null)) sellerMap.put(s.getId(), s);
        } catch (Exception e) {
            log.warn("加载商家信息失败: {}", e.getMessage());
        }

        // 评分聚合
        Map<Long, double[]> reviewStats = new HashMap<>();
        try {
            for (ProductReview pr : productReviewMapper.selectList(
                    new LambdaQueryWrapper<ProductReview>().eq(ProductReview::getIsShow, 1))) {
                if (pr.getProductId() == null || pr.getRating() == null) continue;
                double[] st = reviewStats.computeIfAbsent(pr.getProductId(), k -> new double[]{0, 0});
                st[0] += pr.getRating();
                st[1] += 1;
            }
        } catch (Exception e) {
            log.warn("加载评价统计失败: {}", e.getMessage());
        }

        int maxSales = products.stream().mapToInt(p -> p.getSalesCount() == null ? 0 : p.getSalesCount()).max().orElse(1);
        if (maxSales <= 0) maxSales = 1;

        List<IndexItem> items = new ArrayList<>(products.size());
        Map<Long, IndexItem> byId = new LinkedHashMap<>();
        Set<String> brands = new LinkedHashSet<>();

        for (Product p : products) {
            IndexItem it = new IndexItem();
            it.product = p;
            Seller seller = p.getSellerId() != null ? sellerMap.get(p.getSellerId()) : null;

            // 补全品牌/商家信息，只写入索引项用于展示，绝不修改实体，避免污染查询结果
            String brand = p.getBrand();
            if (!StringUtils.hasText(brand) && seller != null) {
                brand = StringUtils.hasText(seller.getBrandName()) ? seller.getBrandName() : seller.getSellerName();
            }
            String sellerName = p.getSellerName();
            if (sellerName == null && seller != null) sellerName = seller.getSellerName();

            it.nameLower = safeLower(p.getName());
            it.descLower = safeLower(p.getDescription());
            it.brandLower = safeLower(brand);
            it.brand = brand;
            it.sellerName = sellerName;
            it.mainImage = p.getMainImage() != null ? p.getMainImage() : p.getImage();
            it.price = p.getPrice() == null ? BigDecimal.ZERO : p.getPrice();
            it.sales = p.getSalesCount() == null ? 0 : p.getSalesCount();

            // 分类（含父级）
            Set<Long> catIds = new LinkedHashSet<>();
            List<String> catNames = new ArrayList<>();
            Category c = p.getCategoryId() != null ? categoryMap.get(p.getCategoryId()) : null;
            if (c != null) {
                catIds.add(c.getId());
                catNames.add(c.getName());
                if (c.getParentId() != null && c.getParentId() != 0) {
                    Category parent = categoryMap.get(c.getParentId());
                    if (parent != null) {
                        catIds.add(parent.getId());
                        catNames.add(parent.getName());
                    }
                }
            }
            it.catIdSet = catIds;
            it.catNames = catNames;
            it.catLower = String.join(" ", catNames).toLowerCase(Locale.ROOT);

            // 相似度 token
            Set<String> tokens = new HashSet<>();
            for (String tok : it.nameLower.split("[\\s\\-/|,，·]+")) {
                if (tok.length() >= 2 && !tok.matches("\\d+")) tokens.add(tok);
            }
            for (String tok : it.catLower.split("\\s+")) {
                if (tok.length() >= 2) tokens.add(tok);
            }
            it.tokens = tokens;

            // 质量分 0~1：销量 35% + 推荐标签 + 评分 + 库存
            double quality = Math.min(1.0, it.sales / (double) maxSales) * 0.35;
            if (Boolean.TRUE.equals(p.getIsHot())) quality += 0.2;
            if (Boolean.TRUE.equals(p.getIsNew())) quality += 0.12;
            if (Boolean.TRUE.equals(p.getIsRecommend())) quality += 0.15;
            double[] st = reviewStats.get(p.getId());
            if (st != null && st[1] > 0) quality += (st[0] / st[1] / 5.0) * 0.25;
            if (p.getStock() != null && p.getStock() > 0) quality += 0.05;
            it.quality = Math.min(1.0, quality);

            items.add(it);
            byId.put(p.getId(), it);
            if (StringUtils.hasText(p.getBrand())) brands.add(p.getBrand().trim());
            if (StringUtils.hasText(p.getSellerName())) brands.add(p.getSellerName().trim());
        }

        snap.items = items;
        snap.byId = byId;
        snap.categories = categories;
        snap.brands = new ArrayList<>(brands);
        return snap;
    }

    private List<Category> allCategories() {
        try {
            return categoryMapper.selectList(null);
        } catch (Exception e) {
            return List.of();
        }
    }

    // ========================= 通用工具 =========================

    private Map<String, Object> toRow(IndexItem it) {
        Product p = it.product;
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", p.getId());
        row.put("name", p.getName());
        row.put("brand", it.brand);
        row.put("sellerName", it.sellerName);
        row.put("price", p.getPrice());
        row.put("originalPrice", p.getOriginalPrice());
        row.put("image", it.mainImage);
        row.put("salesCount", p.getSalesCount());
        row.put("categoryId", p.getCategoryId());
        row.put("isHot", p.getIsHot());
        row.put("isNew", p.getIsNew());
        row.put("isRecommend", p.getIsRecommend());
        row.put("stock", p.getStock());
        return row;
    }

    private String safeLower(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT);
    }

    /** 从文件名/描述中提取有意义的词（去除扩展名、编号、角度等噪音） */
    private List<String> extractTermsFromText(String text) {
        List<String> terms = new ArrayList<>();
        if (!StringUtils.hasText(text)) return terms;
        String t = text.replaceAll("(?i)\\.(jpg|jpeg|png|webp|gif|bmp)$", "");
        for (String stop : NOISE_WORDS) t = t.replace(stop, " ");
        t = t.replaceAll("[\\[\\]()（）【】\\d]+", " ");
        for (String part : t.split("[\\s\\-_,，。；;、/|]+")) {
            String s = part.trim();
            if (s.length() >= 2 && !s.matches("[a-zA-Z]")) terms.add(s);
        }
        return terms;
    }

    private Set<String> extractColors(String text) {
        Set<String> colors = new LinkedHashSet<>();
        if (!StringUtils.hasText(text)) return colors;
        Matcher m = COLOR_PATTERN.matcher(text);
        while (m.find()) colors.add(m.group());
        return colors;
    }

    private String stripDataUrl(String imageBase64) {
        if (imageBase64 == null) return "";
        int idx = imageBase64.indexOf(',');
        if (imageBase64.startsWith("data:") && idx > 0) return imageBase64.substring(idx + 1);
        return imageBase64;
    }

    private byte[] decodeBase64(String b64) {
        try {
            return Base64.getDecoder().decode(b64);
        } catch (Exception e) {
            return null;
        }
    }
}
