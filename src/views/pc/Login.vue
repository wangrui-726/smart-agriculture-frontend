<template>
  <div class="login-page">
    <div class="login-page__bg">
      <span class="orb orb--blue"></span>
      <span class="orb orb--green"></span>
      <span class="grid-mask"></span>
    </div>

    <section class="login-brand">
      <div class="brand-line">
        <div class="brand-mark">
          <svg viewBox="0 0 32 32" width="24" height="24" aria-hidden="true">
            <path d="M16 29V15" stroke="#fff" stroke-width="2.4" stroke-linecap="round" />
            <path d="M16 19c-5 0-8-3-8-8 5 0 8 3 8 8Z" fill="#9ff0c4" />
            <path d="M16 15c0-5 3-8 8-8 0 5-3 8-8 8Z" fill="#bfe6ff" />
          </svg>
        </div>
        <span>智慧农业综合管理平台</span>
      </div>

      <h1>一屏掌控园区<br />让每一亩土地都有数据</h1>
      <p class="brand-sub">IoT 实时监测 · 农事闭环 · 一物一码溯源 · GIS 可视化</p>

      <ul class="brand-features">
        <li>
          <el-icon><Monitor /></el-icon>
          <div><b>物联网监控</b><span>环境波动、阈值联动、远程启停</span></div>
        </li>
        <li>
          <el-icon><Tickets /></el-icon>
          <div><b>农事生产闭环</b><span>计划排期、工单派发、移动打卡</span></div>
        </li>
        <li>
          <el-icon><Postcard /></el-icon>
          <div><b>全链溯源</b><span>采收批次、一物一码、消费者验真</span></div>
        </li>
      </ul>

      <div class="brand-foot">项目编号 SX-JK-2026-11-02 · 纯前端 Mock 演示环境</div>
    </section>

    <section class="login-panel">
      <div class="login-card">
        <div class="login-card__head">
          <h2>欢迎登录</h2>
          <p>请选择租户并使用演示账号进入平台</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large" @submit.prevent>
          <el-form-item label="所属租户" prop="tenantId">
            <el-select v-model="form.tenantId" placeholder="请选择租户" style="width: 100%">
              <el-option
                v-for="tenant in tenantStore.activeTenants"
                :key="tenant.id"
                :label="tenant.name"
                :value="tenant.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="账号" prop="username">
            <el-input v-model="form.username" placeholder="请输入账号" :prefix-icon="User" clearable />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              show-password
              placeholder="请输入密码"
              :prefix-icon="Lock"
              @keyup.enter="handleLogin"
            />
          </el-form-item>

          <el-form-item label="验证码" prop="captcha">
            <div class="captcha-row">
              <el-input v-model="form.captcha" placeholder="请输入验证码" :prefix-icon="Key" maxlength="4" />
              <button class="captcha-code" type="button" title="点击刷新验证码" @click="refreshCaptcha">
                {{ captchaCode }}
                <el-icon><RefreshRight /></el-icon>
              </button>
            </div>
          </el-form-item>

          <div class="login-options">
            <el-checkbox v-model="remember">记住账号</el-checkbox>
            <el-link type="primary" underline="never" @click="handleForget">忘记密码？</el-link>
          </div>

          <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin">
            登 录
          </el-button>

          <el-button class="mobile-entry-btn" :icon="Cellphone" @click="openMobileLogin">
            农户移动端登录入口
          </el-button>
        </el-form>

        <div class="demo-tip">
          <div class="demo-tip__title">
            <el-icon><InfoFilled /></el-icon>演示账号
            <el-link
              class="demo-tip__toggle"
              type="primary"
              :underline="false"
              @click="showAllAccounts = !showAllAccounts"
            >
              {{ showAllAccounts ? '收起' : '更多角色' }}
            </el-link>
          </div>
          <div class="demo-tip__row"><span>超级管理员</span><b>admin / 123456</b></div>
          <template v-if="showAllAccounts">
            <div class="demo-tip__row"><span>园区管理员</span><b>manager / 123456</b></div>
            <div class="demo-tip__row"><span>运维人员</span><b>operator / 123456</b></div>
            <div class="demo-tip__row"><span>监管人员</span><b>regulator / 123456</b></div>
            <div class="demo-tip__row"><span>农户（移动端）</span><b>worker / 123456</b></div>
          </template>
        </div>
      </div>
    </section>

    <el-dialog
      v-model="resetVisible"
      title="重置密码"
      width="440px"
      :close-on-click-modal="false"
      @closed="handleResetClosed"
    >
      <el-form ref="resetFormRef" :model="resetForm" :rules="resetRules" label-position="top">
        <el-form-item label="账号" prop="username">
          <el-input
            v-model="resetForm.username"
            placeholder="请输入需要重置的账号"
            :prefix-icon="User"
            clearable
          />
        </el-form-item>
        <el-form-item label="绑定手机号" prop="phone">
          <el-input
            v-model="resetForm.phone"
            placeholder="请输入账号绑定的手机号"
            :prefix-icon="Iphone"
            maxlength="11"
            clearable
          />
        </el-form-item>
        <el-form-item label="短信验证码" prop="code">
          <div class="captcha-row">
            <el-input
              v-model="resetForm.code"
              placeholder="请输入 6 位验证码"
              :prefix-icon="Key"
              maxlength="6"
            />
            <el-button class="reset-code-btn" :disabled="countdown > 0" @click="sendResetCode">
              {{ countdown > 0 ? `${countdown}s 后重发` : '获取验证码' }}
            </el-button>
          </div>
        </el-form-item>
        <el-form-item label="新密码" prop="password">
          <el-input
            v-model="resetForm.password"
            type="password"
            show-password
            placeholder="请输入新密码（至少 6 位）"
            :prefix-icon="Lock"
          />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirm">
          <el-input
            v-model="resetForm.confirm"
            type="password"
            show-password
            placeholder="请再次输入新密码"
            :prefix-icon="Lock"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="resetVisible = false">取消</el-button>
        <el-button type="primary" :loading="resetLoading" @click="handleReset">确认重置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Key, Iphone, RefreshRight, Monitor, Tickets, Postcard, InfoFilled, Cellphone } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { useTenantStore } from '@/stores/tenant'
import { setTenantId } from '@/utils/tenant'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const tenantStore = useTenantStore()

const formRef = ref(null)
const loading = ref(false)
const remember = ref(!!localStorage.getItem('farm_login_username'))
const captchaCode = ref('')
const showAllAccounts = ref(false)

const form = reactive({
  tenantId: tenantStore.tenantId || 'tenant001',
  username: localStorage.getItem('farm_login_username') || 'admin',
  password: '123456',
  captcha: ''
})

function refreshCaptcha() {
  const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789'
  captchaCode.value = Array.from({ length: 4 }, () => chars[Math.floor(Math.random() * chars.length)]).join('')
  form.captcha = ''
}

function validateCaptcha(rule, value, callback) {
  if (!value) {
    callback(new Error('请输入图形验证码'))
    return
  }
  if (value.trim().toUpperCase() !== captchaCode.value) {
    callback(new Error('图形验证码不正确'))
    return
  }
  callback()
}

const rules = {
  tenantId: [{ required: true, message: '请选择所属租户', trigger: 'change' }],
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少 6 位', trigger: 'blur' }
  ],
  captcha: [{ validator: validateCaptcha, trigger: 'blur' }]
}

onMounted(async () => {
  refreshCaptcha()
  try {
    await tenantStore.loadTenants()
    // 租户回退（如缓存的是已停用租户）后同步到表单，保证下拉框有正确选中项
    form.tenantId = tenantStore.tenantId
  } catch {
    // 租户加载失败时保持默认租户，登录时由接口提示
  }
})

async function handleLogin() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  loading.value = true
  try {
    setTenantId(form.tenantId)
    await userStore.login({ ...form })
    if (remember.value) {
      localStorage.setItem('farm_login_username', form.username)
    } else {
      localStorage.removeItem('farm_login_username')
    }
    ElMessage.success('登录成功')
    const role = userStore.roles[0]
    const homeByRole = {
      admin: '/dashboard',
      manager: '/dashboard',
      operator: '/iot/alarm',
      worker: '/m/dashboard',
      regulator: '/trace/report'
    }
    const redirect =
      typeof route.query.redirect === 'string'
        ? route.query.redirect
        : homeByRole[role] || '/dashboard'
    router.replace(redirect)
  } catch {
    refreshCaptcha()
    // 错误提示已由 Axios 拦截器统一处理
  } finally {
    loading.value = false
  }
}

function openMobileLogin() {
  window.open('/m/login', '_blank')
}

function handleForget() {
  resetForm.username = form.username || ''
  resetVisible.value = true
}

// 重置密码（Mock 流程：验证码直接通过消息回显，便于演示）
const resetVisible = ref(false)
const resetLoading = ref(false)
const resetFormRef = ref(null)
const resetCode = ref('')
const countdown = ref(0)
let countdownTimer = null

const resetForm = reactive({ username: '', phone: '', code: '', password: '', confirm: '' })

function validateResetConfirm(rule, value, callback) {
  if (!value) {
    callback(new Error('请再次输入新密码'))
    return
  }
  if (value !== resetForm.password) {
    callback(new Error('两次输入的密码不一致'))
    return
  }
  callback()
}

const resetRules = {
  username: [{ required: true, message: '请输入需要重置的账号', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入绑定手机号', trigger: 'blur' },
    { pattern: /^1\d{10}$/, message: '请输入 11 位手机号', trigger: 'blur' }
  ],
  code: [{ required: true, message: '请输入短信验证码', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码至少 6 位', trigger: 'blur' }
  ],
  confirm: [{ validator: validateResetConfirm, trigger: 'blur' }]
}

async function sendResetCode() {
  try {
    await resetFormRef.value.validateField(['username', 'phone'])
  } catch {
    return
  }
  resetCode.value = String(Math.floor(100000 + Math.random() * 900000))
  ElMessage.success(
    `验证码已发送至尾号 ${resetForm.phone.slice(-4)} 的手机（演示码：${resetCode.value}）`
  )
  countdown.value = 60
  clearInterval(countdownTimer)
  countdownTimer = setInterval(() => {
    countdown.value -= 1
    if (countdown.value <= 0) {
      clearInterval(countdownTimer)
      countdownTimer = null
    }
  }, 1000)
}

function handleReset() {
  resetFormRef.value.validate().then((valid) => {
    if (!valid) return
    if (!resetCode.value) {
      ElMessage.warning('请先获取短信验证码')
      return
    }
    if (resetForm.code.trim() !== resetCode.value) {
      ElMessage.error('短信验证码不正确，请检查后重试')
      return
    }
    resetLoading.value = true
    setTimeout(() => {
      resetLoading.value = false
      resetVisible.value = false
      form.username = resetForm.username
      form.password = ''
      refreshCaptcha()
      ElMessage.success('密码重置成功，请使用新密码登录')
    }, 500)
  }).catch(() => {})
}

function handleResetClosed() {
  resetFormRef.value?.resetFields()
  resetCode.value = ''
  countdown.value = 0
  clearInterval(countdownTimer)
  countdownTimer = null
}

onBeforeUnmount(() => clearInterval(countdownTimer))
</script>

<style scoped>
.login-page {
  position: relative;
  display: flex;
  min-height: 100vh;
  overflow: hidden;
  background: linear-gradient(120deg, #0b2149 0%, #10376b 42%, #0d4a54 100%);
}

.login-page__bg {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(10px);
  opacity: 0.5;
}

.orb--blue {
  width: 520px;
  height: 520px;
  top: -160px;
  left: -120px;
  background: radial-gradient(circle, rgba(31, 111, 235, 0.65), transparent 68%);
}

.orb--green {
  width: 460px;
  height: 460px;
  right: -140px;
  bottom: -120px;
  background: radial-gradient(circle, rgba(22, 167, 92, 0.55), transparent 68%);
}

.grid-mask {
  position: absolute;
  inset: 0;
  background-image: linear-gradient(rgba(255, 255, 255, 0.045) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.045) 1px, transparent 1px);
  background-size: 52px 52px;
  mask-image: radial-gradient(circle at 30% 40%, #000 0%, transparent 78%);
}

.login-brand {
  position: relative;
  z-index: 1;
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 8vh 6vw;
  color: #ffffff;
  max-width: 720px;
}

.brand-line {
  display: flex;
  align-items: center;
  gap: 14px;
  font-size: 23px;
  letter-spacing: 2px;
  color: #d6e6ff;
}

.brand-mark {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 54px;
  height: 54px;
  border-radius: 14px;
  background: linear-gradient(135deg, #16a75c, #17b8c9);
  box-shadow: 0 8px 20px rgba(22, 167, 92, 0.45);
}

.login-brand h1 {
  margin: 34px 0 18px;
  font-size: 63px;
  line-height: 1.35;
  letter-spacing: 2px;
  font-weight: 700;
}

.brand-sub {
  margin: 0 0 42px;
  font-size: 22px;
  color: #9db9e0;
  letter-spacing: 1px;
}

.brand-features {
  display: flex;
  flex-direction: column;
  gap: 22px;
  margin: 0;
  padding: 0;
  list-style: none;
}

.brand-features li {
  display: flex;
  align-items: center;
  gap: 16px;
}

.brand-features .el-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 50px;
  height: 50px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.16);
  color: #8fe0b4;
  font-size: 25px;
  flex-shrink: 0;
}

.brand-features b {
  display: block;
  font-size: 23px;
  color: #ffffff;
}

.brand-features span {
  font-size: 19px;
  color: #93aed4;
}

.brand-foot {
  margin-top: 46px;
  font-size: 19px;
  color: #7d95ba;
  letter-spacing: 0.5px;
}

.login-panel {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 1;
  min-width: 0;
  padding: 40px 5vw;
}

.login-card {
  width: 100%;
  max-width: 620px;
  padding: 48px 50px 40px;
  background: rgba(255, 255, 255, 0.97);
  border-radius: 18px;
  box-shadow: 0 24px 60px rgba(4, 18, 42, 0.35);
}

.login-card__head h2 {
  margin: 0;
  font-size: 37px;
  color: var(--text-primary);
  letter-spacing: 1px;
}

.login-card__head p {
  margin: 10px 0 28px;
  font-size: 21px;
  color: var(--text-muted);
}

/* 卡片内表单控件整体加大 */
.login-card :deep(.el-form-item__label) {
  font-size: 19px;
}

.login-card :deep(.el-input),
.login-card :deep(.el-select) {
  font-size: 20px;
}

.login-card :deep(.el-input--large .el-input__inner) {
  height: 46px;
}

.login-card :deep(.el-select__wrapper) {
  min-height: 46px;
}

.login-card :deep(.el-checkbox__label),
.login-card :deep(.el-link) {
  font-size: 19px;
}

.login-options {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: -4px 0 18px;
}

.captcha-row {
  display: flex;
  gap: 10px;
  width: 100%;
}

.captcha-code {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  min-width: 124px;
  height: 48px;
  border: 1px solid var(--border-color);
  border-radius: 6px;
  background: repeating-linear-gradient(135deg, #f0f6ff, #f0f6ff 6px, #eef9f1 6px, #eef9f1 12px);
  color: var(--brand-primary);
  font-size: 22px;
  font-weight: 700;
  letter-spacing: 3px;
  cursor: pointer;
}

.captcha-code:hover {
  border-color: var(--brand-primary);
}

.reset-code-btn {
  min-width: 116px;
  flex-shrink: 0;
}

.login-btn {
  width: 100%;
  height: 60px;
  font-size: 24px;
  letter-spacing: 6px;
  background: linear-gradient(90deg, #16a75c, #17b8c9);
  border: none;
  box-shadow: 0 8px 18px rgba(22, 167, 92, 0.28);
}

.login-btn:hover {
  background: linear-gradient(90deg, #34c77b, #17b8c9);
}

/* 移动端登录入口：与主按钮形成主次层级 */
.mobile-entry-btn {
  width: 100%;
  height: 48px;
  margin: 12px 0 0;
  font-size: 18px;
  color: #0f8a6a;
  border: 1px solid #bfe6d5;
  border-radius: 10px;
  background: linear-gradient(135deg, #f2fbf7, #eff6ff);
}

.mobile-entry-btn:hover {
  color: #16a75c;
  border-color: #16a75c;
  background: linear-gradient(135deg, #eaf9f1, #e8f2ff);
}

.demo-tip {
  margin-top: 24px;
  padding: 16px 18px;
  background: #f5f9ff;
  border: 1px dashed #cddffd;
  border-radius: 10px;
  font-size: 19px;
  color: var(--text-secondary);
}

.demo-tip__title {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 8px;
  font-size: 20px;
  font-weight: 600;
  color: var(--brand-primary);
}

.demo-tip__toggle {
  margin-left: auto;
  font-size: 18px;
}

.demo-tip__row {
  display: flex;
  justify-content: space-between;
  padding: 5px 0;
}

.demo-tip__row b {
  color: var(--text-primary);
  font-weight: 600;
}

@media (max-width: 1080px) {
  .login-brand {
    padding: 6vh 4vw;
  }

  .login-brand h1 {
    font-size: 47px;
  }
}

@media (max-width: 860px) {
  .login-brand {
    display: none;
  }

  .login-panel {
    padding: 24px 18px;
  }

  .login-card {
    padding: 26px 22px 22px;
  }
}
</style>
