import request from './request'

// 获取角色资源列表
export function getRoleResources(roleId) {
  return request.get(`/system/roles/${roleId}/resources`)
}

// 为角色分配资源
export function assignResourcesToRole(roleId, resourceIds) {
  return request.post(`/system/roles/${roleId}/resources`, { resourceIds })
}

// 取消角色资源分配
export function removeResourcesFromRole(roleId, resourceIds) {
  return request.delete(`/system/roles/${roleId}/resources`, { data: { resourceIds } })
}

// 清空角色的所有资源
export function clearRoleResources(roleId) {
  return request.delete(`/system/roles/${roleId}/resources/all`)
}

// 获取用户所有资源权限
export function getUserResources(userId) {
  return request.get(`/system/users/${userId}/resources`)
}