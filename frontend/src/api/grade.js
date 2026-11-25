import request from '@/utils/request'

/**
 * 成绩管理相关接口
 */

/** 获取成绩列表（分页查询） */
export function getGradeList(assignmentId, params) {
  return request.get(`/grade/list/${assignmentId}`, { params })
}

/** 批改评分（教师） */
export function gradeSubmission(data) {
  return request.post('/grade/grade', data)
}

/** 获取我的成绩（学生） */
export function getMyGrades(params) {
  return request.get('/grade/myList', { params })
}

/** 获取成绩统计数据 */
export function getGradeStatistics(assignmentId) {
  return request.get(`/grade/stats/${assignmentId}`)
}

/** 获取成绩分数段分布 */
export function getGradeDistribution(assignmentId) {
  return request.get(`/grade/distribution/${assignmentId}`)
}

/** 导出成绩 */
export function exportGrades(assignmentId) {
  return request.get(`/grade/export/${assignmentId}`, { responseType: 'blob' })
}
