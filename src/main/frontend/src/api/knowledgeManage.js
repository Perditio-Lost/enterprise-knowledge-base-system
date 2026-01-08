import request from './request'

/**
 * 获取所有知识列表
 */
export function getAllKnowledgeApi() {
    return request.get('/knowledge-manage/list')
}

/**
 * 更新知识信息
 */
export function updateKnowledgeApi(data) {
    return request.post('/knowledge-manage/update', data)
}

/**
 * 更新文件（覆盖）
 */
export function updateFileApi(kbId, fileUrl, file) {
    const formData = new FormData()
    formData.append('kbId', kbId)
    formData.append('fileUrl', fileUrl)
    formData.append('file', file)
    
    return request.post('/knowledge-manage/update-file', formData)
}

/**
 * 添加文件
 */
export function addFileApi(kbId, file) {
    const formData = new FormData()
    formData.append('kbId', kbId)
    formData.append('file', file)
    
    return request.post('/knowledge-manage/add-file', formData)
}

/**
 * 删除知识
 */
export function deleteKnowledgeApi(kbId) {
    return request.delete(`/knowledge-manage/delete/${kbId}`)
}
