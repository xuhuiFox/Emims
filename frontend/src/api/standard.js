import request from './request'

export function getStandardPage(params) {
  return request.get('/base/standard/page', { params })
}

export function getStandardAll() {
  return request.get('/base/standard/all')
}

export function getStandardById(id) {
  return request.get(`/base/standard/${id}`)
}

export function createStandard(data) {
  return request.post('/base/standard', data)
}

export function updateStandard(data) {
  return request.put('/base/standard', data)
}

export function deleteStandard(id) {
  return request.delete(`/base/standard/${id}`)
}

export function getStandardItems(id) {
  return request.get(`/base/standard/${id}/items`)
}

export function addStandardItem(data) {
  return request.post('/base/standard/item', data)
}

export function updateStandardItem(data) {
  return request.put('/base/standard/item', data)
}

export function deleteStandardItem(id) {
  return request.delete(`/base/standard/item/${id}`)
}
