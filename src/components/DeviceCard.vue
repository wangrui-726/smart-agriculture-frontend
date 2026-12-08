<template>
  <div class="device-card" :class="{ 'is-offline': device.status === 'offline' }">
    <div class="device-card__head">
      <div class="device-card__icon">
        <el-icon><component :is="device.icon || 'Monitor'" /></el-icon>
      </div>
      <div class="device-card__meta">
        <div class="device-card__name">{{ device.name }}</div>
        <div class="device-card__code">{{ device.code }}</div>
      </div>
      <StatusTag :status="device.status" />
    </div>

    <div class="device-card__body">
      <div class="device-card__item">
        <span>所属地块</span>
        <b>{{ device.plotName || '—' }}</b>
      </div>
      <div class="device-card__item">
        <span>当前读数</span>
        <b>{{ device.value || '—' }}</b>
      </div>
    </div>

    <div class="device-card__foot">
      <span class="device-card__time">最后上报：{{ device.lastReportTime || '—' }}</span>
      <el-switch
        v-model="running"
        :disabled="device.status === 'offline'"
        inline-prompt
        active-text="开"
        inactive-text="关"
        @change="handleToggle"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import StatusTag from './StatusTag.vue'

const props = defineProps({
  device: { type: Object, required: true }
})

const emit = defineEmits(['toggle'])
const running = ref(props.device.running !== false && props.device.status !== 'offline')

watch(
  () => props.device,
  (value) => {
    running.value = value.running !== false && value.status !== 'offline'
  },
  { deep: true }
)

function handleToggle(value) {
  emit('toggle', props.device, value)
}
</script>

<style scoped>
.device-card {
  padding: 16px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
  transition: box-shadow 0.2s ease, transform 0.2s ease;
}

.device-card:hover {
  box-shadow: var(--shadow-hover);
  transform: translateY(-2px);
}

.device-card.is-offline {
  opacity: 0.82;
}

.device-card__head {
  display: flex;
  align-items: center;
  gap: 10px;
}

.device-card__icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 38px;
  height: 38px;
  border-radius: 10px;
  color: var(--brand-primary);
  background: linear-gradient(135deg, #eaf1fe, #e8f8ef);
  font-size: 21px;
}

.device-card__meta {
  flex: 1;
  min-width: 0;
}

.device-card__name {
  font-size: 17px;
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.device-card__code {
  margin-top: 2px;
  font-size: 15px;
  color: var(--text-muted);
}

.device-card__body {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
  margin: 14px 0;
  padding: 10px 12px;
  background: var(--bg-soft);
  border-radius: 8px;
}

.device-card__item span {
  display: block;
  font-size: 15px;
  color: var(--text-muted);
}

.device-card__item b {
  font-size: 17px;
  color: var(--text-primary);
}

.device-card__foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 15px;
  color: var(--text-muted);
}
</style>
