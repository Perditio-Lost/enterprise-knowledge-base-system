import request from './request'

/**
 * AI 聊天接口
 * @param {Object} data - 请求参数
 * @param {string} data.question - 用户提问
 * @returns {Promise} 返回 AI 回答和知识来源
 */
export function chatApi(data) {
    return request.post('/api/ai/chat', data)
}
