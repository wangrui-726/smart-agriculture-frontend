import { reactive, ref, toRef } from 'vue'

export function useTable(fetcher, initialQuery = {}, options = {}) {
  const defaults = { ...initialQuery }
  const query = reactive({ ...defaults })
  const state = reactive({
    list: [],
    total: 0,
    loading: false,
    error: false
  })
  const page = ref(1)
  const pageSize = ref(options.pageSize || 10)

  async function load() {
    state.loading = true
    state.error = false
    try {
      const res = await fetcher({ ...query, page: page.value, pageSize: pageSize.value })
      const list = Array.isArray(res) ? res : res?.list || []
      state.list = list
      state.total = Array.isArray(res) ? list.length : res?.total ?? list.length
    } catch {
      state.error = true
      state.list = []
      state.total = 0
    } finally {
      state.loading = false
    }
  }

  function search() {
    page.value = 1
    return load()
  }

  function reset() {
    Object.keys(query).forEach((key) => delete query[key])
    Object.assign(query, { ...defaults })
    page.value = 1
    return load()
  }

  function handlePageChange(current, size) {
    page.value = current
    pageSize.value = size
    return load()
  }

  return {
    query,
    list: toRef(state, 'list'),
    total: toRef(state, 'total'),
    loading: toRef(state, 'loading'),
    error: toRef(state, 'error'),
    page,
    pageSize,
    load,
    search,
    reset,
    handlePageChange
  }
}
