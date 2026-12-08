<script setup>
import { computed, onMounted, ref } from 'vue'
import { getMobileParcels } from '@/api/mobile'

const keyword = ref('')

const parcels = ref([])
const envByParcel = ref({})

const loadParcels = async () => {
  try {
    const data = await getMobileParcels()
    parcels.value = data.list
    envByParcel.value = data.envByParcel
  } catch {
    parcels.value = []
    envByParcel.value = {}
  }
}

onMounted(loadParcels)

const filteredParcels = computed(() => {
  if (!keyword.value) return parcels.value
  return parcels.value.filter((item) => item.name.includes(keyword.value) || item.crop.includes(keyword.value) || item.manager.includes(keyword.value))
})

const detailVisible = ref(false)
const activeParcel = ref(null)

const activeEnv = computed(() => envByParcel.value[activeParcel.value?.id] || [])

const openDetail = (parcel) => {
  activeParcel.value = parcel
  detailVisible.value = true
}
</script>

<template>
  <div class="mobile-parcels">
    <van-nav-bar title="地块信息" fixed placeholder />

    <van-search v-model="keyword" placeholder="搜索地块 / 作物 / 负责人" shape="round" />

    <div class="parcel-list">
      <div v-for="parcel in filteredParcels" :key="parcel.id" class="parcel-card">
        <div class="parcel-header">
          <div class="parcel-name">{{ parcel.name }}</div>
          <van-tag :type="parcel.status === '生产中' ? 'success' : parcel.status === '休耕' ? 'default' : 'warning'">
            {{ parcel.status }}
          </van-tag>
        </div>

        <van-cell-group :border="false">
          <van-cell title="种植面积" :value="parcel.area" />
          <van-cell title="当前作物" :value="parcel.crop" />
          <van-cell title="土壤类型" :value="parcel.soil" />
          <van-cell title="负责人" :value="parcel.manager" />
          <van-cell title="灌溉方式" :value="parcel.irrigation" />
          <van-cell title="查看地块详情与环境数据" is-link @click="openDetail(parcel)" />
        </van-cell-group>
      </div>

      <van-empty v-if="!filteredParcels.length" description="未找到地块" />
    </div>

    <van-popup v-model:show="detailVisible" round position="bottom">
      <div class="parcel-detail">
        <div class="detail-title">{{ activeParcel?.name }} · 地块详情</div>

        <van-cell-group inset>
          <van-cell title="种植面积" :value="activeParcel?.area" />
          <van-cell title="当前作物" :value="activeParcel?.crop" />
          <van-cell title="土壤类型" :value="activeParcel?.soil" />
          <van-cell title="负责人" :value="activeParcel?.manager" />
          <van-cell title="灌溉方式" :value="activeParcel?.irrigation" />
          <van-cell title="地块状态" :value="activeParcel?.status" />
        </van-cell-group>

        <div class="detail-subtitle">实时环境数据</div>
        <van-grid :column-num="2" :border="false">
          <van-grid-item v-for="item in activeEnv" :key="item.name">
            <div class="env-item">
              <div class="env-name">{{ item.name }}</div>
              <div class="env-value">{{ item.value }}<span>{{ item.unit }}</span></div>
            </div>
          </van-grid-item>
        </van-grid>
      </div>
    </van-popup>
  </div>
</template>

<style scoped>
.mobile-parcels {
  min-height: calc(100vh - 64px);
  background: #f7f8fa;
}

.parcel-list {
  padding: 12px 16px 20px;
}

.parcel-card {
  background: #ffffff;
  border-radius: 14px;
  margin-bottom: 12px;
  overflow: hidden;
}

.parcel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 14px 0;
}

.parcel-name {
  font-size: 16px;
  font-weight: 700;
  color: #1f2937;
}

.parcel-detail {
  padding: 20px 0 28px;
}

.detail-title {
  margin-bottom: 16px;
  text-align: center;
  color: #1f2937;
  font-size: 16px;
  font-weight: 600;
}

.detail-subtitle {
  margin: 18px 16px 10px;
  color: #334155;
  font-size: 14px;
  font-weight: 600;
}

.env-item {
  width: 100%;
  padding: 8px 4px;
  text-align: center;
}

.env-name {
  color: #64748b;
  font-size: 13px;
}

.env-value {
  margin-top: 6px;
  color: var(--m-accent, #0f9d9b);
  font-size: 20px;
  font-weight: 700;
}

.env-value span {
  margin-left: 4px;
  color: #94a3b8;
  font-size: 12px;
  font-weight: 400;
}
</style>
