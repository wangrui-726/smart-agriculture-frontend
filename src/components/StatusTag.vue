<template>
  <span class="status-tag" :class="`status-tag--${statusType}`">
    <span class="status-tag__dot"></span>
    <span>{{ displayText }}</span>
  </span>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  status: { type: [String, Number], default: 'unknown' },
  text: { type: String, default: '' }
})

const MAP = {
  online: { text: '在线', type: 'success' },
  offline: { text: '离线', type: 'info' },
  running: { text: '运行中', type: 'success' },
  stopped: { text: '已停止', type: 'info' },
  normal: { text: '正常', type: 'success' },
  alarm: { text: '告警', type: 'danger' },
  warning: { text: '预警', type: 'warning' },
  pending: { text: '待处理', type: 'warning' },
  processing: { text: '处理中', type: 'primary' },
  done: { text: '已完成', type: 'success' },
  closed: { text: '已关闭', type: 'info' },
  active: { text: '启用', type: 'success' },
  disabled: { text: '停用', type: 'info' },
  qualified: { text: '合格', type: 'success' },
  unqualified: { text: '不合格', type: 'danger' },
  archived: { text: '已归档', type: 'info' },
  high: { text: '严重', type: 'danger' },
  mid: { text: '中等', type: 'warning' },
  medium: { text: '中等', type: 'warning' },
  low: { text: '轻微', type: 'info' },
  unknown: { text: '未知', type: 'info' }
}

const current = computed(() => MAP[props.status] || MAP.unknown)
const displayText = computed(() => props.text || current.value.text)
const statusType = computed(() => current.value.type)
</script>

<style scoped>
.status-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 2px 10px;
  font-size: 15px;
  line-height: 20px;
  border-radius: 20px;
  border: 1px solid transparent;
  white-space: nowrap;
}

.status-tag__dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: currentColor;
}

.status-tag--success {
  color: #0f8a4c;
  background: #e8f8ef;
  border-color: #c4ecd7;
}

.status-tag--info {
  color: #5a6b85;
  background: #f1f5fa;
  border-color: #dde6f0;
}

.status-tag--warning {
  color: #b06f00;
  background: #fff6e6;
  border-color: #ffe3b3;
}

.status-tag--danger {
  color: #c0353a;
  background: #fdecee;
  border-color: #f8c9cc;
}

.status-tag--primary {
  color: var(--brand-primary);
  background: #eaf1fe;
  border-color: #cddffd;
}
</style>
