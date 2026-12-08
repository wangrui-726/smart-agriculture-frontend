import { ok, fail } from './_utils'
import { resolveUser, currentTenantId } from './_guard'
import { screenByTenant } from './data/screen'

function resolveData(req, key) {
  const user = resolveUser(req)
  if (!user) return null
  const tenantId = currentTenantId(req, user)
  return screenByTenant[key][tenantId] || screenByTenant[key].tenant001
}

export default [
  {
    url: '/api/screen/overview',
    method: 'get',
    response: ({ headers }) => {
      const data = resolveData({ headers }, 'overview')
      if (!data) return fail('登录状态已失效，请重新登录', 401)
      return ok(data)
    }
  },
  {
    url: '/api/screen/environment',
    method: 'get',
    response: ({ headers }) => {
      const data = resolveData({ headers }, 'environment')
      if (!data) return fail('登录状态已失效，请重新登录', 401)
      return ok(data)
    }
  },
  {
    url: '/api/screen/farm',
    method: 'get',
    response: ({ headers }) => {
      const data = resolveData({ headers }, 'farm')
      if (!data) return fail('登录状态已失效，请重新登录', 401)
      return ok(data)
    }
  },
  {
    url: '/api/screen/device',
    method: 'get',
    response: ({ headers }) => {
      const data = resolveData({ headers }, 'device')
      if (!data) return fail('登录状态已失效，请重新登录', 401)
      return ok(data)
    }
  }
]
