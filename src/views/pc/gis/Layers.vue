<template>
  <PageWrapper title="图层管理" :subtitle="`${tenantStore.tenantName} · 图层开关、配色与透明度实时联动`">
    <template #extra>
      <el-button :icon="RefreshLeft" :disabled="saving" @click="resetLayers">重置</el-button>
      <el-button type="primary" :icon="Check" :loading="saving" @click="handleSave">
        保存配置
      </el-button>
    </template>

    <el-row :gutter="16" class="mt16">
      <el-col :xs="24" :lg="10">
        <div v-loading="loading" class="app-card layer-card">
          <div class="layer-card__head">
            <div class="layer-card__title">
              <span>图层列表</span>
              <small>共 {{ layers.length }} 个图层</small>
            </div>
            <div class="layer-card__bulk">
              <el-button link type="primary" @click="toggleAll(true)">全部显示</el-button>
              <el-button link type="primary" @click="toggleAll(false)">全部隐藏</el-button>
            </div>
          </div>

          <div v-for="(layer, index) in layers" :key="layer.id" class="layer-item">
            <div class="layer-item__sort">{{ index + 1 }}</div>
            <div class="layer-item__title">
              <i class="layer-item__dot" :style="{ background: layer.color }"></i>
              <span class="layer-item__name">{{ layer.name }}</span>
              <el-tag size="small" effect="plain">{{ layer.type }}</el-tag>
            </div>
            <div class="layer-item__controls">
              <el-color-picker
                v-model="layer.color"
                size="small"
                :predefine="predefineColors"
                @change="markDirty"
              />
              <el-slider
                v-model="layer.opacity"
                :min="0"
                :max="1"
                :step="0.05"
                :format-tooltip="(value) => `${Math.round(value * 100)}%`"
                class="layer-item__slider"
                @change="markDirty"
              />
              <span class="layer-item__opacity">{{ Math.round(layer.opacity * 100) }}%</span>
            </div>
            <div class="layer-item__ops">
              <el-switch v-model="layer.visible" size="small" @change="markDirty" />
              <div class="layer-item__moves">
                <el-button
                  link
                  :icon="ArrowUp"
                  :disabled="index === 0"
                  @click="moveLayer(index, -1)"
                />
                <el-button
                  link
                  :icon="ArrowDown"
                  :disabled="index === layers.length - 1"
                  @click="moveLayer(index, 1)"
                />
              </div>
            </div>
          </div>
        </div>
      </el-col>

      <el-col :xs="24" :lg="14">
        <ChartCard
          title="图层联动预览"
          desc="开关、配色、透明度与排序实时生效"
          :loading="loading"
          :empty="false"
          min-height="520px"
        >
          <EmptyState
            v-if="error"
            type="error"
            description="图层数据加载失败，请重试"
            @retry="load"
          />
          <div v-else class="preview-wrap">
            <div class="preview-toolbar">
              <el-radio-group v-model="baseMap" size="small">
                <el-radio-button value="vector">矢量底图</el-radio-button>
                <el-radio-button value="satellite">卫星底图</el-radio-button>
              </el-radio-group>
            </div>
            <svg
              class="preview-map"
              :class="`is-${baseMap}`"
              viewBox="0 0 100 100"
              preserveAspectRatio="xMidYMid meet"
            >
              <defs>
                <pattern id="preview-grid" width="5" height="5" patternUnits="userSpaceOnUse">
                  <path d="M 5 0 L 0 0 0 5" fill="none" stroke="#dfe8f2" stroke-width="0.4" />
                </pattern>
              </defs>
              <rect
                v-if="baseMap === 'vector'"
                x="0"
                y="0"
                width="100"
                height="100"
                fill="url(#preview-grid)"
              />

              <g v-if="rsLayer?.visible" :opacity="rsLayer.opacity">
                <image
                  :href="rsImageUrl"
                  x="0"
                  y="0"
                  width="100"
                  height="100"
                  preserveAspectRatio="xMidYMid slice"
                />
              </g>

              <template v-for="layer in layers" :key="layer.id">
                <g v-if="layer.id === 'layer-path' && layer.visible" :opacity="layer.opacity">
                  <line
                    v-for="road in mapData.roads"
                    :key="road.id"
                    :x1="road.x1"
                    :y1="road.y1"
                    :x2="road.x2"
                    :y2="road.y2"
                    :stroke="layer.color"
                    stroke-width="2"
                    stroke-dasharray="4 2"
                  />
                </g>

                <g
                  v-else-if="layer.id === 'layer-irrigation' && layer.visible"
                  :opacity="layer.opacity"
                >
                  <rect
                    v-for="zone in mapData.irrigationZones"
                    :key="zone.id"
                    :x="zone.x"
                    :y="zone.y"
                    :width="zone.width"
                    :height="zone.height"
                    :fill="layer.color"
                  />
                </g>

                <g v-else-if="layer.id === 'layer-crop' && layer.visible" :opacity="layer.opacity">
                  <polygon
                    v-for="plot in mapData.plots"
                    :key="`crop-${plot.id}`"
                    :points="toPointsAttr(plot.points)"
                    :fill="layer.color"
                    stroke="none"
                  />
                  <text
                    v-for="plot in mapData.plots"
                    :key="`label-${plot.id}`"
                    :x="centroid(plot.points)[0]"
                    :y="centroid(plot.points)[1] - 3.4"
                    text-anchor="middle"
                    class="preview-label"
                  >
                    {{ plot.crop }}
                  </text>
                </g>

                <g
                  v-else-if="layer.id === 'layer-boundary' && layer.visible"
                  :opacity="layer.opacity"
                >
                  <polygon
                    v-for="plot in mapData.plots"
                    :key="`boundary-${plot.id}`"
                    :points="toPointsAttr(plot.points)"
                    fill="none"
                    :stroke="layer.color"
                    stroke-width="0.9"
                  />
                </g>

                <g v-else-if="layer.id === 'layer-sensor' && layer.visible" :opacity="layer.opacity">
                  <circle
                    v-for="sensor in mapData.sensors"
                    :key="sensor.id"
                    :cx="sensor.x"
                    :cy="sensor.y"
                    r="1.6"
                    :fill="sensor.online ? layer.color : '#8a99ad'"
                  />
                </g>

                <g v-else-if="layer.id === 'layer-poi' && layer.visible" :opacity="layer.opacity">
                  <g
                    v-for="poi in mapData.pois"
                    :key="poi.id"
                    :transform="`translate(${poi.x},${poi.y})`"
                  >
                    <rect
                      x="-2.8"
                      y="-2.8"
                      width="5.6"
                      height="5.6"
                      rx="1.2"
                      :fill="layer.color"
                    />
                    <text y="0.8" text-anchor="middle" class="preview-poi">{{ poi.icon }}</text>
                  </g>
                </g>

                <g
                  v-else-if="layer.id === 'layer-ndvi' && layer.visible"
                  :opacity="layer.opacity"
                >
                  <polygon
                    v-for="(plot, index) in mapData.plots"
                    :key="`ndvi-${plot.id}`"
                    :points="toPointsAttr(plot.points)"
                    :fill="layer.color"
                    :fill-opacity="0.2 + ndviValue(index) * 0.6"
                    stroke="none"
                  />
                  <text
                    v-for="(plot, index) in mapData.plots"
                    :key="`ndvi-label-${plot.id}`"
                    :x="centroid(plot.points)[0]"
                    :y="centroid(plot.points)[1] + 6.6"
                    text-anchor="middle"
                    class="preview-label"
                  >
                    {{ ndviValue(index).toFixed(2) }}
                  </text>
                </g>
              </template>
            </svg>
            <div class="preview-note">
              <span>预览与 GIS 总览使用同一份地块数据</span>
              <span v-if="dirty" class="preview-note__dirty">配置已修改，请保存</span>
            </div>
          </div>
        </ChartCard>
      </el-col>
    </el-row>
  </PageWrapper>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { ArrowUp, ArrowDown, Check, RefreshLeft } from '@element-plus/icons-vue'
import { getLayers, updateLayers, getGisOverview } from '@/api/gis'
import { useTenantStore } from '@/stores/tenant'
import { toPointsAttr, centroid } from '@/utils/gis'
import PageWrapper from '@/components/PageWrapper.vue'
import ChartCard from '@/components/ChartCard.vue'
import EmptyState from '@/components/EmptyState.vue'

const tenantStore = useTenantStore()

const loading = ref(false)
const saving = ref(false)
const error = ref(false)
const dirty = ref(false)
const layers = ref([])

const mapData = reactive({ plots: [], sensors: [], pois: [], irrigationZones: [], roads: [] })

const baseMap = ref('vector')
const rsImageUrl = '/images/gis/ndvi.jpg'

const rsLayer = computed(() => layers.value.find((layer) => layer.id === 'layer-rs'))

// 依据地块序号生成稳定的演示 NDVI 指数（0.45 - 0.90），模拟长势差异
function ndviValue(index) {
  return 0.45 + ((index * 7) % 10) / 20
}

const predefineColors = ['#1f6feb', '#16a75c', '#17b8c9', '#f59e0b', '#8a6cf5', '#e5484d', '#8a99ad']

function markDirty() {
  dirty.value = true
}

function toggleAll(value) {
  layers.value.forEach((layer) => {
    layer.visible = value
  })
  markDirty()
}

function moveLayer(index, direction) {
  const target = index + direction
  if (target < 0 || target >= layers.value.length) return
  const [current] = layers.value.splice(index, 1)
  layers.value.splice(target, 0, current)
  layers.value.forEach((layer, order) => {
    layer.sort = order + 1
  })
  markDirty()
}

async function load() {
  loading.value = true
  error.value = false
  try {
    const [layerList, overview] = await Promise.all([getLayers(), getGisOverview()])
    layers.value = (layerList || []).map((item) => ({ ...item }))
    Object.assign(mapData, {
      plots: overview.plots || [],
      sensors: overview.sensors || [],
      pois: overview.pois || [],
      irrigationZones: overview.irrigationZones || [],
      roads: overview.roads || []
    })
    dirty.value = false
  } catch {
    error.value = true
  } finally {
    loading.value = false
  }
}

async function resetLayers() {
  await load()
  if (error.value) {
    ElMessage.error('图层配置恢复失败，请稍后重试')
    return
  }
  ElMessage.info('已恢复为上次保存的图层配置')
}

async function handleSave() {
  saving.value = true
  try {
    const result = await updateLayers(
      layers.value.map((layer, index) => ({
        id: layer.id,
        visible: layer.visible,
        color: layer.color,
        opacity: layer.opacity,
        sort: index + 1
      }))
    )
    layers.value = (result || []).map((item) => ({ ...item }))
    dirty.value = false
    ElMessage.success('图层配置已保存')
  } catch {
    // 错误提示由 Axios 拦截器统一处理
  } finally {
    saving.value = false
  }
}

onMounted(load)

watch(
  () => tenantStore.tenantId,
  () => load()
)
</script>

<style scoped>
.layer-card {
  padding: 18px 20px 14px;
  height: 100%;
}

.layer-card__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-light);
}

.layer-card__title {
  display: flex;
  align-items: baseline;
  gap: 8px;
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
}

.layer-card__title::before {
  content: '';
  width: 4px;
  height: 16px;
  border-radius: 3px;
  background: linear-gradient(180deg, var(--brand-primary), var(--brand-green));
}

.layer-card__title small {
  font-size: 16px;
  font-weight: 400;
  color: var(--text-muted);
}

.layer-item {
  display: grid;
  grid-template-columns: 26px minmax(190px, 1.1fr) minmax(150px, 0.9fr) auto;
  align-items: center;
  gap: 10px;
  padding: 10px 8px;
  border-bottom: 1px dashed var(--border-light);
  border-radius: 8px;
  transition: background-color 0.2s ease;
}

.layer-item:hover {
  background-color: rgba(22, 167, 92, 0.04);
}

.layer-item:last-child {
  border-bottom: none;
}

.layer-item__sort {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 26px;
  height: 26px;
  font-size: 16px;
  color: var(--text-muted);
  background: var(--bg-soft);
  border-radius: 50%;
  flex-shrink: 0;
}

.layer-item__title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  color: var(--text-primary);
  white-space: nowrap;
}

.layer-item__name {
  font-weight: 500;
}

.layer-item__dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  flex-shrink: 0;
}

.layer-item__controls {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.layer-item__slider {
  flex: 1;
  margin: 0 2px;
}

.layer-item__opacity {
  width: 46px;
  font-size: 16px;
  color: var(--text-muted);
  text-align: right;
  flex-shrink: 0;
}

.layer-item__ops {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  flex-shrink: 0;
}

.layer-item__moves {
  display: flex;
  align-items: center;
}

.layer-item__ops :deep(.el-button) {
  padding: 2px;
}

.preview-wrap {
  width: 100%;
}

.preview-toolbar {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 10px;
}

.preview-map {
  display: block;
  width: 100%;
  height: 470px;
  background: #f8fbf6;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
}

.preview-map.is-satellite {
  background-color: #10241a;
  background-image: url('/images/gis/satellite.jpg');
  background-size: cover;
  background-position: center;
}

.preview-label {
  font-size: 5.8px;
  fill: #1f2d3d;
  font-weight: 600;
  pointer-events: none;
  paint-order: stroke;
  stroke: #ffffff;
  stroke-width: 0.7px;
  stroke-linejoin: round;
}

.preview-poi {
  font-size: 4.2px;
  fill: #ffffff;
  font-weight: 600;
}

.preview-note {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 8px 2px 0;
  font-size: 15px;
  color: var(--text-muted);
}

.preview-note__dirty {
  color: #b06f00;
}

@media (max-width: 768px) {
  .preview-map {
    height: 360px;
  }
}
</style>
