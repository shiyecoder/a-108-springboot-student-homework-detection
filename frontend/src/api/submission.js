import request from '@/utils/request'

/**
 * 作业提交相关接口
 */

/** 获取提交详情 */
export function getSubmissionDetail(id) {
  return request.get(`/submission/${id}`)
}

/** 提交作业（学生，也用于重新提交） */
export function submitAssignment(data) {
  return request.post('/submission/submit', data)
}

/** 更新提交内容（复用提交接口，后端自动处理重复提交） */
export function updateSubmission(data) {
  return request.post('/submission/submit', data)
}

/** 获取某作业的所有提交（教师查看） */
export function getAssignmentSubmissions(assignmentId, params) {
  return request.get(`/submission/list/${assignmentId}`, { params })
}

/** 获取我的提交记录（学生） */
export function getMySubmissions(params) {
  return request.get('/submission/myList', { params })
}

/** 批量下载某作业的所有提交文件（ZIP） */
export function batchDownloadSubmissions(assignmentId) {
  return request.get(`/submission/batchDownload/${assignmentId}`, { responseType: 'blob' })
}

/** 下载单个提交文件 */
export function downloadSubmissionFile(id) {
  return request.get(`/submission/download/${id}`, { responseType: 'blob' })
}
