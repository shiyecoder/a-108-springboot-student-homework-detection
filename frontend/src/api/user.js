import request from '@/utils/request'

/**
 * 用户管理相关接口
 */

/** 获取用户列表（分页查询） */
export function getUserList(params) {
  return request.get('/user/list', { params })
}

/** 新增用户 */
export function addUser(data) {
  return request.post('/user/add', data)
}

/** 更新用户信息 */
export function updateUser(data) {
  return request.put('/user/update', data)
}

/** 删除用户 */
export function deleteUser(id) {
  return request.delete(`/user/delete/${id}`)
}

/** 更新个人资料 */
export function updateProfile(data) {
  return request.put('/user/profile', data)
}

/** 修改密码 */
export function updatePassword(data) {
  return request.put('/user/password', data)
}

/** 上传头像 */
export function uploadAvatar(formData) {
  return request.post('/user/avatar', formData)
}
