<script setup>
import { reactive, ref } from 'vue'
import { showToast } from 'vant'
import { createMobileHarvest, uploadMobilePhoto } from '@/api/mobile'

const showCalendar = ref(false)
const photoList = ref([])

const form = reactive({
  crop: '番茄',
  parcel: '1 号温室',
  date: '2026-11-03',
  yield: '',
  grade: 'A',
  remark: ''
})

const formatDate = (date) => {
  const year = date.getFullYear()
  const month = `${date.getMonth() + 1}`.padStart(2, '0')
  const day = `${date.getDate()}`.padStart(2, '0')
  return `${year}-${month}-${day}`
}

const onConfirmDate = (date) => {
  form.date = formatDate(date)
  showCalendar.value = false
}

const onSubmit = async () => {
  if (!photoList.value.length) {
    showToast('请上传采收照片')
    return
  }

  try {
    const photos = []
    for (const item of photoList.value) {
      if (item.file) {
        const uploaded = await uploadMobilePhoto(item.file)
        photos.push(uploaded.url)
      } else if (item.content || item.url) {
        photos.push(item.content || item.url)
      }
    }
    await createMobileHarvest({
      crop: form.crop,
      parcel: form.parcel,
      date: form.date,
      yield: Number(form.yield),
      grade: form.grade,
      remark: form.remark,
      photos
    })
    showToast({ type: 'success', message: '采收登记已提交' })
  } catch {
    // 错误提示由请求拦截器统一处理
  }
}
</script>

<template>
  <div class="mobile-harvest">
    <van-nav-bar title="采收登记" fixed placeholder />

    <van-form class="harvest-form" @submit="onSubmit">
      <van-cell-group inset>
        <van-field
          v-model="form.crop"
          name="crop"
          label="作物"
          placeholder="请输入作物"
          :rules="[{ required: true, message: '请输入作物' }]"
        />
        <van-field
          v-model="form.parcel"
          name="parcel"
          label="地块"
          placeholder="请输入地块"
          :rules="[{ required: true, message: '请输入地块' }]"
        />
        <van-field
          v-model="form.date"
          is-link
          readonly
          name="date"
          label="采收日期"
          placeholder="请选择采收日期"
          :rules="[{ required: true, message: '请选择采收日期' }]"
          @click="showCalendar = true"
        />
        <van-field
          v-model="form.yield"
          type="number"
          name="yield"
          label="产量（kg）"
          placeholder="请输入产量"
          :rules="[{ required: true, message: '请输入产量' }]"
        />
        <van-field name="grade" label="品级" :rules="[{ required: true, message: '请选择品级' }]">
          <template #input>
            <van-radio-group v-model="form.grade" direction="horizontal">
              <van-radio name="A">A 级</van-radio>
              <van-radio name="B">B 级</van-radio>
              <van-radio name="C">C 级</van-radio>
            </van-radio-group>
          </template>
        </van-field>
        <van-field
          v-model="form.remark"
          type="textarea"
          rows="2"
          autosize
          name="remark"
          label="备注"
          placeholder="请输入备注"
        />
      </van-cell-group>

      <div class="section-title">采收照片</div>
      <van-cell-group inset>
        <div class="uploader-box">
          <van-uploader v-model="photoList" multiple :max-count="3" capture="camera" upload-text="拍照上传" />
        </div>
      </van-cell-group>

      <div class="submit-area">
        <van-button round block type="primary" native-type="submit">提交登记</van-button>
      </div>
    </van-form>

    <van-calendar v-model:show="showCalendar" :min-date="new Date(2026, 0, 1)" @confirm="onConfirmDate" />
  </div>
</template>

<style scoped>
.mobile-harvest {
  min-height: calc(100vh - 64px);
  background: #f7f8fa;
}

.harvest-form {
  padding-top: 12px;
}

.section-title {
  margin: 18px 18px 10px;
  color: #334155;
  font-weight: 600;
}

.uploader-box {
  padding: 16px;
}

.submit-area {
  padding: 20px 16px 28px;
}
</style>
