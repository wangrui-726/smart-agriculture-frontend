<template>
  <div class="h5-layout">
    <div class="h5-shell">
      <router-view />
    </div>
  </div>
</template>

<script setup>
// H5 独立布局：消费者扫码进入，不加载 PC 侧边栏与顶部导航
</script>

<style scoped>
.h5-layout {
  --van-primary-color: #16a75c;
  --van-success-color: #16a75c;
  --van-danger-color: #e5484d;
  --van-text-color: #16233a;
  --van-background: #ffffff;
  --van-cell-vertical-padding: 0.75rem;
  --van-cell-horizontal-padding: 0.875rem;

  width: 100%;
  min-height: 100vh;
  overflow-x: hidden;
  background:
    radial-gradient(circle at 88% 4%, rgba(52, 199, 123, 0.16), transparent 42%),
    linear-gradient(180deg, #edf8f1 0%, #f4faf6 34%, #f7faf8 100%);
  color: #16233a;
  font-family: "PingFang SC", "Microsoft YaHei", "Helvetica Neue", Arial, sans-serif;
}

.h5-shell {
  width: 100%;
  min-height: 100vh;
  margin: 0 auto;
  overflow-x: hidden;
  padding-bottom: env(safe-area-inset-bottom);
}

/* 手机端限宽居中；PC 宽屏（≥768px）整页宽屏布局 */
@media (max-width: 767px) {
  .h5-shell {
    max-width: 480px;
  }
}
</style>

<style>
/* 手机端：Vant 固定导航与 480px 内容区对齐；PC 宽屏通栏 *//* 手机端：Vant 固定导航与 480px 内容区对齐；PC 宽屏通栏 */
@media (max-width: 767px) {
  .h5-layout .van-nav-bar--fixed {
    left: 50%;
    width: 100%;
    max-width: 480px;
    transform: translateX(-50%);
  }
}

/* PC 宽屏：底部弹窗收窄居中，避免整屏拉宽 */
@media (min-width: 768px) {
  .h5-layout .van-popup--bottom {
    left: 50%;
    right: auto;
    width: 640px;
    max-width: 92vw;
    margin-left: -320px;
  }
}
</style>
