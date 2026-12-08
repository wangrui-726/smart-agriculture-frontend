<template>
  <div class="search-form">
    <el-form :model="model" inline label-width="88px" @submit.prevent>
      <el-form-item v-for="field in visibleFields" :key="field.prop" :label="field.label">
        <el-input
          v-if="!field.type || field.type === 'input'"
          v-model="model[field.prop]"
          :placeholder="field.placeholder || `请输入${field.label}`"
          :style="{ width: field.width || '200px' }"
          clearable
          @keyup.enter="emitSearch"
        />
        <el-select
          v-else-if="field.type === 'select'"
          v-model="model[field.prop]"
          :placeholder="field.placeholder || `请选择${field.label}`"
          :style="{ width: field.width || '200px' }"
          clearable
        >
          <el-option
            v-for="opt in field.options || []"
            :key="opt.value"
            :label="opt.label"
            :value="opt.value"
          />
        </el-select>
        <el-date-picker
          v-else-if="field.type === 'date'"
          v-model="model[field.prop]"
          type="date"
          value-format="YYYY-MM-DD"
          :placeholder="field.placeholder || `请选择${field.label}`"
          :style="{ width: field.width || '200px' }"
        />
        <el-date-picker
          v-else-if="field.type === 'daterange'"
          v-model="model[field.prop]"
          type="daterange"
          value-format="YYYY-MM-DD"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          :style="{ width: field.width || '280px' }"
        />
      </el-form-item>
      <el-form-item class="search-form__actions">
        <el-button type="primary" :icon="Search" @click="emitSearch">查询</el-button>
        <el-button :icon="RefreshLeft" @click="handleReset">重置</el-button>
        <el-button
          v-if="fields.length > collapseCount"
          link
          type="primary"
          class="search-form__toggle"
          @click="collapsed = !collapsed"
        >
          {{ collapsed ? '展开' : '收起' }}
          <el-icon>
            <ArrowDown v-if="collapsed" />
            <ArrowUp v-else />
          </el-icon>
        </el-button>
        <slot name="actions" />
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { Search, RefreshLeft, ArrowDown, ArrowUp } from '@element-plus/icons-vue'

const model = defineModel({ type: Object, required: true })

const props = defineProps({
  fields: { type: Array, default: () => [] },
  collapseCount: { type: Number, default: 3 }
})

const emit = defineEmits(['search', 'reset'])
const collapsed = ref(true)

const visibleFields = computed(() =>
  props.fields.length > props.collapseCount && collapsed.value
    ? props.fields.slice(0, props.collapseCount)
    : props.fields
)

function emitSearch() {
  emit('search')
}

function handleReset() {
  props.fields.forEach((field) => {
    model.value[field.prop] = field.default ?? ''
  })
  emit('reset')
}
</script>

<style scoped>
.search-form {
  padding: 16px 16px 2px;
  margin-bottom: 14px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
}

.search-form :deep(.el-form-item) {
  margin-right: 16px;
  margin-bottom: 14px;
}

.search-form__actions :deep(.el-form-item__content) {
  gap: 8px;
}

.search-form__toggle {
  margin-left: 2px;
}

@media (max-width: 768px) {
  .search-form :deep(.el-form-item) {
    margin-right: 0;
    width: 100%;
  }

  .search-form :deep(.el-input),
  .search-form :deep(.el-select),
  .search-form :deep(.el-date-editor) {
    width: 100% !important;
  }
}
</style>
