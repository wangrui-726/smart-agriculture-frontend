<script setup>
import { onBeforeUnmount, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { useUserStore } from '@/stores/user'
import { loginBySms } from '@/api/auth'

// 路由与用户状态
const router = useRouter()		// 页面路由，用于登录后的页面跳转
const userStore = useUserStore()		// 用户状态仓库，用于持久化登录状态

// 演示环境配置
const DEFAULT_ACCOUNT = 'worker'		// 农户演示账号
const DEFAULT_PASSWORD = '123456'		// 农户演示密码
const DEFAULT_TENANT_ID = 'tenant001'		// 演示账号所属租户
const MOBILE_DASHBOARD_PATH = '/m/dashboard'		// 移动端工作台路由
const PC_LOGIN_PATH = '/login'		// 电脑端登录页路由
const SMS_CODE = '123456'		// 短信演示验证码
const SMS_COUNTDOWN_SECONDS = 60		// 短信验证码重发等待秒数
const FINGERPRINT_DELAY = 1500		// 指纹验证演示延时，单位为毫秒
const ONE_SECOND_MS = 1000		// 一秒对应的毫秒数

// 登录交互状态
const loading = ref(false)		// 登录按钮加载状态
const loginMode = ref('password')		// 当前登录方式
const smsRemaining = ref(0)		// 短信验证码剩余重发秒数
let smsTimer = null		// 短信倒计时计时器引用

// 账号密码登录数据
const accountCredentials = reactive({
  account: DEFAULT_ACCOUNT,
  password: DEFAULT_PASSWORD,
  agree: true
})		// 账号密码表单，默认填入农户演示账号

// 短信验证码登录数据
const smsChallenge = reactive({
  phone: '',
  code: ''
})		// 短信验证表单，保存手机号和验证码

// 指纹验证状态
const fingerprintVisible = ref(false)		// 指纹验证弹窗显示状态
let fingerprintTimer = null		// 指纹验证演示计时器引用

/**
 * 校验用户协议后展示指纹弹窗，并在演示延时后完成登录
 */
const openFingerprint = () => {
  if (!accountCredentials.agree) {
    showToast('请先勾选并同意用户协议')
    return
  }

  fingerprintVisible.value = true
  // 演示环境在设定延时后自动完成指纹验证
  fingerprintTimer = setTimeout(async () => {
    fingerprintTimer = null
    try {
      await userStore.login({
        username: DEFAULT_ACCOUNT,
        password: DEFAULT_PASSWORD,
        tenantId: DEFAULT_TENANT_ID
      })
      fingerprintVisible.value = false
      completeLogin('指纹验证成功，已登录')
    } catch {
      // 错误提示已由请求拦截器统一处理
    }
  }, FINGERPRINT_DELAY)
}

/**
 * 指纹弹窗关闭时取消尚未执行的演示计时器
 */
const cancelFingerprint = () => {
  if (fingerprintTimer) {
    clearTimeout(fingerprintTimer)
    fingerprintTimer = null
  }
}

/**
 * 登录成功后提示并跳转工作台，登录态由用户仓库统一写入
 */
const completeLogin = (message) => {
  showToast({ type: 'success', message })
  router.push(MOBILE_DASHBOARD_PATH)
}

/**
 * 组件卸载前清理计时器，避免延迟回调继续执行
 */
onBeforeUnmount(() => {
  clearTimeout(fingerprintTimer)
  clearInterval(smsTimer)
})

/**
 * 校验用户协议并提交账号密码登录
 */
const submitPasswordLogin = async () => {
  if (!accountCredentials.agree) {
    showToast('请先勾选并同意用户协议')
    return
  }

  loading.value = true
  try {
    await userStore.login({
      username: accountCredentials.account.trim(),
      password: accountCredentials.password,
      tenantId: DEFAULT_TENANT_ID
    })
    completeLogin('登录成功')
  } catch {
    // 账号或密码错误等提示已由请求拦截器统一处理
  } finally {
    loading.value = false
  }
}

/**
 * 校验手机号后发送演示验证码，并启动重发倒计时
 */
const sendSmsCode = () => {
  if (!/^1[3-9]\d{9}$/.test(smsChallenge.phone)) {
    showToast('请输入正确的手机号')
    return
  }

  smsRemaining.value = SMS_COUNTDOWN_SECONDS
  showToast(`验证码已发送（演示手机号：13800000055，验证码：${SMS_CODE}）`)
  // 每秒递减剩余秒数，归零后允许重新发送验证码
  smsTimer = setInterval(() => {
    smsRemaining.value -= 1
    if (smsRemaining.value <= 0) {
      clearInterval(smsTimer)
      smsTimer = null
    }
  }, ONE_SECOND_MS)
}

/**
 * 校验手机号、验证码和用户协议后完成验证码登录
 */
const submitSmsLogin = async () => {
  if (!/^1[3-9]\d{9}$/.test(smsChallenge.phone)) {
    showToast('请输入正确的手机号')
    return
  }

  if (!smsChallenge.code) {
    showToast('请输入验证码')
    return
  }

  if (!accountCredentials.agree) {
    showToast('请先勾选并同意用户协议')
    return
  }

  loading.value = true
  try {
    const data = await loginBySms({ phone: smsChallenge.phone, code: smsChallenge.code })
    userStore.applyLogin(data)
    completeLogin('验证码登录成功')
  } catch {
    // 验证码错误或手机号未注册的提示已由请求拦截器统一处理
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="mobile-login">
    <div class="login-hero">
      <div class="login-logo">智慧农业</div>
      <div class="login-subtitle">移动端生产管理助手</div>
    </div>

    <van-tabs v-model:active="loginMode" class="login-tabs" shrink>
      <van-tab title="密码登录" name="password" />
      <van-tab title="验证码登录" name="sms" />
    </van-tabs>

    <van-form class="login-form" @submit="loginMode === 'password' ? submitPasswordLogin() : submitSmsLogin()">
      <van-cell-group v-if="loginMode === 'password'" inset>
        <van-field
          v-model="accountCredentials.account"
          name="account"
          label="账号"
          placeholder="请输入账号"
          clearable
          :rules="[
            { required: true, message: '请输入账号' },
            { pattern: /^.{3,}$/, message: '账号长度不能少于 3 位' }
          ]"
        />
        <van-field
          v-model="accountCredentials.password"
          type="password"
          name="password"
          label="密码"
          placeholder="请输入密码"
          :rules="[
            { required: true, message: '请输入密码' },
            { pattern: /^.{6,}$/, message: '密码长度不能少于 6 位' }
          ]"
        />
      </van-cell-group>

      <van-cell-group v-else inset>
        <van-field
          v-model="smsChallenge.phone"
          type="tel"
          maxlength="11"
          label="手机号"
          placeholder="演示手机号 13800000055"
          clearable
        />
        <van-field v-model="smsChallenge.code" maxlength="6" label="验证码" placeholder="请输入验证码">
          <template #button>
            <van-button size="small" type="primary" plain :disabled="smsRemaining > 0" @click="sendSmsCode">
              {{ smsRemaining > 0 ? `${smsRemaining}s 后重发` : '获取验证码' }}
            </van-button>
          </template>
        </van-field>
      </van-cell-group>

      <div class="agreement">
        <van-checkbox v-model="accountCredentials.agree" shape="square" icon-size="20px">
          我已阅读并同意《用户协议》和《隐私政策》
        </van-checkbox>
      </div>

      <van-button round block type="primary" native-type="submit" :loading="loading" loading-text="登录中……">
        登录
      </van-button>

      <van-divider>其他登录方式</van-divider>

      <van-button round block plain type="primary" icon="lock" @click="openFingerprint">指纹快捷登录</van-button>

      <div class="desktop-link" @click="router.push(PC_LOGIN_PATH)">切换至电脑端登录</div>
    </van-form>

    <van-popup v-model:show="fingerprintVisible" round class="fingerprint-popup" @closed="cancelFingerprint">
      <div class="fingerprint-body">
        <van-loading size="48" color="#0f9d9b" />
        <div class="fingerprint-title">请按压指纹传感器</div>
        <div class="fingerprint-tip">演示环境：1.5 秒后自动完成验证</div>
      </div>
    </van-popup>
  </div>
</template>

<style scoped>
.mobile-login {
  min-height: 100vh;
  padding: 80px 24px 48px;
  background: linear-gradient(170deg, #e4f7f1 0%, #e7f1fd 42%, #f7f8fa 72%);
  box-sizing: border-box;
  --m-accent: #0f9d9b;
  --van-primary-color: #0f9d9b;
}

/* 整体放大：直接覆盖组件选择器，避免受组件内默认字号影响 */
.mobile-login :deep(.van-cell) {
  font-size: 20px;
  line-height: 30px;
  padding-top: 20px;
  padding-bottom: 20px;
}

.mobile-login :deep(.van-field__label) {
  font-size: 19px;
  width: 5em;
}

.mobile-login :deep(.van-field__control) {
  font-size: 20px;
}

.mobile-login :deep(.van-cell-group--inset) {
  border-radius: 18px;
  box-shadow: 0 6px 20px rgba(22, 138, 128, 0.08);
}

.mobile-login :deep(.van-tab) {
  font-size: 20px;
  font-weight: 600;
}

.login-hero {
  text-align: center;
  margin-bottom: 44px;
}

.login-logo {
  font-size: 46px;
  font-weight: 700;
  letter-spacing: 2px;
  background: linear-gradient(120deg, #16a75c 0%, #1598b8 55%, #2f7fe0 100%);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.login-subtitle {
  margin-top: 12px;
  color: #64748b;
  font-size: 18px;
}

.login-form {
  max-width: 640px;
  margin: 0 auto;
}

.login-tabs {
  max-width: 640px;
  margin: 0 auto 28px;
}

.login-form :deep(.van-button--block) {
  height: 62px;
  font-size: 21px;
  font-weight: 600;
}

.login-form :deep(.van-divider) {
  margin: 26px 0;
  font-size: 16px;
}

.login-form :deep(.van-field__button .van-button) {
  font-size: 16px;
  height: 40px;
  padding: 0 14px;
}

.agreement {
  margin: 20px 4px 28px;
  color: #64748b;
  font-size: 16px;
}

.agreement :deep(.van-checkbox__label) {
  font-size: 16px;
  line-height: 1.5;
}

.desktop-link {
  margin-top: 26px;
  text-align: center;
  color: #0f9d9b;
  font-size: 17px;
}

.fingerprint-popup {
  width: 320px;
}

.fingerprint-body {
  padding: 34px 20px;
  text-align: center;
}

.fingerprint-title {
  margin-top: 18px;
  color: #1f2937;
  font-size: 19px;
  font-weight: 600;
}

.fingerprint-tip {
  margin-top: 8px;
  color: #94a3b8;
  font-size: 14px;
}
</style>
