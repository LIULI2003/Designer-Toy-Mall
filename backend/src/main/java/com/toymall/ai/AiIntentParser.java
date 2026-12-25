package com.toymall.ai;

import com.toymall.entity.Category;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * AI 搜索意图解析器
 * <p>
 * 纯本地规则 + 词库实现，不依赖外部大模型即可完成：
 * 分类识别、品牌识别、价格预算抽取、热度/新品/推荐意图识别、中英文分词与停用词过滤。
 */
@Component
public class AiIntentParser {

    /** 分类 -> 口语化同义词（命中后映射到该分类，包含父分类以扩大召回） */
    private static final Map<String, List<String>> CATEGORY_SYNONYMS = new LinkedHashMap<>();

    static {
        CATEGORY_SYNONYMS.put("手办模型", Arrays.asList("手办", "模型", "摆件", "雕像", "gk", "景品", "大娃", "树脂"));
        CATEGORY_SYNONYMS.put("盲盒", Arrays.asList("盲盒", "抽盒", "盲抽", "惊喜盒", "盒蛋", "泡泡玛特", "pop mart", "popmart", "盲盒手办"));
        CATEGORY_SYNONYMS.put("积木", Arrays.asList("积木", "乐高", "lego", "拼装", "拼搭", "积木模型", "积木玩具"));
        CATEGORY_SYNONYMS.put("玩偶公仔", Arrays.asList("玩偶", "公仔", "毛绒", "毛绒玩具", "娃娃", "抱枕", "玩偶公仔", "毛绒公仔"));
        CATEGORY_SYNONYMS.put("卡通衍生品", Arrays.asList("卡通", "衍生品", "周边", "卡通周边"));
        CATEGORY_SYNONYMS.put("动漫手办", Arrays.asList("动漫", "二次元", "番剧", "动漫人物", "漫改"));
        CATEGORY_SYNONYMS.put("电影手办", Arrays.asList("电影", "影视", "电影人物", "影视周边"));
        CATEGORY_SYNONYMS.put("游戏手办", Arrays.asList("游戏", "游戏角色", "电竞", "手游"));
        CATEGORY_SYNONYMS.put("设计师盲盒", Arrays.asList("设计师盲盒", "潮流盲盒", "潮玩盲盒", "艺术盲盒"));
        CATEGORY_SYNONYMS.put("联名盲盒", Arrays.asList("联名盲盒", "联名款", "联名", "跨界", "合作款"));
        CATEGORY_SYNONYMS.put("限定盲盒", Arrays.asList("限定盲盒", "限定款", "限定", "限量", "限量版", "绝版"));
        CATEGORY_SYNONYMS.put("科技积木", Arrays.asList("科技积木", "科技组", "机械组", "机械积木", "工程车", "起重机", "吊车", "卡车", "越野"));
        CATEGORY_SYNONYMS.put("城市积木", Arrays.asList("城市积木", "城市", "街景", "建筑", "城堡", "沙盘", "城市模型"));
        CATEGORY_SYNONYMS.put("军事积木", Arrays.asList("军事", "军事积木", "军迷", "坦克", "导弹车", "军舰", "战机", "导弹"));
        CATEGORY_SYNONYMS.put("毛绒公仔", Arrays.asList("毛绒公仔", "毛绒挂件", "毛绒玩偶", "毛绒手办", "毛绒玩具"));
        CATEGORY_SYNONYMS.put("仿真动物", Arrays.asList("动物", "仿真动物", "仿真", "小猫", "小狗", "猫咪", "兔子", "狐狸"));
        CATEGORY_SYNONYMS.put("拼接玩偶", Arrays.asList("拼接", "拼接玩偶", "拼装玩偶", "积木玩偶"));
        CATEGORY_SYNONYMS.put("卡通挂件", Arrays.asList("挂件", "吊饰", "包包挂件", "钥匙扣", "挂饰", "卡通挂件"));
        CATEGORY_SYNONYMS.put("卡通文具", Arrays.asList("文具", "笔记本", "笔袋", "书签", "卡通文具"));
        CATEGORY_SYNONYMS.put("卡通家居", Arrays.asList("家居", "家居装饰", "桌面摆件", "灯饰", "卡通家居"));
    }

    /** 分类 -> 父分类（用于扩大召回：用户说"手办"，积木里的手办也能被召回） */
    private static final Map<String, String> CATEGORY_PARENT = new LinkedHashMap<>();

    static {
        CATEGORY_PARENT.put("动漫手办", "手办模型");
        CATEGORY_PARENT.put("电影手办", "手办模型");
        CATEGORY_PARENT.put("游戏手办", "手办模型");
        CATEGORY_PARENT.put("设计师盲盒", "盲盒");
        CATEGORY_PARENT.put("联名盲盒", "盲盒");
        CATEGORY_PARENT.put("限定盲盒", "盲盒");
        CATEGORY_PARENT.put("科技积木", "积木");
        CATEGORY_PARENT.put("城市积木", "积木");
        CATEGORY_PARENT.put("军事积木", "积木");
        CATEGORY_PARENT.put("毛绒公仔", "玩偶公仔");
        CATEGORY_PARENT.put("仿真动物", "玩偶公仔");
        CATEGORY_PARENT.put("拼接玩偶", "玩偶公仔");
        CATEGORY_PARENT.put("卡通挂件", "卡通衍生品");
        CATEGORY_PARENT.put("卡通文具", "卡通衍生品");
        CATEGORY_PARENT.put("卡通家居", "卡通衍生品");
    }

    /** 通用风格/属性词（用于关键词加权与解释） */
    private static final Map<String, Double> STYLE_KEYWORDS = new LinkedHashMap<>();

    static {
        STYLE_KEYWORDS.put("国风", 2.2); STYLE_KEYWORDS.put("古风", 2.2); STYLE_KEYWORDS.put("中式", 1.8);
        STYLE_KEYWORDS.put("赛博朋克", 2.2); STYLE_KEYWORDS.put("机甲", 2.2); STYLE_KEYWORDS.put("机器人", 1.8);
        STYLE_KEYWORDS.put("甜酷", 1.8); STYLE_KEYWORDS.put("治愈", 1.8); STYLE_KEYWORDS.put("可爱", 1.6);
        STYLE_KEYWORDS.put("萌", 1.5); STYLE_KEYWORDS.put("酷炫", 1.5); STYLE_KEYWORDS.put("高定", 1.6);
        STYLE_KEYWORDS.put("限定", 2.0); STYLE_KEYWORDS.put("限量", 2.0); STYLE_KEYWORDS.put("绝版", 1.8);
        STYLE_KEYWORDS.put("联名", 2.0); STYLE_KEYWORDS.put("平价", 1.2); STYLE_KEYWORDS.put("高级", 1.2);
        STYLE_KEYWORDS.put("礼物", 1.4); STYLE_KEYWORDS.put("送礼", 1.4); STYLE_KEYWORDS.put("生日", 1.4);
        STYLE_KEYWORDS.put("收藏", 1.2); STYLE_KEYWORDS.put("展示", 1.2); STYLE_KEYWORDS.put("摆件", 1.4);
        STYLE_KEYWORDS.put("大娃", 1.8); STYLE_KEYWORDS.put("乐高", 2.2);
        STYLE_KEYWORDS.put("婚纱", 1.5); STYLE_KEYWORDS.put("童话", 1.5); STYLE_KEYWORDS.put("天使", 1.8);
        STYLE_KEYWORDS.put("骷髅", 1.8); STYLE_KEYWORDS.put("熊猫", 1.8); STYLE_KEYWORDS.put("龙", 1.6);
        STYLE_KEYWORDS.put("狐狸", 1.8); STYLE_KEYWORDS.put("猫", 1.4); STYLE_KEYWORDS.put("兔", 1.4);
        STYLE_KEYWORDS.put("狗", 1.2); STYLE_KEYWORDS.put("樱花", 1.6); STYLE_KEYWORDS.put("粉色", 1.6);
        STYLE_KEYWORDS.put("黑金", 1.6); STYLE_KEYWORDS.put("透明", 1.3); STYLE_KEYWORDS.put("发光", 1.5);
        STYLE_KEYWORDS.put("可动", 1.6); STYLE_KEYWORDS.put("成品", 1.4); STYLE_KEYWORDS.put("场景", 1.4);
        STYLE_KEYWORDS.put("新人", 1.2); STYLE_KEYWORDS.put("入门", 1.2);
    }

    /** 停用词：这些词不参与商品匹配 */
    private static final Set<String> STOPWORDS = new HashSet<>(Arrays.asList(
            "的", "了", "找", "想", "要", "买", "求", "搜", "搜索", "找找", "看看", "推荐", "来个", "来一个", "来款",
            "有没有", "什么", "哪些", "哪个", "怎么", "如何", "请问", "帮我", "给我", "我要", "我想", "喜欢", "适合", "适合送",
            "一下", "一些", "一个", "一款", "那种", "这种", "便宜", "便宜点", "划算", "实惠", "性价比",
            "最", "很", "非常", "比较", "特别", "超", "好", "不错", "热门", "流行", "爆款", "热卖", "畅销",
            "最新", "新款", "新品", "刚出", "上新", "值得", "购买", "入手", "款", "个", "件", "只", "套",
            "元", "块", "钱", "左右", "以内", "以下", "以上", "不超过", "不到", "低于", "高于", "超过", "大约", "大概",
            "是", "在", "有", "和", "与", "或", "及", "中", "里", "上", "到", "把", "被", "让", "给", "对", "为",
            "这", "那", "哪", "谁", "吗", "呢", "吧", "啊", "呀", "哦", "嗯", "我", "你", "他", "她",
            "商品", "产品", "东西", "玩意", "玩具", "潮玩", "摆件", "摆饰", "装饰", "礼品", "礼物",
            "现在", "今天", "最近", "今年", "新出", "刚上市", "上市", "发布",
            "ai", "查找", "查", "问", "请问一下", "看看有没有", "有没有卖",
            "女朋友", "男朋友", "男友", "女友", "女生", "闺蜜", "老婆", "孩子", "小朋友", "儿童", "宝宝",
            "送女朋友", "送男友", "送女生", "送闺蜜", "送老婆", "送男朋友", "送朋友", "送人", "送孩子",
            "好看", "漂亮", "精致", "高质量", "品质", "性价比高", "预算", "价位",
            "对比", "比较", "区别", "差异", "分别", "他们", "它们", "这几款", "这几件", "这几只", "这些",
            "哪个好", "哪款好", "哪个更", "哪个值", "怎么选", "选哪个", "划算", "pk"
    ));

    /** 金额表达式 */
    private static final Pattern PRICE_RANGE = Pattern.compile(
            "(\\d+(?:\\.\\d+)?)\\s*(?:元|块|rmb|¥|人民币)?\\s*(?:-|~|—|到|至)\\s*(\\d+(?:\\.\\d+)?)\\s*(?:元|块)?");
    private static final Pattern PRICE_UNDER = Pattern.compile(
            "(?:不超过|不高于|不到|低于|少于|小于|最多|顶多|之内|以内|以下|≤|<)\\s*(\\d+(?:\\.\\d+)?)\\s*(?:元|块)?");
    private static final Pattern PRICE_OVER = Pattern.compile(
            "(?:超过|高于|大于|至少|最少|以上|≥|>)\\s*(\\d+(?:\\.\\d+)?)\\s*(?:元|块)?");
    private static final Pattern PRICE_AROUND = Pattern.compile(
            "(?:大约|大概|约|差不多|附近|左右)\\s*(\\d+(?:\\.\\d+)?)\\s*(?:元|块)?|(\\d+(?:\\.\\d+)?)\\s*(?:元|块)?\\s*(?:左右|上下|附近)");
    private static final Pattern PRICE_EXACT = Pattern.compile(
            "(\\d+(?:\\.\\d+)?)\\s*(?:元|块|rmb|¥)");
    private static final Pattern PRICE_SUFFIX = Pattern.compile(
            "(\\d+(?:\\.\\d+)?)\\s*(?:元|块)?\\s*(?:以内|以下|之内)");
    /** "预算200" / "预算 200 元" → 视为上限 */
    private static final Pattern PRICE_BUDGET = Pattern.compile(
            "预算\\s*(?:是|为|在)?\\s*(\\d+(?:\\.\\d+)?)\\s*(?:元|块)?");

    /** 解析搜索文本 */
    public AiIntent parse(String query, List<Category> categories, List<String> knownBrands) {
        AiIntent intent = new AiIntent();
        intent.setQuery(query == null ? "" : query.trim());
        String raw = intent.getQuery();
        String text = raw.toLowerCase(Locale.ROOT);
        if (!StringUtils.hasText(text)) {
            return intent;
        }

        // 1. 价格预算（先剥离价格，避免数字干扰后续识别）
        String noPrice = parsePrice(text, intent);
        // 2. 排序/热度/推荐意图
        parseIntentFlags(text, intent);
        // 3. 品牌识别（先识别，后续分类匹配要剔除品牌词，避免"高达模型"被误判成"模型"分类）
        parseBrands(noPrice, knownBrands, intent);
        String noBrand = noPrice;
        for (String b : intent.getBrands()) {
            noBrand = noBrand.replace(b.toLowerCase(Locale.ROOT), " ");
        }
        // 4. 分类识别（基于分类树 + 同义词）
        parseCategory(noBrand, categories, intent);
        // 5. 关键词抽取
        parseKeywords(noBrand, intent);

        buildSummary(intent);
        return intent;
    }

    /** 解析价格，返回去除价格表达后的文本 */
    private String parsePrice(String text, AiIntent intent) {
        // 超长数字串几乎不可能是价格（多为型号/乱码），先抹掉，避免 new BigDecimal 解析大数拖慢或异常
        String work = text.replaceAll("\\d{16,}", " ");

        // 先探测范围/上限/下限，避免 "300元到500元" 被 EXACT 误判
        Matcher m = PRICE_RANGE.matcher(work);
        if (m.find()) {
            BigDecimal low = new BigDecimal(m.group(1));
            BigDecimal high = new BigDecimal(m.group(2));
            if (low.compareTo(high) > 0) {
                BigDecimal t = low; low = high; high = t;
            }
            intent.setMinPrice(low);
            intent.setMaxPrice(high);
            work = work.substring(0, m.start()) + " " + work.substring(m.end());
        } else {
            Matcher under = PRICE_UNDER.matcher(work);
            if (under.find()) {
                intent.setMaxPrice(new BigDecimal(under.group(1)));
                work = work.substring(0, under.start()) + " " + work.substring(under.end());
            } else {
                Matcher suffix = PRICE_SUFFIX.matcher(work);
                if (suffix.find()) {
                    intent.setMaxPrice(new BigDecimal(suffix.group(1)));
                    work = work.substring(0, suffix.start()) + " " + work.substring(suffix.end());
                }
            }

            if (intent.getMaxPrice() == null) {
                Matcher over = PRICE_OVER.matcher(work);
                if (over.find()) {
                    intent.setMinPrice(new BigDecimal(over.group(1)));
                    work = work.substring(0, over.start()) + " " + work.substring(over.end());
                }
            }

            if (intent.getMaxPrice() == null && intent.getMinPrice() == null) {
                Matcher budget = PRICE_BUDGET.matcher(work);
                if (budget.find()) {
                    intent.setMaxPrice(new BigDecimal(budget.group(1)));
                    work = work.substring(0, budget.start()) + " " + work.substring(budget.end());
                }
            }

            if (intent.getMaxPrice() == null && intent.getMinPrice() == null) {
                Matcher around = PRICE_AROUND.matcher(work);
                if (around.find()) {
                    String v = around.group(1) != null ? around.group(1) : around.group(2);
                    BigDecimal center = new BigDecimal(v);
                    // 预算模糊区间：±30%
                    intent.setMinPrice(center.multiply(new BigDecimal("0.7")).setScale(2, RoundingMode.HALF_UP));
                    intent.setMaxPrice(center.multiply(new BigDecimal("1.3")).setScale(2, RoundingMode.HALF_UP));
                    work = work.substring(0, around.start()) + " " + work.substring(around.end());
                } else {
                    Matcher exact = PRICE_EXACT.matcher(work);
                    if (exact.find()) {
                        BigDecimal v = new BigDecimal(exact.group(1));
                        intent.setMinPrice(v);
                        intent.setMaxPrice(v);
                        intent.setExactPrice(true);
                        work = work.substring(0, exact.start()) + " " + work.substring(exact.end());
                    }
                }
            }
        }
        return work.replaceAll("\\s+", " ").trim();
    }

    private void parseIntentFlags(String text, AiIntent intent) {
        if (containsAny(text, "热销", "热门", "爆款", "人气", "畅销", "卖得好", "最火")) {
            intent.setHotIntent(true);
        }
        if (containsAny(text, "新品", "新款", "最新", "刚出", "上新", "新出", "新上市")) {
            intent.setNewIntent(true);
        }
        if (containsAny(text, "推荐", "值得买", "值得入手", "种草", "精选")) {
            intent.setRecommendIntent(true);
        }
        if (containsAny(text, "便宜", "划算", "实惠", "性价比", "低价", "白菜价", "经济实惠")) {
            intent.setCheapIntent(true);
            if (intent.getSort() == null) intent.setSort("price_asc");
        }
        if (containsAny(text, "高端", "高档", "奢华", "最贵", "贵一点", "旗舰", "收藏级", "重量级")) {
            intent.setPremiumIntent(true);
        }
        if (containsAny(text, "销量最高", "销量好", "卖得最好", "最畅销", "最多人买", "卖最好")) {
            intent.setSort("sales");
        }
        if (containsAny(text, "最贵", "价格最高")) {
            intent.setSort("price_desc");
        }
        if (containsAny(text, "最便宜", "价格最低", "最低价")) {
            intent.setSort("price_asc");
            intent.setPriceOnly(true);
            intent.setCheapIntent(true);
        }
        if (containsAny(text, "从低到高", "价格低到高")) {
            intent.setSort("price_asc");
        }
        if (containsAny(text, "从高到低", "价格高到低")) {
            intent.setSort("price_desc");
        }
    }

    private void parseCategory(String text, List<Category> categories, AiIntent intent) {
        if (categories == null || categories.isEmpty()) {
            return;
        }
        Map<Long, Integer> scores = new HashMap<>();
        // 分类名本身优先
        for (Category c : categories) {
            if (c == null || !StringUtils.hasText(c.getName())) continue;
            String name = c.getName().toLowerCase(Locale.ROOT);
            if (name.length() >= 2 && text.contains(name)) {
                scores.merge(c.getId(), 100 + name.length(), Integer::sum);
            }
        }
        // 同义词
        for (Map.Entry<String, List<String>> e : CATEGORY_SYNONYMS.entrySet()) {
            String catName = e.getKey();
            Optional<Category> target = categories.stream()
                    .filter(c -> c.getName() != null && c.getName().equals(catName))
                    .findFirst();
            if (target.isEmpty()) continue;
            for (String synonym : e.getValue()) {
                String syn = synonym.toLowerCase(Locale.ROOT);
                if (text.contains(syn)) {
                    // 同义词越长权重越高，避免"猫"干扰
                    int score = 10 + syn.length() * 3;
                    scores.merge(target.get().getId(), score, Integer::sum);
                    break;
                }
            }
        }
        if (!scores.isEmpty()) {
            // 记录用户直接点名的分类（扩展前）
            intent.setExplicitCategoryIds(new ArrayList<>(scores.keySet()));
            // 扩展：命中的分类 + 其父分类 + 其所有子分类
            Map<Long, Category> byId = new HashMap<>();
            for (Category c : categories) {
                if (c != null && c.getId() != null) byId.put(c.getId(), c);
            }
            Map<Long, Integer> expanded = new HashMap<>(scores);
            for (Long cid : new ArrayList<>(scores.keySet())) {
                Category c = byId.get(cid);
                if (c == null) continue;
                // 父分类
                if (c.getParentId() != null && c.getParentId() != 0) {
                    expanded.merge(c.getParentId(), 3, Integer::sum);
                }
                // 子分类
                for (Category child : categories) {
                    if (child != null && cid.equals(child.getParentId())) {
                        expanded.merge(child.getId(), 5, Integer::sum);
                    }
                }
            }
            List<Long> ids = expanded.entrySet().stream()
                    .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                    .map(Map.Entry::getKey)
                    .limit(16)
                    .toList();
            intent.setCategoryIds(new ArrayList<>(ids));
            // 展示用名称：用户直接点名的分类 + 其直接子分类
            Set<Long> displayIds = new LinkedHashSet<>(scores.keySet());
            for (Category c : categories) {
                if (c != null && c.getParentId() != null && scores.containsKey(c.getParentId())) {
                    displayIds.add(c.getId());
                }
            }
            intent.getCategoryNames().clear();
            for (Category c : categories) {
                if (displayIds.contains(c.getId()) && c.getName() != null
                        && !intent.getCategoryNames().contains(c.getName())) {
                    intent.getCategoryNames().add(c.getName());
                }
            }
        }
    }

    private void parseBrands(String text, List<String> knownBrands, AiIntent intent) {
        if (knownBrands == null) return;
        Set<String> brands = new LinkedHashSet<>();
        for (String b : knownBrands) {
            if (!StringUtils.hasText(b)) continue;
            String lower = b.toLowerCase(Locale.ROOT);
            if (lower.length() < 2) continue;
            // 仅排除通用类别词（例如数据库里品牌就叫"国风""盲盒"，不应被识别为品牌）
            if (GENERIC_WORDS.contains(lower)) continue;
            if (text.contains(lower)) {
                brands.add(b);
            }
        }
        if (!brands.isEmpty()) {
            intent.setBrands(new ArrayList<>(brands));
        }
    }

    /** 分词前先剥离的高频虚词/疑问词（避免"的国风"这类跨词干扰） */
    private static final List<String> SEGMENT_STOPS = Arrays.asList(
            "有没有", "推荐一下", "帮我找", "帮我", "给我", "我想", "我要", "想要", "想找", "想买", "求推荐",
            "什么样的", "什么", "哪些", "哪个", "哪里", "怎么", "如何", "吗", "呢", "吧", "啊", "呀", "哦",
            "一下", "一些", "一个", "一款", "那种", "这种", "适合", "喜欢", "的", "了", "和", "与", "或",
            "是", "在", "有", "找", "想", "要", "买", "求", "搜", "看看", "买", "推荐", "来个", "来一个", "来款",
            "分别", "对比", "比较", "区别", "差异", "他们", "它们", "这几款", "这几件", "这几只", "这些",
            "哪个好", "哪款好", "哪个更", "哪个值", "怎么选", "选哪个", "划算"
    );

    /** 属于通用描述词、不能当作品牌的词 */
    private static final Set<String> GENERIC_WORDS = new HashSet<>(Arrays.asList(
            "潮玩", "玩具", "手办", "盲盒", "积木", "毛绒", "公仔", "玩偶", "模型", "机甲", "手办模型",
            "神秘", "萌宠", "古风", "国风", "科幻", "工程", "城市", "英雄", "动漫", "卡通", "经典", "限定", "联名"
    ));

    private void parseKeywords(String text, AiIntent intent) {
        String work = text.toLowerCase(Locale.ROOT);
        // 去掉已识别的分类名/同义词，避免重复计入关键词
        for (List<String> list : CATEGORY_SYNONYMS.values()) {
            for (String synonym : list) {
                if (synonym.length() >= 2) work = work.replace(synonym.toLowerCase(Locale.ROOT), " ");
            }
        }
        // 已识别品牌不作为普通关键词
        for (String b : intent.getBrands()) {
            work = work.replace(b.toLowerCase(Locale.ROOT), " ");
        }
        // 场景化/口语化修饰词：识别为场景偏好而不是商品关键词
        if (work.contains("送女朋友") || work.contains("送男友") || work.contains("送男友") || work.contains("送女生")
                || work.contains("送闺蜜") || work.contains("送老婆") || work.contains("送男朋友")
                || work.contains("送朋友") || work.contains("送人")) {
            intent.setScenario("gift");
            work = work.replaceAll("送给?女朋友|送给?男友|送给?男友|送给?女生|送给?闺蜜|送给?老婆|送给?男朋友|送给?朋友|送给?人", " ");
        }
        if (work.contains("送孩子") || work.contains("送小朋友") || work.contains("儿童") || work.contains("宝宝")) {
            intent.setScenario("kids");
            work = work.replaceAll("送给?孩子|送给?小朋友|儿童|宝宝", " ");
        }
        // 代词性指代，去掉避免噪声
        work = work.replaceAll("这种|那种|这个|那个|这些|那些", " ");
        // 预算/价格描述残留 & 偏好词（已转为意图标志，不应再作为关键词）
        work = work.replaceAll("预算|价位|价格|块钱|元左右|便宜点|便宜|划算|实惠|性价比|低价|高端|高档|奢华|热销|热门|爆款|新品|新款|最便宜|最贵", " ");

        List<String> tokens = tokenize(work);
        Map<String, Double> kw = new LinkedHashMap<>();
        for (String tok : tokens) {
            if (tok.isEmpty()) continue;
            if (tok.length() < 2 && !tok.matches("[a-z0-9]+")) continue;
            if (STOPWORDS.contains(tok)) continue;
            if (tok.matches("[a-z]{1,2}")) {
                kw.put(tok, 1.5);
                continue;
            }
            if (tok.matches("\\d+")) {
                // 纯数字：多为型号/编号线索，权重低；完全无意义则忽略
                if (tok.length() >= 2 && !tok.matches("20\\d{2}")) kw.put(tok, 0.8);
                continue;
            }
            if (tok.length() < 2) continue;
            double weight = STYLE_KEYWORDS.getOrDefault(tok, 1.8);
            kw.merge(tok, weight, Math::max);
        }

        // 整句（去停用词后）作为高权重短语，用于命中商品名/描述中的连续片段
        String phrase = String.join("", tokens).replaceAll("\\s+", "");
        if (phrase.length() >= 2 && phrase.length() <= 20 && !kw.containsKey(phrase)) {
            kw.put(phrase, 2.4);
        }

        // 场景偏好映射到风格词
        if ("gift".equals(intent.getScenario())) {
            if (!kw.containsKey("粉色")) kw.put("粉色", 1.6);
            if (!kw.containsKey("限定")) kw.put("限定", 1.5);
            if (!kw.containsKey("礼盒")) kw.put("礼盒", 1.4);
        } else if ("kids".equals(intent.getScenario())) {
            if (!kw.containsKey("可爱")) kw.put("可爱", 1.5);
        }

        intent.setKeywords(kw);
        intent.setHasKeywordTerms(!kw.isEmpty());
    }

    /**
     * 轻量中文分词：英文/数字按 token 切分；中文按词典做正向最大匹配，剩余片段用双字切分兜底。
     */
    private List<String> tokenize(String text) {
        List<String> result = new ArrayList<>();
        if (!StringUtils.hasText(text)) return result;

        StringBuilder buf = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch >= 0x4e00 && ch <= 0x9fff) {
                if (buf.length() > 0) flushBuf(buf, result);
                int j = i;
                while (j < text.length() && text.charAt(j) >= 0x4e00 && text.charAt(j) <= 0x9fff) j++;
                result.addAll(segmentChinese(text.substring(i, j)));
                i = j - 1;
            } else if (Character.isLetterOrDigit(ch)) {
                buf.append(ch);
            } else if (buf.length() > 0) {
                flushBuf(buf, result);
            }
        }
        if (buf.length() > 0) flushBuf(buf, result);
        return result;
    }

    private void flushBuf(StringBuilder buf, List<String> result) {
        String s = buf.toString().trim();
        if (!s.isEmpty()) result.add(s);
        buf.setLength(0);
    }

    private List<String> segmentChinese(String seg) {
        List<String> out = new ArrayList<>();
        // 先按停用词/疑问词切分，避免"的国风"这种跨词片段进入词典匹配
        String cleaned = seg;
        List<String> sortedStops = SEGMENT_STOPS.stream().sorted((a, b) -> Integer.compare(b.length(), a.length())).toList();
        for (String stop : sortedStops) {
            if (cleaned.contains(stop)) cleaned = cleaned.replace(stop, "|");
        }
        if (cleaned.contains("|")) {
            for (String part : cleaned.split("\\|+")) {
                if (!part.isEmpty()) out.addAll(segmentChinese(part));
            }
            return out;
        }

        Set<String> dict = new HashSet<>();
        for (List<String> list : CATEGORY_SYNONYMS.values()) {
            for (String s : list) if (isChinese(s)) dict.add(s);
        }
        dict.addAll(STYLE_KEYWORDS.keySet());
        dict.addAll(Arrays.asList(
                "手办", "模型", "盲盒", "积木", "玩偶", "公仔", "毛绒", "挂件", "摆件", "大娃", "机甲", "高达", "雕像",
                "国风", "古风", "赛博", "甜酷", "治愈", "限量", "限定", "联名", "粉色", "白色", "黑色", "红色",
                "蓝色", "金色", "银色", "透明", "发光", "翅膀", "天使", "骷髅", "熊猫", "狐狸", "兔子", "猫咪",
                "小狗", "樱花", "城堡", "游艇", "跑车", "卡车", "吊车", "坦克", "军舰", "战机", "导弹",
                "大福", "招财", "幸运", "星星", "月亮", "太阳", "云朵", "女孩", "男孩", "少女", "公主",
                "骑士", "武士", "忍者", "女巫", "魔女", "剑士", "法师", "战士", "动物", "植物", "仙人掌", "花朵",
                "蝴蝶结", "蕾丝", "渐变", "盘扣", "仙舟", "青龙", "白虎", "火神", "九尾", "九尾狐", "龙女",
                "白龙", "黑龙", "白翼", "破镜", "特效", "展示盒", "礼盒", "套装", "双款"
        ));

        int i = 0;
        while (i < seg.length()) {
            String matched = null;
            int maxLen = Math.min(6, seg.length() - i);
            for (int len = maxLen; len >= 2; len--) {
                String cand = seg.substring(i, i + len);
                if (dict.contains(cand)) {
                    matched = cand;
                    break;
                }
            }
            if (matched != null) {
                out.add(matched);
                i += matched.length();
            } else {
                int len = Math.min(2, seg.length() - i);
                String cand = seg.substring(i, i + len);
                if (!STOPWORDS.contains(cand)) out.add(cand);
                i += len;
            }
        }
        return out;
    }

    private boolean isChinese(String s) {
        if (!StringUtils.hasText(s)) return false;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch < 0x4e00 || ch > 0x9fff) return false;
        }
        return s.length() >= 2;
    }

    private boolean containsAny(String text, String... words) {
        for (String w : words) {
            String lw = w.toLowerCase(Locale.ROOT);
            int idx = text.indexOf(lw);
            while (idx >= 0) {
                boolean beforeDigit = idx > 0 && Character.isDigit(text.charAt(idx - 1));
                boolean afterDigit = idx + lw.length() < text.length() && Character.isDigit(text.charAt(idx + lw.length()));
                if (!beforeDigit && !afterDigit) return true;
                idx = text.indexOf(lw, idx + 1);
            }
        }
        return false;
    }

    private void buildSummary(AiIntent intent) {
        List<String> parts = new ArrayList<>();
        if (!intent.getCategoryNames().isEmpty()) {
            parts.add("分类「" + String.join(" / ", intent.getCategoryNames()) + "」");
        }
        if (!intent.getBrands().isEmpty()) {
            parts.add("品牌「" + String.join(" / ", intent.getBrands()) + "」");
        }
        if (intent.getMinPrice() != null || intent.getMaxPrice() != null) {
            if (intent.isExactPrice() && intent.getMinPrice() != null) {
                parts.add("价格约 ¥" + intent.getMinPrice().stripTrailingZeros().toPlainString());
            } else if (intent.getMinPrice() != null && intent.getMaxPrice() != null) {
                parts.add("预算 ¥" + intent.getMinPrice().stripTrailingZeros().toPlainString()
                        + " ~ ¥" + intent.getMaxPrice().stripTrailingZeros().toPlainString());
            } else if (intent.getMaxPrice() != null) {
                parts.add("预算 ¥" + intent.getMaxPrice().stripTrailingZeros().toPlainString() + " 以内");
            } else if (intent.getMinPrice() != null) {
                parts.add("预算 ¥" + intent.getMinPrice().stripTrailingZeros().toPlainString() + " 以上");
            }
        }
        if (intent.isHotIntent()) parts.add("热销优先");
        if (intent.isNewIntent()) parts.add("新品优先");
        if (intent.isRecommendIntent()) parts.add("智能推荐");
        if (intent.isCheapIntent()) parts.add("性价比优先");
        if (intent.isPremiumIntent()) parts.add("高端优选");
        if (intent.getKeywords() != null && !intent.getKeywords().isEmpty()) {
            parts.add("关键词「" + String.join("」「", intent.getKeywords().keySet()) + "」");
        }
        intent.setSummary(parts.isEmpty() ? "通用搜索" : "已识别 " + String.join(" · ", parts));
        intent.setExplain(parts);
    }
}
