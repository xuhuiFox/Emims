import request from './request'

export function getRecordPage(params) {
  return request.get('/sample/record/page', { params })
}

export function getRecordById(id) {
  return request.get(`/sample/record/${id}`)
}

export function createRecord(data) {
  return request.post('/sample/record', data)
}

export function updateRecord(data) {
  return request.put('/sample/record', data)
}

export function updateRecordStatus(id, data) {
  return request.put(`/sample/record/${id}/status`, data)
}

export function deleteRecord(id) {
  return request.delete(`/sample/record/${id}`)
}
