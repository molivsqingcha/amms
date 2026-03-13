import request from './request'

export function getWorkRecordPage(params) {
  return request.get('/work-records', { params })
}

export function createWorkRecord(data) {
  return request.post('/work-records', data)
}

export function getStatistics() {
  return request.get('/work-records/statistics')
}
