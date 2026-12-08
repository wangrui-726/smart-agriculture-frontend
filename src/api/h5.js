import axios from 'axios'

export const DEFAULT_TRACE_CODE = 'TRC-20261105-01'

const service = axios.create({
  baseURL: import.meta.env.VITE_APP_BASE_API || '/api',
  timeout: 15000,
  headers: { 'Content-Type': 'application/json;charset=UTF-8' }
})

service.interceptors.response.use(
  (response) => {
    const res = response.data
    if (!res || typeof res.code === 'undefined') return res
    if (res.code === 200) return res.data
    const error = new Error(res.message || '请求失败')
    error.code = res.code
    return Promise.reject(error)
  },
  (error) => Promise.reject(error)
)

export function getH5Start() {
  return service.get('/h5/trace/start')
}

export function getH5TraceDetail(code) {
  return service.get('/h5/trace/detail', { params: { code } })
}

export function getH5TraceReport(code) {
  return service.get('/h5/trace/report', { params: { code } })
}

export function getH5TraceVerify(code) {
  return service.get('/h5/trace/verify', { params: { code } })
}

export function submitH5TraceVerify(data) {
  return service.post('/h5/trace/verify', data)
}
