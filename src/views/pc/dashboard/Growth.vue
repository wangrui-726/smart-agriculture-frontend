<template>
  <PageWrapper title="作物长势分析" :subtitle="`${data.farmName} · 长势曲线与历史图片对比`">
    <SearchForm v-model="query" :fields="searchFields" @search="loadData" @reset="loadData" />

    <el-row :gutter="16" class="metric-row">
      <el-col v-for="item in data.metrics" :key="item.label" :xs="12" :sm="12" :lg="6">
        <MetricCard
          :label="item.label"
          :value="item.value"
          :unit="item.unit"
          :trend="item.trend"
          :icon="item.icon"
          :color="item.color"
        />
      </el-col>
    </el-row>

    <ChartCard
      title="长势趋势"
      desc="按周统计株高、叶绿素与长势指数"
      :loading="loading"
      :empty="!error && !data.trend.series.length"
      :error="error"
      @retry="loadData"
      class="mt16"
    >
      <template #extra>
        <el-tag effect="plain" size="small">最近 8 周</el-tag>
      </template>
      <el-table :data="trendRows" class="summary-table" size="small">
        <el-table-column label="周次" min-width="180">
          <template #default="{ row }">
            <div class="week-cell">
              <span class="week-cell__name">{{ row.week }}</span>
              <span class="week-cell__range">{{ row.range }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="height" label="株高（cm）" min-width="110" align="right" />
        <el-table-column prop="chlorophyll" label="叶绿素（SPAD）" min-width="140" align="right" />
        <el-table-column prop="vigor" label="长势指数" min-width="110" align="right" />
        <el-table-column label="长势指数较上周" min-width="150" align="right">
          <template #default="{ row }">
            <span v-if="row.delta === null" class="delta is-flat">—</span>
            <span v-else class="delta" :class="row.delta >= 0 ? 'is-up' : 'is-down'">
              <el-icon>
                <CaretTop v-if="row.delta >= 0" />
                <CaretBottom v-else />
              </el-icon>
              {{ Math.abs(row.delta) }}
            </span>
          </template>
        </el-table-column>
      </el-table>
    </ChartCard>

    <div class="app-card forecast-panel mt16">
      <div class="forecast-panel__head">
        <div class="forecast-panel__title">
          <span>成熟期与产量预测</span>
          <small>基于近 8 周长势数据模型推算（演示）</small>
        </div>
        <el-tag effect="plain" size="small" type="success">当前生育期：{{ data.forecast.stage }}</el-tag>
      </div>

      <el-row :gutter="16" class="forecast-grid">
        <el-col :xs="12" :sm="6">
          <div class="forecast-item">
            <span class="forecast-item__label">预计成熟日期</span>
            <strong class="forecast-item__value">{{ data.forecast.maturityDate }}</strong>
            <span class="forecast-item__sub">约 {{ data.forecast.daysLeft }} 天后</span>
          </div>
        </el-col>
        <el-col :xs="12" :sm="6">
          <div class="forecast-item">
            <span class="forecast-item__label">预估单产</span>
            <strong class="forecast-item__value">{{ formatNumber(data.forecast.yieldPerMu) }} kg/亩</strong>
            <span class="forecast-item__sub">较去年同期 +5.2%</span>
          </div>
        </el-col>
        <el-col :xs="12" :sm="6">
          <div class="forecast-item">
            <span class="forecast-item__label">预估总产量</span>
            <strong class="forecast-item__value">{{ formatNumber(data.forecast.totalYield) }} kg</strong>
            <span class="forecast-item__sub">覆盖 {{ data.plots.length }} 个地块</span>
          </div>
        </el-col>
        <el-col :xs="12" :sm="6">
          <div class="forecast-item">
            <span class="forecast-item__label">预测置信度</span>
            <el-progress
              type="dashboard"
              :percentage="data.forecast.confidence"
              :width="92"
              :stroke-width="8"
              color="#16a75c"
            />
          </div>
        </el-col>
      </el-row>

      <div class="forecast-advices">
        <div v-for="(advice, index) in data.forecast.advices" :key="index" class="forecast-advice">
          <el-icon><Sunny /></el-icon>
          <span>{{ advice }}</span>
        </div>
      </div>
    </div>

    <div class="app-card image-panel mt16">
      <div class="image-panel__head">
        <div class="image-panel__title">
          <span>长势图片对比</span>
          <small>同一地块不同生育期的实拍记录</small>
        </div>
        <el-tag effect="plain" size="small" type="info">点击图片可放大预览</el-tag>
      </div>

      <EmptyState
        v-if="error"
        type="error"
        description="长势图片加载失败，请重试"
        @retry="loadData"
      />
      <el-row v-else :gutter="16">
        <el-col v-for="image in data.images" :key="image.date" :xs="24" :sm="8">
          <div class="growth-image">
            <el-image
              :src="image.url"
              :preview-src-list="[image.url]"
              preview-teleported
              fit="cover"
              class="growth-image__img"
              lazy
            >
              <template #error>
                <div class="growth-image__fallback">
                  <el-icon><PictureRounded /></el-icon>
                  <span>图片加载失败</span>
                  <el-button size="small" link type="primary" @click.stop="retryImage(image)">
                    重试
                  </el-button>
                </div>
              </template>
            </el-image>
            <div class="growth-image__meta">
              <div class="growth-image__title">
                <span>{{ image.stage }}</span>
                <em>{{ image.date }}</em>
              </div>
              <p>{{ image.desc }}</p>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
  </PageWrapper>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { CaretBottom, CaretTop, PictureRounded, Sunny } from '@element-plus/icons-vue'
import { getGrowthData } from '@/api/report'
import { useTenantStore } from '@/stores/tenant'
import { formatNumber } from '@/utils/format'
import PageWrapper from '@/components/PageWrapper.vue'
import SearchForm from '@/components/SearchForm.vue'
import MetricCard from '@/components/MetricCard.vue'
import ChartCard from '@/components/ChartCard.vue'
import EmptyState from '@/components/EmptyState.vue'

const tenantStore = useTenantStore()
const loading = ref(false)
const error = ref(false)

const data = reactive({
  farmName: '',
  plots: [],
  crops: [],
  metrics: [],
  trend: { weeks: [], weekDates: [], series: [] },
  images: [],
  forecast: {
    maturityDate: '',
    daysLeft: 0,
    stage: '',
    yieldPerMu: 0,
    totalYield: 0,
    confidence: 0,
    advices: []
  }
})

const query = reactive({ plot: '', crop: '' })

const searchFields = computed(() => [
  {
    prop: 'plot',
    label: '地块',
    type: 'select',
    options: data.plots.map((item) => ({ label: item, value: item })),
    placeholder: '全部地块'
  },
  {
    prop: 'crop',
    label: '作物',
    type: 'select',
    options: data.crops.map((item) => ({ label: item, value: item })),
    placeholder: '全部作物'
  }
])

const trendRows = computed(() => {
  const { weeks, weekDates, series } = data.trend
  if (!weeks.length || !series.length) return []
  return weeks.map((week, index) => {
    const height = series[0]?.data[index] ?? 0
    const chlorophyll = series[1]?.data[index] ?? 0
    const vigor = series[2]?.data[index] ?? 0
    const prevVigor = index > 0 ? series[2]?.data[index - 1] ?? 0 : null
    const delta = prevVigor === null ? null : Number((vigor - prevVigor).toFixed(1))
    return { week, range: weekDates[index] || '', height, chlorophyll, vigor, delta }
  })
})

function retryImage(image) {
  // 追加时间戳绕过浏览器缓存，重新触发 el-image 加载
  const separator = image.url.includes('?') ? '&' : '?'
  image.url = `${image.url}${separator}retry=${Date.now()}`
}

async function loadData() {
  loading.value = true
  error.value = false
  try {
    const res = await getGrowthData({ ...query })
    Object.assign(data, {
      farmName: res.farmName,
      plots: res.plots || [],
      crops: res.crops || [],
      metrics: res.metrics || [],
      trend: res.trend || { weeks: [], weekDates: [], series: [] },
      images: res.images || [],
      forecast: res.forecast || {
        maturityDate: '',
        daysLeft: 0,
        stage: '',
        yieldPerMu: 0,
        totalYield: 0,
        confidence: 0,
        advices: []
      }
    })
  } catch {
    error.value = true
  } finally {
    loading.value = false
  }
}

onMounted(loadData)

watch(
  () => tenantStore.tenantId,
  () => loadData()
)
</script>

<style scoped>
.metric-row {
  row-gap: 16px;
}

.metric-row :deep(.el-col) {
  margin-bottom: 0;
}

.summary-table {
  font-size: 18px;
}

.summary-table :deep(th.el-table__cell) {
  height: 50px;
  padding: 0 12px;
  font-size: 18px;
}

.summary-table :deep(td.el-table__cell) {
  height: 54px;
  padding: 0 12px;
}

.week-cell {
  display: flex;
  flex-direction: column;
  line-height: 1.45;
}

.week-cell__name {
  font-weight: 600;
  color: var(--text-primary);
}

.week-cell__range {
  font-size: 16px;
  color: var(--text-muted);
  font-variant-numeric: tabular-nums;
}

.delta {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  font-weight: 600;
  font-variant-numeric: tabular-nums;
}

.delta.is-up {
  color: #0f8a4c;
}

.delta.is-down {
  color: #e5484d;
}

.delta.is-flat {
  color: var(--text-muted);
  font-weight: 400;
}

.image-panel {
  padding: 16px 18px 18px;
}

.forecast-panel {
  padding: 16px 18px 18px;
}

.forecast-panel__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-light);
}

.forecast-panel__title {
  display: flex;
  align-items: baseline;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
}

.forecast-panel__title small {
  font-size: 15px;
  font-weight: 400;
  color: var(--text-muted);
}

.forecast-grid {
  row-gap: 16px;
  padding-top: 16px;
}

.forecast-item {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 4px;
  padding: 14px 16px;
  background: var(--bg-soft);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  height: 100%;
  box-sizing: border-box;
}

.forecast-item__label {
  font-size: 16px;
  color: var(--text-muted);
}

.forecast-item__value {
  font-size: 21px;
  font-weight: 700;
  color: var(--text-primary);
}

.forecast-item__sub {
  font-size: 16px;
  color: #16a75c;
}

.forecast-advices {
  margin-top: 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.forecast-advice {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  font-size: 16px;
  color: var(--text-primary);
  background: #f0f9f4;
  border: 1px solid #d4edde;
  border-radius: 8px;
}

.forecast-advice .el-icon {
  color: #16a75c;
  flex: none;
}

.image-panel__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-light);
}

.image-panel__title {
  display: flex;
  align-items: baseline;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
}

.image-panel__title small {
  font-size: 15px;
  font-weight: 400;
  color: var(--text-muted);
}

.growth-image {
  margin-top: 16px;
  overflow: hidden;
  background: var(--bg-soft);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
}

.growth-image__img {
  display: block;
  width: 100%;
  height: 200px;
  background: #f2f6fb;
}

.growth-image__fallback {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  height: 200px;
  color: var(--text-muted);
  font-size: 15px;
}

.growth-image__meta {
  padding: 12px 14px 14px;
}

.growth-image__title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  font-size: 17px;
  font-weight: 600;
  color: var(--text-primary);
}

.growth-image__title em {
  font-style: normal;
  font-size: 15px;
  font-weight: 400;
  color: var(--text-muted);
}

.growth-image__meta p {
  margin: 6px 0 0;
  font-size: 15px;
  line-height: 1.6;
  color: var(--text-muted);
}
</style>
