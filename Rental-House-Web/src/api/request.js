import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

let tokenExpiredHandled = false

const handleTokenExpired = () => {
  if (tokenExpiredHandled) return
  tokenExpiredHandled = true
  ElMessage.error('Token过期或者Token认证失败，请重新登录')
  localStorage.clear()
  if (router.currentRoute.value.path !== '/login') {
    router.push('/login')
  }
}

const isTokenError = (res) => {
  if (!res) return false
  if (res.code === 401 || res.code === 1003) return true
  const msg = String(res.msg || '')
  return /token|登录|认证|未登录/i.test(msg)
}

// 所有后端接口统一走 /rental-house 上下文根
export const API_CONTEXT = '/rental-house'

const request = axios.create({
  baseURL: API_CONTEXT,
  timeout: 30000
})

request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = 'Bearer ' + token
  }
  // 显式声明为接口请求，便于开发代理 / nginx 区分静态资源与接口
  config.headers.Accept = 'application/json'
  return config
}, error => Promise.reject(error))

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 200) {
      tokenExpiredHandled = false
      return res
    }
    if (isTokenError(res)) {
      handleTokenExpired()
      return Promise.reject(new Error(res.msg || 'Token过期或者Token认证失败，请重新登录'))
    }
    ElMessage.error(res.msg || '请求失败')
    return Promise.reject(new Error(res.msg))
  },
  error => {
    const status = error.response?.status
    const code = error.response?.data?.code
    const res = error.response?.data
    if (status === 401 || code === 401 || code === 1003 || isTokenError(res)) {
      handleTokenExpired()
      return Promise.reject(error)
    }
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export default request

