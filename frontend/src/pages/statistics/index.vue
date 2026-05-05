<script setup lang="ts">
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import SummaryCard from '../../components/SummaryCard.vue'
import { getCategoryShare, getMonthlyTrend, getOverview, getTopSpending } from '../../api/statistics'

const overview = ref({ monthlyTotal: 0, annualTotal: 0, budgetUsageRate: 0 })
const categories = ref<Array<{ categoryName: string; amount: number; percentage: number }>>([])
const trend = ref<Array<{ month: string; amount: number }>>([])
const top = ref<Array<{ name: string; amount: number; percentage: number }>>([])
const currentMonth = ref(new Date().toISOString().slice(0, 7))
const mode = ref<'month' | 'year'>('month')

async function load() {
  try {
    const remoteOverview = await getOverview(currentMonth.value)
    const remoteCategories = await getCategoryShare(currentMonth.value)
    const remoteTrend = await getMonthlyTrend()
    const remoteTop = await getTopSpending(currentMonth.value)
    overview.value = { ...overview.value, ...remoteOverview }
    categories.value = remoteCategories
    trend.value = remoteTrend
    top.value = remoteTop
  } catch (error) {
    uni.showToast({ title: error instanceof Error ? error.message : '统计加载失败', icon: 'none' })
  }
}

onShow(load)

function barHeight(amount: number) {
  const max = Math.max(...trend.value.map((item) => Number(item.amount)), 1)
  return `${Math.max(24, Number(amount) / max * 160)}rpx`
}

function changeMonth(offset: number) {
  const [year, month] = currentMonth.value.split('-').map(Number)
  const date = new Date()
  date.setFullYear(year, month - 1 + offset, 1)
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  currentMonth.value = `${y}-${m}`
  load()
}

function monthText() {
  const [year, month] = currentMonth.value.split('-')
  return `${year}年${Number(month)}月`
}
</script>

<template>
  <view class="page statistics-page">
    <view class="topbar">
      <text class="screen-title">统计</text>
      <view class="bell"><uni-icons type="notification" size="24" color="#101828" /></view>
    </view>

    <view class="stats-head">
      <view class="switch"><view class="switch-item" :class="{ active: mode === 'month' }" @tap="mode='month'">本月</view><view class="switch-item" :class="{ active: mode === 'year' }" @tap="mode='year'">本年</view></view>
      <view class="month-nav">
        <view class="month-arrow" @tap="changeMonth(-1)">
          <uni-icons type="left" size="20" color="#101828" />
        </view>
        <view class="month-pill">{{ monthText() }}</view>
        <view class="month-arrow" @tap="changeMonth(1)">
          <uni-icons type="right" size="20" color="#101828" />
        </view>
      </view>
    </view>

    <view class="metric-grid">
      <SummaryCard title="本月总支出" :value="`¥${overview.monthlyTotal}`" icon="stat-month" />
      <SummaryCard title="年度累计支出" :value="`¥${overview.annualTotal}`" tone="blue" icon="stat-year" />
      <SummaryCard title="预算使用率" :value="`${overview.budgetUsageRate}%`" tone="warning" icon="stat-budget" />
    </view>

    <view class="card">
      <view class="section-head">
        <text class="section-title">分类支出占比</text>
        <text class="section-link">本月分类 {{ categories.length }} 项 ›</text>
      </view>
      <view class="category-layout">
        <view class="donut">
          <view class="donut-hole"><text>¥{{ overview.monthlyTotal }}</text><text>总支出</text></view>
        </view>
        <view class="category-list">
          <view v-for="(item, index) in categories" :key="item.categoryName" class="category-row">
            <view class="legend" :class="`legend-${index}`"></view>
            <text class="cat-name">{{ item.categoryName }}</text>
            <text class="cat-amount">¥{{ item.amount }}</text>
            <text class="cat-percent">{{ item.percentage }}%</text>
          </view>
        </view>
      </view>
      <text v-if="!categories.length" class="empty-line">暂无分类支出数据</text>
    </view>

    <view class="card">
      <view class="section-head">
        <text class="section-title">近 12 个月支出趋势</text>
        <view class="pill">月度支出 ⌄</view>
      </view>
      <view class="chart">
        <view v-for="item in trend" :key="item.month" class="chart-col">
          <view class="bar-bg"><view class="bar-fill" :style="{ height: barHeight(item.amount) }"></view></view>
          <text>{{ item.month }}</text>
        </view>
      </view>
      <text v-if="!trend.length" class="empty-line">暂无趋势数据</text>
    </view>

    <view class="card">
      <view class="section-head">
        <text class="section-title">支出最高订阅排行</text>
        <text class="section-link">查看全部 ›</text>
      </view>
      <view v-for="(item, index) in top" :key="item.name" class="rank-row">
        <view class="rank-no" :class="{ medal: index < 3 }">{{ index + 1 }}</view>
        <text class="rank-name">{{ item.name }}</text>
        <text class="rank-amount">¥{{ item.amount }}</text>
        <text class="rank-percent">{{ item.percentage }}%</text>
      </view>
      <text v-if="!top.length" class="empty-line">暂无排行数据</text>
      <text class="updated">数据来自后端实时统计</text>
    </view>
  </view>
</template>

<style scoped>
.statistics-page {
  width: 100%;
  max-width: 430px;
  margin: 0 auto;
  box-sizing: border-box;
  padding: 54rpx 30rpx 170rpx;
  background:
    radial-gradient(circle at 12% 6%, rgba(0, 159, 149, 0.12), transparent 34%),
    linear-gradient(180deg, #fbfcfd 0%, #f4f7fb 100%);
}
.stats-head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 24rpx; }
.switch { display: flex; width: 260rpx; height: 76rpx; padding: 4rpx; border-radius: 18rpx; background: #fff; border: 1px solid #e7ebf2; }
.switch-item { flex: 1; display: flex; align-items: center; justify-content: center; color: #475467; font-weight: 800; border-radius: 14rpx; }
.switch-item.active { background: #009f95; color: #fff; }
.month-nav { display: flex; align-items: center; gap: 10rpx; }
.month-pill { height: 70rpx; padding: 0 24rpx; border-radius: 999rpx; background: #fff; border: 1px solid #e7ebf2; display: flex; align-items: center; justify-content: center; font-weight: 800; }
.month-arrow { width: 70rpx; height: 70rpx; padding: 0; border-radius: 50%; background: #fff; border: 1px solid #e7ebf2; display: flex; align-items: center; justify-content: center; }
.metric-grid { display: grid; grid-template-columns: 1fr; gap: 20rpx; margin-bottom: 24rpx; }
.category-layout { display: grid; grid-template-columns: 250rpx 1fr; gap: 28rpx; align-items: center; }
.donut { width: 236rpx; height: 236rpx; border-radius: 50%; background: conic-gradient(#12c7a5 0 34%, #1677ff 34% 64%, #7047eb 64% 80%, #ff8a1f 80% 91%, #ec5b8c 91% 100%); display: flex; align-items: center; justify-content: center; }
.donut-hole { width: 126rpx; height: 126rpx; border-radius: 50%; background: #fff; display: flex; flex-direction: column; align-items: center; justify-content: center; }
.donut-hole text:first-child { font-size: 28rpx; font-weight: 900; }
.donut-hole text:last-child { color: #667085; font-size: 22rpx; margin-top: 6rpx; }
.category-row { display: grid; grid-template-columns: 16rpx 1fr auto auto; gap: 12rpx; align-items: center; padding: 10rpx 0; font-size: 24rpx; }
.legend { width: 14rpx; height: 14rpx; border-radius: 50%; }
.legend-0 { background: #12c7a5; } .legend-1 { background: #1677ff; } .legend-2 { background: #7047eb; } .legend-3 { background: #ff8a1f; } .legend-4 { background: #ec5b8c; }
.cat-name { font-weight: 800; }
.cat-amount { color: #475467; }
.cat-percent { color: #667085; }
.chart { height: 230rpx; display: grid; grid-template-columns: repeat(12, 1fr); align-items: end; gap: 10rpx; }
.chart-col { display: flex; flex-direction: column; align-items: center; gap: 10rpx; color: #667085; font-size: 20rpx; }
.bar-bg { height: 170rpx; width: 22rpx; border-radius: 999rpx; background: #dff8f4; display: flex; align-items: flex-end; overflow: hidden; }
.bar-fill { width: 100%; border-radius: 999rpx; background: #00a99d; }
.rank-row { display: grid; grid-template-columns: 44rpx 1fr auto 76rpx; gap: 18rpx; align-items: center; padding: 18rpx 0; border-bottom: 1px solid #e7ebf2; }
.rank-no { width: 40rpx; height: 40rpx; border-radius: 50%; background: #eef2f7; color: #667085; display: flex; align-items: center; justify-content: center; font-size: 22rpx; font-weight: 900; }
.rank-no.medal { background: #f6c547; color: #fff; }
.rank-name { font-weight: 800; }
.rank-amount { font-weight: 900; }
.rank-percent { color: #ff6a00; text-align: right; }
.updated { display: block; margin-top: 22rpx; color: #98a2b3; text-align: center; font-size: 24rpx; }
.empty-line { display: block; padding: 28rpx 0 6rpx; color: #98a2b3; text-align: center; font-size: 26rpx; }
</style>
