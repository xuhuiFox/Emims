import request from './request'

export function getItemPage(params) {
  return request.get('/base/item/page', { params })
}

export function getItemAll() {
  return request.get('/base/item/all')
}

export function getItemById(id) {
  return request.get(`/base/item/${id}`)
}

export function createItem(data) {
  return request.post('/base/item', data)
}

export function updateItem(data) {
  return request.put('/base/item', data)
}

export function deleteItem(id) {
  return request.delete(`/base/item/${id}`)
}
