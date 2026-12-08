const TENANT_KEY = 'farm_tenant_id'
export const DEFAULT_TENANT = 'tenant001'

export function getTenantId() {
  return localStorage.getItem(TENANT_KEY) || DEFAULT_TENANT
}

export function setTenantId(id) {
  if (id) localStorage.setItem(TENANT_KEY, id)
}
