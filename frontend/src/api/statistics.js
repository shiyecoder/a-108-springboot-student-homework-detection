import request from '@/utils/request'

/** 获取概览统计数据 */
export function getOverviewStats() {
  return request.get('/statistics/overview')
}

/** 获取用户角色分布 */
export function getUserDistribution() {
  return request.get('/statistics/userDistribution')
}

/** 获取课程学生人数 */
export function getCourseStudentCount() {
  return request.get('/statistics/courseStudentCount')
}

/** 获取提交趋势 */
export function getSubmissionTrend(days = 30) {
  return request.get('/statistics/submissionTrend', { params: { days } })
}

/** 获取成绩分布 */
export function getGradeDistribution() {
  return request.get('/statistics/gradeDistribution')
}

/** 获取检测任务状态分布 */
export function getDetectionStatus() {
  return request.get('/statistics/detectionStatus')
}

/** 获取最近作业列表 */
export function getRecentAssignments(limit = 5) {
  return request.get('/statistics/recentAssignments', { params: { limit } })
}

/** 获取检测概览 */
export function getDetectionOverview() {
  return request.get('/statistics/detectionOverview')
}

/** 获取学生成绩趋势 */
export function getGradeTrend(params) {
  return request.get('/statistics/gradeTrend', { params })
}

/** 获取教师概览统计 */
export function getTeacherOverview() {
  return request.get('/statistics/teacherOverview')
}

/** 获取学生概览统计 */
export function getStudentOverview() {
  return request.get('/statistics/studentOverview')
}
