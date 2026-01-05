import request from './request'

// 添加评论
export function addReviewApi(data) {
    return request.post('/review/add', data)
}

// 删除评论
export function deleteReviewApi(id) {
    return request.delete('/review/delete', { params: { id } })
}

// 更新评论
export function updateReviewApi(data) {
    return request.put('/review/update', data)
}

// 获取某知识库的所有评论（按时间倒序）
export function listReviewsApi(kbId) {
    return request.get('/review/list', { params: { kbId } })
}

// 搜索评论
export function searchReviewsApi(data) {
    return request.post('/review/search', data)
}

// 根据ID获取评论详情
export function getReviewDetailApi(id) {
    return request.get('/review/detail', { params: { id } })
}

// 根据业务编号获取评论详情
export function getReviewDetailByNumApi(num) {
    return request.get('/review/detail-by-num', { params: { num } })
}

// 统计某知识库的评论数
export function countReviewsApi(kbId) {
    return request.get('/review/count', { params: { kbId } })
}
