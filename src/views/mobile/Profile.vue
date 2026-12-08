<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showConfirmDialog, showToast } from 'vant'
import { useUserStore } from '@/stores/user'
import { changePassword } from '@/api/auth'
import { getMobileProfileSummary } from '@/api/mobile'

const router = useRouter()
const userStore = useUserStore()

const summary = reactive({
  workorder: '--',
  alert: '--',
  harvest: '--'
})

const loadSummary = async () => {
  try {
    Object.assign(summary, await getMobileProfileSummary())
  } catch {
    // 错误提示由请求拦截器统一处理
  }
}

onMounted(loadSummary)

const profileVisible = ref(false)
const passwordVisible = ref(false)
const notifyVisible = ref(false)

const notifyForm = reactive({
  alarm: true,
  workorder: true,
  quietHours: false
})

const saveNotify = () => {
  notifyVisible.value = false
  showToast({ type: 'success', message: '消息通知设置已保存' })
}

const profileForm = reactive({
  name: '王芮',
  phone: '13800000000',
  email: 'wangrui@example.com',
  department: '平台研发部'
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 已登录时用当前账号信息回填表单与卡片
if (userStore.userInfo) {
  profileForm.name = userStore.userInfo.realName || profileForm.name
  profileForm.phone = userStore.userInfo.phone || profileForm.phone
  profileForm.email = userStore.userInfo.email || profileForm.email
  profileForm.department = userStore.userInfo.deptName || profileForm.department
}

const saveProfile = async () => {
  try {
    await userStore.updateProfile({
      realName: profileForm.name,
      phone: profileForm.phone,
      email: profileForm.email
    })
    profileVisible.value = false
    showToast({ type: 'success', message: '个人资料已保存' })
  } catch {
    // 保存失败的提示由请求拦截器统一处理
  }
}

const savePassword = async () => {
  if (!passwordForm.oldPassword) {
    showToast('请输入原密码')
    return
  }

  if (passwordForm.newPassword.length < 6) {
    showToast('新密码长度不能少于 6 位')
    return
  }

  if (passwordForm.newPassword === passwordForm.oldPassword) {
    showToast('新密码不能与原密码一致')
    return
  }

  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    showToast('两次输入的新密码不一致')
    return
  }

  try {
    await changePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    passwordVisible.value = false
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
    showToast({ type: 'success', message: '密码修改成功' })
  } catch {
    // 原密码错误的提示由请求拦截器统一处理
  }
}

const handleLogout = () => {
  showConfirmDialog({
    title: '退出登录',
    message: '确定要退出移动端账号吗？'
  }).then(() => {
    // 必须同步清空 Pinia 中的 token，否则路由守卫仍判定为已登录并跳回工作台
    userStore.reset()
    showToast({ type: 'success', message: '已退出登录' })
    router.replace('/m/login')
  }).catch(() => {})
}
</script>

<template>
  <div class="mobile-profile">
    <van-nav-bar title="个人中心" fixed placeholder />

    <div class="user-card">
      <div class="avatar">{{ userStore.avatarText }}</div>
      <div class="user-info">
        <div class="user-name">{{ userStore.displayName }}</div>
        <div class="user-role">{{ userStore.roleName }} ｜ 智慧农业示范园区</div>
      </div>
    </div>

    <van-cell-group inset>
      <van-cell title="我的工单" :value="summary.workorder" is-link icon="orders-o" />
      <van-cell title="告警处理" :value="summary.alert" is-link icon="bell" />
      <van-cell title="采收记录" :value="summary.harvest" is-link icon="records" />
      <van-cell title="消息通知" is-link icon="chat-o" @click="notifyVisible = true" />
    </van-cell-group>

    <van-cell-group inset class="settings-group">
      <van-cell title="个人资料" is-link icon="contact-o" @click="profileVisible = true" />
      <van-cell title="修改密码" is-link icon="lock" @click="passwordVisible = true" />
      <van-cell title="账号安全" is-link icon="shield-o" />
      <van-cell title="关于平台" value="H5 v1.0.0" is-link icon="info-o" />
      <van-cell title="切换电脑端" is-link icon="desktop-o" @click="router.push('/dashboard')" />
    </van-cell-group>

    <div class="logout-area">
      <van-button round block type="danger" @click="handleLogout">退出登录</van-button>
    </div>

    <van-popup v-model:show="profileVisible" round position="bottom">
      <div class="form-panel">
        <div class="form-title">个人资料</div>
        <van-form @submit="saveProfile">
          <van-cell-group inset>
            <van-field
              v-model="profileForm.name"
              label="姓名"
              placeholder="请输入姓名"
              :rules="[{ required: true, message: '请输入姓名' }]"
            />
            <van-field
              v-model="profileForm.phone"
              type="tel"
              maxlength="11"
              label="手机号"
              placeholder="请输入手机号"
              :rules="[
                { required: true, message: '请输入手机号' },
                { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确' }
              ]"
            />
            <van-field
              v-model="profileForm.email"
              label="邮箱"
              placeholder="请输入邮箱"
              :rules="[
                { required: true, message: '请输入邮箱' },
                { pattern: /^\S+@\S+\.\S+$/, message: '邮箱格式不正确' }
              ]"
            />
            <van-field
              v-model="profileForm.department"
              label="部门"
              placeholder="请输入部门"
              :rules="[{ required: true, message: '请输入部门' }]"
            />
          </van-cell-group>

          <div class="form-actions">
            <van-button round block type="primary" native-type="submit">保存资料</van-button>
          </div>
        </van-form>
      </div>
    </van-popup>

    <van-popup v-model:show="notifyVisible" round position="bottom">
      <div class="form-panel">
        <div class="form-title">消息通知设置</div>
        <van-cell-group inset>
          <van-cell title="告警推送" label="设备与环境告警实时推送">
            <template #right-icon>
              <van-switch v-model="notifyForm.alarm" size="22" />
            </template>
          </van-cell>
          <van-cell title="工单提醒" label="新工单派发与临期提醒">
            <template #right-icon>
              <van-switch v-model="notifyForm.workorder" size="22" />
            </template>
          </van-cell>
          <van-cell title="夜间免打扰" label="22:00 - 07:00 仅接收高等级告警">
            <template #right-icon>
              <van-switch v-model="notifyForm.quietHours" size="22" />
            </template>
          </van-cell>
        </van-cell-group>

        <div class="form-actions">
          <van-button round block type="primary" @click="saveNotify">保存设置</van-button>
        </div>
      </div>
    </van-popup>

    <van-popup v-model:show="passwordVisible" round position="bottom">
      <div class="form-panel">
        <div class="form-title">修改密码</div>
        <van-form @submit="savePassword">
          <van-cell-group inset>
            <van-field
              v-model="passwordForm.oldPassword"
              type="password"
              label="原密码"
              placeholder="请输入原密码"
              :rules="[{ required: true, message: '请输入原密码' }]"
            />
            <van-field
              v-model="passwordForm.newPassword"
              type="password"
              label="新密码"
              placeholder="请输入新密码"
              :rules="[
                { required: true, message: '请输入新密码' },
                { pattern: /^.{6,}$/, message: '新密码长度不能少于 6 位' }
              ]"
            />
            <van-field
              v-model="passwordForm.confirmPassword"
              type="password"
              label="确认密码"
              placeholder="请再次输入新密码"
              :rules="[
                { required: true, message: '请再次输入新密码' },
                { validator: (value) => value === passwordForm.newPassword, message: '两次输入的密码不一致' }
              ]"
            />
          </van-cell-group>

          <div class="form-actions">
            <van-button round block type="primary" native-type="submit">确认修改</van-button>
          </div>
        </van-form>
      </div>
    </van-popup>
  </div>
</template>

<style scoped>
.mobile-profile {
  min-height: calc(100vh - 64px);
  background: #f7f8fa;
}

.form-panel {
  padding: 20px 0 28px;
}

.form-title {
  margin-bottom: 16px;
  text-align: center;
  color: #1f2937;
  font-size: 16px;
  font-weight: 600;
}

.form-actions {
  padding: 18px 16px 0;
}

.user-card {
  margin: 12px 16px;
  padding: 18px;
  border-radius: 14px;
  background: var(--m-gradient, linear-gradient(135deg, #16a75c 0%, #1699b8 55%, #2f7fe0 100%));
  color: #ffffff;
  display: flex;
  align-items: center;
  gap: 14px;
}

.avatar {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.25);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: 700;
}

.user-name {
  font-size: 18px;
  font-weight: 700;
}

.user-role {
  margin-top: 6px;
  font-size: 12px;
  opacity: 0.9;
}

.settings-group {
  margin-top: 14px;
}

.logout-area {
  padding: 24px 16px 32px;
}
</style>
