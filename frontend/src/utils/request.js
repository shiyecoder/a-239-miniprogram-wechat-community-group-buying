import axios from 'axios'
import { ElMessage } from 'element-plus'

/**
 * axios请求封装
 * 统一处理请求和响应
 */
const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器：清除空字符串/null/undefined的查询参数，避免后端类型转换异常
request.interceptors.request.use(
  config => {
    if (config.params && typeof config.params === 'object') {
      const cleaned = {}
      Object.keys(config.params).forEach(key => {
        const val = config.params[key]
        if (val !== '' && val !== null && val !== undefined) {
          cleaned[key] = val
        }
      })
      config.params = cleaned
    }
    return config
  },
  error => Promise.reject(error)
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.msg || '请求失败')
      return Promise.reject(new Error(res.msg || '请求失败'))
    }
    return res
  },
  error => {
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export default request
