<template>
  <div class="metric-card" :style="{ '--metric-color': color }">
    <div class="metric-card__main">
      <div class="metric-card__label">{{ label }}</div>
      <div class="metric-card__value">
        <span>{{ value }}</span>
        <small v-if="unit">{{ unit }}</small>
      </div>
      <div v-if="trend !== null && trend !== undefined" class="metric-card__trend">
        <el-icon :class="trend >= 0 ? 'is-up' : 'is-down'">
          <CaretTop v-if="trend >= 0" />
          <CaretBottom v-else />
        </el-icon>
        <span>{{ Math.abs(trend) }}%</span>
        <em>较上周期</em>
      </div>
    </div>
    <div class="metric-card__icon">
      <el-icon><component :is="icon" /></el-icon>
    </div>
  </div>
</template>

<script setup>
import { CaretTop, CaretBottom } from '@element-plus/icons-vue'

defineProps({
  label: { type: String, required: true },
  value: { type: [String, Number], default: '—' },
  unit: { type: String, default: '' },
  trend: { type: Number, default: null },
  icon: { type: String, default: 'DataLine' },
  color: { type: String, default: '#1f6feb' }
})
</script>

<style scoped>
.metric-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  height: 100%;
  padding: 18px 20px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
}

.metric-card__label {
  font-size: 16px;
  color: var(--text-muted);
}

.metric-card__value {
  margin-top: 10px;
  font-size: 29px;
  font-weight: 700;
  line-height: 1.1;
  color: var(--text-primary);
}

.metric-card__value small {
  margin-left: 4px;
  font-size: 15px;
  font-weight: 400;
  color: var(--text-muted);
}

.metric-card__trend {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 8px;
  font-size: 15px;
  color: var(--brand-green);
}

.metric-card__trend .is-down {
  color: #e5484d;
}

.metric-card__trend em {
  font-style: normal;
  color: var(--text-muted);
}

.metric-card__icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 46px;
  height: 46px;
  font-size: 25px;
  color: var(--metric-color);
  background: color-mix(in srgb, var(--metric-color) 12%, #fff);
  border-radius: 12px;
}
</style>
