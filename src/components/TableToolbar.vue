<template>
  <div class="table-toolbar">
    <div class="table-toolbar__left">
      <slot name="left" />
    </div>
    <div class="table-toolbar__right">
      <slot name="right" />
      <el-tooltip v-if="showRefresh" content="刷新" placement="top">
        <el-button :icon="Refresh" circle @click="$emit('refresh')" />
      </el-tooltip>
    </div>
  </div>
</template>

<script setup>
import { Refresh } from '@element-plus/icons-vue'

defineProps({
  showRefresh: { type: Boolean, default: true }
})

defineEmits(['refresh'])
</script>

<style scoped>
.table-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.table-toolbar__left,
.table-toolbar__right {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}
</style>
