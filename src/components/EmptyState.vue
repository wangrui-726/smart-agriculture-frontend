<template>
  <div class="empty-state">
    <div class="empty-state__art" :class="`is-${type}`">
      <svg v-if="type === 'empty'" viewBox="0 0 120 100" aria-hidden="true">
        <rect x="18" y="34" width="84" height="50" rx="8" fill="#eef4fd" stroke="#cddffd" />
        <path d="M18 44h84" stroke="#cddffd" />
        <circle cx="60" cy="66" r="10" fill="#dff1e7" stroke="#a8dcc0" />
        <path d="M60 58c-4-7-11-6-11-6s2 7 11 6Z" fill="#16a75c" />
      </svg>
      <svg v-else-if="type === 'error'" viewBox="0 0 120 100" aria-hidden="true">
        <circle cx="60" cy="52" r="26" fill="#fdecee" stroke="#f3b6ba" />
        <path d="M50 42l20 20M70 42l-20 20" stroke="#e5484d" stroke-width="3" stroke-linecap="round" />
      </svg>
      <svg v-else viewBox="0 0 120 100" aria-hidden="true">
        <rect x="34" y="36" width="52" height="38" rx="6" fill="#f1f5fa" stroke="#dde6f0" />
        <rect x="48" y="26" width="24" height="14" rx="7" fill="#eaf1fe" stroke="#cddffd" />
        <circle cx="60" cy="55" r="5" fill="#16a75c" />
      </svg>
    </div>
    <p class="empty-state__text">{{ description }}</p>
    <div v-if="type === 'error' || $slots.action" class="empty-state__action">
      <el-button v-if="type === 'error'" size="small" type="primary" plain @click="$emit('retry')">
        重新加载
      </el-button>
      <slot name="action" />
    </div>
  </div>
</template>

<script setup>
defineProps({
  type: { type: String, default: 'empty' },
  description: { type: String, default: '暂无数据' }
})

defineEmits(['retry'])
</script>

<style scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 28px 12px;
  color: var(--text-muted);
}

.empty-state__art svg {
  width: 120px;
  height: 100px;
  opacity: 0.95;
}

.empty-state__text {
  margin: 6px 0 12px;
  font-size: 16px;
}

.empty-state__action {
  display: flex;
  gap: 8px;
}
</style>
