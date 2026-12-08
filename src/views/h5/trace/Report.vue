<template>
  <div class="report-page">
    <van-nav-bar title="检测报告公示" left-text="返回" left-arrow fixed placeholder @click-left="goBack" />

    <van-skeleton v-if="loading" class="page-skeleton" title :row="10" />

    <van-empty v-else-if="error" image="search" :description="error">
      <div class="empty-actions">
        <van-button round type="primary" size="small" @click="load">重新查询</van-button>
        <van-button round plain size="small" @click="goBack">返回详情</van-button>
      </div>
    </van-empty>

    <template v-else>
      <div class="content">
        <article class="paper">
          <header class="paper__head">
            <span class="paper__org">{{ report.institution }}</span>
            <h1>农产品质量安全检测报告</h1>
            <p>Agricultural Product Quality Safety Test Report</p>
            <div class="paper__meta-line">
              <span>报告编号</span>
              <strong>{{ report.reportNo }}</strong>
            </div>
            <div :class="['seal', conclusionClass(report.conclusion)]">
              <span>检测专用章</span>
              <strong>{{ report.conclusionText }}</strong>
            </div>
          </header>

          <section class="paper__section">
            <div class="meta-grid">
              <div class="meta-item">
                <span>样品名称</span>
                <strong>{{ report.sampleName }}</strong>
              </div>
              <div class="meta-item">
                <span>样品编号</span>
                <strong>{{ report.sampleNo }}</strong>
              </div>
              <div class="meta-item">
                <span>检测机构</span>
                <strong>{{ report.institution }}</strong>
              </div>
              <div class="meta-item">
                <span>检测人员</span>
                <strong>{{ report.inspector }}</strong>
              </div>
              <div class="meta-item">
                <span>检测日期</span>
                <strong>{{ report.reportDate }}</strong>
              </div>
              <div class="meta-item">
                <span>检测依据</span>
                <strong>{{ report.standard }}</strong>
              </div>
              <div class="meta-item is-span">
                <span>产地信息</span>
                <strong>{{ report.origin }}</strong>
              </div>
            </div>
          </section>

          <section class="paper__section">
            <div class="section__head">
              <h2>检测项目与结果</h2>
              <span>
                {{ report.qualifiedCount }}/{{ report.totalCount }} 项符合限量
              </span>
            </div>
            <table class="report-table">
              <thead>
                <tr>
                  <th class="col-name">检测项目</th>
                  <th class="col-result">检测结果</th>
                  <th class="col-limit">限量值</th>
                  <th class="col-judge">判定</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="item in report.items" :key="item.name">
                  <td class="col-name">{{ item.name }}</td>
                  <td class="col-result">{{ item.result }} {{ item.unit }}</td>
                  <td class="col-limit">{{ item.limit }}</td>
                  <td class="col-judge">
                    <span :class="['judge', item.judge]">
                      {{ item.judge === 'qualified' ? '合格' : '不合格' }}
                    </span>
                  </td>
                </tr>
              </tbody>
            </table>
            <p class="table-note">注：检测结果单位为 mg/kg，限量值依据 GB 2763-2021 判定。</p>
          </section>

          <section class="paper__section">
            <div class="section__head">
              <h2>检测结论</h2>
            </div>
            <div :class="['conclusion', conclusionClass(report.conclusion)]">
              <div class="conclusion__icon">
                <van-icon
                  :name="
                    report.conclusion === 'qualified'
                      ? 'passed'
                      : report.conclusion === 'unqualified'
                        ? 'warning'
                        : 'clock-o'
                  "
                />
              </div>
              <div>
                <h3>{{ report.conclusionText }}</h3>
                <p>{{ report.conclusionNote }}</p>
              </div>
            </div>
          </section>

          <section class="paper__section">
            <div class="section__head">
              <h2>报告说明</h2>
            </div>
            <ul class="note-list">
              <li v-for="(note, index) in report.notes" :key="note">
                <span>{{ index + 1 }}</span>
                <p>{{ note }}</p>
              </li>
            </ul>
          </section>

          <footer class="paper__foot">
            <span>报告生成时间：{{ report.reportDate }} 16:30</span>
            <span>公示平台：智慧农业综合管理平台</span>
          </footer>
        </article>

        <p class="page-foot">本报告为电子公示版本，与纸质盖章报告具有同等效力。</p>
      </div>

      <footer class="actions">
        <van-button block round plain type="primary" icon="records" @click="goBack">
          返回详情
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
import { DEFAULT_TRACE_CODE, getH5TraceReport } from '@/api/h5'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const error = ref('')
const report = ref(null)

const currentCode = computed(() => String(route.query.code || DEFAULT_TRACE_CODE).toUpperCase())

function conclusionClass(value) {
  if (value === 'qualified') return 'is-ok'
  if (value === 'unqualified') return 'is-bad'
  return 'is-pending'
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    report.value = await getH5TraceReport(currentCode.value)
  } catch (err) {
    report.value = null
    error.value = err.message || '未查询到该溯源码对应的检测报告'
  } finally {
    loading.value = false
  }
}

function goBack() {
  router.push({ path: '/h5/trace/detail', query: { code: currentCode.value } })
}

function goVerify() {
  router.push({ path: '/h5/trace/verify', query: { code: currentCode.value } })
}

onMounted(load)
</script>

<style scoped>
.report-page {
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

.content {
  padding: 0.85rem 1rem 1rem;
}

.paper {
  position: relative;
  padding: 14px;
  background: #ffffff;
  border: 1px solid #e6f2ea;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(15, 42, 80, 0.06);
}

.paper__head {
  position: relative;
  padding: 0 4.6rem 0.75rem 0;
  border-bottom: 2px solid #eaf5ee;
}

.paper__org {
  display: inline-block;
  margin-bottom: 0.35rem;
  font-size: 0.75rem;
  color: #16a75c;
  letter-spacing: 0.02em;
}

.paper__head h1 {
  margin: 0;
  font-size: 1.25rem;
  font-weight: 700;
  letter-spacing: 0.04em;
}

.paper__head p {
  margin: 0.2rem 0 0;
  font-size: 0.75rem;
  color: #8494a9;
  letter-spacing: 0.02em;
}

.paper__meta-line {
  display: flex;
  align-items: center;
  gap: 0.4rem;
  margin-top: 0.55rem;
  font-size: 0.8125rem;
}

.paper__meta-line span {
  color: #64748b;
}

.paper__meta-line strong {
  font-family: ui-monospace, Consolas, monospace;
  color: #3d4d66;
  letter-spacing: 0.02em;
}

.seal {
  position: absolute;
  top: 0.2rem;
  right: 0;
  width: 4.4rem;
  height: 4.4rem;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 0.1rem;
  border: 2px solid;
  border-radius: 50%;
  transform: rotate(-14deg);
  opacity: 0.88;
}

.seal::after {
  content: "";
  position: absolute;
  inset: 0.22rem;
  border: 1px dashed;
  border-radius: 50%;
  opacity: 0.7;
}

.seal span {
  font-size: 0.75rem;
  letter-spacing: 0.02em;
}

.seal strong {
  font-size: 0.85rem;
  font-weight: 700;
  letter-spacing: 0.06em;
}

.seal.is-ok {
  color: #16a75c;
}

.seal.is-bad {
  color: #e5484d;
}

.seal.is-pending {
  color: #f59e0b;
}

.paper__section {
  padding: 0.8rem 0 0;
}

.meta-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0.5rem;
}

.meta-item {
  display: flex;
  flex-direction: column;
  gap: 0.15rem;
  padding: 0.45rem 0.5rem;
  background: #f8fbf9;
  border-radius: 0.45rem;
}

.meta-item.is-span {
  grid-column: span 2;
}

.meta-item span {
  font-size: 0.75rem;
  color: #64748b;
}

.meta-item strong {
  font-family: ui-monospace, Consolas, monospace;
  font-size: 0.8125rem;
  font-weight: 500;
  line-height: 1.45;
  color: #3d4d66;
  word-break: break-all;
}

.section__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.5rem;
  margin-bottom: 0.45rem;
}

.section__head h2 {
  margin: 0;
  font-size: 1rem;
  font-weight: 600;
}

.section__head span {
  font-size: 0.75rem;
  color: #16a75c;
}

.report-table {
  width: 100%;
  table-layout: fixed;
  border-collapse: collapse;
  font-size: 0.8125rem;
}

.report-table th {
  padding: 0.4rem 0.3rem;
  font-weight: 500;
  color: #5a6b85;
  background: #f2f9f5;
  border-bottom: 1px solid #e2f0e8;
}

.report-table th:first-child {
  border-top-left-radius: 0.4rem;
}

.report-table th:last-child {
  border-top-right-radius: 0.4rem;
}

.report-table td {
  padding: 0.42rem 0.3rem;
  color: #3d4d66;
  border-bottom: 1px solid #f0f5f2;
  word-break: break-word;
}

.report-table tr:last-child td {
  border-bottom: none;
}

.col-name {
  width: 33%;
  text-align: left;
  padding-left: 0.45rem !important;
}

.col-result {
  width: 29%;
  text-align: center;
}

.col-limit {
  width: 22%;
  text-align: center;
  color: #64748b !important;
}

.col-judge {
  width: 16%;
  text-align: center;
}

.judge {
  display: inline-block;
  padding: 0.1rem 0.32rem;
  font-size: 0.75rem;
  border-radius: 0.25rem;
}

.judge.qualified {
  color: #0f8a4c;
  background: #e7f7ed;
}

.judge.unqualified {
  color: #c2333a;
  background: #fdecec;
}

.table-note {
  margin: 0.45rem 0 0;
  font-size: 0.75rem;
  line-height: 1.6;
  color: #8494a9;
}

.conclusion {
  display: flex;
  gap: 0.6rem;
  padding: 0.75rem;
  border-radius: 0.6rem;
}

.conclusion.is-ok {
  background: #f0faf4;
  border: 1px solid #d9f0e2;
}

.conclusion.is-bad {
  background: #fdf3f3;
  border: 1px solid #f8dcdc;
}

.conclusion.is-pending {
  background: #fffaf0;
  border: 1px solid #fbeccd;
}

.conclusion__icon {
  flex: 0 0 auto;
  width: 2rem;
  height: 2rem;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.2rem;
  border-radius: 50%;
  background: #ffffff;
}

.conclusion.is-ok .conclusion__icon {
  color: #16a75c;
}

.conclusion.is-bad .conclusion__icon {
  color: #e5484d;
}

.conclusion.is-pending .conclusion__icon {
  color: #f59e0b;
}

.conclusion h3 {
  margin: 0;
  font-size: 1rem;
  font-weight: 600;
}

.conclusion p {
  margin: 0.2rem 0 0;
  font-size: 0.8125rem;
  line-height: 1.6;
  color: #5a6b85;
}

.note-list {
  margin: 0;
  padding: 0;
  list-style: none;
}

.note-list li {
  display: flex;
  gap: 0.45rem;
  margin-bottom: 0.4rem;
}

.note-list li span {
  flex: 0 0 auto;
  width: 1.25rem;
  height: 1.25rem;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.75rem;
  color: #16a75c;
  background: #f0faf4;
  border-radius: 50%;
}

.note-list li p {
  margin: 0;
  font-size: 0.8125rem;
  line-height: 1.55;
  color: #5a6b85;
}

.paper__foot {
  display: flex;
  flex-direction: column;
  gap: 0.15rem;
  margin-top: 0.9rem;
  padding-top: 0.6rem;
  font-size: 0.75rem;
  color: #8494a9;
  border-top: 1px dashed #eaf5ee;
}

.page-foot {
  margin: 0.75rem 0 1rem;
  text-align: center;
  font-size: 0.75rem;
  line-height: 1.6;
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

/* PC 宽屏（≥768px）：报告纸卡限宽 1200px 居中，元信息三列栅格 */
@media (min-width: 768px) {
  .content {
    max-width: 1200px;
    margin: 0 auto;
    padding: 24px 32px 32px;
  }

  .paper {
    padding: 20px;
  }

  .paper__head {
    padding-right: 5.2rem;
  }

  .paper__head h1 {
    font-size: 24px;
  }

  .paper__org,
  .paper__head p,
  .section__head span,
  .meta-item span,
  .note-list li span,
  .judge,
  .table-note,
  .paper__foot,
  .page-foot {
    font-size: 13px;
  }

  .paper__meta-line,
  .meta-item strong,
  .conclusion p,
  .note-list li p {
    font-size: 15px;
  }

  .section__head h2 {
    font-size: 20px;
  }

  .conclusion h3 {
    font-size: 17px;
  }

  .seal span {
    font-size: 13px;
  }

  .seal strong {
    font-size: 15px;
  }

  .paper__section {
    padding-top: 28px;
  }

  .meta-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 16px;
    max-width: calc(100% - 160px);
  }

  .meta-item.is-span {
    grid-column: 1 / -1;
  }

  .report-table {
    font-size: 15px;
  }

  .report-table th,
  .report-table td {
    padding: 10px 8px;
  }

  .actions {
    width: min(1200px, 100vw);
    max-width: none;
    justify-content: center;
    padding: 16px 32px;
  }

  .actions :deep(.van-button) {
    flex: 0 1 300px;
    width: auto;
  }
}
</style>
