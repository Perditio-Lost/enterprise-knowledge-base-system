import request from './request'

/**
 * 发送邮箱验证码
 * @param {string} email - 邮箱地址
 * @returns {Promise}
 */
export const sendVerificationCodeApi = (email) => {
  return request.post('/api/email/send-code', {
    email
  })
}
