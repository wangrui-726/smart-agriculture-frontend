<template>
  <el-dialog
    v-model="visible"
    :title="title"
    :width="width"
    append-to-body
    destroy-on-close
    :close-on-click-modal="false"
    @closed="handleClosed"
  >
    <el-form ref="formRef" :model="formData" :rules="rules" :label-width="labelWidth">
      <slot />
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="loading" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref } from 'vue'

const visible = defineModel({ type: Boolean, default: false })

const props = defineProps({
  title: { type: String, default: '编辑' },
  width: { type: String, default: '560px' },
  labelWidth: { type: String, default: '100px' },
  formData: { type: Object, required: true },
  rules: { type: Object, default: () => ({}) },
  loading: Boolean
})

const emit = defineEmits(['submit', 'closed'])
const formRef = ref(null)

async function handleSubmit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
    emit('submit', props.formData)
  } catch {
    // 表单校验失败，保持弹窗
  }
}

function handleClosed() {
  formRef.value?.resetFields()
  emit('closed')
}
</script>
