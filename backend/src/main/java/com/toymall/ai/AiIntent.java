package com.toymall.ai;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * AI 搜索意图解析结果
 */
@Data
public class AiIntent {

    /** 原始搜索文本 */
    private String query;

    /** 命中的分类 ID 列表（按置信度排序） */
    private List<Long> categoryIds = new ArrayList<>();

    /** 用户直接点名的分类 ID（未扩展父子），用于判断是否"明确指定了分类" */
    private List<Long> explicitCategoryIds = new ArrayList<>();

    /** 命中的分类名称（用于展示与解释） */
    private List<String> categoryNames = new ArrayList<>();

    /** 命中的品牌关键词 */
    private List<String> brands = new ArrayList<>();

    /** 关键词权重表：词 -> 权重（越高越重要） */
    private Map<String, Double> keywords = new LinkedHashMap<>();

    /** 是否正在为该命题发起搜索 */
    private boolean hasKeywordTerms = false;

    /** 价格区间 */
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    /** 是否要求价格恰好等于某值（如"50元的"） */
    private boolean exactPrice = false;

    /** 是否"便宜/低价"诉求 */
    private boolean cheapIntent = false;
    /** 是否"高端/高价"诉求 */
    private boolean premiumIntent = false;

    /** 排序偏好：sales / price_asc / price_desc / null */
    private String sort = null;

    /** 是否热销/新品偏好 */
    private boolean hotIntent = false;
    private boolean newIntent = false;
    private boolean recommendIntent = false;

    /** 是否识别为商品搜索请求（否则可能只是分类浏览） */
    private boolean searchable = true;

    /** 自然语言解释 */
    private String summary = "";

    /** 用于排序的解释片段 */
    private List<String> explain = new ArrayList<>();

    /** 场景：gift(送礼) / kids(儿童) / 空 */
    private String scenario;

    /** 是否"只看价格"意图：true 时分值不再稀释价格排序 */
    private boolean priceOnly = false;
}
