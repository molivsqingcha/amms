import request from './request'

export function getReservationPage(params) {
  return request.get('/reservations', { params })
}

export function getReservationById(id) {
  return request.get(`/reservations/${id}`)
}

export function createReservation(data) {
  return request.post('/reservations', data)
}

export function approveReservation(id) {
  return request.put(`/reservations/${id}/approve`)
}

export function rejectReservation(id, reason) {
  return request.put(`/reservations/${id}/reject`, { reason })
}

export function completeReservation(id) {
  return request.put(`/reservations/${id}/complete`)
}

export function getBoard(date) {
  return request.get('/reservations/board', { params: { date } })
}

export function getEligibleReservationsForWork() {
  return request.get('/reservations/eligible-for-work')
}
