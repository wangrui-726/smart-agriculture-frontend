<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import PageWrapper from '@/components/PageWrapper.vue'
import { changePassword } from '@/api/auth'

const formRef = ref()
const submitting = ref(false)

const form = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateNewPassword = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请输入新密码'))
    return
  }

  if (value.length < 6) {
    callback(new Error('新密码长度不能少于 6 位'))
    return
  }

  if (value === form.oldPassword) {
    callback(new Error('新密码不能与原密码一致'))
    return
  }

  callback()
}

const validateConfirmPassword = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请再次输入新密码'))
    return
  }

  if (value !== form.newPassword) {
    callback(new Error('两次输入的新密码不一致'))
    return
  }

  callback()
}

const rules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' },
    { min: 6, message: '原密码长度不能少于 6 位', trigger: 'blur' }
  ],
  newPassword: [{ validator: validateNewPassword, trigger: 'blur' }],
  confirmPassword: [{ validator: validateConfirmPassword, trigger: 'blur' }]
}

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      await changePassword({ oldPassword: form.oldPassword, newPassword: form.newPassword })
      ElMessage.success('密码修改成功')
      formRef.value.resetFields()
    } catch {
      // 原密码错误的提示由请求拦截器统一处理
    } finally {
      submitting.value = false
    }
  })
}

const handleReset = () => {
  formRef.value.resetFields()
}
</script>

<template>
  <PageWrapper title="修改密码" subtitle="定期更换密码以保障账号安全">
    <el-card shadow="never" class="password-card">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" class="password-form" size="large">
      <el-form-item label="原密码" prop="oldPassword">
        <el-input v-model="form.oldPassword" type="password" placeholder="请输入原密码" show-password />
      </el-form-item>

      <el-form-item label="新密码" prop="newPassword">
        <el-input v-model="form.newPassword" type="password" placeholder="请输入新密码" show-password />
      </el-form-item>

      <el-form-item label="确认密码" prop="confirmPassword">
        <el-input v-model="form.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
      </el-form-item>

      <el-form-item>
        <el-button type="primary" @click="handleSubmit">确认修改</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>
  </el-card>
  </PageWrapper>
</template>

<style scoped>
:deep(.page-wrapper__head) {
  margin-bottom: 22px;
}

.password-card {
  width: 100%;
  max-width: 1100px;
}

.password-card :deep(.el-card__body) {
  padding: 28px 32px;
}

.password-form {
  max-width: 900px;
}

.password-form :deep(.el-form-item) {
  margin-bottom: 22px;
}

.password-form :deep(.el-form-item__label) {
  height: 44px;
  font-size: 20px;
  line-height: 44px;
}

.password-form :deep(.el-input__wrapper) {
  min-height: 44px;
  padding-right: 16px;
  padding-left: 16px;
}

.password-form :deep(.el-input__inner) {
  font-size: 20px;
}

.password-form :deep(.el-button) {
  min-width: 96px;
  height: 44px;
  padding: 0 28px;
  font-size: 20px;
}

.password-form :deep(.el-form-item__error) {
  font-size: 16px;
}
</style>
