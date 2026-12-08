<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { createRole, getRoleList, saveRolePermissions } from '@/api/system'
import PageWrapper from '@/components/PageWrapper.vue'

const router = useRouter()
const treeRef = ref()
const activeRole = ref('admin')

const roles = ref([])
const permissionTree = ref([])
const rolePermissions = ref({})

const roleDialogVisible = ref(false)
const roleFormRef = ref()

const roleForm = reactive({
  name: '',
  desc: ''
})

const roleRules = {
  name: [
    { required: true, message: '请输入角色名称', trigger: 'blur' },
    { min: 2, max: 10, message: '角色名称需在 2 到 10 个字符之间', trigger: 'blur' }
  ],
  desc: [{ required: true, message: '请输入角色描述', trigger: 'blur' }]
}

const openAddRole = () => {
  roleForm.name = ''
  roleForm.desc = ''
  roleDialogVisible.value = true
  nextTick(() => roleFormRef.value?.clearValidate())
}

const submitAddRole = async () => {
  if (!roleFormRef.value) return
  const valid = await roleFormRef.value.validate().catch(() => false)
  if (!valid) return

  const name = roleForm.name.trim()
  if (roles.value.some((role) => role.name === name)) {
    ElMessage.warning('该角色名称已存在')
    return
  }

  try {
    const record = await createRole({ name, desc: roleForm.desc.trim() })
    roles.value.push(record)
    rolePermissions.value[record.key] = ['dashboard']
    permissionVersion.value++
    roleDialogVisible.value = false
    ElMessage.success(`新增角色「${name}」成功`)
  } catch {
    // 错误提示由请求拦截器统一处理
  }
}

const loadRoles = async () => {
  try {
    const data = await getRoleList()
    roles.value = data.roles
    permissionTree.value = data.permissionTree
    rolePermissions.value = data.permissions
  } catch {
    roles.value = []
    permissionTree.value = []
    rolePermissions.value = {}
  }
}

const defaultProps = {
  children: 'children',
  label: 'label'
}

const activeRoleName = computed(() => roles.value.find((item) => item.key === activeRole.value)?.name || '')
const activeRoleDesc = computed(() => roles.value.find((item) => item.key === activeRole.value)?.desc || '')
const checkedCount = ref(0)
const permissionVersion = ref(0)

const roleCounts = computed(() => {
  permissionVersion.value
  return Object.fromEntries(
    Object.entries(rolePermissions.value).map(([key, list]) => [key, (list || []).length])
  )
})

const syncCheckedCount = () => {
  checkedCount.value = treeRef.value?.getCheckedKeys().length || 0
}

const setRolePermissions = (roleKey) => {
  nextTick(() => {
    treeRef.value?.setCheckedKeys(rolePermissions.value[roleKey] || [])
    syncCheckedCount()
  })
}

const handleRoleSelect = (roleKey) => {
  activeRole.value = roleKey
  setRolePermissions(roleKey)
}

const handleSave = async () => {
  const checkedKeys = treeRef.value?.getCheckedKeys() || []
  try {
    await saveRolePermissions({ roleKey: activeRole.value, checkedKeys })
    rolePermissions.value[activeRole.value] = checkedKeys
    permissionVersion.value++
    ElMessage.success(`已保存「${activeRoleName.value}」权限，共 ${checkedKeys.length} 项`)
  } catch {
    // 错误提示由请求拦截器统一处理
  }
}

const handleReset = () => {
  setRolePermissions(activeRole.value)
}

onMounted(async () => {
  await loadRoles()
  setRolePermissions(activeRole.value)
})
</script>

<template>
  <PageWrapper title="角色权限" subtitle="角色定义与菜单权限分配">
    <div class="roles-page">
    <el-row :gutter="16">
    <el-col :xs="24" :md="10">
      <el-card shadow="never" class="role-list-card">
        <template #header>
          <div class="card-header">
            <span>角色列表</span>
            <div class="card-header-right">
              <el-tag type="success" effect="plain" round>{{ roles.length }} 个角色</el-tag>
              <el-button type="primary" :icon="Plus" @click="openAddRole">新增角色</el-button>
            </div>
          </div>
        </template>
        <el-menu :default-active="activeRole" class="role-menu" @select="handleRoleSelect">
          <el-menu-item v-for="role in roles" :key="role.key" :index="role.key">
            <div class="role-item">
              <span class="role-avatar">{{ role.name.slice(0, 1) }}</span>
              <div class="role-item-main">
                <div class="role-name-row">
                  <span class="role-name">{{ role.name }}</span>
                  <span class="role-count">{{ roleCounts[role.key] }} 项</span>
                </div>
                <div class="role-desc">{{ role.desc }}</div>
                <div class="role-meta">关联用户 {{ role.userCount }} 人</div>
              </div>
            </div>
          </el-menu-item>
        </el-menu>
      </el-card>
    </el-col>

    <el-col :xs="24" :md="14">
      <el-card shadow="never" class="permission-card">
        <template #header>
          <div class="permission-header">
            <span>权限配置 - {{ activeRoleName }}</span>
            <div>
              <el-button type="success" plain @click="router.push('/system/users')">分配角色</el-button>
              <el-button @click="handleReset">恢复默认</el-button>
              <el-button type="primary" @click="handleSave">保存权限</el-button>
            </div>
          </div>
        </template>

        <div class="permission-summary">
          <div class="summary-left">
            <span class="summary-role">{{ activeRoleName }}</span>
            <span class="summary-desc">{{ activeRoleDesc }}</span>
          </div>
          <div class="summary-right">
            已选 <b>{{ checkedCount }}</b> 项权限
          </div>
        </div>

        <div class="permission-tree">
          <el-tree
            ref="treeRef"
            :data="permissionTree"
            :props="defaultProps"
            node-key="id"
            show-checkbox
            default-expand-all
            :indent="22"
            @check="syncCheckedCount"
          />
        </div>
      </el-card>
    </el-col>
  </el-row>
  </div>

  <el-dialog v-model="roleDialogVisible" title="新增角色" width="520px" append-to-body>
    <el-form ref="roleFormRef" :model="roleForm" :rules="roleRules" label-width="90px">
      <el-form-item label="角色名称" prop="name">
        <el-input v-model="roleForm.name" placeholder="请输入角色名称" clearable />
      </el-form-item>
      <el-form-item label="角色描述" prop="desc">
        <el-input v-model="roleForm.desc" type="textarea" :rows="3" placeholder="请输入角色描述" />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="roleDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitAddRole">确定</el-button>
    </template>
  </el-dialog>
  </PageWrapper>
</template>

<style scoped>
/* 左右两栏等高、同字号、同内边距，避免视觉割裂 */
.roles-page :deep(.el-row) {
  align-items: stretch;
}

.roles-page :deep(.el-col) {
  display: flex;
}

.role-list-card,
.permission-card {
  flex: 1;
  display: flex;
  flex-direction: column;
  border-radius: var(--radius-md);
}

.role-list-card :deep(.el-card__header),
.permission-card :deep(.el-card__header) {
  padding: 18px 20px;
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
}

.role-list-card :deep(.el-card__body),
.permission-card :deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0;
  padding: 18px 20px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: nowrap;
  gap: 8px;
}

.card-header-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.role-meta {
  margin-top: 6px;
  color: #64748b;
  font-size: 16px;
}

.role-menu {
  border-right: none;
  padding: 0;
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  overflow-x: hidden;
}

.role-menu :deep(.el-menu-item) {
  height: auto;
  margin: 6px 0;
  padding: 14px;
  border-radius: 10px;
  line-height: 1.4;
}

.role-menu :deep(.el-menu-item:hover) {
  background: #eef6f0;
}

.role-menu :deep(.el-menu-item.is-active) {
  background: #f0fdf4;
  color: #15803d;
  font-weight: 700;
  box-shadow: inset 3px 0 0 #16a34a;
}

.role-menu :deep(.el-menu-item.is-active) .role-name {
  color: #15803d;
}

.role-item {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
}

.role-avatar {
  width: 38px;
  height: 38px;
  flex: 0 0 38px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  background: linear-gradient(135deg, rgba(37, 99, 235, 0.14), rgba(22, 163, 74, 0.16));
  color: #15803d;
  font-size: 19px;
  font-weight: 800;
}

.role-menu :deep(.el-menu-item.is-active) .role-avatar {
  background: linear-gradient(135deg, rgba(37, 99, 235, 0.2), rgba(22, 163, 74, 0.24));
}

.role-item-main {
  min-width: 0;
  flex: 1;
}

.role-name-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.role-name {
  color: #1f2937;
  font-size: 20px;
  font-weight: 700;
  white-space: nowrap;
}

.role-count {
  flex: 0 0 auto;
  padding: 2px 10px;
  border-radius: 999px;
  background: #f1f5f9;
  color: #64748b;
  font-size: 16px;
  font-weight: 600;
}

.role-menu :deep(.el-menu-item.is-active) .role-count {
  background: #dcfce7;
  color: #15803d;
}

.role-desc {
  margin-top: 4px;
  color: #94a3b8;
  font-size: 17px;
  white-space: normal;
}

.permission-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 10px;
}

.permission-summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
  margin-bottom: 16px;
  padding: 14px 18px;
  border-radius: 12px;
  background: #f0fdf4;
  border: 1px solid #e2f5e9;
}

.summary-left {
  display: flex;
  align-items: baseline;
  gap: 12px;
  min-width: 0;
}

.summary-role {
  color: #15803d;
  font-size: 20px;
  font-weight: 800;
}

.summary-desc {
  color: #64748b;
  font-size: 17px;
}

.summary-right {
  color: #64748b;
  font-size: 18px;
}

.summary-right b {
  color: #15803d;
  font-size: 25px;
  font-weight: 800;
  margin: 0 2px;
}

.permission-tree {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 12px 16px;
  border-radius: 12px;
  background: #f8fafc;
  border: 1px solid #eef2f7;
}

.permission-tree :deep(.el-tree) {
  background: transparent;
}

.permission-tree :deep(.el-tree-node__content) {
  height: 44px;
  border-radius: 8px;
  font-size: 19px;
}

.permission-tree :deep(.el-tree-node__content:hover) {
  background: #eef6f0;
}

.permission-tree :deep(.el-tree-node__label) {
  font-size: 19px;
}

.permission-tree :deep(.el-checkbox__inner) {
  width: 18px;
  height: 18px;
}
</style>
