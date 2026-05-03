import request from './request'

export function getDictTypePage(params) {
  return request.get('/system/dict/type/page', { params })
}

export function createDictType(data) {
  return request.post('/system/dict/type', data)
}

export function updateDictType(data) {
  return request.put('/system/dict/type', data)
}

export function deleteDictType(id) {
  return request.delete(`/system/dict/type/${id}`)
}

export function getDictData(dictCode) {
  return request.get(`/system/dict/data/${dictCode}`)
}

export function getDictDataPage(params) {
  return request.get('/system/dict/data/page', { params })
}

export function createDictData(data) {
  return request.post('/system/dict/data', data)
}

export function updateDictData(data) {
  return request.put('/system/dict/data', data)
}

export function deleteDictData(id) {
  return request.delete(`/system/dict/data/${id}`)
}
