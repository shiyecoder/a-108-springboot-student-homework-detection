import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

/**
 * 创建 Axios 实例
 * baseURL 设为 /api，由 Vite 代理转发到后端
 */
const request = axios.create({
  baseURL: '/api',
  timeout: 30000
})

/**
 * 请求拦截器
 * 在每个请求发送前，自动附加 Authorization 令牌
 */
request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = token
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

/**
 * 响应拦截器
 * 统一处理后端返回的数据格式和错误码
 */
request.interceptors.response.use(
  (response) => {
    // blob 类型响应（文件下载）直接返回整个 response，不走 JSON 解析
    if (response.config.responseType === 'blob') {
      return response
    }
    const res = response.data
    if (res.code === 200) {
      return res
    }
    if (res.code === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      localStorage.removeItem('menus')
      ElMessage.error(res.message || '登录已过期，请重新登录')
      setTimeout(() => {
        window.location.href = '/login'
      }, 300)
      return Promise.reject(new Error(res.message || '未认证'))
    }
    ElMessage.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  (error) => {
    ElMessage.error(error.message || '网络异常，请稍后重试')
    return Promise.reject(error)
  }
)

export default request
