<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { ref } from 'vue'
import SummaryCard from '../../components/SummaryCard.vue'
import EmptyState from '../../components/EmptyState.vue'
import { getCategoryShare, getMonthlyTrend, getOverview, getTopSpending } from '../../api/statistics'

const overview = ref({ monthlyTotal: 0, annualTotal: 0, budgetUsageRate: 0 })
const categories = ref<Array<{ categoryName: string; amount: number; percentage: number }>>([])
const trend = ref<Array<{ month: string; amount: number }>>([])
const top = ref<Array<{ name: string; amount: number; percentage: number }>>([])

onShow(async () => {
  try {
    overview.value = await getOverview()
    categories.value = await getCategoryShare()
    trend.value = await getMonthlyTrend()
    top.value = await getTopSpending()
  } catch {
    categories.value = []
  }
})
</script>

<template>
  <view class="page">
    <text class="title">统计</text>
    <view class="grid">
      <SummaryCard title="本月总支出" :value="`¥${overview.monthlyTotal}`" />
      <SummaryCard title="年度累计支出" :value="`¥${overview.annualTotal}`" tone="blue" />
      <SummaryCard title="预算使用率" :value="`${overview.budgetUsageRate}%`" tone="warning" />
    </view>
    <view class="card">
      <text class="section-title">分类支出占比</text>
      <EmptyState v-if="!categories.length" title="暂无分类统计" />
      <view v-for="item in categories" :key="item.categoryName" class="row">
        <text>{{ item.categoryName }}</text><text>¥{{ item.amount }} · {{ item.percentage }}%</text>
      </view>
    </view>
    <view class="card">
      <text class="section-title">近 12 个月支出趋势</text>
      <view v-for="item in trend" :key="item.month" class="row"><text>{{ item.month }}</text><text>¥{{ item.amount }}</text></view>
    </view>
    <view class="card">
      <text class="section-title">支出最高订阅排行</text>
      <view v-for="item in top" :key="item.name" class="row"><text>{{ item.name }}</text><text>¥{{ item.amount }}</text></view>
    </view>
  </view>
</template>

<style scoped>
.grid { display: grid; grid-template-columns: 1fr; gap: 20rpx; }
.section-title { display: block; font-weight: 800; margin-bottom: 24rpx; }
.row { display: flex; justify-content: space-between; padding: 18rpx 0; border-bottom: 1px solid #e6eaf0; }
</style>
