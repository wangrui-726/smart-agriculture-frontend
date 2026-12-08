import { ok, fail, encodeToken } from './_utils'
import { resolveUser } from './_guard'
import { tenants, users, menusByRole } from './data/system'

function publicUser(user) {
  const { password, ...rest } = user
  return rest
}

function loginResult(user) {
  return ok(
    {
      token: encodeToken({ u: user.username, t: user.tenantId, ts: Date.now() }),
      userInfo: publicUser(user),
      roles: [user.roleKey],
      permissions: user.permissions
    },
    '登录成功'
  )
}

export default [
  {
    url: '/api/auth/login',
    method: 'post',
    response: ({ body }) => {
      const username = String(body?.username || '').trim()
      const password = String(body?.password || '')
      const tenantId = body?.tenantId || 'tenant001'
      const tenant = tenants.find((item) => item.id === tenantId)
      if (!tenant) return fail('所选租户不存在', 404)
      if (tenant.status !== 'active') return fail('该租户已停用，请联系平台管理员', 403)

      const user = users.find((item) => item.username === username)
      if (!user || user.password !== password) return fail('账号或密码错误', 401)
      if (user.tenantId !== tenantId) return fail('该账号不属于所选租户，请切换租户', 403)

      return loginResult(user)
    }
  },
  {
    // 移动端短信验证码登录：演示验证码固定为 123456，按手机号匹配已注册用户
    url: '/api/auth/sms-login',
    method: 'post',
    response: ({ body }) => {
      const phone = String(body?.phone || '').trim()
      const code = String(body?.code || '')
      if (code !== '123456') return fail('验证码不正确')
      const user = users.find((item) => item.phone === phone)
      if (!user) return fail('该手机号未注册，请使用演示手机号 13800000055', 404)
      const tenant = tenants.find((item) => item.id === user.tenantId)
      if (!tenant || tenant.status !== 'active') return fail('该租户已停用，请联系平台管理员', 403)
      return loginResult(user)
    }
  },
  {
    url: '/api/auth/logout',
    method: 'post',
    response: () => ok(null, '已退出登录')
  },
  {
    url: '/api/auth/tenants',
    method: 'get',
    response: () => ok(tenants)
  },
  {
    url: '/api/auth/menus',
    method: 'get',
    response: ({ headers }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      return ok(menusByRole[user.roleKey] || [])
    }
  },
  {
    url: '/api/auth/profile',
    method: 'get',
    response: ({ headers }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      return ok(publicUser(user))
    }
  },
  {
    url: '/api/auth/profile',
    method: 'put',
    response: ({ headers, body }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      const allowed = ['realName', 'phone', 'email']
      allowed.forEach((key) => {
        if (body?.[key] !== undefined) user[key] = body[key]
      })
      return ok(publicUser(user), '个人资料已更新')
    }
  },
  {
    url: '/api/auth/password',
    method: 'put',
    response: ({ headers, body }) => {
      const user = resolveUser({ headers })
      if (!user) return fail('登录状态已失效，请重新登录', 401)
      if (user.password !== body?.oldPassword) return fail('原密码不正确')
      if (!body?.newPassword || String(body.newPassword).length < 6) {
        return fail('新密码长度至少 6 位')
      }
      user.password = body.newPassword
      return ok(null, '密码修改成功')
    }
  }
]
