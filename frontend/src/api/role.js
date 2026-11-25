import request from '@/utils/request'

/**
 * 角色管理相关接口
 */

/** 获取角色列表（分页查询） */
export function getRoleList(params) {
  return request.get('/role/list', { params })
}

/** 获取所有角色（不分页，用于下拉选择） */
export function getAllRoles() {
  return request.get('/role/list')
}

/** 新增角色 */
export function addRole(data) {
  return request.post('/role/add', data)
}

/** 更新角色 */
export function updateRole(data) {
  return request.put('/role/update', data)
}

/** 删除角色 */
export function deleteRole(id) {
  return request.delete(`/role/delete/${id}`)
}

/** 获取角色的菜单权限 */
export function getRoleMenus(roleId) {
  return request.get(`/menu/roleMenuIds/${roleId}`)
}

/** 分配角色菜单权限 */
export function assignRoleMenus(data) {
  return request.post('/menu/assignMenus', data)
}
