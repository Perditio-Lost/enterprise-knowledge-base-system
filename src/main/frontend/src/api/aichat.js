import request from './request'

/**
 * AI 聊天接口
 * @param {Object} data - 请求参数
 * @param {string} data.question - 用户提问
 * @returns {Promise} 返回 AI 回答和知识来源
 */
export function chatApi(data) {
    return request.post('/ai-chat', data)
}

/**
 * 知识点推荐接口
 * @param {Object} data - 请求参数
 * @param {number} data.kbId - 当前知识点ID
 * @param {number} data.topK - 推荐数量，默认5
 * @returns {Promise} 返回推荐的知识点列表
 */
export function recommendKnowledgeApi(data) {
    return request.post('/knowledge/recommend', data)
}
