<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import { assignUserRole, createUser, deleteUser, getUserList, updateUser } from '@/api/system'
import PageWrapper from '@/components/PageWrapper.vue'

const query = reactive({
  keyword: '',
  role: '',
  status: ''
})

const page = reactive({
  current: 1,
  size: 10
})

const tableData = ref([])

const loadUsers = async () => {
  try {
    const { list } = await getUserList()
    tableData.value = list
  } catch {
    tableData.value = []
  }
}

onMounted(loadUsers)

const roleOptions = ['系统超级管理员', '园区管理员', '运维人员', '农户', '监管人员']

const filteredData = computed(() => {
  return tableData.value.filter((item) => {
    const matchKeyword =
      !query.keyword ||
      item.username.includes(query.keyword) ||
      item.name.includes(query.keyword) ||
      item.phone.includes(query.keyword)
    const matchRole = !query.role || item.role === query.role
    const matchStatus = !query.status || item.status === query.status

    return matchKeyword && matchRole && matchStatus
  })
})

const total = computed(() => filteredData.value.length)

const pagedData = computed(() => {
  const start = (page.current - 1) * page.size
  return filteredData.value.slice(start, start + page.size)
})

const handleSearch = () => {
  page.current = 1
}

const handleReset = () => {
  query.keyword = ''
  query.role = ''
  query.status = ''
  page.current = 1
}

const dialogVisible = ref(false)
const formRef = ref()
const editingId = ref(null)

const form = reactive({
  username: '',
  name: '',
  phone: '',
  email: '',
  department: '',
  role: ''
})

const rules = {
  username: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { min: 3, max: 20, message: '账号长度需在 3 到 20 个字符之间', trigger: 'blur' }
  ],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  department: [{ required: true, message: '请输入部门', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

const resetForm = () => {
  form.username = ''
  form.name = ''
  form.phone = ''
  form.email = ''
  form.department = ''
  form.role = ''
  editingId.value = null
  nextTick(() => formRef.value?.clearValidate())
}

const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  editingId.value = row.id
  form.username = row.username
  form.name = row.name
  form.phone = row.phone
  form.email = row.email
  form.department = row.department
  form.role = row.role
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

const roleDialogVisible = ref(false)
const roleFormRef = ref()
const roleForm = reactive({ id: null, name: '', role: '' })

const roleRules = {
  role: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

const openRoleAssign = (row) => {
  roleForm.id = row.id
  roleForm.name = row.name
  roleForm.role = row.role
  roleDialogVisible.value = true
  nextTick(() => roleFormRef.value?.clearValidate())
}

const submitRoleAssign = async () => {
  if (!roleFormRef.value) return
  const valid = await roleFormRef.value.validate().catch(() => false)
  if (!valid) return

  try {
    const record = await assignUserRole({ id: roleForm.id, role: roleForm.role })
    const target = tableData.value.find((item) => item.id === roleForm.id)
    if (target) target.role = record.role
    roleDialogVisible.value = false
    ElMessage.success(`已将「${roleForm.name}」的角色调整为「${roleForm.role}」`)
  } catch {
    // 错误提示由请求拦截器统一处理
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  try {
    if (editingId.value === null) {
      const record = await createUser({ ...form })
      tableData.value.unshift(record)
      ElMessage.success('新增用户成功')
      page.current = 1
    } else {
      const record = await updateUser({ id: editingId.value, ...form })
      const target = tableData.value.find((item) => item.id === editingId.value)
      if (target) Object.assign(target, record)
      ElMessage.success('编辑用户成功')
    }

    dialogVisible.value = false
  } catch {
    // 错误提示由请求拦截器统一处理
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除用户「${row.name}」吗？删除后不可恢复。`, '删除确认', {
      type: 'warning',
      confirmButtonText: '确定删除',
      cancelButtonText: '取消'
    })
  } catch {
    return
  }

  try {
    await deleteUser(row.id)
    tableData.value = tableData.value.filter((item) => item.id !== row.id)
    if (pagedData.value.length === 0 && page.current > 1) {
      page.current -= 1
    }
    ElMessage.success(`用户「${row.name}」已删除`)
  } catch {
    // 错误提示由请求拦截器统一处理
  }
}
</script>

<template>
  <PageWrapper title="用户管理" subtitle="平台账号、角色分配与启停状态">
    <div class="users-page">
    <el-card shadow="never" class="search-card">
      <el-form :model="query" inline>
        <el-form-item label="关键字">
          <el-input v-model="query.keyword" placeholder="账号 / 姓名 / 手机号" clearable style="width: 220px" />
        </el-form-item>

        <el-form-item label="角色">
          <el-select v-model="query.role" placeholder="请选择角色" clearable style="width: 160px">
            <el-option v-for="role in roleOptions" :key="role" :label="role" :value="role" />
          </el-select>
        </el-form-item>

        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="请选择状态" clearable style="width: 140px">
            <el-option label="启用" value="启用" />
            <el-option label="停用" value="停用" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <div class="table-toolbar">
        <span>用户列表</span>
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增用户</el-button>
      </div>

      <el-table :data="pagedData" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="账号" min-width="120" />
        <el-table-column prop="name" label="姓名" min-width="100" />
        <el-table-column prop="role" label="角色" min-width="120">
          <template #default="{ row }">
            <el-tag :type="row.role === '平台管理员' ? 'danger' : row.role === '基地管理员' ? 'warning' : 'primary'">
              {{ row.role }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" min-width="130" />
        <el-table-column prop="email" label="邮箱" min-width="200" />
        <el-table-column prop="department" label="部门" min-width="130" />
        <el-table-column prop="base" label="所属基地" min-width="160" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === '启用' ? 'success' : 'info'">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastLogin" label="最近登录" min-width="160" />
        <el-table-column label="操作" width="240">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
              <el-button type="success" link @click="openRoleAssign(row)">分配角色</el-button>
              <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="page.current"
          v-model:page-size="page.size"
          :page-sizes="[5, 10, 20]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑用户' : '新增用户'" width="520px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="账号" prop="username">
          <el-input v-model="form.username" placeholder="请输入账号" clearable />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名" clearable />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" clearable />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" clearable />
        </el-form-item>
        <el-form-item label="部门" prop="department">
          <el-input v-model="form.department" placeholder="请输入部门" clearable />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="form.role" placeholder="请选择角色" style="width: 100%">
            <el-option v-for="role in roleOptions" :key="role" :label="role" :value="role" />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="roleDialogVisible" title="分配角色" width="480px" append-to-body>
      <el-form ref="roleFormRef" :model="roleForm" :rules="roleRules" label-width="90px">
        <el-form-item label="用户">
          <el-input :model-value="roleForm.name" disabled />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="roleForm.role" placeholder="请选择角色" style="width: 100%">
            <el-option v-for="role in roleOptions" :key="role" :label="role" :value="role" />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRoleAssign">确定</el-button>
      </template>
    </el-dialog>
  </div>
  </PageWrapper>
</template>

<style scoped>
.search-card {
  margin-bottom: 16px;
}

.table-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.table-actions {
  display: inline-flex;
  align-items: center;
  gap: 12px;
}

.table-actions .el-button {
  font-size: 17px;
  font-weight: 500;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
