package com.toymall.ai;

import java.util.Map;
import java.util.Set;

/**
 * 意图解析辅助判断
 */
public final class AiIntentParserSupport {

    private AiIntentParserSupport() {}

    /** 泛化风格词（即便长度>=3也不代表具体商品特征） */
    private static final Set<String> STYLE_TERMS = Set.of(
            "国风", "古风", "甜酷", "治愈", "可爱", "赛博朋克", "机甲", "粉色", "白色", "红色", "透明",
            "限定", "限量", "联名", "礼盒", "高定", "礼物", "萌宠", "二次元", "复古", "清新", "梦幻", "可爱风");

    /**
     * 判断关键词里是否有"具体商品特征词"（>=3 字且不是泛化风格词）。
     * 例如 "高达模型"、"魔女" 等，这类词不命中通常意味着该商品不相关。
     */
    public static boolean hasSpecificProductTerm(Map<String, Double> keywords) {
        if (keywords == null) return false;
        for (String k : keywords.keySet()) {
            if (k.length() < 3) continue;
            if (k.matches("\\d+")) continue;
            if (STYLE_TERMS.contains(k)) continue;
            return true;
        }
        return false;
    }
}
