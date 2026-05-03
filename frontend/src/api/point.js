import request from './request'

export function getPointPage(params) {
  return request.get('/base/point/page', { params })
}

export function getPointAll(params) {
  return request.get('/base/point/all', { params })
}

export function getPointById(id) {
  return request.get(`/base/point/${id}`)
}

export function createPoint(data) {
  return request.post('/base/point', data)
}

export function updatePoint(data) {
  return request.put('/base/point', data)
}

export function deletePoint(id) {
  return request.delete(`/base/point/${id}`)
}
