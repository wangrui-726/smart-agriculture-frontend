import { defineStore } from 'pinia'
import { login as loginApi, logout as logoutApi, updateProfile as updateProfileApi } from '@/api/auth'
import { getToken, setToken, removeToken } from '@/utils/auth'

const CACHE_KEY = 'farm_user_cache'

function readCache() {
  try {
    return JSON.parse(localStorage.getItem(CACHE_KEY) || 'null')
  } catch {
    return null
  }
}

const cache = readCache()

export const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken(),
    userInfo: cache?.userInfo || null,
    roles: cache?.roles || [],
    permissions: cache?.permissions || []
  }),
  getters: {
    isLogin: (state) => !!state.token,
    displayName: (state) => state.userInfo?.realName || state.userInfo?.username || '未登录',
    roleName: (state) => state.userInfo?.roleName || '访客',
    avatarText: (state) => (state.userInfo?.realName || '农').slice(0, 1)
  },
  actions: {
    persist() {
      localStorage.setItem(
        CACHE_KEY,
        JSON.stringify({ userInfo: this.userInfo, roles: this.roles, permissions: this.permissions })
      )
    },
    applyLogin(data) {
      this.token = data.token
      this.userInfo = data.userInfo
      this.roles = data.roles
      this.permissions = data.permissions
      setToken(data.token)
      this.persist()
    },
    async login(payload) {
      const data = await loginApi(payload)
      this.applyLogin(data)
      return data
    },
    async updateProfile(form) {
      const data = await updateProfileApi(form)
      this.userInfo = { ...this.userInfo, ...data }
      this.persist()
      return data
    },
    async logout() {
      try {
        await logoutApi()
      } catch {
        // 退出接口失败不阻塞前端登出
      } finally {
        this.reset()
      }
    },
    reset() {
      this.token = ''
      this.userInfo = null
      this.roles = []
      this.permissions = []
      removeToken()
      localStorage.removeItem(CACHE_KEY)
    }
  }
})
