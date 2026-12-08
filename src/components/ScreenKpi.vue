<template>
  <div class="screen-kpi" :style="{ '--kpi-color': colorValue }">
    <div class="screen-kpi__icon">
      <el-icon><component :is="icon || 'DataLine'" /></el-icon>
    </div>
    <div class="screen-kpi__content">
      <span class="screen-kpi__label">{{ label }}</span>
      <div class="screen-kpi__value">
        <strong>{{ value }}</strong>
        <small>{{ unit }}</small>
      </div>
    </div>
    <div class="screen-kpi__trend" :class="trendClass">
      {{ trendText }}
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  label: { type: String, default: '' },
  value: { type: [String, Number], default: 0 },
  unit: { type: String, default: '' },
  trend: { type: Number, default: 0 },
  color: { type: String, default: 'cyan' },
  icon: { type: String, default: 'DataLine' }
})

const COLORS = {
  cyan: '#22d3ee',
  blue: '#4a90ff',
  green: '#34c77b',
  orange: '#f5a524',
  purple: '#a78bfa',
  red: '#ff6b6b'
}

const colorValue = computed(() => COLORS[props.color] || COLORS.cyan)
const trendClass = computed(() => (props.trend >= 0 ? 'is-up' : 'is-down'))
const trendText = computed(() =>
  props.trend === 0
    ? '持平'
    : `${props.trend > 0 ? '+' : ''}${props.trend}%`
)
</script>

<style scoped>
.screen-kpi {
  position: relative;
  display: flex;
  align-items: center;
  gap: 14px;
  height: 104px;
  padding: 0 18px;
  background: linear-gradient(135deg, rgba(18, 48, 88, 0.9), rgba(8, 25, 47, 0.92));
  border: 1px solid rgba(52, 199, 123, 0.22);
  box-shadow: inset 0 0 24px rgba(22, 167, 92, 0.14);
  overflow: hidden;
}

.screen-kpi::after {
  content: '';
  position: absolute;
  left: 0;
  bottom: 0;
  width: 3px;
  height: 100%;
  background: linear-gradient(180deg, transparent, var(--kpi-color), transparent);
  box-shadow: 0 0 12px var(--kpi-color);
}

.screen-kpi__icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 48px;
  height: 48px;
  border-radius: 10px;
  color: var(--kpi-color);
  background: color-mix(in srgb, var(--kpi-color) 14%, transparent);
  border: 1px solid color-mix(in srgb, var(--kpi-color) 38%, transparent);
  font-size: 24px;
  flex-shrink: 0;
}

.screen-kpi__content {
  flex: 1;
  min-width: 0;
}

.screen-kpi__label {
  font-size: 13px;
  color: #8aa99a;
  letter-spacing: 1px;
}

.screen-kpi__value {
  display: flex;
  align-items: baseline;
  gap: 6px;
  margin-top: 4px;
}

.screen-kpi__value strong {
  font-family: 'DIN Alternate', 'Consolas', monospace;
  font-size: 30px;
  font-weight: 700;
  color: #e6fff2;
  line-height: 1.1;
  text-shadow: 0 0 12px color-mix(in srgb, var(--kpi-color) 45%, transparent);
}

.screen-kpi__value small {
  font-size: 12px;
  color: #8aa99a;
}

.screen-kpi__trend {
  position: absolute;
  right: 14px;
  bottom: 12px;
  font-size: 12px;
  font-weight: 600;
}

.screen-kpi__trend.is-up {
  color: #34c77b;
}

.screen-kpi__trend.is-down {
  color: #f5a524;
}
</style>
