<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { ref } from 'vue'
import SummaryCard from '../../components/SummaryCard.vue'
import BudgetProgress from '../../components/BudgetProgress.vue'
import EmptyState from '../../components/EmptyState.vue'
import { getDashboard } from '../../api/statistics'
import type { Dashboard } from '../../types/models'

const dashboard = ref<Dashboard | null>(null)

onShow(async () => {
  try {
    dashboard.value = await getDashboard()
  } catch {
    dashboard.value = {
      monthlyExpected: 0,
      monthlyPaid: 0,
      pendingBillCount: 0,
      upcomingSubscriptionCount: 0,
      budgetUsageRate: 0,
      upcomingSubscriptions: [],
      recentBills: []
    }
  }
})

const go = (url: string) => uni.navigateTo({ url })
const goStats = () => uni.switchTab({ url: '/pages/statistics/index' })
const showCalendarToast = () => uni.showToast({ title: '日历将在后续版本提供', icon: 'none' })
</script>

<template>
  <view class="page">
    <text class="title">首页</text>
    <view class="grid">
      <SummaryCard title="本月预计支出" :value="`¥${dashboard?.monthlyExpected || 0}`" />
      <SummaryCard title="本月已支付" :value="`¥${dashboard?.monthlyPaid || 0}`" />
      <SummaryCard title="待支付账单数" :value="dashboard?.pendingBillCount || 0" tone="warning" />
      <SummaryCard title="即将到期订阅" :value="dashboard?.upcomingSubscriptionCount || 0" tone="danger" />
    </view>
    <view class="card actions">
      <button @tap="go('/pages/subscription/edit')">添加订阅</button>
      <button @tap="go('/pages/bill/index')">添加账单</button>
      <button @tap="showCalendarToast">查看日历</button>
      <button @tap="goStats">查看统计</button>
    </view>
    <view class="card">
      <text class="section-title">本月预算使用率</text>
      <BudgetProgress :rate="dashboard?.budgetUsageRate || 0" />
    </view>
    <view class="card">
      <text class="section-title">即将到期订阅</text>
      <EmptyState v-if="!dashboard?.upcomingSubscriptions.length" title="暂无即将到期订阅" />
      <view v-for="item in dashboard?.upcomingSubscriptions" :key="item.id" class="row">
        <text>{{ item.name }}</text><text>¥{{ item.amount }}</text>
      </view>
    </view>
    <view class="card">
      <text class="section-title">最近账单</text>
      <EmptyState v-if="!dashboard?.recentBills.length" title="暂无最近账单" />
      <view v-for="item in dashboard?.recentBills" :key="item.id" class="row">
        <text>{{ item.billName }}</text><text>¥{{ item.amount }}</text>
      </view>
    </view>
  </view>
</template>

<style scoped>
.grid { display: grid; grid-template-columns: 1fr 1fr; gap: 20rpx; }
.actions { display: grid; grid-template-columns: 1fr 1fr; gap: 18rpx; }
.actions button { background: #eefbf9; color: #009f95; border-radius: 16rpx; }
.section-title { display: block; font-weight: 800; margin-bottom: 24rpx; }
.row { display: flex; justify-content: space-between; padding: 20rpx 0; border-bottom: 1px solid #e6eaf0; }
</style>
