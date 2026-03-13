import request from './request'

export function getMessagePage(params) {
  return request.get('/messages', { params })
}

export function markRead(id) {
  return request.put(`/messages/${id}/read`)
}

export function getUnreadCount() {
  return request.get('/messages/unread-count')
}
