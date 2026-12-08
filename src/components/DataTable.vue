<template>
  <div class="data-table">
    <el-table
      v-loading="loading"
      :data="data"
      :row-key="rowKey"
      :height="height || '100%'"
      border
      stripe
      @selection-change="handleSelection"
    >
      <el-table-column v-if="selection" type="selection" width="46" />
      <el-table-column v-if="index" type="index" label="#" width="56" />
      <el-table-column
        v-for="col in columns"
        :key="col.prop || col.label"
        v-bind="col"
      >
        <template v-if="col.slot" #default="scope">
          <slot :name="col.slot" v-bind="scope" />
        </template>
      </el-table-column>
      <template #empty>
        <EmptyState
          :type="error ? 'error' : 'empty'"
          :description="error ? '数据加载失败，请重试' : emptyText"
          @retry="$emit('retry')"
        />
      </template>
    </el-table>

    <div v-if="showPagination" class="data-table__pager">
      <el-pagination
        background
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        :current-page="page"
        :page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        @current-change="handlePageChange"
        @size-change="handleSizeChange"
      />
    </div>
  </div>
</template>

<script setup>
import EmptyState from './EmptyState.vue'

const props = defineProps({
  columns: { type: Array, default: () => [] },
  data: { type: Array, default: () => [] },
  loading: Boolean,
  error: Boolean,
  total: { type: Number, default: 0 },
  page: { type: Number, default: 1 },
  pageSize: { type: Number, default: 10 },
  rowKey: { type: String, default: 'id' },
  height: { type: [String, Number], default: undefined },
  selection: Boolean,
  index: Boolean,
  showPagination: { type: Boolean, default: true },
  emptyText: { type: String, default: '暂无数据' }
})

const emit = defineEmits(['page-change', 'selection-change', 'retry'])

function handleSelection(rows) {
  emit('selection-change', rows)
}

function handlePageChange(current) {
  emit('page-change', current, props.pageSize)
}

function handleSizeChange(size) {
  emit('page-change', 1, size)
}
</script>

<style scoped>
.data-table {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-height: 0;
  width: 100%;
}

.data-table__pager {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
  flex-shrink: 0;
}

@media (max-width: 768px) {
  .data-table__pager {
    justify-content: center;
    overflow-x: auto;
  }
}
</style>
