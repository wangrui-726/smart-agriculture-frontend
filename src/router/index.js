import { createRouter, createWebHistory } from 'vue-router'
import PcLayout from '@/layout/PcLayout.vue'
import ScreenLayout from '@/layout/ScreenLayout.vue'
import H5Layout from '@/layout/H5Layout.vue'
import MobileLayout from '@/layout/MobileLayout.vue'

export const constantRoutes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/pc/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    name: 'Root',
    component: PcLayout,
    redirect: '/dashboard',
    children: [
      {
        path: '/dashboard',
        name: 'Workbench',
        component: () => import('@/views/pc/Dashboard.vue'),
        meta: { title: '工作台首页' }
      },
      {
        path: '/profile/basic',
        name: 'ProfileBasic',
        component: () => import('@/views/pc/profile/Basic.vue'),
        meta: { title: '基本资料' }
      },
      {
        path: '/profile/password',
        name: 'ProfilePassword',
        component: () => import('@/views/pc/profile/Password.vue'),
        meta: { title: '修改密码' }
      },
      {
        path: '/iot/devices/:id',
        name: 'IotDeviceDetail',
        component: () => import('@/views/pc/iot/DeviceDetail.vue'),
        meta: { title: '设备详情' }
      }
    ]
  },
  {
    path: '/screen',
    name: 'ScreenRoot',
    component: ScreenLayout,
    redirect: '/screen/overview',
    meta: { title: '可视化大屏' },
    children: [
      {
        path: 'overview',
        name: 'ScreenOverview',
        component: () => import('@/views/screen/Overview.vue'),
        meta: { title: '智慧农业总览大屏' }
      },
      {
        path: 'environment',
        name: 'ScreenEnvironment',
        component: () => import('@/views/screen/Environment.vue'),
        meta: { title: '环境监测大屏' }
      },
      {
        path: 'farm',
        name: 'ScreenFarm',
        component: () => import('@/views/screen/Farm.vue'),
        meta: { title: '农事与采收统计大屏' }
      },
      {
        path: 'device',
        name: 'ScreenDevice',
        component: () => import('@/views/screen/Device.vue'),
        meta: { title: '设备运维大屏' }
      }
    ]
  },
  {
    path: '/h5',
    name: 'H5Root',
    component: H5Layout,
    redirect: '/h5/trace/start',
    meta: { title: '消费者溯源' },
    children: [
      {
        path: 'trace/start',
        name: 'H5TraceStart',
        component: () => import('@/views/h5/trace/Start.vue'),
        meta: { title: '溯源首页' }
      },
      {
        path: 'trace/detail',
        name: 'H5TraceDetail',
        component: () => import('@/views/h5/trace/Detail.vue'),
        meta: { title: '溯源详情' }
      },
      {
        path: 'trace/report',
        name: 'H5TraceReport',
        component: () => import('@/views/h5/trace/Report.vue'),
        meta: { title: '检测报告公示' }
      },
      {
        path: 'trace/verify',
        name: 'H5TraceVerify',
        component: () => import('@/views/h5/trace/Verify.vue'),
        meta: { title: '溯源防伪验证' }
      }
    ]
  },
  {
    path: '/m/login',
    name: 'MobileLogin',
    component: () => import('@/views/mobile/UserLogin.vue'),
    meta: { title: '移动端登录' }
  },
  {
    path: '/m',
    name: 'MobileRoot',
    component: MobileLayout,
    redirect: '/m/dashboard',
    meta: { title: '农户移动端' },
    children: [
      {
        path: 'dashboard',
        name: 'MobileDashboard',
        component: () => import('@/views/mobile/Dashboard.vue'),
        meta: { title: '移动工作台' }
      },
      {
        path: 'env',
        name: 'MobileEnv',
        component: () => import('@/views/mobile/Env.vue'),
        meta: { title: '实时环境' }
      },
      {
        path: 'video',
        name: 'MobileVideo',
        component: () => import('@/views/mobile/Video.vue'),
        meta: { title: '视频预览' }
      },
      {
        path: 'control',
        name: 'MobileControl',
        component: () => import('@/views/mobile/Control.vue'),
        meta: { title: '设备控制' }
      },
      {
        path: 'alerts',
        name: 'MobileAlerts',
        component: () => import('@/views/mobile/Alerts.vue'),
        meta: { title: '告警消息' }
      },
      {
        path: 'tasks',
        name: 'MobileTasks',
        component: () => import('@/views/mobile/Tasks.vue'),
        meta: { title: '工单执行' }
      },
      {
        path: 'parcels',
        name: 'MobileParcels',
        component: () => import('@/views/mobile/Parcels.vue'),
        meta: { title: '地块信息' }
      },
      {
        path: 'harvest',
        name: 'MobileHarvest',
        component: () => import('@/views/mobile/Harvest.vue'),
        meta: { title: '采收登记' }
      },
      {
        path: 'profile',
        name: 'MobileProfile',
        component: () => import('@/views/mobile/Profile.vue'),
        meta: { title: '个人中心' }
      }
    ]
  },
  // 《前端页面清单》与项目实际路由的兼容映射
  { path: '/system/menus', redirect: '/system/menu' },
  { path: '/system/tenants', redirect: '/system/tenant' },
  // 页面清单中的“用户新增/编辑弹窗”不是独立页面，入口为 /system/users 内的弹窗
  { path: '/system/users/edit', redirect: '/system/users' },
  { path: '/trace/batches', redirect: '/trace/batch' },
  { path: '/trace/lab', redirect: '/trace/report' },
  { path: '/trace/consumer/scan', redirect: '/h5/trace/start' },
  { path: '/trace/consumer/detail', redirect: '/h5/trace/detail' },
  { path: '/trace/consumer/lab', redirect: '/h5/trace/report' },
  { path: '/trace/consumer/verify', redirect: '/h5/trace/verify' },
  { path: '/farm/tasks', redirect: '/farm/plans' },
  { path: '/farm/staff', redirect: '/system/staff' },
  { path: '/farm/inputs/stock', redirect: '/farm/inputs' },
  { path: '/farm/inputs/inventory', redirect: '/farm/inputs' },
  { path: '/analysis/overview', redirect: '/dashboard/overview' },
  { path: '/analysis/growth', redirect: '/dashboard/growth' },
  { path: '/analysis/pest', redirect: '/dashboard/pest' },
  { path: '/reports', redirect: '/report/center' },
  { path: '/iot/env', redirect: '/iot/sensor' },
  { path: '/iot/alerts', redirect: '/iot/alarm' },
  { path: '/iot/alerts/stats', redirect: '/report/alarm' },
  { path: '/iot/devices/detail', redirect: '/iot/devices/1' },
  { path: '/trace/stats', redirect: '/report/trace' },
  { path: '/gis/map', redirect: '/gis/overview' },
  { path: '/gis/parcels', redirect: '/gis/plot' },
  { path: '/gis/layers', redirect: '/gis/layer' },
  { path: '/screen/env', redirect: '/screen/environment' },
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('@/views/pc/NotFound.vue'),
    meta: { title: '页面不存在' }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'CatchAll',
    component: () => import('@/views/pc/NotFound.vue'),
    meta: { title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes: constantRoutes,
  scrollBehavior: () => ({ top: 0 })
})

export default router
