package com.toymall.controller;

import com.toymall.common.Result;
import com.toymall.service.AiSearchService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * AI 功能接口：AI 智能搜索 / AI 图像识别（以图搜图）/ AI 个性化推荐
 */
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiSearchController {

    private final AiSearchService aiSearchService;
    private final com.toymall.service.ProductKnowledgeBaseService knowledgeBaseService;
    private final com.toymall.ai.SimpleRateLimiter rateLimiter;

    /**
     * AI 智能搜索
     * GET /api/ai/search?q=100元以内的国风手办
     * 返回：意图解析摘要 + 打分排序后的商品 + 匹配原因 + 搜索联想词
     */
    @GetMapping("/search")
    public Result<Map<String, Object>> search(
            @RequestParam(value = "q", required = false) String q,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        AiSearchService.SearchOutcome outcome = aiSearchService.smartSearch(q, userId);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("query", outcome.query);
        data.put("summary", outcome.summary);
        data.put("explain", outcome.explain);
        data.put("intent", outcome.intent);
        data.put("items", outcome.items);
        data.put("suggestions", outcome.suggestions);
        data.put("total", outcome.total);
        return Result.success(data);
    }

    /**
     * AI 图像识别 / 以图搜图
     * POST /api/ai/image-search
     * body: { "imageBase64": "data:image/jpeg;base64,...", "filename": "xxx.jpg", "hint": "可选提示词" }
     * 返回：识别出的品牌/品类/色系/特征，以及与图片最相似的商品列表
     */
    @PostMapping("/image-search")
    public Result<Map<String, Object>> imageSearch(@RequestBody ImageSearchRequest body) {
        if (body == null || body.getImageBase64() == null || body.getImageBase64().isBlank()) {
            return Result.error(400, "请上传要识别的图片");
        }
        Map<String, Object> data = aiSearchService.recognizeImage(
                body.getImageBase64(), body.getFilename(), body.getHint());
        if (data.containsKey("error")) {
            return Result.error((String) data.get("error"));
        }
        return Result.success(data);
    }

    /**
     * AI 个性化推荐
     * GET /api/ai/recommend?productId=&limit=8&mode=home
     * - 未登录：热门/精选综合排序
     * - 已登录：结合收藏、购物车、订单构建用户画像
     * - 传 productId：相似商品推荐
     */
    @GetMapping("/recommend")
    public Result<Map<String, Object>> recommend(
            @RequestParam(value = "productId", required = false) Long productId,
            @RequestParam(value = "limit", defaultValue = "8") Integer limit,
            @RequestParam(value = "mode", required = false) String mode,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> data = aiSearchService.recommend(productId, userId, limit, mode);
        return Result.success(data);
    }

    /**
     * 商品详情页"猜你喜欢"：当前商品相似 + 用户偏好
     */
    @GetMapping("/recommend/related")
    public Result<Map<String, Object>> related(
            @RequestParam("productId") Long productId,
            @RequestParam(value = "limit", defaultValue = "8") Integer limit,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> data = aiSearchService.getRelatedForDetail(productId, userId, limit);
        return Result.success(data);
    }

    /**
     * AI 知识库问答（RAG）：本地向量召回商品知识库 + DeepSeek 生成回答
     * POST /api/ai/chat
     * body: { "question": "100元以内的国风手办有哪些？", "history": [{"role":"user","content":"..."}] }
     */
    @PostMapping("/chat")
    public Result<Map<String, Object>> chat(@RequestBody ChatRequest body, HttpServletRequest request) {
        if (body == null || body.getQuestion() == null || body.getQuestion().isBlank()) {
            return Result.error(400, "请输入你的问题");
        }
        // 该接口匿名可访问且每次可能触发一次外部大模型调用，必须限流防止刷额度
        if (!rateLimiter.allow("ai:chat:" + clientIp(request), 20, 60_000)) {
            return Result.error(429, "提问太频繁了，请稍后再试");
        }
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> data = knowledgeBaseService.answer(
                body.getQuestion(), body.getHistory(), body.getContextProductIds(), userId);
        return Result.success(data);
    }

    /**
     * 知识库状态：条目数、是否已配置 DeepSeek、当前模式
     */
    @GetMapping("/chat/status")
    public Result<Map<String, Object>> chatStatus() {
        return Result.success(knowledgeBaseService.status());
    }

    /**
     * 手动重建商品知识库（商品批量变更后可调用）
     */
    @PostMapping("/knowledge/rebuild")
    public Result<Map<String, Object>> rebuildKnowledge(HttpServletRequest request) {
        // 重建会全表扫描 + 重建索引，成本高，仅管理员可触发
        if (request.getAttribute("adminId") == null) {
            return Result.error(403, "仅管理员可重建知识库");
        }
        aiSearchService.evictIndex();
        knowledgeBaseService.rebuild();
        Map<String, Object> data = knowledgeBaseService.status();
        data.put("rebuilt", true);
        return Result.success(data);
    }

    /** 取客户端 IP（兼容 nginx 反代的 X-Forwarded-For） */
    private String clientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            int comma = xff.indexOf(',');
            return (comma > 0 ? xff.substring(0, comma) : xff).trim();
        }
        return request.getRemoteAddr();
    }

    @Data
    public static class ChatRequest {
        private String question;
        private List<Map<String, String>> history;
        /** 上一轮展示给用户的商品 ID（用于「对比他们」这类追问的指代消解） */
        private List<Long> contextProductIds;
    }

    /**
     * AI 能力状态（供前端展示当前启用了哪些引擎/是否启用视觉大模型）
     */
    @GetMapping("/capabilities")
    public Result<Map<String, Object>> capabilities() {
        Map<String, Object> data = new LinkedHashMap<>();
        List<String> engines = new ArrayList<>();
        engines.add("semantic-search");
        engines.add("image-recognition");
        engines.add("personalized-recommend");
        engines.add("knowledge-base-chat");
        data.put("engines", engines);
        data.put("visionModelEnabled", aiSearchService.isVisionEnabled());
        data.put("knowledgeBase", knowledgeBaseService.status());
        data.put("mode", aiSearchService.isVisionEnabled() ? "rule-engine+vision-llm" : "local-rule-engine");
        return Result.success(data);
    }

    @Data
    public static class ImageSearchRequest {
        private String imageBase64;
        private String filename;
        private String hint;
    }
}
