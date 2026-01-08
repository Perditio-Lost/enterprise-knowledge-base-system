import request from './request'

export function uploadFile(file, title, tags, keywords, batchId) {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('title', title || '')
  formData.append('tags', tags || '')
  formData.append('keywords', keywords || '')
  if (batchId) {
    formData.append('batchId', batchId)
  }
  
  return request({
    url: '/file/upload',
    method: 'post',
    data: formData
    // 注意：不设置Content-Type，让浏览器自动设置boundary
  })
}

// 审核相关函数
export function auditApi(documentId, status) {
  return request({
    url: `/file/audit/${documentId}`,
    method: 'post',
    data: {
      status
    }
  })
}

export function getPendingFilesDetailedApi() {
  return request({
    url: '/file/pending/detailed',
    method: 'get'
  })
}