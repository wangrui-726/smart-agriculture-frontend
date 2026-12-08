<template>
  <section class="screen-panel" :style="{ height }">
    <header class="screen-panel__head">
      <div class="screen-panel__title">
        <span class="screen-panel__bar"></span>
        <h3>{{ title }}</h3>
      </div>
      <span v-if="extra" class="screen-panel__extra">{{ extra }}</span>
    </header>
    <div class="screen-panel__body" :class="{ 'is-plain': plain }">
      <slot />
    </div>
  </section>
</template>

<script setup>
defineProps({
  title: { type: String, default: '' },
  extra: { type: [String, Number], default: '' },
  height: { type: String, default: '100%' },
  plain: Boolean
})
</script>

<style scoped>
.screen-panel {
  position: relative;
  display: flex;
  flex-direction: column;
  min-height: 0;
  padding: 12px 14px 14px;
  background: linear-gradient(180deg, rgba(12, 36, 68, 0.92) 0%, rgba(6, 22, 42, 0.94) 100%);
  border: 1px solid rgba(52, 199, 123, 0.24);
  box-shadow: inset 0 0 30px rgba(22, 167, 92, 0.14), 0 8px 20px rgba(2, 8, 20, 0.45);
  overflow: hidden;
}

.screen-panel::before,
.screen-panel::after {
  content: '';
  position: absolute;
  width: 12px;
  height: 12px;
  border-color: #34c77b;
  opacity: 0.8;
}

.screen-panel::before {
  top: -1px;
  left: -1px;
  border-top: 2px solid;
  border-left: 2px solid;
}

.screen-panel::after {
  right: -1px;
  bottom: -1px;
  border-right: 2px solid;
  border-bottom: 2px solid;
}

.screen-panel__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  height: 28px;
  flex-shrink: 0;
}

.screen-panel__title {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.screen-panel__bar {
  width: 4px;
  height: 15px;
  border-radius: 2px;
  background: linear-gradient(180deg, #8fe7b4, #16a75c);
  box-shadow: 0 0 8px rgba(52, 199, 123, 0.8);
}

.screen-panel__title h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 2px;
  color: #e6fff2;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.screen-panel__extra {
  font-size: 12px;
  color: #8aa99a;
  white-space: nowrap;
}

.screen-panel__body {
  flex: 1;
  min-height: 0;
  padding-top: 8px;
}

.screen-panel__body.is-plain {
  padding-top: 0;
}
</style>
