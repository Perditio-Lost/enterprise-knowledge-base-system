import request from './request'

export function addCommentApi(data) {
    return request.post('/knowledge-review/add', data)
}

export function updateCommentApi(data) {
    return request.put('/knowledge-review/update', data)
}

export function deleteCommentApi(id) {
    return request.delete('/knowledge-review/delete', { params: { id } })
}

export function getKnowledgeWithCommentsApi(kbId) {
    return request.get(`/knowledge-review/knowledge/${kbId}`)
}
