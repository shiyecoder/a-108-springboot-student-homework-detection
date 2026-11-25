import request from '@/utils/request'

/**
 * 文件上传下载相关接口
 */

/** 上传文件 */
export function uploadFile(formData) {
  return request.post('/file/upload', formData)
}

/** 获取文件下载地址 */
export function getFileUrl(path) {
  return `/api/file/download/${path}`
}

/** 获取文件在线预览地址（inline 模式） */
export function getFilePreviewUrl(path) {
  return `/api/file/preview/${path}`
}

/** 判断文件是否可在浏览器内预览，并返回预览类型 */
export function getPreviewType(fileName = '') {
  const name = String(fileName).toLowerCase()
  const ext = name.includes('.') ? name.substring(name.lastIndexOf('.') + 1) : ''
  if (['png', 'jpg', 'jpeg', 'gif', 'bmp', 'webp', 'svg'].includes(ext)) return 'image'
  if (ext === 'pdf') return 'pdf'
  if (ext === 'docx') return 'docx'
  if ([
    'txt', 'md', 'log', 'json', 'xml', 'csv', 'html', 'htm', 'css', 'js', 'ts', 'vue',
    'java', 'py', 'c', 'cpp', 'h', 'hpp', 'cs', 'go', 'rs', 'php', 'rb', 'sql',
    'sh', 'yml', 'yaml', 'properties', 'kt', 'swift', 'scala'
  ].includes(ext)) return 'text'
  return 'unsupported'
}
