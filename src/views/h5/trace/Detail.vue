<template>
  <div class="detail-page">
    <van-nav-bar title="产品溯源档案" left-text="返回" left-arrow fixed placeholder @click-left="goBack" />

    <van-skeleton v-if="loading" class="page-skeleton" title :row="10" />

    <van-empty v-else-if="error" image="search" :description="error">
      <div class="empty-actions">
        <van-button round type="primary" size="small" @click="load">重新查询</van-button>
        <van-button round plain size="small" @click="goBack">返回首页</van-button>
      </div>
    </van-empty>

    <template v-else>
      <section class="profile">
        <div class="profile__glow"></div>
        <div class="profile__main">
          <div class="profile__top">
            <span class="profile__crop">{{ detail.crop }}</span>
            <span class="profile__verified">
              <van-icon name="passed" />
              {{ detail.report.conclusion === 'qualified' ? '检测合格' : detail.report.conclusionText }}
            </span>
          </div>
          <h1>{{ detail.product.variety }}</h1>
          <p class="profile__batch">{{ detail.batchNo }} · {{ detail.plotName }}</p>
          <div class="profile__code">
            <span>溯源码</span>
            <strong>{{ detail.code }}</strong>
            <button type="button" class="profile__copy" @click="copyCode">复制</button>
          </div>
        </div>
        <div class="profile__kpis">
          <div class="profile__kpi">
            <span>采收日期</span>
            <strong>{{ detail.harvestDate }}</strong>
          </div>
          <div class="profile__kpi">
            <span>采收数量</span>
            <strong>{{ detail.product.quantity }}</strong>
          </div>
          <div class="profile__kpi">
            <span>检测项目</span>
            <strong>{{ detail.report.qualifiedCount }}/{{ detail.report.totalCount }} 项合格</strong>
          </div>
        </div>
      </section>

      <div class="content">
        <div class="content__col content__col--left">
          <section class="card card--info">
            <div class="card__head">
              <h2><van-icon name="goods-collect-o" /> 产品信息</h2>
              <span class="card__hint">{{ detail.harvestDate }} 采收</span>
            </div>
            <div class="info-grid">
              <div
                v-for="item in infoItems"
                :key="item.label"
                :class="['info-item', { 'is-span': item.span }]"
              >
                <span class="info-item__label">{{ item.label }}</span>
                <span class="info-item__value">{{ item.value }}</span>
              </div>
            </div>
          </section>

          <section class="card card--env">
            <div class="card__head">
              <h2><van-icon name="flower-o" /> 生长环境</h2>
              <span class="card__hint">{{ detail.environment.updatedAt }} 更新</span>
            </div>
            <div class="env-grid">
              <div
                v-for="metric in detail.environment.metrics"
                :key="metric.key"
                class="env-item"
                :style="{ '--metric-color': metric.color }"
              >
                <div class="env-item__top">
                  <span>{{ metric.name }}</span>
                  <i :class="['env-item__dot', { 'is-warning': metric.status === 'warning' }]"></i>
                </div>
                <strong>
                  {{ metric.value }}
                  <small>{{ metric.unit }}</small>
                </strong>
                <span class="env-item__range">适宜区间 {{ metric.range }}</span>
              </div>
            </div>
            <p class="env-note">数据来源于 {{ detail.environment.plotName }} 物联网采集终端，每小时同步一次。</p>
          </section>
        </div>

        <div class="content__col content__col--main">
          <section class="card card--timeline">
            <div class="card__head">
              <h2><van-icon name="records" /> 生产溯源时间线</h2>
              <span class="card__hint">共 {{ detail.timeline.length }} 个节点</span>
            </div>
            <van-steps
              direction="vertical"
              :active="detail.timeline.length - 1"
              active-color="#16a75c"
              class="timeline"
            >
              <van-step v-for="step in detail.timeline" :key="step.title">
                <div class="timeline__title">
                  <h3>{{ step.title }}</h3>
                  <span>{{ step.date }}</span>
                </div>
                <p class="timeline__operator">操作人：{{ step.operator }}</p>
                <p class="timeline__desc">{{ step.desc }}</p>
              </van-step>
            </van-steps>
          </section>
        </div>

        <div class="content__col content__col--side">
          <button class="report-card" type="button" @click="goReport">
            <div class="report-card__main">
              <span class="report-card__icon"><van-icon name="certificate" /></span>
              <div class="report-card__text">
                <h3>农产品质量安全检测报告</h3>
                <p>{{ detail.report.reportNo }} · {{ detail.report.institution }}</p>
                <p class="report-card__sub">
                  检测日期 {{ detail.report.reportDate }} · {{ detail.report.qualifiedCount }}/{{
                    detail.report.totalCount
                  }}
                  项符合限量
                </p>
              </div>
            </div>
            <div class="report-card__right">
              <span :class="['status-tag', conclusionClass(detail.report.conclusion)]">
                {{ detail.report.conclusionText }}
              </span>
              <van-icon name="arrow" />
            </div>
          </button>

          <section class="card card--company">
            <div class="card__head">
              <h2><van-icon name="shop-o" /> 生产企业</h2>
            </div>
            <div class="company-row">
              <span>企业名称</span>
              <strong>{{ detail.company.name }}</strong>
            </div>
            <div class="company-row">
              <span>统一社会信用代码</span>
              <strong>{{ detail.company.creditCode }}</strong>
            </div>
            <div class="company-row">
              <span>生产地址</span>
              <strong>{{ detail.company.address }}</strong>
            </div>
            <div class="company-row">
              <span>联系电话</span>
              <strong>{{ detail.company.phone }}</strong>
            </div>
          </section>

          <section class="card card--cert">
            <div class="card__head">
              <h2><van-icon name="medal-o" /> 认证与资质</h2>
            </div>
            <div class="cert-list">
              <span v-for="item in detail.company.certifications" :key="item" class="cert-item">
                <van-icon name="checked" />
                {{ item }}
              </span>
            </div>
          </section>
        </div>

        <p class="page-foot">本档案由生产企业录入并经平台备案，如有疑问请联系企业核实。</p>
      </div>

      <footer class="actions">
        <van-button block round plain type="primary" icon="certificate" @click="goReport">
          检测报告
        </van-button>
        <van-button block round type="primary" icon="shield-o" @click="goVerify">
          防伪验证
        </van-button>
      </footer>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import { DEFAULT_TRACE_CODE, getH5TraceDetail } from '@/api/h5'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const error = ref('')
const detail = ref(null)

const currentCode = computed(() => String(route.query.code || DEFAULT_TRACE_CODE).toUpperCase())

const infoItems = computed(() => {
  const product = detail.value?.product
  if (!product) return []
  return [
    { label: '产品品种', value: product.variety },
    { label: '产品等级', value: product.grade },
    { label: '规格净含量', value: product.spec },
    { label: '采收数量', value: product.quantity },
    { label: '产地', value: product.origin, span: true },
    { label: '包装方式', value: product.package, span: true },
    { label: '储存条件', value: product.storage },
    { label: '保质期', value: product.shelfLife }
  ]
})

function conclusionClass(value) {
  if (value === 'qualified') return 'is-ok'
  if (value === 'unqualified') return 'is-bad'
  return 'is-pending'
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    detail.value = await getH5TraceDetail(currentCode.value)
  } catch (err) {
    detail.value = null
    error.value = err.message || '未查询到该溯源码对应的产品档案'
  } finally {
    loading.value = false
  }
}

function goBack() {
  router.push('/h5/trace/start')
}

function goReport() {
  router.push({ path: '/h5/trace/report', query: { code: currentCode.value } })
}

function goVerify() {
  router.push({ path: '/h5/trace/verify', query: { code: currentCode.value } })
}

async function copyCode() {
  try {
    await navigator.clipboard.writeText(currentCode.value)
    showToast('溯源码已复制')
  } catch {
    showToast('复制失败，请手动选择')
  }
}

onMounted(load)
</script>

<style scoped>
.detail-page {
  width: 100%;
  min-height: 100vh;
  overflow-x: hidden;
  padding-bottom: calc(4.8rem + env(safe-area-inset-bottom));
}

.page-skeleton {
  padding: 1rem;
}

.empty-actions {
  display: flex;
  gap: 0.75rem;
  justify-content: center;
  margin-top: 0.5rem;
}

.profile {
  position: relative;
  padding: 1.1rem 1.25rem 1.4rem;
  overflow: hidden;
  color: #ffffff;
  background:
    radial-gradient(circle at 85% 15%, rgba(255, 255, 255, 0.24), transparent 45%),
    linear-gradient(140deg, #0d7a43 0%, #16a75c 55%, #34c77b 100%);
}

.profile__glow {
  position: absolute;
  right: -2rem;
  bottom: -3rem;
  width: 9rem;
  height: 9rem;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
}

.profile__top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.5rem;
}

.profile__crop {
  display: inline-flex;
  align-items: center;
  padding: 0.18rem 0.6rem;
  font-size: 0.75rem;
  color: #0f8a4c;
  background: #ffffff;
  border-radius: 999px;
}

.profile__verified {
  display: inline-flex;
  align-items: center;
  gap: 0.2rem;
  padding: 0.18rem 0.55rem;
  font-size: 0.75rem;
  color: #ffffff;
  background: rgba(6, 66, 34, 0.26);
  border: 1px solid rgba(255, 255, 255, 0.36);
  border-radius: 999px;
}

.profile h1 {
  margin: 0.7rem 0 0.2rem;
  font-size: 1.5rem;
  font-weight: 700;
}

.profile__batch {
  margin: 0;
  font-family: ui-monospace, Consolas, monospace;
  font-size: 0.78rem;
  color: rgba(255, 255, 255, 0.86);
}

.profile__main {
  min-width: 0;
}

.profile__kpis {
  display: none;
}

.profile__code {
  display: flex;
  align-items: center;
  gap: 0.45rem;
  margin-top: 0.85rem;
  padding: 0.5rem 0.65rem;
  font-size: 0.75rem;
  background: rgba(255, 255, 255, 0.16);
  border: 1px solid rgba(255, 255, 255, 0.28);
  border-radius: 0.55rem;
}

.profile__code span {
  color: rgba(255, 255, 255, 0.8);
}

.profile__code strong {
  flex: 1;
  min-width: 0;
  font-family: ui-monospace, Consolas, monospace;
  font-size: 0.9rem;
  letter-spacing: 0.04em;
  word-break: break-all;
}

.profile__copy {
  flex: 0 0 auto;
  padding: 0.15rem 0.45rem;
  font-size: 0.75rem;
  color: #ffffff;
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.34);
  border-radius: 999px;
}

.content {
  display: flex;
  flex-direction: column;
  padding: 0.85rem 1rem 1rem;
}

/* 手机端：三栏容器不参与布局，卡片按原顺序纵向排列 */
.content__col {
  display: contents;
}

.card--info {
  order: 1;
}

.card--timeline {
  order: 2;
}

.card--env {
  order: 3;
}

.report-card {
  order: 4;
}

.card--cert {
  order: 5;
}

.card--company {
  order: 6;
}

.page-foot {
  order: 7;
}

.card {
  margin-bottom: 14px;
  padding: 14px;
  background: #ffffff;
  border: 1px solid #e6f2ea;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(15, 42, 80, 0.06);
}

.card__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.5rem;
  margin-bottom: 0.75rem;
}

.card__head h2 {
  display: inline-flex;
  align-items: center;
  gap: 0.3rem;
  margin: 0;
  font-size: 1rem;
  font-weight: 600;
}

.card__head h2 :deep(.van-icon) {
  color: #16a75c;
}

.card__hint {
  font-size: 0.75rem;
  color: #64748b;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0.6rem;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
  padding: 0.55rem 0.6rem;
  background: #f8fbf9;
  border-radius: 0.55rem;
}

.info-item.is-span {
  grid-column: span 2;
}

.info-item__label {
  font-size: 0.75rem;
  color: #64748b;
}

.info-item__value {
  font-size: 0.82rem;
  font-weight: 500;
  color: #16233a;
  word-break: break-all;
}

.timeline {
  padding: 0.2rem 0 0;
}

.timeline :deep(.van-steps) {
  background: transparent;
}

.timeline :deep(.van-step__title) {
  margin-left: -0.2rem;
}

.timeline__title {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 0.5rem;
}

.timeline__title h3 {
  margin: 0;
  font-size: 0.85rem;
  font-weight: 600;
  color: #16233a;
}

.timeline__title span {
  font-size: 0.75rem;
  color: #16a75c;
}

.timeline__operator {
  margin: 0.15rem 0 0;
  font-size: 0.75rem;
  color: #64748b;
}

.timeline__desc {
  margin: 0.3rem 0 0;
  font-size: 0.8125rem;
  line-height: 1.6;
  color: #5a6b85;
}

.env-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0.6rem;
}

.env-item {
  padding: 0.6rem 0.65rem;
  background: #f8fbf9;
  border-left: 3px solid var(--metric-color);
  border-radius: 0.5rem;
}

.env-item__top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 0.75rem;
  color: #5a6b85;
}

.env-item__dot {
  width: 0.4rem;
  height: 0.4rem;
  background: var(--metric-color);
  border-radius: 50%;
}

.env-item__dot.is-warning {
  background: #f59e0b;
  box-shadow: 0 0 0 3px rgba(245, 158, 11, 0.16);
}

.env-item strong {
  display: block;
  margin-top: 0.2rem;
  font-size: 1.35rem;
  font-weight: 700;
  color: #16233a;
}

.env-item strong small {
  margin-left: 0.1rem;
  font-size: 0.75rem;
  font-weight: 400;
  color: #64748b;
}

.env-item__range {
  font-size: 0.75rem;
  color: #8494a9;
}

.env-note {
  margin: 0.65rem 0 0;
  font-size: 0.75rem;
  color: #8494a9;
}

.report-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.6rem;
  width: 100%;
  margin-bottom: 14px;
  padding: 14px;
  text-align: left;
  background: linear-gradient(135deg, #f2fbf5, #ffffff);
  border: 1px solid #d9f0e2;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(15, 42, 80, 0.06);
}

.report-card__main {
  display: flex;
  align-items: center;
  gap: 0.65rem;
  min-width: 0;
}

.report-card__icon {
  flex: 0 0 auto;
  width: 2.3rem;
  height: 2.3rem;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.2rem;
  color: #16a75c;
  background: #e7f7ed;
  border-radius: 50%;
}

.report-card__text {
  min-width: 0;
}

.report-card__text h3 {
  margin: 0;
  font-size: 0.85rem;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.report-card__text p {
  margin: 0.2rem 0 0;
  font-size: 0.75rem;
  color: #64748b;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.report-card__sub {
  color: #5a6b85 !important;
}

.report-card__right {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  gap: 0.25rem;
  color: #b6c4d4;
}

.status-tag {
  padding: 0.15rem 0.5rem;
  font-size: 0.75rem;
  border-radius: 999px;
}

.status-tag.is-ok {
  color: #0f8a4c;
  background: #e7f7ed;
}

.status-tag.is-bad {
  color: #c2333a;
  background: #fdecec;
}

.status-tag.is-pending {
  color: #b77808;
  background: #fff5e2;
}

.cert-list {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.cert-item {
  display: inline-flex;
  align-items: center;
  gap: 0.2rem;
  padding: 0.3rem 0.6rem;
  font-size: 0.75rem;
  color: #0f8a4c;
  background: #f0faf4;
  border: 1px solid #dcf2e4;
  border-radius: 999px;
}

.company-row {
  display: flex;
  align-items: flex-start;
  gap: 0.6rem;
  padding: 0.55rem 0;
  border-bottom: 1px dashed #eef3f9;
}

.company-row:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.company-row span {
  flex: 0 0 6.2rem;
  font-size: 0.75rem;
  color: #64748b;
}

.company-row strong {
  flex: 1;
  font-size: 0.8125rem;
  font-weight: 500;
  line-height: 1.5;
  color: #3d4d66;
  word-break: break-all;
}

.page-foot {
  margin: 0.5rem 0 1rem;
  text-align: center;
  font-size: 0.75rem;
  line-height: 1.7;
  color: #8494a9;
}

.actions {
  position: fixed;
  left: 50%;
  bottom: 0;
  z-index: 3;
  transform: translateX(-50%);
  width: 100%;
  max-width: 480px;
  display: flex;
  gap: 0.65rem;
  padding: 0.7rem 1rem calc(0.7rem + env(safe-area-inset-bottom));
  background: rgba(255, 255, 255, 0.94);
  border-top: 1px solid #e6f2ea;
  backdrop-filter: blur(8px);
}

/* PC 宽屏（≥768px）：整页一屏三栏布局，所有卡片装进可视区 */
@media (min-width: 768px) {
  .detail-page {
    display: flex;
    flex-direction: column;
    height: 100vh;
    min-height: 0;
    padding-bottom: 0;
    overflow: hidden;
  }

  .profile {
    flex: 0 0 auto;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 48px;
    padding: 18px max(32px, calc((100% - 1400px) / 2)) 22px;
  }

  .profile__top {
    justify-content: flex-start;
    gap: 10px;
  }

  .profile h1 {
    margin: 0.4rem 0 0.12rem;
    font-size: 26px;
  }

  .profile__code {
    margin-top: 0.55rem;
    padding: 0.35rem 0.55rem;
  }

  .profile__kpis {
    flex: 0 0 auto;
    display: flex;
    gap: 12px;
  }

  .profile__kpi {
    min-width: 132px;
    padding: 10px 16px;
    background: rgba(255, 255, 255, 0.14);
    border: 1px solid rgba(255, 255, 255, 0.24);
    border-radius: 12px;
  }

  .profile__kpi span {
    display: block;
    font-size: 12px;
    color: rgba(255, 255, 255, 0.78);
  }

  .profile__kpi strong {
    display: block;
    margin-top: 3px;
    font-size: 16px;
    font-weight: 600;
    white-space: nowrap;
  }

  .profile__glow {
    display: none;
  }

  .profile__crop,
  .profile__verified,
  .profile__batch,
  .profile__code,
  .profile__copy {
    font-size: 13px;
  }

  .profile__code strong {
    font-size: 15px;
  }

  .content {
    flex: 1;
    min-height: 0;
    display: grid;
    grid-template-columns: 1fr 1.12fr 0.95fr;
    gap: 16px;
    align-items: stretch;
    width: 100%;
    max-width: 1400px;
    margin: 0 auto;
    padding: 16px 32px 14px;
    overflow-y: auto;
    scrollbar-width: none;
  }

  .content::-webkit-scrollbar {
    display: none;
  }

  /* 三栏各自独立纵向堆叠，卡片之间间距一致，不再被共享网格行拉开 */
  .content__col {
    display: flex;
    flex-direction: column;
    gap: 14px;
    min-width: 0;
    min-height: 0;
  }

  .content__col > * {
    margin-bottom: 0;
  }

  /* 每栏末张卡片撑满剩余高度，三栏上下边对齐 */
  .content__col--left .card--env,
  .content__col--main .card--timeline,
  .content__col--side .card--company {
    flex: 1;
    min-height: 0;
  }

  .page-foot {
    display: none;
  }

  .info-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 10px;
  }

  .env-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 10px;
  }

  .card {
    padding: 16px 18px;
    border-radius: 16px;
    border: 1px solid #e7f1ea;
    box-shadow: 0 6px 20px rgba(15, 42, 80, 0.05);
  }

  .card__head {
    margin-bottom: 12px;
    padding-bottom: 10px;
    border-bottom: 1px solid #f1f6f3;
  }

  .card__head h2 {
    gap: 8px;
    font-size: 15px;
    font-weight: 600;
    color: #16233a;
  }

  .card__head h2 :deep(.van-icon) {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 26px;
    height: 26px;
    font-size: 15px;
    color: #12a05a;
    background: #e8f7ef;
    border-radius: 8px;
  }

  .card__hint {
    padding: 2px 8px;
    font-size: 12px;
    color: #7d8ea6;
    background: #f4f8f6;
    border-radius: 999px;
  }

  .info-item {
    padding: 8px 10px;
    background: #f7fbf9;
    border: 1px solid #ecf4ef;
    border-radius: 10px;
  }

  .info-item__label {
    font-size: 12px;
    color: #8797ab;
  }

  .info-item__value {
    margin-top: 3px;
    font-size: 14px;
    font-weight: 600;
    color: #1d2c44;
  }

  .env-item {
    padding: 9px 11px;
    border: 1px solid #ecf4ef;
    border-left: 3px solid var(--metric-color);
    border-radius: 10px;
    background: linear-gradient(180deg, #f9fcfa, #ffffff);
  }

  .env-item__top {
    font-size: 12px;
    color: #6d7f96;
  }

  .env-item strong {
    margin-top: 2px;
    font-size: 21px;
    color: #10345c;
  }

  .env-item__range {
    font-size: 11.5px;
    color: #8b9aae;
  }

  .env-note {
    margin-top: 10px;
    font-size: 11.5px;
    color: #93a2b5;
  }

  .timeline :deep(.van-steps) {
    padding: 0;
    background: transparent;
  }

  .timeline :deep(.van-step) {
    padding-bottom: 16px;
  }

  .timeline :deep(.van-step:last-child) {
    padding-bottom: 0;
  }

  .timeline__title h3 {
    font-size: 14px;
    color: #16233a;
  }

  .timeline__title span {
    padding: 2px 8px;
    font-size: 11.5px;
    color: #0f8a4c;
    background: #eaf8f1;
    border-radius: 999px;
  }

  .timeline__operator {
    margin-top: 2px;
    font-size: 11.5px;
    color: #93a2b5;
  }

  .timeline__desc {
    display: -webkit-box;
    margin-top: 4px;
    font-size: 12.5px;
    line-height: 1.55;
    color: #55677f;
    -webkit-line-clamp: 2;
    line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }

  .report-card {
    padding: 14px 16px;
    border: 1px solid #d9efe2;
    border-radius: 16px;
    background: linear-gradient(120deg, #effbf4 0%, #ffffff 72%);
    box-shadow: 0 6px 18px rgba(18, 160, 90, 0.08);
    transition: transform 0.18s ease, box-shadow 0.18s ease;
  }

  .report-card:hover {
    transform: translateY(-2px);
    box-shadow: 0 10px 24px rgba(18, 160, 90, 0.14);
  }

  .report-card__icon {
    width: 42px;
    height: 42px;
    font-size: 20px;
  }

  .report-card__text h3 {
    font-size: 15px;
    color: #16233a;
  }

  .report-card__sub {
    margin-top: 2px;
    font-size: 12px;
    color: #7d8ea6;
  }

  .cert-list {
    gap: 8px;
  }

  .cert-item {
    padding: 4px 10px;
    font-size: 12px;
    border-radius: 999px;
  }

  .company-row {
    padding: 7px 0;
    border-bottom: 1px dashed #eef4f0;
  }

  .company-row:last-child {
    border-bottom: none;
  }

  .company-row span {
    width: 5.5rem;
    font-size: 12px;
    color: #8797ab;
  }

  .company-row strong {
    font-weight: 500;
    font-size: 13px;
    color: #2c3c55;
  }

  .status-tag {
    font-size: 12px;
  }

  .actions {
    position: static;
    flex: 0 0 auto;
    transform: none;
    width: 100%;
    max-width: none;
    justify-content: center;
    padding: 10px 32px;
    border-top: 1px solid #e6f2ea;
    backdrop-filter: none;
  }

  .actions :deep(.van-button) {
    flex: 0 1 300px;
    width: auto;
  }
}
</style>
