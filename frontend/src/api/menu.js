import request from './request'

export function getMenuTree() {
  return request.get('/system/menu/tree')
}

export function getMenuById(id) {
  return request.get(`/system/menu/${id}`)
}

export function createMenu(data) {
  return request.post('/system/menu', data)
}

export function updateMenu(data) {
  return request.put('/system/menu', data)
}

export function deleteMenu(id) {
  return request.delete(`/system/menu/${id}`)
}
