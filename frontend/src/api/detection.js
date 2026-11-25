import request from '@/utils/request'

/**
 * 抄袭检测相关接口
 */

/** 获取检测任务列表（分页查询） */
export function getDetectionTaskList(params) {
  return request.get('/detection/taskList', { params })
}

/** 获取检测任务的结果列表 */
export function getDetectionDetail(id) {
  return request.get(`/detection/results/${id}`)
}

/** 创建并启动检测任务 */
export function createDetection(data) {
  return request.post('/detection/start', data)
}

/** 获取检测报告列表 */
export function getReportList(params) {
  return request.get('/detection/report/list', { params })
}

/** 获取两份提交的相似度对比详情 */
export function getCompareDetail(reportId) {
  return request.get(`/detection/result/${reportId}`)
}

/** 生成检测报告 */
export function generateReport(taskId) {
  return request.post(`/detection/report/${taskId}`)
}

/** 下载检测报告 */
export function downloadReport(reportId) {
  return request.get(`/detection/report/download/${reportId}`, { responseType: 'blob' })
}
