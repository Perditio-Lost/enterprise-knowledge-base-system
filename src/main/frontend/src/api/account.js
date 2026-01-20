import request from './request'

/**
 * 获取所有账户（仅 Root 用户）
 */
export const getAllAccountsApi = () => {
  return request.get('/account/all')
}

/**
 * 提权：user → manager
 */
export const promoteUserApi = (username) => {
  return request.post('/account/promote', { username })
}

/**
 * 降权：manager → user
 */
export const demoteUserApi = (username) => {
  return request.post('/account/demote', { username })
}

/**
 * 注销账户
 */
export const deleteAccountApi = (username) => {
  return request.delete(`/account/delete/${username}`)
}
