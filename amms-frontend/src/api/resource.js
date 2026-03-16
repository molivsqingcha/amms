import request from './request'

// 获取当前登录用户的菜单树
export function getMyMenus() {
  return request.get('/system/resources/my')
}

// 获取资源树
export function getResourceTree() {
  return request.get('/system/resources/tree')
}

// 获取资源详情
export function getResourceDetail(id) {
  return request.get(`/system/resources/${id}`)
}

// 创建资源
export function createResource(data) {
  return request.post('/system/resources', data)
}

// 更新资源
export function updateResource(id, data) {
  return request.put(`/system/resources/${id}`, data)
}

// 删除资源
export function deleteResource(id) {
  return request.delete(`/system/resources/${id}`)
}