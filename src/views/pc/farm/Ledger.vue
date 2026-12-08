<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Download, Refresh, Search } from '@element-plus/icons-vue'
import { getLedgerList } from '@/api/farm'
import { exportToExcel } from '@/utils/export'
import PageWrapper from '@/components/PageWrapper.vue'

const query = reactive({
  type: '',
  operator: '',
  dateRange: []
})

const page = reactive({
  current: 1,
  size: 10
})

const typeOptions = ['整枝', '水肥', '植保', '环控', '采收', '授粉']

const ledgers = ref([])

const loadLedgers = async () => {
  try {
    const { list } = await getLedgerList({
      type: query.type,
      operator: query.operator,
      dateRange: query.dateRange
    })
    ledgers.value = list
  } catch {
    ledgers.value = []
  }
}

onMounted(loadLedgers)

const filteredLedgers = computed(() => {
  return ledgers.value.filter((item) => {
    const matchType = !query.type || item.type === query.type
    const matchOperator = !query.operator.trim() || item.operator.includes(query.operator.trim())
    const matchDate =
      !query.dateRange?.length ||
      (item.time.slice(0, 10) >= query.dateRange[0] && item.time.slice(0, 10) <= query.dateRange[1])

    return matchType && matchOperator && matchDate
  })
})

const total = computed(() => filteredLedgers.value.length)
const pagedLedgers = computed(() => {
  const start = (page.current - 1) * page.size
  return filteredLedgers.value.slice(start, start + page.size)
})

const typeTag = (type) => {
  const map = { 整枝: 'success', 水肥: 'primary', 植保: 'warning', 环控: 'info', 采收: 'danger', 授粉: 'success' }
  return map[type] || 'info'
}

const handleSearch = () => {
  page.current = 1
}

const exportLoading = ref(false)

const handleExport = () => {
  exportLoading.value = true

  setTimeout(() => {
    exportToExcel(
      '农事台账.xlsx',
      ['操作时间', '农事类型', '农事内容', '执行人', '地块'],
      filteredLedgers.value.map((item) => [item.time, item.type, item.content, item.operator, item.plot]),
      '农事台账'
    )

    exportLoading.value = false
    ElMessage.success(`导出成功，共 ${filteredLedgers.value.length} 条台账记录`)
  }, 800)
}

const handleReset = () => {
  query.type = ''
  query.operator = ''
  query.dateRange = []
  page.current = 1
}
</script>

<template>
  <PageWrapper title="生产台账" subtitle="农事作业、投入品与生产记录归档">
    <div class="ledger-page">
    <el-card shadow="never" class="search-card">
      <el-form :model="query" inline>
        <el-form-item label="农事类型">
          <el-select v-model="query.type" placeholder="请选择类型" clearable style="width: 160px">
            <el-option v-for="type in typeOptions" :key="type" :label="type" :value="type" />
          </el-select>
        </el-form-item>

        <el-form-item label="操作人">
          <el-input v-model="query.operator" placeholder="请输入操作人姓名" clearable style="width: 200px" />
        </el-form-item>

        <el-form-item label="日期区间">
          <el-date-picker
            v-model="query.dateRange"
            type="daterange"
            value-format="YYYY-MM-DD"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 280px"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <template #header>
        <div class="table-header">
          <span>农事台账</span>
          <div class="table-header-right">
            <span class="table-total">共 {{ total }} 条记录</span>
            <el-button type="success" :icon="Download" :loading="exportLoading" @click="handleExport">
              {{ exportLoading ? '导出中...' : '导出 Excel' }}
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="pagedLedgers" border stripe>
        <el-table-column prop="time" label="操作时间" width="180" />
        <el-table-column prop="type" label="农事类型" width="120">
          <template #default="{ row }">
            <el-tag :type="typeTag(row.type)" round>{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="农事内容" min-width="320" show-overflow-tooltip />
        <el-table-column prop="operator" label="执行人" width="120" />
        <el-table-column prop="plot" label="地块" min-width="150" />
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="page.current"
          v-model:page-size="page.size"
          :page-sizes="[5, 10, 20]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
        />
      </div>
    </el-card>
  </div>
  </PageWrapper>
</template>

<style scoped>
.search-card {
  margin-bottom: 16px;
}

.table-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.table-header-right {
  display: flex;
  align-items: center;
  gap: 14px;
}

.table-total {
  color: #94a3b8;
  font-size: 17px;
  font-weight: 400;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
