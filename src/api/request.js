import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getToken, removeToken } from '@/utils/auth'
import { getTenantId } from '@/utils/tenant'

const service = axios.create({
  baseURL: import.meta.env.VITE_APP_BASE_API || '/api',
  timeout: 15000,
  headers: { 'Content-Type': 'application/json;charset=UTF-8' }
})

let redirecting = false

/**
 * 登录态失效时重置 Pinia 中的用户与权限状态
 * 动态引入避免 request 与 store/api 之间的循环依赖
 */
function resetUserState() {
  Promise.all([import('@/stores/user'), import('@/stores/permission')])
    .then(([{ useUserStore }, { usePermissionStore }]) => {
      useUserStore().reset()
      usePermissionStore().reset()
    })
    .catch(() => {
      // 状态重置失败不阻塞跳转
    })
}

function redirectToLogin() {
  removeToken()
  resetUserState()
  if (redirecting) return
  redirecting = true
  setTimeout(() => {
    redirecting = false
    const loginPath = window.location.pathname.startsWith('/m') ? '/m/login' : '/login'
    if (window.location.pathname !== loginPath) {
      window.location.href = loginPath
    }
  }, 600)
}

service.interceptors.request.use(
  (config) => {
    const token = getToken()
    if (token) config.headers.Authorization = `Bearer ${token}`
    config.headers.tenantId = getTenantId()
    if (config.data instanceof FormData) {
      // 由浏览器自动生成 multipart 边界
      delete config.headers['Content-Type']
    }
    return config
  },
  (error) => Promise.reject(error)
)

service.interceptors.response.use(
  (response) => {
    const res = response.data
    if (!res || typeof res.code === 'undefined') return res
    if (res.code === 200) return res.data
    if (res.code === 401) {
      ElMessage.error(res.message || '登录状态已失效，请重新登录')
      // 登录接口本身返回 401 时只提示错误，不跳转；仅已登录会话失效才跳登录页
      if (getToken()) redirectToLogin()
      return Promise.reject(new Error(res.message || 'unauthorized'))
    }
    ElMessage.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || 'request failed'))
  },
  (error) => {
    if (error.response?.status === 401) {
      if (getToken()) {
        ElMessage.error('登录状态已失效，请重新登录')
        redirectToLogin()
      } else {
        ElMessage.error(error.response.data?.message || '账号或密码错误')
      }
    } else {
      const message = error.code === 'ECONNABORTED' ? '请求超时，请稍后重试' : '网络异常，请检查服务是否可用'
      ElMessage.error(message)
    }
    return Promise.reject(error)
  }
)

export default service
