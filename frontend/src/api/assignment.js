import request from '@/utils/request'

/**
 * 作业管理相关接口
 */

/** 获取所有作业列表（管理员视角，分页查询） */
export function getAllAssignments(params) {
  return request.get('/assignment/list', { params })
}

/** 获取作业列表（教师视角，分页查询） */
export function getAssignmentList(params) {
  return request.get('/assignment/teacherList', { params })
}

/** 获取作业详情 */
export function getAssignmentDetail(id) {
  return request.get(`/assignment/${id}`)
}

/** 新增作业（教师发布） */
export function addAssignment(data) {
  return request.post('/assignment/add', data)
}

/** 更新作业 */
export function updateAssignment(data) {
  return request.put('/assignment/update', data)
}

/** 删除作业 */
export function deleteAssignment(id) {
  return request.delete(`/assignment/delete/${id}`)
}

/** 获取我的作业列表（学生视角） */
export function getMyAssignments(params) {
  return request.get('/assignment/studentList', { params })
}
