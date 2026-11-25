import request from '@/utils/request'

/**
 * 课程管理相关接口
 */

/** 获取课程列表（分页查询） */
export function getCourseList(params) {
  return request.get('/course/list', { params })
}

/** 获取教师的课程列表 */
export function getAllCourses(params) {
  return request.get('/course/myList', { params })
}

/** 获取课程详情 */
export function getCourseDetail(id) {
  return request.get(`/course/${id}`)
}

/** 新增课程 */
export function addCourse(data) {
  return request.post('/course/add', data)
}

/** 更新课程 */
export function updateCourse(data) {
  return request.put('/course/update', data)
}

/** 删除课程 */
export function deleteCourse(id) {
  return request.delete(`/course/delete/${id}`)
}

/** 获取我的课程列表（学生视角） */
export function getMyCourses(params) {
  return request.get('/course/studentList', { params })
}

/** 学生选课 */
export function joinCourse(courseCode) {
  return request.post('/course/join', { courseCode })
}

/** 从课程中移除学生 */
export function removeStudent(courseId, studentId) {
  return request.delete('/course/removeStudent', { params: { courseId, studentId } })
}

/** 获取课程学生列表 */
export function getCourseStudents(courseId) {
  return request.get(`/course/students/${courseId}`)
}
