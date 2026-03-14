import request from './request'

export function getMachinePage(params) {
  return request.get('/machines', { params })
}

export function getAllMachines() {
  return request.get('/machines/all')
}

export function getMachineById(id) {
  return request.get(`/machines/${id}`)
}

export function createMachine(data) {
  return request.post('/machines', data)
}

export function updateMachine(id, data) {
  return request.put(`/machines/${id}`, data)
}

export function scrapMachine(id, reason) {
  return request.put(`/machines/${id}/scrap`, { reason })
}

export function deleteMachine(id) {
  return request.delete(`/machines/${id}`)
}

export function uploadMachineImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/machines/upload-image', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function getOperatorOptions() {
  return request.get('/system/users/operators')
}
