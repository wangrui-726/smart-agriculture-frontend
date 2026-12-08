import { getHeader, decodeToken } from './_utils'
import { users } from './data/system'

export function resolveUser(req) {
  const token = getHeader(req, 'authorization').replace(/^Bearer\s+/i, '')
  const payload = decodeToken(token)
  if (!payload?.u) return null
  return users.find((item) => item.username === payload.u && item.tenantId === payload.t) || null
}

export function currentTenantId(req, user) {
  return getHeader(req, 'tenantId') || user.tenantId
}
