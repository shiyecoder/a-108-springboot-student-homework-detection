import request from '@/utils/request'

/**
 * 菜单管理相关接口
 */

/** 获取菜单树形列表 */
export function getMenuTree() {
  return request.get('/menu/tree')
}

/** 获取菜单列表（同树形结构） */
export function getMenuList() {
  return request.get('/menu/tree')
}

/** 新增菜单 */
export function addMenu(data) {
  return request.post('/menu/add', data)
}

/** 更新菜单 */
export function updateMenu(data) {
  return request.put('/menu/update', data)
}

/** 删除菜单 */
export function deleteMenu(id) {
  return request.delete(`/menu/delete/${id}`)
}

/** 根据角色获取菜单列表（用于动态路由） */
export function getMenusByRole(roleId) {
  return request.get(`/menu/roleTree/${roleId}`)
}
