import request from './request'

export function getReportPage(params) {
  return request.get('/lab/report/page', { params })
}

export function getReportById(id) {
  return request.get(`/lab/report/${id}`)
}

export function createReport(data) {
  return request.post('/lab/report', data)
}

export function updateReport(data) {
  return request.put('/lab/report', data)
}

export function updateReportStatus(id, data) {
  return request.put(`/lab/report/${id}/status`, data)
}

export function deleteReport(id) {
  return request.delete(`/lab/report/${id}`)
}
