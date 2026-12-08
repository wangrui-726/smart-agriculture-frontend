<template>
  <template v-for="item in items" :key="item.path || item.id">
    <el-sub-menu v-if="item.children && item.children.length" :index="item.path || item.id">
      <template #title>
        <el-icon v-if="item.meta?.icon"><component :is="item.meta.icon" /></el-icon>
        <span>{{ item.meta?.title }}</span>
      </template>
      <PcMenu :items="item.children" />
    </el-sub-menu>
    <el-menu-item v-else :index="item.path">
      <el-icon v-if="item.meta?.icon"><component :is="item.meta.icon" /></el-icon>
      <template #title>
        <span>{{ item.meta?.title }}</span>
      </template>
    </el-menu-item>
  </template>
</template>

<script setup>
defineProps({
  items: { type: Array, default: () => [] }
})
</script>
