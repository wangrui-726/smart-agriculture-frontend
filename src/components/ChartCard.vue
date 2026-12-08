<template>
  <div class="chart-card">
    <div class="chart-card__head">
      <div class="chart-card__title">
        <span>{{ title }}</span>
      </div>
      <div class="chart-card__extra">
        <slot name="extra" />
      </div>
    </div>
    <div v-loading="loading" class="chart-card__body" :style="{ minHeight: minHeight }">
      <EmptyState
        v-if="error"
        type="error"
        :description="errorText"
        @retry="$emit('retry')"
      />
      <EmptyState v-else-if="empty" :description="emptyText" />
      <slot v-else />
    </div>
  </div>
</template>

<script setup>
import EmptyState from './EmptyState.vue'

defineProps({
  title: { type: String, required: true },
  desc: { type: String, default: '' },
  loading: Boolean,
  empty: Boolean,
  emptyText: { type: String, default: '暂无图表数据' },
  error: Boolean,
  errorText: { type: String, default: '图表加载失败，请重试' },
  minHeight: { type: String, default: '280px' }
})

defineEmits(['retry'])
</script>

<style scoped>
.chart-card {
  height: 100%;
  padding: 16px 18px 14px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
}

.chart-card__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding-bottom: 10px;
  border-bottom: 1px solid var(--border-light);
}

.chart-card__title {
  display: flex;
  align-items: baseline;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
}

.chart-card__title::before {
  content: '';
  width: 4px;
  height: 14px;
  border-radius: 3px;
  background: linear-gradient(180deg, var(--brand-primary), var(--brand-green));
}

.chart-card__body {
  padding-top: 10px;
  display: flex;
  align-items: center;
}

.chart-card__body > * {
  width: 100%;
}
</style>
