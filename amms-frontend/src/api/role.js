import request from './request'

// 获取角色列表（分页）
export function getRoleList(params) {
  return request.get('/system/roles', { params })
}

// 获取所有角色（用于下拉选择）
export function getAllRoles() {
  return request.get('/system/roles/all')
}

// 获取角色详情
export function getRoleDetail(id) {
  return request.get(`/system/roles/${id}`)
}

// 创建角色
export function createRole(data) {
  return request.post('/system/roles', data)
}

// 更新角色
export function updateRole(id, data) {
  return request.put(`/system/roles/${id}`, data)
}

// 更新角色状态
export function updateRoleStatus(id, status) {
  return request.put(`/system/roles/${id}/status`, { status })
}

// 删除角色
export function deleteRole(id) {
  return request.delete(`/system/roles/${id}`)
}