import request from './request'

export function getRolePage(params) {
  return request.get('/system/role/page', { params })
}

export function getAllRoles() {
  return request.get('/system/role/all')
}

export function getRoleById(id) {
  return request.get(`/system/role/${id}`)
}

export function createRole(data) {
  return request.post('/system/role', data)
}

export function updateRole(data) {
  return request.put('/system/role', data)
}

export function deleteRole(id) {
  return request.delete(`/system/role/${id}`)
}

export function getRoleMenus(id) {
  return request.get(`/system/role/${id}/menus`)
}

export function assignRoleMenus(id, menuIds) {
  return request.put(`/system/role/${id}/menus`, { menuIds })
}
