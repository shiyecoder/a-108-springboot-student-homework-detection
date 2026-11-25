/**
 * 全局日期格式化工具函数
 * 统一处理系统中所有时间格式
 */

/**
 * 将输入转换为 Date 对象
 * @param {Date|string|number} date - 日期输入
 * @returns {Date|null} 转换后的 Date 对象，无效输入返回 null
 */
function toDate(date) {
  if (!date && date !== 0) return null
  if (date instanceof Date) return date
  const parsed = new Date(date)
  return isNaN(parsed.getTime()) ? null : parsed
}

/**
 * 数字补零（个位数前补0）
 */
function pad(num) {
  return String(num).padStart(2, '0')
}

/**
 * 格式化为完整日期时间字符串
 * @param {Date|string} date - 日期输入
 * @returns {string} 格式：YYYY-MM-DD HH:mm:ss
 */
export function formatDateTime(date) {
  const d = toDate(date)
  if (!d) return ''
  const year = d.getFullYear()
  const month = pad(d.getMonth() + 1)
  const day = pad(d.getDate())
  const hours = pad(d.getHours())
  const minutes = pad(d.getMinutes())
  const seconds = pad(d.getSeconds())
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

/**
 * 格式化为日期字符串
 * @param {Date|string} date - 日期输入
 * @returns {string} 格式：YYYY-MM-DD
 */
export function formatDate(date) {
  const d = toDate(date)
  if (!d) return ''
  const year = d.getFullYear()
  const month = pad(d.getMonth() + 1)
  const day = pad(d.getDate())
  return `${year}-${month}-${day}`
}

/**
 * 格式化为时间字符串
 * @param {Date|string} date - 日期输入
 * @returns {string} 格式：HH:mm:ss
 */
export function formatTime(date) {
  const d = toDate(date)
  if (!d) return ''
  const hours = pad(d.getHours())
  const minutes = pad(d.getMinutes())
  const seconds = pad(d.getSeconds())
  return `${hours}:${minutes}:${seconds}`
}

/**
 * 将日期转换为相对时间描述（中文）
 * @param {Date|string} date - 日期输入
 * @returns {string} 如："刚刚"、"5分钟前"、"3小时前"、"2天前"
 */
export function timeAgo(date) {
  const d = toDate(date)
  if (!d) return ''
  const now = Date.now()
  const diff = now - d.getTime()

  // 不到1分钟
  if (diff < 60 * 1000) return '刚刚'
  // 不到1小时
  if (diff < 60 * 60 * 1000) return `${Math.floor(diff / (60 * 1000))}分钟前`
  // 不到1天
  if (diff < 24 * 60 * 60 * 1000) return `${Math.floor(diff / (60 * 60 * 1000))}小时前`
  // 不到30天
  if (diff < 30 * 24 * 60 * 60 * 1000) return `${Math.floor(diff / (24 * 60 * 60 * 1000))}天前`
  // 超过30天，返回完整日期
  return formatDate(date)
}
