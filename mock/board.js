import { ok, fail } from './_utils'
import { resolveUser, currentTenantId } from './_guard'
import { buildOverview } from './data/board'
import { tenants } from './data/system'

export default [
  {
    url: '/api/board/overview',
    method: 'get',
    response: ({ headers }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const tenantId = currentTenantId({ headers }, user)
      const tenant = tenants.find((item) => item.id === tenantId)
      if (!tenant) return fail('租户不存在', 404)
      return ok({
        tenant: { id: tenant.id, name: tenant.name, code: tenant.code },
        ...buildOverview(tenantId)
      })
    }
  }
]
