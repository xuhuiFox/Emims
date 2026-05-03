import request from './request'

export function getUserPage(params) {
  return request.get('/system/user/page', { params })
}

export function getUserById(id) {
  return request.get(`/system/user/${id}`)
}

export function createUser(data) {
  return request.post('/system/user', data)
}

export function updateUser(data) {
  return request.put('/system/user', data)
}

export function deleteUser(id) {
  return request.delete(`/system/user/${id}`)
}

export function resetPassword(id, data) {
  return request.put(`/system/user/${id}/password`, data)
}

export function toggleUserStatus(id, data) {
  return request.put(`/system/user/${id}/status`, data)
}
