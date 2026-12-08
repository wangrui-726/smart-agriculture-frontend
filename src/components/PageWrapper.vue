<template>
  <div class="page-wrapper">
    <header v-if="title || $slots.extra" class="page-wrapper__head">
      <div class="page-wrapper__title">
        <h2>{{ title }}</h2>
      </div>
      <div class="page-wrapper__extra">
        <slot name="extra" />
      </div>
    </header>
    <div class="page-wrapper__body">
      <slot />
    </div>
  </div>
</template>

<script setup>
defineProps({
  title: { type: String, default: '' },
  subtitle: { type: String, default: '' }
})
</script>

<style scoped>
.page-wrapper {
  display: flex;
  flex-direction: column;
  height: 100%;
  padding: 20px 24px 24px;
  overflow: hidden;
}

.page-wrapper__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
  flex-wrap: wrap;
  flex-shrink: 0;
}

.page-wrapper__title h2 {
  margin: 0;
  font-size: var(--font-page-title, 33px);
  font-weight: 600;
  color: var(--text-primary);
  letter-spacing: 0.5px;
}

.page-wrapper__extra {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.page-wrapper__body {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
  scrollbar-width: none; /* 兜底：内容超高时隐形滚动，不出现滚动条 */
}

.page-wrapper__body::-webkit-scrollbar {
  display: none;
}

/* 含表格的卡片占满剩余高度，溢出由表格内部滚动（:has 避免弹窗占位影响） */
.page-wrapper__body > :deep(.app-card):has(.data-table) {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
}

@media (max-width: 768px) {
  .page-wrapper {
    padding: 16px;
  }
}
</style>
