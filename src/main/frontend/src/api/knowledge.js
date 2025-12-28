import request from './request'

export function uploadFileDocumentApi(file, username) {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('username', username)
  
  return request({
    url: '/api/files/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function getFileDocumentsApi(username) {
  return request({
    url: '/api/files/list',
    method: 'get',
    params: {
      username
    }
  })
}

export function getRedisStatusApi() {
  return request({
    url: '/api/redis-verification/status',
    method: 'get'
  })
}

export function checkDocumentInRedisApi(documentId) {
  return request({
    url: `/api/redis-verification/document/${documentId}`,
    method: 'get'
  })
}