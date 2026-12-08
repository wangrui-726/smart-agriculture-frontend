<template>
  <header class="screen-header">
    <div class="screen-header__side">
      <span class="screen-header__farm">{{ farmName || '智慧农业综合管理平台' }}</span>
      <span class="screen-header__date">{{ dateText }}</span>
    </div>

    <div class="screen-header__center">
      <div class="screen-header__deco screen-header__deco--left"></div>
      <div class="screen-header__title-wrap">
        <h1>{{ title }}</h1>
        <p v-if="subtitle">{{ subtitle }}</p>
      </div>
      <div class="screen-header__deco screen-header__deco--right"></div>
    </div>

    <div class="screen-header__side screen-header__side--right">
      <span class="screen-header__status">
        <i></i>
        系统运行正常
      </span>
      <span class="screen-header__clock">{{ timeText }}</span>
    </div>
  </header>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useTimer } from '@/composables/useTimer'

defineProps({
  title: { type: String, default: '智慧农业可视化大屏' },
  subtitle: { type: String, default: '' },
  farmName: { type: String, default: '' }
})

const timer = useTimer()
const timeText = ref('')
const dateText = ref('')

const pad = (value) => String(value).padStart(2, '0')

function refreshClock() {
  const date = new Date()
  timeText.value = `${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
  dateText.value = `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六'][date.getDay()]}`
}

onMounted(() => {
  refreshClock()
  timer.start(refreshClock, 1000)
})
</script>

<style scoped>
.screen-header {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 92px;
  padding: 0 8px;
  flex-shrink: 0;
}

.screen-header__side {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 300px;
  font-size: 14px;
  color: #86a8cd;
  letter-spacing: 1px;
}

.screen-header__side--right {
  align-items: flex-end;
}

.screen-header__farm {
  font-size: 18px;
  font-weight: 600;
  color: #cfe6ff;
  letter-spacing: 3px;
}

.screen-header__date {
  font-size: 13px;
  color: #6f91b8;
}

.screen-header__status {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #34c77b;
}

.screen-header__status i {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #34c77b;
  box-shadow: 0 0 8px rgba(52, 199, 123, 0.9);
}

.screen-header__clock {
  font-family: 'DIN Alternate', 'Consolas', monospace;
  font-size: 22px;
  font-weight: 600;
  color: #9fe8bd;
  letter-spacing: 3px;
}

.screen-header__center {
  position: absolute;
  left: 50%;
  top: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  align-items: center;
  gap: 20px;
}

.screen-header__title-wrap {
  text-align: center;
}

.screen-header__title-wrap h1 {
  margin: 0;
  font-size: 34px;
  font-weight: 700;
  letter-spacing: 8px;
  color: #e6fff2;
  text-shadow: 0 0 16px rgba(52, 199, 123, 0.75), 0 0 36px rgba(22, 167, 92, 0.4);
}

.screen-header__title-wrap p {
  margin: 5px 0 0;
  font-size: 12px;
  letter-spacing: 4px;
  color: #6f9bc7;
}

.screen-header__deco {
  width: 160px;
  height: 2px;
  background: linear-gradient(90deg, transparent, rgba(52, 199, 123, 0.75), transparent);
  position: relative;
}

.screen-header__deco::after {
  content: '';
  position: absolute;
  top: -3px;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #34c77b;
  box-shadow: 0 0 10px #34c77b;
}

.screen-header__deco--left::after {
  right: 24px;
}

.screen-header__deco--right::after {
  left: 24px;
}
</style>
