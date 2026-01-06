import request from './request'

export function searchKnowledgeApi(keyword) {
    return request.get('/knowledge/search', { params: { keyword } })
}

export function listAllKnowledgeApi() {
    return request.get('/knowledge/list')
}

export function getKnowledgeDetailApi(id) {
    return request.get(`/knowledge/${id}`)
}

// 根据单个标签查询
export function findByTagApi(tag) {
    return request.get(`/knowledge/tag/${tag}`)
}

// 根据多个标签查询（逗号分隔）
export function findByTagsApi(tags) {
    return request.get('/knowledge/tags', { params: { tags } })
}

// 获取所有标签
export function getAllTagsApi() {
    return request.get('/knowledge/tags/all')
}
