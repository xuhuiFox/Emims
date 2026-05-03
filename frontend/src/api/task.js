import request from './request'

export function getTaskPage(params) {
  return request.get('/sample/task/page', { params })
}

export function getTaskAll(params) {
  return request.get('/sample/task', { params })
}

export function getTaskById(id) {
  return request.get(`/sample/task/${id}`)
}

export function createTask(data) {
  return request.post('/sample/task', data)
}

export function updateTask(data) {
  return request.put('/sample/task', data)
}

export function updateTaskStatus(id, data) {
  return request.put(`/sample/task/${id}/status`, data)
}

export function deleteTask(id) {
  return request.delete(`/sample/task/${id}`)
}

export function getTaskPoints(id) {
  return request.get(`/sample/task/${id}/points`)
}

export function addTaskPoints(id, data) {
  return request.post(`/sample/task/${id}/points`, data)
}

export function removeTaskPoint(id, pointId) {
  return request.delete(`/sample/task/${id}/points/${pointId}`)
}
