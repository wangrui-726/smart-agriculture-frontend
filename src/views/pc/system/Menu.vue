<template>
  <PageWrapper title="菜单权限管理" :subtitle="`维护平台菜单、路由与按钮权限标识 · ${tenantStore.tenantName}`">
    <template #extra>
      <el-button v-permission="'system:menu:add'" type="primary" :icon="Plus" @click="openCreate()">
        新增菜单
      </el-button>
    </template>

    <div class="menu-page">
    <SearchForm v-model="query" :fields="searchFields" @search="loadMenus" @reset="loadMenus" />

    <div class="app-card menu-panel">
      <TableToolbar show-refresh @refresh="loadMenus">
        <template #left>
          <span class="menu-panel__summary">共 {{ totalCount }} 个菜单节点</span>
        </template>
        <template #right>
          <el-tag effect="plain" type="info">按钮权限支持 v-permission 校验</el-tag>
        </template>
      </TableToolbar>

      <EmptyState
        v-if="error"
        type="error"
        description="菜单数据加载失败，请重试"
        @retry="loadMenus"
      />
      <el-table
        v-else
        v-loading="loading"
        :data="tree"
        row-key="id"
        border
        default-expand-all
        :tree-props="{ children: 'children' }"
        :empty-text="loading ? '加载中…' : '暂无菜单数据'"
      >
        <el-table-column prop="name" label="菜单名称" min-width="220">
          <template #default="{ row }">
            <div class="menu-name">
              <el-icon v-if="row.icon" class="menu-name__icon">
                <component :is="row.icon" />
              </el-icon>
              <span>{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="typeMap[row.type].tag" size="small">
              {{ typeMap[row.type].text }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由路径" min-width="180" class-name="cell-nowrap">
          <template #default="{ row }">{{ row.path || '—' }}</template>
        </el-table-column>
        <el-table-column prop="permission" label="权限标识" min-width="250" class-name="cell-nowrap">
          <template #default="{ row }">
            <code v-if="row.permission" class="perm-code">{{ row.permission }}</code>
            <span v-else>—</span>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <StatusTag :status="row.status" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" align="center" fixed="right">
          <template #default="{ row }">
            <div class="row-actions">
              <el-button
                v-permission="'system:menu:add'"
                type="primary"
                link
                :icon="Plus"
                @click="openCreate(row)"
              >
                子菜单
              </el-button>
              <el-button
                v-permission="'system:menu:edit'"
                type="primary"
                link
                :icon="Edit"
                @click="openEdit(row)"
              >
                编辑
              </el-button>
              <el-button
                v-permission="'system:menu:delete'"
                type="danger"
                link
                :icon="Delete"
                @click="handleDelete(row)"
              >
                删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>
    </div>

    <FormDialog
      v-model="dialogVisible"
      :title="form.id ? '编辑菜单' : '新增菜单'"
      :form-data="form"
      :rules="rules"
      :loading="saving"
      width="600px"
      @submit="handleSubmit"
    >
      <el-form-item label="上级菜单" prop="parentId">
        <el-tree-select
          v-model="form.parentId"
          :data="parentOptions"
          node-key="id"
          :props="{ label: 'name', value: 'id', children: 'children' }"
          check-strictly
          clearable
          placeholder="不选择则为顶级菜单"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="菜单名称" prop="name">
        <el-input v-model="form.name" maxlength="20" placeholder="请输入菜单名称" />
      </el-form-item>
      <el-form-item label="菜单类型" prop="type">
        <el-radio-group v-model="form.type">
          <el-radio value="dir">目录</el-radio>
          <el-radio value="menu">菜单</el-radio>
          <el-radio value="button">按钮</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item v-if="form.type !== 'button'" label="路由路径" prop="path">
        <el-input v-model="form.path" placeholder="如 /system/menu" />
      </el-form-item>
      <el-form-item v-if="form.type === 'menu'" label="组件路径" prop="component">
        <el-input v-model="form.component" placeholder="如 pc/system/menu/index" />
      </el-form-item>
      <el-form-item v-if="form.type !== 'dir'" label="权限标识" prop="permission">
        <el-input v-model="form.permission" placeholder="如 system:menu:add" />
      </el-form-item>
      <el-form-item v-if="form.type !== 'button'" label="图标" prop="icon">
        <el-input v-model="form.icon" placeholder="Element Plus 图标名，如 Setting" />
      </el-form-item>
      <el-form-item label="排序" prop="sort">
        <el-input-number v-model="form.sort" :min="0" :max="999" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="form.status">
          <el-radio value="active">启用</el-radio>
          <el-radio value="disabled">停用</el-radio>
        </el-radio-group>
      </el-form-item>
    </FormDialog>
  </PageWrapper>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import { getMenuTree, createMenu, updateMenu, deleteMenu } from '@/api/system'
import { useTenantStore } from '@/stores/tenant'
import PageWrapper from '@/components/PageWrapper.vue'
import SearchForm from '@/components/SearchForm.vue'
import TableToolbar from '@/components/TableToolbar.vue'
import EmptyState from '@/components/EmptyState.vue'
import StatusTag from '@/components/StatusTag.vue'
import FormDialog from '@/components/FormDialog.vue'

const tenantStore = useTenantStore()
const loading = ref(false)
const error = ref(false)
const saving = ref(false)
const tree = ref([])
const rawTree = ref([])
const dialogVisible = ref(false)

const query = reactive({ keyword: '', type: '', status: '' })

const searchFields = [
  { prop: 'keyword', label: '菜单名称', placeholder: '名称 / 路由 / 权限' },
  {
    prop: 'type',
    label: '菜单类型',
    type: 'select',
    options: [
      { label: '目录', value: 'dir' },
      { label: '菜单', value: 'menu' },
      { label: '按钮', value: 'button' }
    ]
  },
  {
    prop: 'status',
    label: '状态',
    type: 'select',
    options: [
      { label: '启用', value: 'active' },
      { label: '停用', value: 'disabled' }
    ]
  }
]

const typeMap = {
  dir: { text: '目录', tag: 'info' },
  menu: { text: '菜单', tag: 'primary' },
  button: { text: '按钮', tag: 'warning' }
}

const form = reactive({
  id: '',
  parentId: null,
  name: '',
  type: 'menu',
  path: '',
  component: '',
  permission: '',
  icon: '',
  sort: 0,
  status: 'active'
})

const rules = {
  name: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择菜单类型', trigger: 'change' }],
  path: [
    {
      validator: (_rule, value, callback) => {
        if (form.type !== 'button' && !value) callback(new Error('请输入路由路径'))
        else callback()
      },
      trigger: 'blur'
    }
  ],
  component: [
    {
      validator: (_rule, value, callback) => {
        if (form.type === 'menu' && !value) callback(new Error('请输入组件路径'))
        else callback()
      },
      trigger: 'blur'
    }
  ],
  permission: [
    { pattern: /^[a-zA-Z0-9:*_-]+$/, message: '仅支持字母、数字与 : * - _', trigger: 'blur' }
  ]
}

const totalCount = computed(() => {
  let count = 0
  const walk = (nodes) => {
    nodes.forEach((node) => {
      count += 1
      walk(node.children || [])
    })
  }
  walk(tree.value)
  return count
})

const parentOptions = computed(() => {
  const prune = (nodes) =>
    nodes
      .filter((node) => node.id !== form.id)
      .map((node) => ({ ...node, children: prune(node.children || []) }))
  // 上级菜单选项基于未过滤的完整树，筛选状态下也能选到其他分支
  return prune(rawTree.value.length ? rawTree.value : tree.value)
})

function resetForm() {
  Object.assign(form, {
    id: '',
    parentId: null,
    name: '',
    type: 'menu',
    path: '',
    component: '',
    permission: '',
    icon: '',
    sort: 0,
    status: 'active'
  })
}

function openCreate(parent) {
  resetForm()
  form.parentId = parent?.id || null
  form.sort = (parent?.children?.length || tree.value.length) + 1
  dialogVisible.value = true
}

function openEdit(row) {
  Object.assign(form, {
    id: row.id,
    parentId: row.parentId,
    name: row.name,
    type: row.type,
    path: row.path,
    component: row.component,
    permission: row.permission,
    icon: row.icon,
    sort: row.sort,
    status: row.status
  })
  dialogVisible.value = true
}

async function loadMenus() {
  loading.value = true
  error.value = false
  try {
    const [filtered, all] = await Promise.all([
      getMenuTree({ keyword: query.keyword, type: query.type, status: query.status }),
      getMenuTree({})
    ])
    tree.value = filtered
    rawTree.value = all
  } catch {
    error.value = true
    tree.value = []
    rawTree.value = []
  } finally {
    loading.value = false
  }
}

async function handleSubmit(payload) {
  saving.value = true
  try {
    if (form.id) {
      await updateMenu(payload)
      ElMessage.success('菜单更新成功')
    } else {
      await createMenu(payload)
      ElMessage.success('菜单创建成功')
    }
    dialogVisible.value = false
    await loadMenus()
  } catch {
    // 错误提示由 Axios 拦截器统一处理
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除菜单「${row.name}」吗？`, '删除确认', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
    await deleteMenu(row.id)
    ElMessage.success('菜单已删除')
    loadMenus()
  } catch {
    // 取消删除或接口异常
  }
}

onMounted(loadMenus)

watch(
  () => tenantStore.tenantId,
  () => loadMenus()
)
</script>

<style scoped>
.menu-panel {
  padding: 18px 20px 20px;
}

/* 操作列按钮：文字按钮单行排列 */
.row-actions {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-wrap: nowrap;
  gap: 12px;
}

.row-actions :deep(.el-button) {
  margin-left: 0;
  padding: 0;
  font-size: 17px;
  font-weight: 500;
}

.row-actions :deep(.el-button + .el-button) {
  margin-left: 0;
}

.menu-panel__summary {
  font-size: 17px;
  color: var(--text-muted);
}

.menu-name {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
}

.menu-name__icon {
  color: var(--brand-primary);
}

.perm-code {
  padding: 2px 8px;
  font-family: inherit;
  font-size: 18px;
  color: var(--brand-primary);
  background: #eaf1fe;
  border-radius: 6px;
  white-space: nowrap;
}
</style>
