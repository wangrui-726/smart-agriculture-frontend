import { defineStore } from 'pinia'
import { getMenus } from '@/api/auth'

const viewModules = import.meta.glob('../views/**/*.vue')

// 动态路由的移除函数保存在模块作用域，避免被 Pinia 响应式包装
let routeRemovers = []

function resolveView(component) {
  const key = `../views/${component}.vue`
  return viewModules[key] || (() => import('@/views/pc/NotFound.vue'))
}

function flattenMenus(items, result = []) {
  items.forEach((item) => {
    if (item.children?.length) {
      flattenMenus(item.children, result)
    } else if (item.component && item.path) {
      result.push(item)
    }
  })
  return result
}

export function flattenMenuTree(items) {
  return flattenMenus(items, [])
}

export const usePermissionStore = defineStore('permission', {
  state: () => ({
    menus: [],
    routes: [],
    routesLoaded: false
  }),
  actions: {
    /**
     * 拉取当前角色菜单并注册为 Root 的子路由
     * 重复调用会先移除上一轮动态路由，避免切换角色后旧路由残留
     * @param {import('vue-router').Router} router 路由实例
     */
    async generateRoutes(router) {
      const menus = await getMenus()
      this.menus = menus || []
      this.routes = flattenMenuTree(this.menus).map((item) => ({
        path: item.path,
        name: item.name,
        component: resolveView(item.component),
        meta: item.meta || {}
      }))

      this.removeRoutes()
      if (router) {
        routeRemovers = this.routes.map((route) => router.addRoute('Root', route))
      }

      this.routesLoaded = true
      return this.routes
    },
    removeRoutes() {
      routeRemovers.forEach((remove) => {
        try {
          remove()
        } catch {
          // 路由已被移除时忽略
        }
      })
      routeRemovers = []
    },
    reset() {
      this.removeRoutes()
      this.menus = []
      this.routes = []
      this.routesLoaded = false
    }
  }
})
