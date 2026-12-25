import request, { get, post } from '@/utils/request'

/**
 * AI 智能搜索
 * @param {string} q 自然语言查询，如 "100元以内的国风手办"
 */
export function aiSearch(q) {
  return get('/ai/search', { q })
}

/**
 * AI 以图搜图
 * @param {{ imageBase64: string, filename?: string, hint?: string }} data
 */
export function aiImageSearch(data) {
  return post('/ai/image-search', data)
}

/**
 * AI 个性化推荐
 * @param {{ productId?: number, limit?: number, mode?: string }} params
 */
export function aiRecommend(params) {
  return get('/ai/recommend', params)
}

/**
 * 商品详情页相似推荐（当前商品 + 用户偏好）
 */
export function aiRelated(productId, limit = 8) {
  return get('/ai/recommend/related', { productId, limit })
}

/**
 * AI 能力状态
 */
export function aiCapabilities() {
  return get('/ai/capabilities')
}

/**
 * AI 知识库问答（RAG：商品知识库召回 + DeepSeek 生成回答）
 * DeepSeek 生成可能耗时较长，单独放宽超时到 60 秒
 * @param {{ question: string, history?: Array<{role:string, content:string}>, contextProductIds?: number[] }} data
 */
export function aiChat(data) {
  return request({
    url: '/ai/chat',
    method: 'post',
    data,
    timeout: 60000
  })
}

/**
 * 知识库状态（条目数 / 是否已配置 DeepSeek）
 */
export function aiChatStatus() {
  return get('/ai/chat/status')
}

/**
 * 手动重建商品知识库
 */
export function aiRebuildKnowledge() {
  return post('/ai/knowledge/rebuild', {})
}
