import request from './request'

export function getCustomerPage(params) {
  return request.get('/base/customer/page', { params })
}

export function getCustomerAll() {
  return request.get('/base/customer/all')
}

export function getCustomerById(id) {
  return request.get(`/base/customer/${id}`)
}

export function createCustomer(data) {
  return request.post('/base/customer', data)
}

export function updateCustomer(data) {
  return request.put('/base/customer', data)
}

export function deleteCustomer(id) {
  return request.delete(`/base/customer/${id}`)
}
