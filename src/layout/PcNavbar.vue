<template>
  <header class="pc-navbar">
    <div class="navbar-left">
      <el-button
        text
        class="collapse-btn"
        :icon="appStore.sidebarCollapsed ? Expand : Fold"
        @click="appStore.toggleSidebar()"
      />
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item v-if="route.path !== '/dashboard'">
          {{ route.meta?.title || '当前页面' }}
        </el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <div class="navbar-right">
      <el-select
        v-model="tenantId"
        size="large"
        class="tenant-select"
        placeholder="切换租户"
        @change="handleTenantChange"
      >
        <template #prefix>
          <el-icon><OfficeBuilding /></el-icon>
        </template>
        <el-option
          v-for="tenant in tenantStore.activeTenants"
          :key="tenant.id"
          :label="tenant.name"
          :value="tenant.id"
        />
      </el-select>

      <el-tooltip content="全屏" placement="bottom">
        <el-button text :icon="FullScreen" @click="toggleFullscreen" />
      </el-tooltip>

      <el-tooltip content="告警通知" placement="bottom">
        <el-badge :value="pendingCount" :max="99" :hidden="pendingCount === 0" class="nav-badge">
          <el-button text :icon="Bell" @click="goAlarm" />
        </el-badge>
      </el-tooltip>

      <el-dropdown trigger="click" @command="handleCommand">
        <div class="user-chip">
          <el-avatar :size="40" class="user-avatar">{{ userStore.avatarText }}</el-avatar>
          <div class="user-chip__text">
            <span>{{ userStore.displayName }}</span>
            <small>{{ userStore.roleName }}</small>
          </div>
          <el-icon class="user-chip__arrow"><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">个人中心</el-dropdown-item>
            <el-dropdown-item divided command="logout" :icon="SwitchButton">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getIotAlarms } from '@/api/iot'
import {
  Expand,
  Fold,
  FullScreen,
  Bell,
  ArrowDown,
  SwitchButton
} from '@element-plus/icons-vue'
import { useAppStore } from '@/stores/app'
import { useUserStore } from '@/stores/user'
import { useTenantStore } from '@/stores/tenant'
import { usePermissionStore } from '@/stores/permission'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()
const tenantStore = useTenantStore()
const permissionStore = usePermissionStore()

const tenantId = ref(tenantStore.tenantId)
const pendingCount = ref(0)

const hasAlarmRoute = computed(() =>
  permissionStore.routes.some((item) => item.path === '/iot/alarm')
)

watch(
  () => tenantStore.tenantId,
  (value) => {
    tenantId.value = value
    loadPendingCount()
  }
)

async function loadPendingCount() {
  if (!hasAlarmRoute.value) {
    pendingCount.value = 0
    return
  }
  try {
    const res = await getIotAlarms({ status: 'pending', page: 1, pageSize: 1 })
    pendingCount.value = res.stats?.pending ?? res.total ?? 0
  } catch {
    pendingCount.value = 0
  }
}

function handleTenantChange(value) {
  const target = tenantStore.tenants.find((item) => item.id === value)
  if (!target || value === tenantStore.tenantId) return
  ElMessageBox.confirm(
    `切换至「${target.name}」后，页面数据将按新租户隔离展示，是否继续？`,
    '切换租户',
    { type: 'warning', confirmButtonText: '切换', cancelButtonText: '取消' }
  )
    .then(() => {
      tenantStore.switchTenant(value)
      // 租户身份绑定在 Token 中，切换租户必须退出旧会话后重新登录
      userStore.reset()
      ElMessage.success(`已切换至 ${target.name}，请重新登录该租户账号`)
      router.replace({ path: '/login' })
    })
    .catch(() => {
      tenantId.value = tenantStore.tenantId
    })
}

function toggleFullscreen() {
  if (document.fullscreenElement) {
    document.exitFullscreen()
  } else {
    document.documentElement.requestFullscreen?.()
  }
}

function goAlarm() {
  if (!hasAlarmRoute.value) {
    ElMessage.warning('当前账号暂无告警中心权限')
    return
  }
  router.push('/iot/alarm')
}

onMounted(() => {
  loadPendingCount()
  // 告警页流转后通知顶部角标刷新
  window.addEventListener('iot:alarm-changed', loadPendingCount)
})

onBeforeUnmount(() => {
  window.removeEventListener('iot:alarm-changed', loadPendingCount)
})

function handleCommand(command) {
  if (command === 'profile') {
    router.push('/profile/basic')
    return
  }
  if (command === 'logout') {
    ElMessageBox.confirm('退出后需要重新登录，是否退出当前账号？', '退出登录', {
      type: 'warning',
      confirmButtonText: '退出',
      cancelButtonText: '取消'
    })
      .then(async () => {
        await userStore.logout()
        await router.replace('/login')
        permissionStore.reset()
        ElMessage.success('已退出登录')
      })
      .catch(() => {})
  }
}
</script>

<style scoped>
.pc-navbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: var(--navbar-height);
  padding: 0 24px;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(8px);
  border-bottom: 1px solid var(--border-color);
  flex-shrink: 0;
  gap: 16px;
}

.navbar-left {
  display: flex;
  align-items: center;
  gap: 16px;
  min-width: 0;
}

.collapse-btn {
  width: 44px;
  height: 44px;
  padding: 0;
  font-size: 27px;
  color: var(--text-secondary);
}

.navbar-left :deep(.el-breadcrumb__inner),
.navbar-left :deep(.el-breadcrumb__separator) {
  font-size: 20px;
}

.navbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.tenant-select {
  width: 220px;
}

.tenant-select :deep(.el-select__wrapper) {
  min-height: 44px;
  font-size: 19px;
}

.navbar-right :deep(.el-button.is-text) {
  width: 44px;
  height: 44px;
  font-size: 25px;
}

.nav-badge :deep(.el-badge__content) {
  top: 4px;
  right: 8px;
  min-width: 20px;
  height: 20px;
  line-height: 20px;
  font-size: 15px;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 10px 6px 6px;
  border-radius: 10px;
  cursor: pointer;
  transition: background 0.2s ease;
}

.user-chip:hover {
  background: var(--bg-soft);
}

.user-avatar {
  background: linear-gradient(135deg, #16a75c, #17b8c9);
  color: #fff;
  font-size: 21px;
  font-weight: 600;
}

.user-chip__text {
  display: flex;
  flex-direction: column;
  line-height: 1.3;
}

.user-chip__text span {
  font-size: 19px;
  font-weight: 600;
  color: var(--text-primary);
}

.user-chip__text small {
  font-size: 16px;
  color: var(--text-muted);
}

.user-chip__arrow {
  color: var(--text-muted);
  font-size: 18px;
}

@media (max-width: 1100px) {
  .tenant-select {
    width: 140px;
  }

  .user-chip__text {
    display: none;
  }
}

@media (max-width: 768px) {
  .pc-navbar {
    padding: 0 12px;
  }

  .tenant-select {
    width: 120px;
  }
}
</style>
