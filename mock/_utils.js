export function getHeader(req, name) {
  const headers = req?.headers || {}
  const target = name.toLowerCase()
  const key = Object.keys(headers).find((item) => item.toLowerCase() === target)
  return key ? headers[key] : ''
}

export function ok(data = null, message = 'ok') {
  return { code: 200, data, message }
}

export function fail(message = '操作失败', code = 500) {
  return { code, data: null, message }
}

export function paginate(list = [], query = {}) {
  const page = Math.max(Number(query.page) || 1, 1)
  const pageSize = Math.max(Number(query.pageSize) || 10, 1)
  const start = (page - 1) * pageSize
  return {
    list: list.slice(start, start + pageSize),
    total: list.length,
    page,
    pageSize
  }
}

export function encodeToken(payload) {
  try {
    return `mock.${btoa(encodeURIComponent(JSON.stringify(payload)))}`
  } catch {
    return ''
  }
}

export function decodeToken(token) {
  if (!token || !token.startsWith('mock.')) return null
  try {
    return JSON.parse(decodeURIComponent(atob(token.slice(5))));
  } catch {
    return null
  }
}
