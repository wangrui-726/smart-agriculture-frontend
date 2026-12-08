<template>
  <div class="not-found">
    <div class="not-found__inner">
      <div class="not-found__code">404</div>
      <h2>页面走丢了</h2>
      <p>您访问的页面不存在或已被移除，请检查地址是否正确。</p>
      <div class="not-found__actions">
        <el-button type="primary" @click="router.push('/dashboard/overview')">返回首页</el-button>
        <el-button @click="router.back()">返回上一页</el-button>
      </div>
    </div>
    <div class="not-found__decor" aria-hidden="true">
      <span class="leaf leaf--1"></span>
      <span class="leaf leaf--2"></span>
      <span class="leaf leaf--3"></span>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<style scoped>
.not-found {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  overflow: hidden;
  background: radial-gradient(circle at 50% 35%, #ffffff 0%, #f3f7fb 58%, #eaf3ee 100%);
  padding: 24px;
}

.not-found__inner {
  position: relative;
  z-index: 1;
  text-align: center;
}

.not-found__code {
  font-size: 123px;
  font-weight: 800;
  line-height: 1;
  letter-spacing: 8px;
  background: linear-gradient(120deg, #16a75c, #34c77b);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  user-select: none;
}

.not-found__inner h2 {
  margin: 18px 0 8px;
  font-size: 27px;
  color: var(--text-primary);
}

.not-found__inner p {
  margin: 0 0 26px;
  font-size: 17px;
  color: var(--text-muted);
}

.not-found__actions {
  display: flex;
  gap: 12px;
  justify-content: center;
}

.not-found__decor .leaf {
  position: absolute;
  border-radius: 100% 0 100% 0;
  opacity: 0.14;
}

.leaf--1 {
  width: 220px;
  height: 220px;
  left: 8%;
  bottom: 8%;
  background: #16a75c;
  transform: rotate(18deg);
}

.leaf--2 {
  width: 150px;
  height: 150px;
  right: 12%;
  top: 12%;
  background: #16a75c;
  transform: rotate(40deg);
}

.leaf--3 {
  width: 90px;
  height: 90px;
  right: 22%;
  bottom: 18%;
  background: #16a75c;
  transform: rotate(-20deg);
}

@media (max-width: 768px) {
  .not-found__code {
    font-size: 83px;
  }
}
</style>
