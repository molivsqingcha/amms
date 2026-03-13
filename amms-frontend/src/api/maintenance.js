import request from './request'

export function getAlertPage(params) {
  return request.get('/maintenance/alerts', { params })
}

export function handleAlert(id, data) {
  return request.put(`/maintenance/alerts/${id}/handle`, data)
}

export function getRepairPage(params) {
  return request.get('/maintenance/repairs', { params })
}

export function createRepair(data) {
  return request.post('/maintenance/repairs', data)
}

export function getRepairById(id) {
  return request.get(`/maintenance/repairs/${id}`)
}
