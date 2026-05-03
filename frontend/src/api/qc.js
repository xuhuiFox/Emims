import request from './request'

export function getQcPage(params) {
  return request.get('/lab/qc/page', { params })
}

export function createQc(data) {
  return request.post('/lab/qc', data)
}

export function updateQc(data) {
  return request.put('/lab/qc', data)
}

export function deleteQc(id) {
  return request.delete(`/lab/qc/${id}`)
}
