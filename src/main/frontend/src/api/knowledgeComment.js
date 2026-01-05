import request from './request'

export function addCommentApi(data) {
    return request.post('/knowledge-comment/add', data)
}

export function updateCommentApi(data) {
    return request.put('/knowledge-comment/update', data)
}

export function deleteCommentApi(id) {
    return request.delete('/knowledge-comment/delete', { params: { id } })
}

export function getKnowledgeWithCommentsApi(kbId) {
    return request.get(`/knowledge-comment/knowledge/${kbId}`)
}
