import request from './request'

// 登录
export function loginApi(data) {
    return request.post('/api/account/login', data)
}

// 注册
export function registerApi(data) {
    return request.post('/api/account/register', data)
}

// 修改密码
export function updatePasswordApi(data) {
    return request.post('/api/account/update-password', data)
}

// 删除账户
export function deleteAccountApi(username) {
    return request.delete('/api/account/delete', { params: { username } })
}

// 解锁账户
export function unlockAccountApi(username) {
    return request.post('/api/account/unlock', null, { params: { username } })
}

// 获取账户状态
export function getAccountStatusApi(username) {
    return request.get('/api/account/status', { params: { username } })
}

// 获取账户列表
export function getAccountListApi() {
    return request.get('/api/account/list')
}

// 获取系统监控信息
export function getSystemMonitorApi() {
    return request.get('/api/account/monitor')
}

// 重置密码（忘记密码）
export function resetPasswordApi(data) {
    return request.post('/api/account/reset-password', data)
}
