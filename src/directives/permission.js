import { useUserStore } from '@/stores/user'

function hasPermission(value) {
  const store = useUserStore()
  const permissions = store.permissions || []
  if (permissions.includes('*:*:*')) return true
  const required = Array.isArray(value) ? value : [value]
  return required.some((item) => permissions.includes(item))
}

export default {
  install(app) {
    app.directive('permission', {
      mounted(el, binding) {
        if (!hasPermission(binding.value)) {
          el.parentNode?.removeChild(el)
        }
      }
    })
  }
}
