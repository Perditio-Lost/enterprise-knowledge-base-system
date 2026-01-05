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
