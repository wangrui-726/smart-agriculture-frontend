<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getMobileDashboard } from '@/api/mobile'

const router = useRouter()

const stats = ref([])

const loadDashboard = async () => {
  try {
    const data = await getMobileDashboard()
    stats.value = data.stats
  } catch {
    stats.value = []
  }
}

onMounted(loadDashboard)

const actions = [
  { text: '实时环境', icon: 'chart-trending-o', path: '/m/env', color: '#0f9d9b' },
  { text: '视频预览', icon: 'video-o', path: '/m/video', color: '#2f7fe0' },
  { text: '设备控制', icon: 'setting-o', path: '/m/control', color: '#1699b8' },
  { text: '告警消息', icon: 'bell', path: '/m/alerts', color: '#1f8fe0' },
  { text: '工单执行', icon: 'orders-o', path: '/m/tasks', color: '#16a75c' },
  { text: '地块信息', icon: 'location-o', path: '/m/parcels', color: '#12a3a3' },
  { text: '采收登记', icon: 'records', path: '/m/harvest', color: '#22a06b' },
  { text: '个人中心', icon: 'user-o', path: '/m/profile', color: '#4b7bec' }
]

const goPage = (path) => {
  router.push(path)
}
</script>

<template>
  <div class="mobile-dashboard">
    <van-nav-bar title="移动端工作台" fixed placeholder />

    <div class="welcome-card">
      <div class="welcome-title">早上好，张大山</div>
      <div class="welcome-desc">今天 1 号温室温度偏高，请关注通风策略执行情况。</div>
    </div>

    <van-grid :column-num="2" :border="false" class="stat-grid">
      <van-grid-item v-for="item in stats" :key="item.label">
        <div class="stat-value">{{ item.value }}</div>
        <div class="stat-label">{{ item.label }}</div>
      </van-grid-item>
    </van-grid>

    <div class="section-title">快捷功能</div>
    <van-grid :column-num="4" :border="false">
      <van-grid-item
        v-for="action in actions"
        :key="action.text"
        :text="action.text"
        @click="goPage(action.path)"
      >
        <template #icon>
          <span class="action-icon" :style="{ background: `${action.color}1a` }">
            <van-icon :name="action.icon" :color="action.color" size="24" />
          </span>
        </template>
      </van-grid-item>
    </van-grid>

    <div class="section-title">今日重点</div>
    <van-cell-group inset>
      <van-cell title="10:30 前完成番茄整枝工单复核" label="负责人：李阳" is-link />
      <van-cell title="2 号温室灌溉阀门离线排查" label="优先级：高" is-link />
      <van-cell title="上传今日采收品级照片" label="负责人：王芮" is-link />
    </van-cell-group>
  </div>
</template>

<style scoped>
.mobile-dashboard {
  min-height: calc(100vh - 64px);
  background: #f7f8fa;
}

.welcome-card {
  margin: 12px 16px;
  padding: 18px;
  border-radius: 14px;
  color: #ffffff;
  background: var(--m-gradient, linear-gradient(135deg, #16a75c 0%, #1699b8 55%, #2f7fe0 100%));
  box-shadow: 0 8px 20px rgba(22, 153, 184, 0.22);
}

.welcome-title {
  font-size: 20px;
  font-weight: 700;
}

.welcome-desc {
  margin-top: 8px;
  font-size: 13px;
  opacity: 0.9;
}

.stat-grid {
  margin: 0 8px;
}

.stat-value {
  font-size: 20px;
  font-weight: 700;
  color: var(--m-accent, #0f9d9b);
}

.stat-label {
  margin-top: 4px;
  color: #64748b;
  font-size: 12px;
}

.section-title {
  margin: 18px 18px 10px;
  color: #334155;
  font-weight: 600;
}
</style>
