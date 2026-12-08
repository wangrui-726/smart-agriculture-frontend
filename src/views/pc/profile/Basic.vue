<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import PageWrapper from '@/components/PageWrapper.vue'
import { getProfile } from '@/api/auth'
import { useUserStore } from '@/stores/user'

const formRef = ref()
const userStore = useUserStore()
const saving = ref(false)

const form = reactive({
  name: '王芮',
  account: 'wangrui',
  phone: '13800000000',
  email: 'wangrui@example.com',
  department: '平台研发部',
  position: '前端开发工程师',
  role: '平台管理员',
  org: '智慧农业示范园区',
  remark: '负责平台基础架构与核心功能维护。'
})

function fillForm(info) {
  if (!info) return
  form.name = info.realName || form.name
  form.account = info.username || form.account
  form.phone = info.phone || form.phone
  form.email = info.email || form.email
  form.department = info.deptName || form.department
  form.role = info.roleName || form.role
}

// 先使用登录缓存渲染，再通过后端资料接口刷新，避免缓存数据过期
fillForm(userStore.userInfo)
onMounted(async () => {
  try {
    const data = await getProfile()
    fillForm(data)
    userStore.userInfo = { ...userStore.userInfo, ...data }
    userStore.persist()
  } catch {
    // 加载失败的提示由请求拦截器统一处理
  }
})

const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  account: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  department: [{ required: true, message: '请输入部门', trigger: 'blur' }],
  position: [{ required: true, message: '请输入职位', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }],
  org: [{ required: true, message: '请输入所属组织', trigger: 'blur' }]
}

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      await userStore.updateProfile({ realName: form.name, phone: form.phone, email: form.email })
      ElMessage.success('基本资料已保存')
    } catch {
      // 保存失败的提示由请求拦截器统一处理
    } finally {
      saving.value = false
    }
  })
}

const handleReset = () => {
  formRef.value.resetFields()
}
</script>

<template>
  <PageWrapper title="基本资料" subtitle="个人账号与联系信息维护">
    <el-card shadow="never" class="basic-card">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" class="basic-form" size="large">
      <el-form-item label="姓名" prop="name">
        <el-input v-model="form.name" placeholder="请输入姓名" />
      </el-form-item>

      <el-form-item label="账号" prop="account">
        <el-input v-model="form.account" placeholder="请输入账号" disabled />
      </el-form-item>

      <el-form-item label="手机号" prop="phone">
        <el-input v-model="form.phone" placeholder="请输入手机号" />
      </el-form-item>

      <el-form-item label="邮箱" prop="email">
        <el-input v-model="form.email" placeholder="请输入邮箱" />
      </el-form-item>

      <el-form-item label="部门" prop="department">
        <el-input v-model="form.department" placeholder="请输入部门" />
      </el-form-item>

      <el-form-item label="职位" prop="position">
        <el-input v-model="form.position" placeholder="请输入职位" />
      </el-form-item>

      <el-form-item label="角色" prop="role">
        <el-select v-model="form.role" placeholder="请选择角色">
          <el-option label="系统超级管理员" value="系统超级管理员" />
          <el-option label="园区管理员" value="园区管理员" />
          <el-option label="运维人员" value="运维人员" />
          <el-option label="农户" value="农户" />
          <el-option label="监管人员" value="监管人员" />
        </el-select>
      </el-form-item>

      <el-form-item label="所属组织" prop="org">
        <el-input v-model="form.org" placeholder="请输入所属组织" />
      </el-form-item>

      <el-form-item label="备注" prop="remark">
        <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" />
      </el-form-item>

      <el-form-item>
        <el-button type="primary" @click="handleSubmit">保存</el-button>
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

.basic-card {
  width: 100%;
  max-width: 1100px;
}

.basic-card :deep(.el-card__body) {
  padding: 28px 32px;
}

.basic-form {
  max-width: 900px;
}

.basic-form :deep(.el-form-item) {
  margin-bottom: 22px;
}

.basic-form :deep(.el-form-item__label) {
  height: 44px;
  font-size: 20px;
  line-height: 44px;
}

.basic-form :deep(.el-input__wrapper),
.basic-form :deep(.el-select__wrapper) {
  min-height: 44px;
  padding-right: 16px;
  padding-left: 16px;
  font-size: 20px;
}

.basic-form :deep(.el-input__inner),
.basic-form :deep(.el-select__selected-item),
.basic-form :deep(.el-select__placeholder) {
  font-size: 20px;
}

.basic-form :deep(.el-select) {
  width: 100%;
}

.basic-form :deep(.el-textarea__inner) {
  padding: 12px 16px;
  font-size: 20px;
  line-height: 1.6;
}

.basic-form :deep(.el-button) {
  min-width: 96px;
  height: 44px;
  padding: 0 28px;
  font-size: 20px;
}

.basic-form :deep(.el-form-item__error) {
  font-size: 16px;
}
</style>
