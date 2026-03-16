import request from './request'

export function getDictOptions(dictType) {
  return request.get('/system/dicts/options', { params: { dictType } })
}

export function getDictPage(params) {
  return request.get('/system/dicts/page', { params })
}

export function createDictItem(data) {
  return request.post('/system/dicts', data)
}

export function updateDictItem(id, data) {
  return request.put(`/system/dicts/${id}`, data)
}

export function deleteDictItem(id) {
  return request.delete(`/system/dicts/${id}`)
}