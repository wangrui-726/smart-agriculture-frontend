<template>
  <el-button
    v-bind="$attrs"
    :type="type"
    :plain="plain"
    @click="handleClick"
  >
    <slot />
  </el-button>
</template>

<script setup>
import { ElMessageBox } from 'element-plus'

defineOptions({ inheritAttrs: false })

const props = defineProps({
  type: { type: String, default: 'danger' },
  plain: { type: Boolean, default: false },
  title: { type: String, default: '操作确认' },
  content: { type: String, default: '该操作不可撤销，是否继续？' },
  confirmText: { type: String, default: '确定' },
  cancelText: { type: String, default: '取消' }
})

const emit = defineEmits(['confirm'])

async function handleClick() {
  try {
    await ElMessageBox.confirm(props.content, props.title, {
      confirmButtonText: props.confirmText,
      cancelButtonText: props.cancelText,
      type: 'warning',
      draggable: true
    })
    emit('confirm')
  } catch {
    // 用户取消
  }
}
</script>
