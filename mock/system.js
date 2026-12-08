import { ok, fail, paginate } from './_utils'
import { resolveUser, currentTenantId } from './_guard'
import { tenants, menuRecords, staffs } from './data/system'

function buildTree(list, parentId = null) {
  return list
    .filter((item) => item.parentId === parentId)
    .sort((a, b) => a.sort - b.sort)
    .map((item) => ({
      ...item,
      children: buildTree(list, item.id)
    }))
}

function filterTree(nodes, { keyword = '', type = '', status = '' }) {
  return nodes
    .map((node) => {
      const children = filterTree(node.children || [], { keyword, type, status })
      const keywordMatched =
        !keyword ||
        node.name.includes(keyword) ||
        (node.path || '').includes(keyword) ||
        (node.permission || '').includes(keyword)
      const matched =
        keywordMatched && (!type || node.type === type) && (!status || node.status === status)
      if (matched || children.length) return { ...node, children }
      return null
    })
    .filter(Boolean)
}

function uniqueCode(code, excludeId) {
  return tenants.some((item) => item.code === code && item.id !== excludeId)
}

export default [
  {
    url: '/api/system/menu/tree',
    method: 'get',
    response: ({ headers, query }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const tree = filterTree(buildTree(menuRecords), {
        keyword: query.keyword || '',
        type: query.type || '',
        status: query.status || ''
      })
      return ok(tree)
    }
  },
  {
    url: '/api/system/menu',
    method: 'post',
    response: ({ headers, body }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      if (!body?.name) return fail('菜单名称不能为空')
      if (body.type !== 'button' && !body.path) return fail('路由路径不能为空')
      if (body.type === 'menu' && !body.component) return fail('组件路径不能为空')
      const duplicated =
        body.type !== 'button' &&
        menuRecords.some((item) => item.type !== 'button' && item.path === body.path)
      if (duplicated) return fail('该路由路径已存在')
      const record = {
        id: `M${Date.now()}`,
        parentId: body.parentId || null,
        name: body.name,
        type: body.type || 'menu',
        path: body.path || '',
        component: body.component || '',
        permission: body.permission || '',
        icon: body.icon || '',
        sort: Number(body.sort) || 0,
        status: body.status || 'active'
      }
      menuRecords.push(record)
      return ok(record, '菜单创建成功')
    }
  },
  {
    url: '/api/system/menu',
    method: 'put',
    response: ({ headers, body }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const record = menuRecords.find((item) => item.id === body?.id)
      if (!record) return fail('菜单不存在', 404)
      if (body.parentId === record.id) return fail('上级菜单不能选择自身')
      const allowed = ['parentId', 'name', 'type', 'path', 'component', 'permission', 'icon', 'sort', 'status']
      allowed.forEach((key) => {
        if (body[key] !== undefined) record[key] = key === 'sort' ? Number(body[key]) : body[key]
      })
      return ok(record, '菜单更新成功')
    }
  },
  {
    url: '/api/system/menu',
    method: 'delete',
    response: ({ headers, query }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const record = menuRecords.find((item) => item.id === query.id)
      if (!record) return fail('菜单不存在', 404)
      if (menuRecords.some((item) => item.parentId === record.id)) {
        return fail('该菜单存在子节点，请先删除子菜单')
      }
      menuRecords.splice(menuRecords.indexOf(record), 1)
      return ok(null, '菜单已删除')
    }
  },
  {
    url: '/api/system/tenant/list',
    method: 'get',
    response: ({ headers, query }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const keyword = (query.keyword || '').trim()
      const status = query.status || ''
      const plan = query.plan || ''
      const list = tenants.filter((item) => {
        const keywordMatched = !keyword || item.name.includes(keyword) || item.code.includes(keyword)
        const statusMatched = !status || item.status === status
        const planMatched = !plan || item.plan === plan
        return keywordMatched && statusMatched && planMatched
      })
      return ok(paginate(list, query))
    }
  },
  {
    url: '/api/system/tenant',
    method: 'post',
    response: ({ headers, body }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      if (!body?.name || !body?.code) return fail('租户名称与编码不能为空')
      if (uniqueCode(body.code)) return fail('租户编码已存在')
      const record = {
        id: `tenant${String(tenants.length + 1).padStart(3, '0')}`,
        name: body.name,
        shortName: body.shortName || body.name,
        code: body.code,
        contact: body.contact || '',
        phone: body.phone || '',
        status: body.status || 'active',
        plan: body.plan || '基础版',
        createdAt: new Date().toISOString().slice(0, 10)
      }
      tenants.push(record)
      return ok(record, '租户创建成功')
    }
  },
  {
    url: '/api/system/tenant',
    method: 'put',
    response: ({ headers, body }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const record = tenants.find((item) => item.id === body?.id)
      if (!record) return fail('租户不存在', 404)
      if (body.code && uniqueCode(body.code, record.id)) return fail('租户编码已存在')
      const allowed = ['name', 'shortName', 'code', 'contact', 'phone', 'status', 'plan']
      allowed.forEach((key) => {
        if (body[key] !== undefined) record[key] = body[key]
      })
      return ok(record, '租户更新成功')
    }
  },
  {
    url: '/api/system/tenant/status',
    method: 'put',
    response: ({ headers, body }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const record = tenants.find((item) => item.id === body?.id)
      if (!record) return fail('租户不存在', 404)
      record.status = body.status === 'active' ? 'active' : 'disabled'
      return ok(record, record.status === 'active' ? '租户已启用' : '租户已停用')
    }
  },
  {
    url: '/api/system/staff/list',
    method: 'get',
    response: ({ headers, query }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const tenantId = currentTenantId({ headers }, user)
      const keyword = (query.keyword || '').trim()
      const role = query.role || ''
      const status = query.status || ''
      const list = staffs.filter((item) => {
        const tenantMatched = item.tenantId === tenantId
        const keywordMatched = !keyword || item.name.includes(keyword) || item.staffNo.includes(keyword)
        const roleMatched = !role || item.role === role
        const statusMatched = !status || item.status === status
        return tenantMatched && keywordMatched && roleMatched && statusMatched
      })
      return ok(paginate(list, query))
    }
  },
  {
    url: '/api/system/staff',
    method: 'post',
    response: ({ headers, body }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      if (!body?.name || !body?.staffNo) return fail('姓名与工号不能为空')
      const tenantId = currentTenantId({ headers }, user)
      if (staffs.some((item) => item.tenantId === tenantId && item.staffNo === body.staffNo)) {
        return fail('该工号已存在')
      }
      const record = {
        id: `S-${Date.now()}`,
        tenantId,
        name: body.name,
        staffNo: body.staffNo,
        role: body.role || '种植农户',
        plotName: body.plotName || '',
        phone: body.phone || '',
        hireDate: body.hireDate || new Date().toISOString().slice(0, 10),
        monthHours: Number(body.monthHours) || 0,
        status: body.status || 'active',
        attendanceRate: Number(body.attendanceRate) || 96
      }
      staffs.push(record)
      return ok(record, '人员创建成功')
    }
  },
  {
    url: '/api/system/staff',
    method: 'put',
    response: ({ headers, body }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const tenantId = currentTenantId({ headers }, user)
      const record = staffs.find((item) => item.id === body?.id && item.tenantId === tenantId)
      if (!record) return fail('人员不存在', 404)
      if (
        body.staffNo &&
        staffs.some(
          (item) => item.id !== record.id && item.tenantId === tenantId && item.staffNo === body.staffNo
        )
      ) {
        return fail('该工号已存在')
      }
      const allowed = ['name', 'staffNo', 'role', 'plotName', 'phone', 'hireDate', 'monthHours', 'status']
      allowed.forEach((key) => {
        if (body[key] !== undefined) {
          record[key] = key === 'monthHours' ? Number(body[key]) : body[key]
        }
      })
      return ok(record, '人员信息已更新')
    }
  },
  {
    url: '/api/system/staff/worktime',
    method: 'get',
    response: ({ headers }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const tenantId = currentTenantId({ headers }, user)
      const list = staffs.filter((item) => item.tenantId === tenantId)
      const staffHours = list
        .slice()
        .sort((a, b) => b.monthHours - a.monthHours)
        .map((item) => ({ name: item.name, hours: item.monthHours }))
      const roleMap = {}
      list.forEach((item) => {
        roleMap[item.role] = (roleMap[item.role] || 0) + 1
      })
      const roles = Object.entries(roleMap).map(([name, value]) => ({ name, value }))
      // 工作量统计：按地块汇总本月投入工时，反映各片区作业强度
      const plotMap = {}
      list.forEach((item) => {
        const key = item.plotName || '未分配地块'
        plotMap[key] = (plotMap[key] || 0) + item.monthHours
      })
      const plotWorkload = Object.entries(plotMap)
        .sort((a, b) => b[1] - a[1])
        .slice(0, 6)
        .map(([name, hours]) => ({ name, hours }))
      return ok({
        staffHours,
        roles,
        plotWorkload,
        avgHours: list.length
          ? Number((list.reduce((sum, item) => sum + item.monthHours, 0) / list.length).toFixed(1))
          : 0
      })
    }
  }
]
