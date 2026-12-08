<template>
  <div class="screen-layout">
    <router-view />

    <div class="screen-layout__nav">
      <router-link
        v-for="item in screens"
        :key="item.path"
        :to="item.path"
        class="screen-nav__item"
        :class="{ 'is-active': route.path === item.path }"
        @click="handleNav"
      >
        {{ item.title }}
      </router-link>
      <button
        class="screen-nav__toggle"
        :title="autoplay ? '暂停轮播' : '开启轮播'"
        @click="toggleAutoplay"
      >
        <el-icon>
          <VideoPause v-if="autoplay" />
          <VideoPlay v-else />
        </el-icon>
      </button>
    </div>

    <div class="screen-layout__actions">
      <el-button class="screen-back" size="small" :icon="Back" @click="goBack">
        返回后台
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Back, VideoPause, VideoPlay } from '@element-plus/icons-vue'
import { useRoute, useRouter } from 'vue-router'
import { useTimer } from '@/composables/useTimer'

const route = useRoute()
const router = useRouter()
const timer = useTimer()

const screens = [
  { path: '/screen/overview', title: '总览大屏' },
  { path: '/screen/environment', title: '环境监测' },
  { path: '/screen/farm', title: '农事采收' },
  { path: '/screen/device', title: '设备运维' }
]

const autoplay = ref(true)

function goBack() {
  router.push('/dashboard/overview')
}

function nextScreen() {
  const index = screens.findIndex((item) => item.path === route.path)
  const next = screens[(index + 1) % screens.length]
  if (next.path !== route.path) {
    router.push(next.path)
  }
}

function startAutoplay() {
  timer.start(nextScreen, 30000)
}

function toggleAutoplay() {
  autoplay.value = !autoplay.value
  if (autoplay.value) {
    startAutoplay()
  } else {
    timer.stop()
  }
}

// 手动切换大屏后重置轮播计时，避免立即跳走
function handleNav() {
  if (autoplay.value) {
    startAutoplay()
  }
}

startAutoplay()
</script>

<style scoped>
.screen-layout {
  position: fixed;
  inset: 0;
  overflow: hidden;
  background: #061224;
}

.screen-layout__nav {
  position: fixed;
  bottom: 14px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 99;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 5px 8px;
  border-radius: 999px;
  background: rgba(12, 40, 74, 0.82);
  border: 1px solid rgba(64, 158, 255, 0.3);
  backdrop-filter: blur(6px);
  opacity: 0.55;
  transition: opacity 0.2s ease;
}

.screen-layout__nav:hover {
  opacity: 1;
}

.screen-nav__item {
  padding: 5px 14px;
  border-radius: 999px;
  font-size: 16px;
  color: #bfe0ff;
  text-decoration: none;
  transition: all 0.2s ease;
}

.screen-nav__item:hover {
  color: #ffffff;
}

.screen-nav__item.is-active {
  color: #ffffff;
  background: rgba(22, 167, 92, 0.85);
}

.screen-nav__toggle {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 26px;
  height: 26px;
  padding: 0;
  border: none;
  border-radius: 50%;
  cursor: pointer;
  color: #bfe0ff;
  background: transparent;
}

.screen-nav__toggle:hover {
  color: #ffffff;
  background: rgba(64, 158, 255, 0.35);
}

.screen-layout__actions {
  position: fixed;
  right: 18px;
  bottom: 14px;
  z-index: 99;
  opacity: 0.4;
  transition: opacity 0.2s ease;
}

.screen-layout__actions:hover {
  opacity: 1;
}

.screen-back {
  color: #bfe0ff;
  background: rgba(12, 40, 74, 0.82);
  border-color: rgba(64, 158, 255, 0.45);
}

.screen-back:hover {
  color: #ffffff;
  background: rgba(22, 167, 92, 0.85);
  border-color: #34c77b;
}
</style>
