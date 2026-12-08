import { ok, fail } from './_utils'
import {
  systemUsers,
  systemRoles,
  systemPermissionTree,
  systemRolePermissions,
  systemLoginLogs,
  systemOperationLogs
} from './data/systemAccount'

const ROLE_OPTIONS = ['系统超级管理员', '园区管理员', '运维人员', '农户', '监管人员']

export default [
  {
    url: '/api/system/users',
    method: 'get',
    response: ({ query }) => {
      const keyword = String(query.keyword || '').trim()
      const role = query.role || ''
      const status = query.status || ''
      const list = systemUsers.filter((item) => {
        const matchKeyword =
          !keyword || item.username.includes(keyword) || item.name.includes(keyword) || item.phone.includes(keyword)
        return matchKeyword && (!role || item.role === role) && (!status || item.status === status)
      })
      return ok({ list, roles: ROLE_OPTIONS })
    }
  },
  {
    url: '/api/system/users',
    method: 'post',
    response: ({ body }) => {
      const username = String(body?.username || '').trim()
      const name = String(body?.name || '').trim()
      const phone = String(body?.phone || '').trim()
      const email = String(body?.email || '').trim()
      const department = String(body?.department || '').trim()
      const role = String(body?.role || '').trim()
      if (!username || !name || !phone || !email || !department || !role) return fail('用户信息不完整')
      if (systemUsers.some((item) => item.username === username)) return fail('该账号已存在')
      if (!ROLE_OPTIONS.includes(role)) return fail('角色不合法')

      const record = {
        id: systemUsers.reduce((max, item) => Math.max(max, item.id), 0) + 1,
        username,
        name,
        role,
        phone,
        email,
        department,
        base: '-',
        status: '启用',
        lastLogin: '-'
      }
      systemUsers.unshift(record)
      return ok(record, '新增用户成功')
    }
  },
  {
    url: '/api/system/users',
    method: 'put',
    response: ({ body }) => {
      const record = systemUsers.find((item) => item.id === body?.id)
      if (!record) return fail('用户不存在', 404)
      if (body?.role && !ROLE_OPTIONS.includes(body.role)) return fail('角色不合法')
      Object.assign(record, {
        username: body?.username ?? record.username,
        name: body?.name ?? record.name,
        phone: body?.phone ?? record.phone,
        email: body?.email ?? record.email,
        department: body?.department ?? record.department,
        role: body?.role ?? record.role
      })
      return ok(record, '编辑用户成功')
    }
  },
  {
    url: '/api/system/users',
    method: 'delete',
    response: ({ query }) => {
      const id = Number(query.id)
      const index = systemUsers.findIndex((item) => item.id === id)
      if (index === -1) return fail('用户不存在', 404)
      systemUsers.splice(index, 1)
      return ok(null, '用户已删除')
    }
  },
  {
    url: '/api/system/users/role',
    method: 'put',
    response: ({ body }) => {
      const record = systemUsers.find((item) => item.id === body?.id)
      if (!record) return fail('用户不存在', 404)
      const role = String(body?.role || '')
      if (!ROLE_OPTIONS.includes(role)) return fail('角色不合法')
      record.role = role
      return ok(record, `已将「${record.name}」的角色调整为「${role}」`)
    }
  },
  {
    url: '/api/system/roles',
    method: 'get',
    response: () => ok({
      roles: systemRoles,
      permissionTree: systemPermissionTree,
      permissions: systemRolePermissions
    })
  },
  {
    url: '/api/system/roles',
    method: 'post',
    response: ({ body }) => {
      const name = String(body?.name || '').trim()
      const desc = String(body?.desc || '').trim()
      if (!name || !desc) return fail('角色名称与描述不能为空')
      if (systemRoles.some((item) => item.name === name)) return fail('该角色名称已存在')

      const key = `role_${Date.now()}`
      const record = { key, name, desc, userCount: 0 }
      systemRoles.push(record)
      systemRolePermissions[key] = ['dashboard']
      return ok(record, `新增角色「${name}」成功`)
    }
  },
  {
    url: '/api/system/roles/permissions',
    method: 'put',
    response: ({ body }) => {
      const key = String(body?.roleKey || '')
      if (!key || !systemRolePermissions[key]) return fail('角色不存在', 404)
      const checkedKeys = Array.isArray(body?.checkedKeys) ? body.checkedKeys : []
      systemRolePermissions[key] = checkedKeys
      return ok({ key, checkedKeys }, `已保存权限，共 ${checkedKeys.length} 项`)
    }
  },
  {
    url: '/api/system/logs',
    method: 'get',
    response: ({ query }) => {
      const type = query.type === 'operation' ? 'operation' : 'login'
      const keyword = String(query.keyword || '').trim().toLowerCase()
      const status = query.status || ''
      const source = type === 'operation' ? systemOperationLogs : systemLoginLogs
      const list = source.filter((item) => {
        const matchKeyword =
          !keyword ||
          item.username.toLowerCase().includes(keyword) ||
          item.name.toLowerCase().includes(keyword) ||
          item.ip.toLowerCase().includes(keyword)
        return matchKeyword && (!status || item.status === status)
      })
      return ok({ type, list })
    }
  }
]
