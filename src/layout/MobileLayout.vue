<template>
  <div class="mobile-shell">
    <router-view />

    <van-tabbar :model-value="active" route fixed border safe-area-inset-bottom>
      <van-tabbar-item to="/m/dashboard" icon="wap-home-o">工作台</van-tabbar-item>
      <van-tabbar-item to="/m/env" icon="chart-trending-o">环境</van-tabbar-item>
      <van-tabbar-item to="/m/control" icon="setting-o">控制</van-tabbar-item>
      <van-tabbar-item to="/m/tasks" icon="orders-o">工单</van-tabbar-item>
      <van-tabbar-item to="/m/profile" icon="user-o">我的</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const active = computed(() => route.path)
</script>

<style scoped>
.mobile-shell {
  /* 移动端统一蓝绿渐变主题 */
  --m-gradient: linear-gradient(135deg, #16a75c 0%, #1699b8 55%, #2f7fe0 100%);
  --m-gradient-soft: linear-gradient(160deg, #e8f7f2 0%, #eaf2fd 55%, #f7f8fa 100%);
  --m-accent: #0f9d9b;
  --van-primary-color: #0f9d9b;

  min-height: 100vh;
  background: #f7f8fa;
  padding-bottom: 64px;
}
</style>

<!-- 移动端全局视觉规范：与 PC 端保持同一套圆角、阴影、配色语言 -->
<style>
.mobile-shell {
  --m-radius: 14px;
  --m-border: 1px solid #eef2f7;
  --m-shadow: 0 2px 10px rgba(15, 23, 42, 0.05);
}

/* 顶部导航 */
.mobile-shell .van-nav-bar {
  background: #ffffff;
  border-bottom: var(--m-border);
}

.mobile-shell .van-nav-bar::after {
  display: none;
}

.mobile-shell .van-nav-bar__title {
  color: #1f2937;
  font-weight: 600;
  font-size: 16px;
}

/* 卡片组 */
.mobile-shell .van-cell-group--inset {
  margin: 0 16px;
  border: var(--m-border);
  border-radius: var(--m-radius);
  overflow: hidden;
  box-shadow: var(--m-shadow);
}

.mobile-shell .van-cell {
  padding: 13px 16px;
  font-size: 14px;
  color: #334155;
}

.mobile-shell .van-cell__value {
  color: #1f2937;
}

.mobile-shell .van-cell::after {
  border-color: #f1f5f9;
}

/* 搜索框 */
.mobile-shell .van-search {
  padding: 12px 16px;
  background: transparent;
}

.mobile-shell .van-search__content {
  background: #ffffff;
  border: var(--m-border);
  border-radius: 10px;
  box-shadow: var(--m-shadow);
}

/* 提示条 */
.mobile-shell .van-notice-bar {
  margin: 12px 16px;
  padding: 9px 12px;
  border-radius: 10px;
  background: #eefaf6;
  color: #0f8a6a;
}

/* 标签 */
.mobile-shell .van-tag {
  border-radius: 999px;
  padding: 1px 8px;
}

/* 底部导航 */
.mobile-shell .van-tabbar {
  height: 56px;
  border-top: var(--m-border);
  box-shadow: 0 -4px 16px rgba(15, 23, 42, 0.06);
}

.mobile-shell .van-tabbar-item {
  font-size: 12px;
}

.mobile-shell .van-tabbar-item--active {
  font-weight: 600;
}

/* 弹窗 */
.mobile-shell .van-popup--bottom {
  border-radius: 16px 16px 0 0;
}

/* 主按钮：蓝绿渐变，与 PC 端品牌色一致 */
.mobile-shell .van-button--primary:not(.van-button--plain) {
  border: none;
  background: linear-gradient(135deg, #16a75c 0%, #1699b8 55%, #2f7fe0 100%);
  box-shadow: 0 6px 16px rgba(22, 153, 184, 0.24);
}

.mobile-shell .van-button--primary.van-button--plain {
  border: 1px solid #cdeee0;
  background: #f0fbf7;
  color: #0f8a6a;
  box-shadow: none;
}

/* 区块标题：左侧渐变竖条 */
.mobile-shell .section-title {
  position: relative;
  padding-left: 12px;
  font-size: 15px;
  font-weight: 600;
  color: #1f2937;
}

.mobile-shell .section-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  width: 4px;
  height: 14px;
  border-radius: 2px;
  transform: translateY(-50%);
  background: linear-gradient(180deg, #16a75c, #2f7fe0);
}

/* 通用白色卡片 */
.mobile-shell .parcel-card,
.mobile-shell .alert-card,
.mobile-shell .player-card,
.mobile-shell .snapshot-item,
.mobile-shell .metric-card {
  border: var(--m-border);
  border-radius: var(--m-radius);
  box-shadow: var(--m-shadow);
}

/* 工作台统计卡与快捷入口 */
.mobile-shell .stat-grid .van-grid-item__content {
  margin: 4px 6px;
  padding: 14px 10px;
  background: #ffffff;
  border: var(--m-border);
  border-radius: var(--m-radius);
  box-shadow: var(--m-shadow);
}

.mobile-shell .van-grid-item__content::after {
  border: none;
}

.mobile-shell .action-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  margin-bottom: 6px;
  border-radius: 14px;
}
</style>
