import request from './request'

export function getPartsPage(params) {
  return request.get('/parts', { params })
}

export function createParts(data) {
  return request.post('/parts', data)
}

export function updateParts(id, data) {
  return request.put(`/parts/${id}`, data)
}

export function deleteParts(id) {
  return request.delete(`/parts/${id}`)
}

export function stockIn(id, data) {
  return request.post(`/parts/${id}/stock-in`, data)
}

export function stockOut(id, data) {
  return request.post(`/parts/${id}/stock-out`, data)
}
