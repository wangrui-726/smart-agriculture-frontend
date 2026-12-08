import { defineStore } from 'pinia'
import { getTenants } from '@/api/auth'
import { getTenantId, setTenantId, DEFAULT_TENANT } from '@/utils/tenant'

export const useTenantStore = defineStore('tenant', {
  state: () => ({
    tenantId: getTenantId(),
    tenants: []
  }),
  getters: {
    currentTenant: (state) => state.tenants.find((item) => item.id === state.tenantId) || null,
    tenantName: (state) => state.tenants.find((item) => item.id === state.tenantId)?.name || '智慧农业示范园',
    activeTenants: (state) => state.tenants.filter((item) => item.status === 'active')
  },
  actions: {
    async loadTenants() {
      const list = await getTenants()
      this.tenants = list || []
      const current = this.tenants.find((item) => item.id === this.tenantId)
      // 本地缓存的租户被删除或已停用时，回退到第一个启用租户，避免登录页选中无效租户
      if (!current || current.status !== 'active') {
        const fallback = this.tenants.find((item) => item.status === 'active')?.id || DEFAULT_TENANT
        this.switchTenant(fallback)
      }
      return this.tenants
    },
    switchTenant(id) {
      this.tenantId = id
      setTenantId(id)
    }
  }
})
