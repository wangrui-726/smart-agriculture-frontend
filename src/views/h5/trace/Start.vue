<template>
  <div class="start-page">
    <section class="hero">
      <div class="hero__orb hero__orb--one"></div>
      <div class="hero__orb hero__orb--two"></div>
      <div class="hero__leaf"></div>
      <div class="hero__badge">
        <van-icon name="shield-o" />
        <span>全程可追溯 · 检测可查询</span>
      </div>
      <h1>绿源溯源</h1>
      <p class="hero__desc">从田间到餐桌，每一份农产品都有据可查</p>
      <div class="hero__tags">
        <span>产地直供</span>
        <span>农残检测</span>
        <span>防伪校验</span>
      </div>
    </section>

    <div class="content">
      <van-skeleton v-if="loading" title :row="8" class="skeleton" />

      <van-empty v-else-if="error" image="network" :description="error">
        <van-button round type="primary" size="small" @click="load">重新加载</van-button>
      </van-empty>

      <template v-else>
        <section class="qr-card">
          <div class="qr-card__head">
            <div>
              <h2>扫码查看溯源档案</h2>
              <p>微信 / 相机扫码，或输入溯源码查询</p>
            </div>
            <van-tag round plain type="success" size="medium">官方备案</van-tag>
          </div>

          <div class="qr-card__body">
            <div class="qr-box">
              <QrcodeVue
                :value="qrValue"
                :size="106"
                level="M"
                render-as="svg"
              />
            </div>
            <div class="qr-meta">
              <span class="qr-meta__label">默认演示溯源码</span>
              <strong class="qr-meta__code">{{ defaultCode }}</strong>
              <p class="qr-meta__tip">扫码后可查看批次产地、田间管理、检测报告与防伪信息</p>
              <div class="qr-meta__chips">
                <span><van-icon name="checked" /> 批次可查</span>
                <span><van-icon name="checked" /> 报告公示</span>
              </div>
            </div>
          </div>

          <van-field
            v-model="keyword"
            class="code-field"
            placeholder="请输入溯源码，如 TRC-20261105-01"
            clearable
            maxlength="24"
            @keyup.enter="handleQuery"
          >
            <template #left-icon>
              <van-icon name="search" />
            </template>
            <template #button>
              <van-button size="small" type="primary" round @click="handleQuery">查询</van-button>
            </template>
          </van-field>

          <van-button
            class="scan-btn"
            block
            round
            type="primary"
            icon="scan"
            @click="handleScan"
          >
            模拟扫码溯源
          </van-button>
        </section>

        <section class="stats-panel">
          <div class="stat-item">
            <strong>{{ stats.totalScans }}</strong>
            <span>累计扫码</span>
          </div>
          <div class="stat-item">
            <strong>{{ stats.todayScans }}</strong>
            <span>今日查询</span>
          </div>
          <div class="stat-item">
            <strong>{{ stats.qualifiedRate }}<small>%</small></strong>
            <span>检测合格率</span>
          </div>
          <div class="stat-item">
            <strong>{{ stats.batchCount }}</strong>
            <span>已备案批次</span>
          </div>
        </section>

        <section class="panel">
          <div class="panel__head">
            <h2>最近溯源批次</h2>
            <button class="panel__link" type="button" @click="goVerify()">
              防伪验证
              <van-icon name="arrow" />
            </button>
          </div>
          <div class="sample-list">
            <button
              v-for="item in start.samples"
              :key="item.code"
              class="sample"
              type="button"
              @click="goDetail(item.code)"
            >
              <span
                class="sample__badge"
                :style="{ background: `${item.cropColor}1f`, color: item.cropColor }"
              >
                {{ item.crop.slice(0, 1) }}
              </span>
              <span class="sample__main">
                <span class="sample__title">
                  {{ item.crop }} · {{ item.plotName }}
                  <van-tag
                    round
                    size="mini"
                    :type="
                      item.conclusion === 'qualified'
                        ? 'success'
                        : item.conclusion === 'unqualified'
                          ? 'danger'
                          : 'warning'
                    "
                  >
                    {{ item.conclusionText }}
                  </van-tag>
                </span>
                <span class="sample__sub">{{ item.batchNo }} · {{ item.harvestDate }}</span>
                <span class="sample__meta">
                  <span>{{ item.quantity }}</span>
                  <span>扫码 {{ item.scanCount }} 次</span>
                </span>
              </span>
              <van-icon name="arrow" class="sample__arrow" />
            </button>
          </div>
        </section>

        <section class="panel guide">
          <div class="panel__head">
            <h2>溯源四步</h2>
            <span class="panel__hint">数据实时同步</span>
          </div>
          <div class="guide-grid">
            <div v-for="(item, index) in start.guide" :key="item.title" class="guide-item">
              <span class="guide-item__index">{{ index + 1 }}</span>
              <div>
                <h3>{{ item.title }}</h3>
                <p>{{ item.desc }}</p>
              </div>
            </div>
          </div>
        </section>

        <footer class="foot">
          <p>本页面数据由生产企业提供并经平台备案</p>
          <p>消费者溯源服务 · 智慧农业综合管理平台</p>
        </footer>
      </template>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import QrcodeVue from 'qrcode.vue'
import { showToast } from 'vant'
import { DEFAULT_TRACE_CODE, getH5Start } from '@/api/h5'
import { buildTraceDetailUrl } from '@/utils/traceLink'

const router = useRouter()
const loading = ref(true)
const error = ref('')
const start = ref(null)
const keyword = ref('')

const defaultCode = computed(() => start.value?.defaultCode || DEFAULT_TRACE_CODE)
const qrValue = computed(() => buildTraceDetailUrl(defaultCode.value))
const stats = computed(
  () =>
    start.value?.stats || {
      totalScans: 0,
      todayScans: 0,
      qualifiedRate: 0,
      batchCount: 0,
      cropCount: 0
    }
)

async function load() {
  loading.value = true
  error.value = ''
  try {
    start.value = await getH5Start()
  } catch (err) {
    error.value = err.message || '溯源数据加载失败'
  } finally {
    loading.value = false
  }
}

function goDetail(code) {
  router.push({ path: '/h5/trace/detail', query: { code } })
}

function goVerify(code = defaultCode.value) {
  router.push({ path: '/h5/trace/verify', query: { code } })
}

function handleQuery() {
  const code = keyword.value.trim().toUpperCase()
  if (!code) {
    showToast('请输入溯源码')
    return
  }
  goDetail(code)
}

function handleScan() {
  showToast({
    message: '已识别包装溯源码',
    position: 'bottom'
  })
  goDetail(defaultCode.value)
}

onMounted(load)
</script>

<style scoped>
.start-page {
  width: 100%;
  overflow-x: hidden;
}

.hero {
  position: relative;
  padding: 1.5rem 1.25rem 4.25rem;
  overflow: hidden;
  color: #ffffff;
  background:
    radial-gradient(circle at 78% 18%, rgba(255, 255, 255, 0.28), transparent 46%),
    linear-gradient(145deg, #0f8a4c 0%, #16a75c 48%, #34c77b 100%);
  border-bottom-left-radius: 1.5rem;
  border-bottom-right-radius: 1.5rem;
}

.hero__orb {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.12);
}

.hero__orb--one {
  top: -2.5rem;
  right: -1.5rem;
  width: 8rem;
  height: 8rem;
}

.hero__orb--two {
  top: 3.5rem;
  right: 3.5rem;
  width: 3rem;
  height: 3rem;
  background: rgba(255, 255, 255, 0.18);
}

.hero__leaf {
  position: absolute;
  right: 1.5rem;
  bottom: 2.8rem;
  width: 4.5rem;
  height: 4.5rem;
  background: rgba(255, 255, 255, 0.16);
  border-radius: 0 60% 0 60%;
  transform: rotate(-18deg);
}

.hero__badge {
  display: inline-flex;
  align-items: center;
  gap: 0.3rem;
  padding: 0.25rem 0.7rem;
  font-size: 0.75rem;
  color: rgba(255, 255, 255, 0.92);
  background: rgba(255, 255, 255, 0.18);
  border: 1px solid rgba(255, 255, 255, 0.32);
  border-radius: 999px;
  backdrop-filter: blur(4px);
}

.hero h1 {
  margin: 0.7rem 0 0.3rem;
  font-size: 1.5rem;
  font-weight: 700;
  letter-spacing: 0.12em;
}

.hero__desc {
  margin: 0;
  font-size: 0.9rem;
  line-height: 1.5;
  color: rgba(255, 255, 255, 0.9);
}

.hero__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin-top: 1rem;
}

.hero__tags span {
  padding: 0.2rem 0.6rem;
  font-size: 0.75rem;
  color: #e9fbf1;
  background: rgba(6, 66, 34, 0.22);
  border-radius: 0.35rem;
}

.content {
  padding: 0 1rem 1.5rem;
}

.skeleton {
  margin-top: -2.5rem;
  padding: 14px;
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(15, 42, 80, 0.06);
}

.qr-card {
  position: relative;
  z-index: 2;
  margin-top: -3rem;
  padding: 14px;
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(15, 42, 80, 0.06);
}

.qr-card__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 0.5rem;
}

.qr-card__head h2 {
  margin: 0;
  font-size: 1rem;
  font-weight: 600;
}

.qr-card__head p {
  margin: 0.25rem 0 0;
  font-size: 0.75rem;
  color: #64748b;
}

.qr-card__body {
  display: flex;
  gap: 0.9rem;
  margin-top: 0.9rem;
  padding: 0.75rem;
  background: #f5faf7;
  border: 1px solid #e2f2e8;
  border-radius: 0.75rem;
}

.qr-box {
  flex: 0 0 auto;
  width: 7.6rem;
  height: 7.6rem;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #ffffff;
  border-radius: 0.55rem;
  box-shadow: 0 2px 10px rgba(22, 167, 92, 0.1);
}

.qr-box :deep(svg) {
  width: 100%;
  height: 100%;
}

.qr-meta {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
  min-width: 0;
}

.qr-meta__label {
  font-size: 0.75rem;
  color: #64748b;
}

.qr-meta__code {
  font-family: ui-monospace, Consolas, monospace;
  font-size: 1rem;
  color: #0f8a4c;
  letter-spacing: 0.04em;
  word-break: break-all;
}

.qr-meta__tip {
  margin: 0.15rem 0 0;
  font-size: 0.75rem;
  line-height: 1.5;
  color: #5a6b85;
}

.qr-meta__chips {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin-top: auto;
  font-size: 0.75rem;
  color: #16a75c;
}

.qr-meta__chips span {
  display: inline-flex;
  align-items: center;
  gap: 0.15rem;
}

.code-field {
  margin-top: 0.85rem;
  padding: 0.15rem 0.35rem 0.15rem 0.6rem;
  background: #f5faf7;
  border: 1px solid #dceee3;
  border-radius: 0.65rem;
}

.code-field :deep(.van-field__left-icon) {
  color: #16a75c;
}

.scan-btn {
  margin-top: 0.75rem;
  font-weight: 600;
  box-shadow: 0 8px 18px rgba(22, 167, 92, 0.26);
}

.stats-panel {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin-top: 1rem;
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
  padding: 14px;
  background: #ffffff;
  border: 1px solid #e6f2ea;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(15, 42, 80, 0.06);
}

.stat-item strong {
  font-size: 1.5rem;
  font-weight: 700;
  color: #0f8a4c;
}

.stat-item strong small {
  margin-left: 0.1rem;
  font-size: 0.75rem;
  font-weight: 500;
}

.stat-item span {
  font-size: 0.75rem;
  color: #64748b;
}

.panel {
  margin-top: 14px;
  padding: 14px;
  background: #ffffff;
  border: 1px solid #e6f2ea;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(15, 42, 80, 0.06);
}

.panel__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.5rem;
  margin-bottom: 0.6rem;
}

.panel__head h2 {
  margin: 0;
  font-size: 1rem;
  font-weight: 600;
}

.panel__link {
  display: inline-flex;
  align-items: center;
  gap: 0.1rem;
  padding: 0;
  font-size: 0.75rem;
  color: #16a75c;
  background: transparent;
  border: none;
}

.panel__hint {
  font-size: 0.75rem;
  color: #64748b;
}

.sample-list {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
}

.sample {
  display: flex;
  align-items: center;
  gap: 0.7rem;
  width: 100%;
  padding: 0.7rem;
  text-align: left;
  background: #f8fbf9;
  border: 1px solid #eaf5ee;
  border-radius: 0.7rem;
}

.sample__badge {
  flex: 0 0 auto;
  width: 2.4rem;
  height: 2.4rem;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1rem;
  font-weight: 700;
  border-radius: 50%;
}

.sample__main {
  display: flex;
  flex-direction: column;
  gap: 0.15rem;
  min-width: 0;
  flex: 1;
}

.sample__title {
  display: flex;
  align-items: center;
  gap: 0.35rem;
  font-size: 0.85rem;
  font-weight: 600;
  color: #16233a;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.sample__sub {
  font-family: ui-monospace, Consolas, monospace;
  font-size: 0.75rem;
  color: #64748b;
}

.sample__meta {
  display: flex;
  gap: 0.75rem;
  font-size: 0.75rem;
  color: #5a6b85;
}

.sample__arrow {
  color: #b6c4d4;
}

.guide-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0.7rem;
}

.guide-item {
  display: flex;
  gap: 0.55rem;
  padding: 0.7rem;
  background: #f8fbf9;
  border: 1px solid #eaf5ee;
  border-radius: 0.7rem;
}

.guide-item__index {
  flex: 0 0 auto;
  width: 1.4rem;
  height: 1.4rem;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.75rem;
  font-weight: 700;
  color: #ffffff;
  background: linear-gradient(135deg, #16a75c, #34c77b);
  border-radius: 50%;
}

.guide-item h3 {
  margin: 0;
  font-size: 0.8125rem;
  font-weight: 600;
}

.guide-item p {
  margin: 0.2rem 0 0;
  font-size: 0.75rem;
  line-height: 1.5;
  color: #64748b;
}

.foot {
  margin-top: 1.5rem;
  text-align: center;
  font-size: 0.75rem;
  line-height: 1.8;
  color: #8494a9;
}

.foot p {
  margin: 0;
}

/* PC 宽屏（≥768px）：通栏 banner 保留，内容限宽 1200px 居中并栅格化 */
@media (min-width: 768px) {
  .hero {
    padding: 56px max(32px, calc((100% - 1200px) / 2)) 64px;
  }

  .hero__orb--one {
    top: -4rem;
    right: 10%;
    width: 13rem;
    height: 13rem;
  }

  .hero__leaf {
    top: 50%;
    bottom: auto;
    right: max(48px, calc((100% - 1200px) / 2 + 40px));
    width: 11rem;
    height: 11rem;
    transform: translateY(-56%) rotate(-18deg);
  }

  .hero h1 {
    font-size: 32px;
  }

  .hero__desc {
    font-size: 15px;
  }

  .hero__badge,
  .hero__tags span {
    font-size: 13px;
  }

  .content {
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 32px 32px;
  }

  .qr-card {
    margin-top: 24px;
    padding: 20px;
  }

  .qr-card__head h2 {
    font-size: 17px;
  }

  .qr-card__head p,
  .qr-meta__label,
  .qr-meta__tip,
  .qr-meta__chips,
  .panel__link,
  .panel__hint,
  .sample__sub,
  .sample__meta,
  .guide-item p,
  .stat-item span,
  .stat-item strong small,
  .foot {
    font-size: 13px;
  }

  .sample__title,
  .guide-item h3 {
    font-size: 15px;
  }

  .stats-panel {
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 24px;
    margin-top: 24px;
  }

  .stat-item strong {
    font-size: 24px;
  }

  .panel {
    margin-top: 24px;
    padding: 20px;
  }

  .panel__head h2 {
    font-size: 20px;
  }

  .sample-list {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 16px;
  }

  .guide-grid {
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 16px;
  }

  .foot {
    margin-top: 32px;
  }
}
</style>
