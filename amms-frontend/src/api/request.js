import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getToken, removeToken } from '@/utils/auth'
import router from '@/router'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

function localizeClientErrorMessage(message) {
  if (!message) {
    return '网络错误'
  }
  const raw = String(message)
  if (raw.includes('Network Error')) {
    return '网络异常，请检查网络连接'
  }
  if (raw.includes('timeout of') && raw.includes('exceeded')) {
    return '请求超时，请稍后重试'
  }
  if (raw.includes('Request failed with status code')) {
    return '请求失败，请稍后重试'
  }
  if (raw.includes('Invalid Date')) {
    return '时间格式不正确'
  }
  if (/[\u4e00-\u9fa5]/.test(raw)) {
    return raw
  }
  return '请求失败，请稍后重试'
}

request.interceptors.request.use(
  (config) => {
    const token = getToken()
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.msg || '请求失败')
      return Promise.reject(new Error(res.msg || '请求失败'))
    }
    return res
  },
  (error) => {
    const status = error?.response?.status
    const responseMsg = error?.response?.data?.msg
    if (status === 401) {
      ElMessage.error('登录已过期，请重新登录')
      removeToken()
      router.push('/login')
    } else {
      ElMessage.error(localizeClientErrorMessage(responseMsg || error?.message))
    }
    return Promise.reject(error)
  }
)

export default request