import NProgress from 'nprogress'
import router from './index'
import { useUserStore } from '@/stores/user'
import { usePermissionStore } from '@/stores/permission'

NProgress.configure({ showSpinner: false })

const WHITE_LIST = ['/login', '/404']
const PUBLIC_PREFIXES = ['/h5']

function isPublicPath(path) {
  return PUBLIC_PREFIXES.some((prefix) => path === prefix || path.startsWith(`${prefix}/`))
}

function isMobilePath(path) {
  return path === '/m' || path.startsWith('/m/')
}

router.beforeEach(async (to, from, next) => {
  NProgress.start()
  const userStore = useUserStore()
  const permissionStore = usePermissionStore()

  if (isPublicPath(to.path)) {
    next()
    return
  }

  // 移动端使用独立登录入口与本地 Mock 登录状态
  if (isMobilePath(to.path)) {
    if (to.path === '/m/login') {
      next(userStore.token ? { path: '/m/dashboard', replace: true } : undefined)
      return
    }
    next(userStore.token ? undefined : { path: '/m/login', query: { redirect: to.fullPath } })
    return
  }

  if (!userStore.token) {
    if (WHITE_LIST.includes(to.path)) {
      next()
      return
    }
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }

  if (!permissionStore.routesLoaded) {
    try {
      await permissionStore.generateRoutes(router)
      next({ path: to.fullPath, replace: true })
    } catch {
      userStore.reset()
      permissionStore.reset()
      next({ path: '/login', query: { redirect: to.fullPath } })
    }
    return
  }

  next()
})

router.afterEach((to) => {
  NProgress.done()
  document.title = to.meta?.title
    ? `${to.meta.title} - 智慧农业综合管理平台`
    : '智慧农业综合管理平台'
})

router.onError(() => {
  NProgress.done()
})
