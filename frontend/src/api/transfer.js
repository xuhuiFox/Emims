import request from './request'

export function getTransferList(params) {
  return request.get('/sample/transfer/list', { params })
}

export function createTransfer(data) {
  return request.post('/sample/transfer', data)
}

export function confirmTransfer(id) {
  return request.put(`/sample/transfer/${id}/confirm`)
}
