<template>
  <div class="verify-page">
    <van-nav-bar title="防伪验证" left-text="返回" left-arrow fixed placeholder @click-left="goBack" />

    <van-skeleton v-if="loading" class="page-skeleton" title :row="8" />

    <van-empty v-else-if="error" image="search" :description="error">
      <div class="empty-actions">
        <van-button round type="primary" size="small" @click="load">重新查询</van-button>
        <van-button round plain size="small" @click="goBack">返回首页</van-button>
      </div>
    </van-empty>

    <template v-else>
      <section class="hero">
        <div class="hero__ring"></div>
        <span class="hero__shield"><van-icon name="shield-o" /></span>
        <h1>防伪验证</h1>
        <p>输入包装喷码区的防伪码，验证产品是否为正品</p>
        <div class="hero__code">
          <span>溯源码</span>
          <strong>{{ info.code }}</strong>
        </div>
      </section>

      <div class="content">
        <section class="form-card">
          <div class="form-card__head">
            <h2>输入防伪码</h2>
          </div>
          <van-field
            v-model="verifyCode"
            class="verify-field"
            placeholder="如 VF-8K2-9P3Q"
            maxlength="16"
            clearable
            @keyup.enter="handleSubmit"
          >
            <template #left-icon>
              <van-icon name="qr" />
            </template>
          </van-field>
          <p class="form-card__tip">防伪码位于产品包装封口处，刮开涂层即可查看，不区分大小写。</p>
          <van-button
            block
            round
            type="primary"
            class="submit-btn"
            :loading="verifying"
            loading-text="校验中..."
            @click="handleSubmit"
          >
            立即验证
          </van-button>
        </section>

        <section v-if="result" :class="['result-card', result.valid ? 'is-valid' : 'is-invalid']">
          <span class="result-card__icon">
            <van-icon :name="result.valid ? 'success' : 'warning'" />
          </span>
          <div class="result-card__body">
            <h2>{{ result.valid ? '验证通过 · 正品' : '验证未通过' }}</h2>
            <p>{{ result.message }}</p>
            <div v-if="result.valid" class="result-card__meta">
              <span>{{ info.crop }} · {{ info.batchNo }}</span>
              <span>累计查询 {{ result.scanCount }} 次</span>
            </div>
            <div v-else class="result-card__meta">
              <span>请核对包装防伪码后重新输入</span>
            </div>
          </div>
        </section>

        <section class="card">
          <div class="card__head">
            <h2><van-icon name="eye-o" /> 查询信息</h2>
            <span class="card__hint">{{ info.crop }} · {{ info.batchNo }}</span>
          </div>
          <div class="scan-grid">
            <div class="scan-item">
              <strong>{{ info.scanCount }}</strong>
              <span>累计扫码次数</span>
            </div>
            <div class="scan-item">
              <strong>{{ info.conclusionText }}</strong>
              <span>检测结论</span>
            </div>
          </div>
          <div class="scan-row">
            <span>首次查询时间</span>
            <strong>{{ info.firstScanAt }}</strong>
          </div>
          <div class="scan-row">
            <span>最近查询时间</span>
            <strong>{{ info.lastScanAt }}</strong>
          </div>
          <p class="scan-note">若首次查询时间明显早于您的购买时间，请谨慎判断并联系生产企业核实。</p>
        </section>

        <section class="card">
          <div class="card__head">
            <h2><van-icon name="records" /> 最近查询记录</h2>
            <span class="card__hint">仅展示最近 4 条</span>
          </div>
          <div class="record-list">
            <div
              v-for="(record, index) in info.records.slice(0, 4)"
              :key="`${record.time}-${index}`"
              class="record"
            >
              <span class="record__dot"></span>
              <div class="record__main">
                <span class="record__city">{{ record.city }} · {{ record.channel }}</span>
                <span class="record__time">{{ record.time }}</span>
              </div>
              <span class="record__tag">通过</span>
            </div>
          </div>
        </section>

        <section class="card tips">
          <div class="card__head">
            <h2><van-icon name="info-o" /> 验证说明</h2>
          </div>
          <ul class="tip-list">
            <li>同一防伪码可被多次查询，首次查询时间可作为正品参考依据。</li>
            <li>若提示防伪码不匹配，请检查涂层是否完整、输入是否存在错漏。</li>
            <li>溯源档案与检测报告均由生产企业录入并经平台备案，可放心查看。</li>
          </ul>
        </section>

        <p class="page-foot">防伪验证服务由智慧农业综合管理平台提供</p>
      </div>

      <footer class="actions">
        <van-button block round plain type="primary" icon="records" @click="goDetail">
          产品档案
        </van-button>
        <van-button block round type="primary" icon="certificate" @click="goReport">
          检测报告
        </van-button>
      </footer>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import {
  DEFAULT_TRACE_CODE,
  getH5TraceVerify,
  submitH5TraceVerify
} from '@/api/h5'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const error = ref('')
const info = ref(null)
const verifyCode = ref('')
const verifying = ref(false)
const result = ref(null)

const currentCode = computed(() => String(route.query.code || DEFAULT_TRACE_CODE).toUpperCase())

async function load() {
  loading.value = true
  error.value = ''
  result.value = null
  try {
    info.value = await getH5TraceVerify(currentCode.value)
  } catch (err) {
    info.value = null
    error.value = err.message || '未查询到该溯源码的防伪信息'
  } finally {
    loading.value = false
  }
}

async function handleSubmit() {
  // 防止回车与按钮同时触发重复校验
  if (verifying.value) return
  const code = verifyCode.value.trim().toUpperCase()
  if (!code) {
    showToast('请输入防伪码')
    return
  }
  verifying.value = true
  try {
    const data = await submitH5TraceVerify({ code: currentCode.value, verifyCode: code })
    result.value = data
    if (data.valid) {
      info.value.scanCount = data.scanCount
      info.value.lastScanAt = data.lastScanAt
      info.value.records = data.records
      showToast({ message: '验证通过，该产品为正品', position: 'bottom' })
    } else {
      showToast({ message: data.message, position: 'bottom' })
    }
  } catch (err) {
    showToast(err.message || '验证失败，请稍后重试')
  } finally {
    verifying.value = false
  }
}

function goBack() {
  router.push('/h5/trace/start')
}

function goDetail() {
  router.push({ path: '/h5/trace/detail', query: { code: currentCode.value } })
}

function goReport() {
  router.push({ path: '/h5/trace/report', query: { code: currentCode.value } })
}

onMounted(load)
</script>

<style scoped>
.verify-page {
  width: 100%;
  min-height: 100vh;
  overflow-x: hidden;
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

.hero {
  position: relative;
  padding: 1.2rem 1.25rem 1.5rem;
  overflow: hidden;
  text-align: center;
  color: #ffffff;
  background:
    radial-gradient(circle at 20% 12%, rgba(255, 255, 255, 0.22), transparent 42%),
    linear-gradient(150deg, #0d7a43 0%, #16a75c 58%, #34c77b 100%);
  border-bottom-left-radius: 1.5rem;
  border-bottom-right-radius: 1.5rem;
}

.hero__ring {
  position: absolute;
  right: -2.2rem;
  bottom: -3.5rem;
  width: 9rem;
  height: 9rem;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
}

.hero__shield {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 3.4rem;
  height: 3.4rem;
  font-size: 1.8rem;
  color: #0f8a4c;
  background: #ffffff;
  border-radius: 50%;
  box-shadow: 0 8px 20px rgba(6, 66, 34, 0.2);
}

.hero h1 {
  margin: 0.7rem 0 0.2rem;
  font-size: 1.4rem;
  font-weight: 700;
  letter-spacing: 0.08em;
}

.hero p {
  margin: 0;
  font-size: 0.78rem;
  line-height: 1.5;
  color: rgba(255, 255, 255, 0.88);
}

.hero__code {
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
  margin-top: 0.85rem;
  padding: 0.35rem 0.7rem;
  font-size: 0.75rem;
  background: rgba(255, 255, 255, 0.16);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 999px;
}

.hero__code span {
  color: rgba(255, 255, 255, 0.78);
}

.hero__code strong {
  font-family: ui-monospace, Consolas, monospace;
  font-size: 0.82rem;
  letter-spacing: 0.04em;
}

.content {
  padding: 0.85rem 1rem 1rem;
}

.form-card {
  padding: 14px;
  background: #ffffff;
  border: 1px solid #e6f2ea;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(15, 42, 80, 0.06);
}

.form-card__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.5rem;
}

.form-card__head h2 {
  margin: 0;
  font-size: 1rem;
  font-weight: 600;
}

.form-card__fill {
  padding: 0.15rem 0.5rem;
  font-size: 0.75rem;
  color: #16a75c;
  background: #f0faf4;
  border: 1px solid #dcf2e4;
  border-radius: 999px;
}

.verify-field {
  margin-top: 0.7rem;
  padding: 0.3rem 0.7rem;
  background: #f7fbf8;
  border: 1px solid #dceee3;
  border-radius: 0.6rem;
}

.verify-field :deep(.van-field__left-icon) {
  color: #16a75c;
}

.form-card__tip {
  margin: 0.5rem 0 0.7rem;
  font-size: 0.75rem;
  line-height: 1.6;
  color: #64748b;
}

.submit-btn {
  font-weight: 600;
  box-shadow: 0 8px 18px rgba(22, 167, 92, 0.22);
}

.result-card {
  display: flex;
  gap: 0.7rem;
  margin-top: 14px;
  padding: 14px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(15, 42, 80, 0.06);
}

.result-card.is-valid {
  background: linear-gradient(135deg, #f0faf4, #ffffff);
  border: 1px solid #d4efdf;
}

.result-card.is-invalid {
  background: linear-gradient(135deg, #fdf3f3, #ffffff);
  border: 1px solid #f6dada;
}

.result-card__icon {
  flex: 0 0 auto;
  width: 2.4rem;
  height: 2.4rem;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.4rem;
  border-radius: 50%;
  background: #ffffff;
}

.result-card.is-valid .result-card__icon {
  color: #16a75c;
}

.result-card.is-invalid .result-card__icon {
  color: #e5484d;
}

.result-card__body {
  flex: 1;
  min-width: 0;
}

.result-card__body h2 {
  margin: 0;
  font-size: 1rem;
  font-weight: 600;
}

.result-card.is-valid .result-card__body h2 {
  color: #0f8a4c;
}

.result-card.is-invalid .result-card__body h2 {
  color: #c2333a;
}

.result-card__body p {
  margin: 0.25rem 0 0;
  font-size: 0.8125rem;
  line-height: 1.6;
  color: #5a6b85;
}

.result-card__meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 0.35rem 0.75rem;
  margin-top: 0.45rem;
  font-size: 0.75rem;
  color: #64748b;
}

.result-card__meta button {
  padding: 0.15rem 0.45rem;
  font-size: 0.75rem;
  color: #16a75c;
  background: #ffffff;
  border: 1px solid #d4efdf;
  border-radius: 999px;
}

.card {
  position: relative;
  margin-top: 14px;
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
  margin-bottom: 0.65rem;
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

.scan-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0.6rem;
  margin-bottom: 0.55rem;
}

.scan-item {
  padding: 0.6rem;
  background: #f8fbf9;
  border-radius: 0.55rem;
}

.scan-item strong {
  display: block;
  font-size: 1.35rem;
  font-weight: 700;
  color: #0f8a4c;
}

.scan-item span {
  font-size: 0.75rem;
  color: #64748b;
}

.scan-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.5rem;
  padding: 0.5rem 0;
  border-bottom: 1px dashed #eef3f9;
}

.scan-row span {
  font-size: 0.75rem;
  color: #64748b;
}

.scan-row strong {
  font-size: 0.8125rem;
  font-weight: 500;
  color: #3d4d66;
}

.scan-row:last-of-type {
  border-bottom: none;
}

.scan-note {
  margin: 0.35rem 0 0;
  font-size: 0.75rem;
  line-height: 1.6;
  color: #8494a9;
}

.record-list {
  display: flex;
  flex-direction: column;
  gap: 0.65rem;
}

.record {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.record__dot {
  flex: 0 0 auto;
  width: 0.42rem;
  height: 0.42rem;
  background: #16a75c;
  border-radius: 50%;
  box-shadow: 0 0 0 3px rgba(22, 167, 92, 0.12);
}

.record__main {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.5rem;
  min-width: 0;
}

.record__city {
  font-size: 0.8125rem;
  color: #3d4d66;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.record__time {
  flex: 0 0 auto;
  font-size: 0.75rem;
  color: #8494a9;
}

.record__tag {
  flex: 0 0 auto;
  padding: 0.08rem 0.35rem;
  font-size: 0.75rem;
  color: #0f8a4c;
  background: #e7f7ed;
  border-radius: 0.25rem;
}

.tip-list {
  margin: 0;
  padding: 0;
  list-style: none;
}

.tip-list li {
  position: relative;
  padding-left: 0.75rem;
  margin-bottom: 0.4rem;
  font-size: 0.8125rem;
  line-height: 1.6;
  color: #5a6b85;
}

.tip-list li::before {
  content: "";
  position: absolute;
  top: 0.45rem;
  left: 0;
  width: 0.28rem;
  height: 0.28rem;
  background: #16a75c;
  border-radius: 50%;
}

.tip-list li:last-child {
  margin-bottom: 0;
}

.page-foot {
  margin: 0.85rem 0 1rem;
  text-align: center;
  font-size: 0.75rem;
  color: #8494a9;
}

.actions {
  position: sticky;
  bottom: 0;
  z-index: 3;
  display: flex;
  gap: 0.65rem;
  padding: 0.7rem 1rem calc(0.7rem + env(safe-area-inset-bottom));
  background: rgba(255, 255, 255, 0.94);
  border-top: 1px solid #e6f2ea;
  backdrop-filter: blur(8px);
}

/* PC 宽屏（≥768px）：验证表单类页面单列限宽 720px 居中 */
@media (min-width: 768px) {
  .hero {
    padding: 40px max(32px, calc((100% - 1200px) / 2)) 48px;
  }

  .hero h1 {
    font-size: 32px;
  }

  .hero p {
    font-size: 15px;
  }

  .hero__code {
    font-size: 13px;
  }

  .hero__code strong {
    font-size: 15px;
  }

  .content {
    max-width: 720px;
    margin: 0 auto;
    padding: 24px 32px 32px;
  }

  .form-card,
  .result-card,
  .card {
    padding: 20px;
  }

  .result-card,
  .card {
    margin-top: 24px;
  }

  .form-card__head h2,
  .card__head h2,
  .result-card__body h2 {
    font-size: 17px;
  }

  .form-card__tip,
  .form-card__fill,
  .card__hint,
  .result-card__meta,
  .result-card__meta button,
  .scan-item span,
  .scan-row span,
  .scan-note,
  .record__time,
  .record__tag,
  .page-foot {
    font-size: 13px;
  }

  .result-card__body p,
  .scan-row strong,
  .record__city,
  .tip-list li {
    font-size: 15px;
  }

  .scan-item strong {
    font-size: 22px;
  }

  .actions {
    justify-content: center;
    padding: 16px 32px;
  }

  .actions :deep(.van-button) {
    flex: 0 1 300px;
    width: auto;
  }
}
</style>
