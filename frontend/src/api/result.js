import request from './request'

export function getResultPage(params) {
  return request.get('/lab/result/page', { params })
}

export function getResultById(id) {
  return request.get(`/lab/result/${id}`)
}

export function createResult(data) {
  return request.post('/lab/result', data)
}

export function updateResult(data) {
  return request.put('/lab/result', data)
}

export function updateResultStatus(id, data) {
  return request.put(`/lab/result/${id}/status`, data)
}

export function deleteResult(id) {
  return request.delete(`/lab/result/${id}`)
}
