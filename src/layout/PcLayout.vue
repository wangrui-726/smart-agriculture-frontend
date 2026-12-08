<template>
  <div class="pc-layout" :class="{ 'is-collapsed': appStore.sidebarCollapsed }">
    <aside class="pc-layout__aside">
      <div class="brand">
        <div class="brand__logo">
          <svg viewBox="0 0 32 32" width="26" height="26" aria-hidden="true">
            <path d="M16 29V15" stroke="#ffffff" stroke-width="2.4" stroke-linecap="round" />
            <path d="M16 19c-5 0-8-3-8-8 5 0 8 3 8 8Z" fill="#7ce3ab" />
            <path d="M16 15c0-5 3-8 8-8 0 5-3 8-8 8Z" fill="#bfe8ff" />
          </svg>
        </div>
        <div v-show="!appStore.sidebarCollapsed" class="brand__text">
          <strong>智慧农业</strong>
          <span>综合管理平台</span>
        </div>
      </div>

      <el-scrollbar class="pc-layout__menu">
        <el-menu
          :default-active="activeMenu"
          :collapse="appStore.sidebarCollapsed"
          :collapse-transition="false"
          unique-opened
          background-color="transparent"
          text-color="#b9ccec"
          active-text-color="#ffffff"
          @select="handleMenuSelect"
        >
          <PcMenu :items="permissionStore.menus" />
        </el-menu>
      </el-scrollbar>

      <div class="aside-foot">
        <span v-show="!appStore.sidebarCollapsed">SX-JK-2026-11-02 · 演示环境</span>
      </div>
    </aside>

    <div class="pc-layout__main">
      <PcNavbar />
      <main class="pc-layout__content">
        <router-view v-slot="{ Component }">
          <transition name="page-fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import PcMenu from './PcMenu.vue'
import PcNavbar from './PcNavbar.vue'
import { useAppStore } from '@/stores/app'
import { usePermissionStore } from '@/stores/permission'
import { useTenantStore } from '@/stores/tenant'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const permissionStore = usePermissionStore()
const tenantStore = useTenantStore()

const activeMenu = computed(() => route.path)

// 可视化大屏 / 消费者溯源 H5 是独立场景（监控大屏、手机端），
// 新标签页打开，后台管理页保持不跳转
function handleMenuSelect(path) {
  if (/^\/(screen|h5)(\/|$)/.test(path)) {
    window.open(path, '_blank')
    return
  }
  router.push(path)
}

onMounted(() => {
  if (!tenantStore.tenants.length) {
    tenantStore.loadTenants().catch(() => {})
  }
})
</script>

<style scoped>
.pc-layout {
  display: flex;
  height: 100vh;
  overflow: hidden;
  background: var(--bg-page);
}

.pc-layout__aside {
  display: flex;
  flex-direction: column;
  width: var(--aside-width);
  flex-shrink: 0;
  background: linear-gradient(180deg, #102a54 0%, #0b1f40 55%, #0a2038 100%);
  transition: width 0.24s ease;
  overflow: hidden;
}

.pc-layout.is-collapsed .pc-layout__aside {
  width: var(--aside-collapsed-width);
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  height: var(--navbar-height);
  padding: 0 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  flex-shrink: 0;
}

.brand__logo {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 12px;
  background: linear-gradient(135deg, #16a75c, #17b8c9);
  box-shadow: 0 4px 12px rgba(22, 167, 92, 0.35);
  flex-shrink: 0;
}

.brand__text {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
  white-space: nowrap;
}

.brand__text strong {
  color: #ffffff;
  font-size: 20px;
  letter-spacing: 1px;
}

.brand__text span {
  color: #8fa8cc;
  font-size: 16px;
  letter-spacing: 0.5px;
}

.pc-layout__menu {
  flex: 1;
  padding: 10px 8px;
}

.pc-layout__menu :deep(.el-menu) {
  border-right: none;
}

.pc-layout__menu :deep(.el-menu-item),
.pc-layout__menu :deep(.el-sub-menu__title) {
  height: 64px;
  line-height: 64px;
  margin-bottom: 6px;
  border-radius: 10px;
  font-size: 20px;
}

.pc-layout__menu :deep(.el-sub-menu__title) {
  font-weight: 600;
}

.pc-layout__menu :deep(.el-menu-item .el-icon),
.pc-layout__menu :deep(.el-sub-menu__title .el-icon) {
  font-size: 23px;
}

.pc-layout__menu :deep(.el-menu-item:hover),
.pc-layout__menu :deep(.el-sub-menu__title:hover) {
  background: rgba(255, 255, 255, 0.08) !important;
}

.pc-layout__menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, rgba(31, 111, 235, 0.9), rgba(22, 167, 92, 0.75)) !important;
  box-shadow: 0 4px 12px rgba(31, 111, 235, 0.28);
  font-weight: 600;
}

.aside-foot {
  padding: 12px 16px;
  font-size: 15px;
  color: #7c93b7;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
  white-space: nowrap;
  overflow: hidden;
}

.pc-layout__main {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-width: 0;
  overflow: hidden;
}

.pc-layout__content {
  flex: 1;
  overflow: hidden;
}

/* 页面一屏自适应：整页不出滚动条，溢出由各页面内部区域消化 */
.pc-layout__content > * {
  height: 100%;
}

@media (max-width: 900px) {
  .pc-layout__aside {
    width: var(--aside-collapsed-width);
  }
}
</style>
