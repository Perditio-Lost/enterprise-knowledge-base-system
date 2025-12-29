import request from './request'

export function uploadFileApi(file, username, title, tags, keywords) {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('username', username)
  formData.append('title', title || '')
  formData.append('tags', tags || '')
  formData.append('keywords', keywords || '')
  
  return request({
    url: '/fileupload/upload',
    method: 'post',
    data: formData
    // 注意：不设置Content-Type，让浏览器自动设置boundary
  })
}

export function getFileDocumentsApi(username) {
  return request({
    url: '/fileupload/list',
    method: 'get',
    params: {
      username
    }
  })
}

export function getRedisStatusApi() {
  return request({
    url: '/redis-verification/status',
    method: 'get'
  })
}

export function checkDocumentInRedisApi(documentId) {
  return request({
    url: `/redis-verification/document/${documentId}`,
    method: 'get'
  })
}

// 审核相关函数
export function auditFileDocumentApi(documentId, status) {
  return request({
    url: `/knowledgeaudit/audit/${documentId}`,
    method: 'post',
    data: {
      status
    }
  })
}

export function getFilesForAuditApi() {
  return request({
    url: '/knowledgeaudit/pending',
    method: 'get'
  })
}