import request from './request'

/**
 * AI 智能问答接口
 * @param {Object} data - 问答数据
 * @param {string} data.question - 用户问题
 * @param {boolean} data.enableWebSearch - 是否启用联网搜索
 * @param {boolean} data.enableThinking - 是否启用深度思考
 * @returns {Promise}
 */
export const chatApi = (data) => {
  return request({
    url: '/ai-chat',
    method: 'post',
    data,
    timeout: 20000 // AI 问答超时时间设置为 120 秒
  })
}

/**
 * 知识推荐接口
 * @param {number} kbId - 知识库 ID
 * @param {number} topK - 推荐数量，默认 3
 * @returns {Promise}
 */
export const recommendApi = (kbId, topK = 3) => {
  return request({
    url: '/knowledge/recommend',
    method: 'post',
    data: { kbId, topK },
    timeout: 20000 // 推荐接口超时时间设置为 20 秒
  })
}