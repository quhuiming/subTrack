<script setup lang="ts">
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import SummaryCard from '../../components/SummaryCard.vue'
import BudgetProgress from '../../components/BudgetProgress.vue'
import StatusBadge from '../../components/StatusBadge.vue'
import { getDashboard } from '../../api/statistics'
import type { Bill, Dashboard, Subscription } from '../../types/models'

const dashboard = ref<Dashboard>({
  monthlyExpected: 0,
  monthlyPaid: 0,
  pendingBillCount: 0,
  upcomingSubscriptionCount: 0,
  budgetUsageRate: 0,
  upcomingSubscriptions: [],
  recentBills: []
})
const loading = ref(false)

onShow(async () => {
  loading.value = true
  try {
    dashboard.value = await getDashboard()
  } catch (error) {
    uni.showToast({ title: error instanceof Error ? error.message : '首页数据加载失败', icon: 'none' })
  } finally {
    loading.value = false
  }
})

const budgetText = computed(() => `已支付 ¥${dashboard.value.monthlyPaid}`)
const monthText = computed(() => {
  const [year, month] = currentMonth.split('-')
  return `${year}年${Number(month)}月`
})
const subscriptionIcon = (index: number) => ['云', '域', 'AI'][index] || '订'
const billIcon = (bill: Bill) => bill.status === 'PAID' ? '✓' : '!'
const go = (url: string) => uni.navigateTo({ url })
const goBillAdd = () => uni.navigateTo({ url: '/pages/bill/edit' })
const goStats = () => uni.switchTab({ url: '/pages/statistics/index' })
const showCalendarToast = () => uni.showToast({ title: '日历将在后续版本提供', icon: 'none' })
</script>

<template>
  <view class="page home-page">
    <view class="topbar">
      <view>
        <text class="screen-title">首页</text>
        <view class="month-line">
          <text>{{ monthText }}</text>
          <text class="chevron">⌄</text>
        </view>
        <text class="subtitle">本月支出概览</text>
      </view>
      <view class="bell">⌾</view>
    </view>

    <view class="summary-grid">
      <SummaryCard title="本月预计支出" :value="`¥${dashboard.monthlyExpected}`" icon="钱" />
      <SummaryCard title="本月已支付" :value="`¥${dashboard.monthlyPaid}`" tone="green" icon="卡" />
      <SummaryCard title="待支付账单数" :value="dashboard.pendingBillCount" tone="warning" icon="单" />
      <SummaryCard title="即将到期订阅" :value="dashboard.upcomingSubscriptionCount" tone="danger" icon="钟" />
    </view>

    <view class="card quick-card">
      <text class="section-title">快捷操作</text>
      <view class="quick-grid">
        <view class="quick-item" @tap="go('/pages/subscription/edit')"><view class="quick-icon primary">+</view><text>添加订阅</text></view>
        <view class="quick-item" @tap="goBillAdd"><view class="quick-icon blue">单</view><text>添加账单</text></view>
        <view class="quick-item" @tap="showCalendarToast"><view class="quick-icon green">历</view><text>查看日历</text></view>
        <view class="quick-item" @tap="goStats"><view class="quick-icon chart">图</view><text>查看统计</text></view>
      </view>
    </view>

    <view class="card budget-card">
      <view class="section-head">
        <text class="section-title">本月预算使用率</text>
        <view class="remind-pill">预算提醒</view>
      </view>
      <view class="budget-row">
        <text class="muted">{{ budgetText }}</text>
        <text class="budget-rate">{{ dashboard.budgetUsageRate }}%</text>
      </view>
      <BudgetProgress :rate="dashboard.budgetUsageRate" />
      <text class="budget-warning">{{ dashboard.pendingBillCount ? `本月还有 ${dashboard.pendingBillCount} 笔待支付，请注意控制支出` : '本月暂无待支付账单' }}</text>
    </view>

    <view class="card">
      <view class="section-head">
        <text class="section-title">即将到期订阅</text>
        <text class="section-link">查看全部 ›</text>
      </view>
      <view v-for="(item, index) in dashboard.upcomingSubscriptions.slice(0, 3)" :key="item.id" class="row-line">
        <view class="list-main">
          <view class="icon-box" :class="index === 1 ? 'icon-green' : index === 2 ? 'icon-purple' : 'icon-blue'">{{ subscriptionIcon(index) }}</view>
          <view>
            <text class="item-title">{{ item.name }}</text>
            <text class="item-meta">{{ index + 3 }}天后到期 · {{ item.nextBillingDate.slice(5) }}</text>
          </view>
        </view>
        <view class="list-side">
          <text class="item-price">¥{{ item.amount }}/{{ item.cycleType === 'YEARLY' ? '年' : '月' }}</text>
          <StatusBadge :text="index === 1 ? '待处理' : index === 2 ? '自动续费' : '即将到期'" :type="index === 2 ? 'primary' : 'warning'" />
        </view>
      </view>
      <view v-if="!loading && !dashboard.upcomingSubscriptions.length" class="empty-line">暂无即将到期订阅</view>
    </view>

    <view class="card">
      <view class="section-head">
        <text class="section-title">最近账单</text>
        <text class="section-link">更多 ›</text>
      </view>
      <view v-for="bill in dashboard.recentBills" :key="bill.id" class="row-line">
        <view class="list-main">
          <view class="icon-box" :class="bill.status === 'PAID' ? 'icon-green' : 'icon-orange'">{{ billIcon(bill) }}</view>
          <view>
            <text class="item-title">{{ bill.billName }}</text>
            <text class="item-meta">{{ bill.dueDate.slice(5) }}</text>
          </view>
        </view>
        <view class="list-side">
          <text class="item-price">¥{{ bill.amount }}</text>
          <StatusBadge :text="bill.status" :type="bill.status === 'PAID' ? 'success' : 'warning'" />
        </view>
      </view>
      <view v-if="!loading && !dashboard.recentBills.length" class="empty-line">暂无最近账单</view>
    </view>
  </view>
</template>

<style scoped>
.home-page { padding-top: 48rpx; }
.month-line {
  display: flex;
  align-items: center;
  gap: 12rpx;
  color: #009f95;
  font-size: 44rpx;
  line-height: 1;
  font-weight: 900;
  margin-bottom: 14rpx;
}
.chevron { font-size: 32rpx; }
.subtitle { color: #667085; font-size: 28rpx; }
.summary-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 22rpx;
  margin-bottom: 24rpx;
}
.quick-card { padding-top: 24rpx; }
.quick-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 26rpx;
  margin-top: 22rpx;
}
.quick-item {
  min-width: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 14rpx;
  color: #101828;
  font-size: 24rpx;
  font-weight: 700;
}
.quick-icon {
  width: 86rpx;
  height: 86rpx;
  border-radius: 18rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 34rpx;
  font-weight: 900;
}
.quick-icon.primary { color: #009f95; background: #dff8f4; }
.quick-icon.blue { color: #1677ff; background: #e8f2ff; }
.quick-icon.green { color: #12b76a; background: #e7f8ef; }
.quick-icon.chart { color: #1677ff; background: #edf4ff; }
.remind-pill {
  height: 48rpx;
  padding: 0 20rpx;
  border-radius: 999rpx;
  background: #dff8f4;
  color: #009f95;
  display: flex;
  align-items: center;
  font-size: 24rpx;
  font-weight: 800;
}
.budget-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16rpx;
}
.budget-rate {
  color: #009f95;
  font-size: 42rpx;
  font-weight: 900;
}
.budget-warning {
  display: block;
  margin-top: 18rpx;
  color: #ff6a00;
  font-size: 26rpx;
}
.list-main {
  display: flex;
  align-items: center;
  gap: 20rpx;
  min-width: 0;
}
.item-title {
  display: block;
  max-width: 330rpx;
  color: #101828;
  font-size: 30rpx;
  font-weight: 900;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.item-meta {
  display: block;
  margin-top: 8rpx;
  color: #667085;
  font-size: 24rpx;
}
.list-side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10rpx;
}
.item-price {
  color: #101828;
  font-size: 28rpx;
  font-weight: 800;
}
.empty-line {
  padding: 32rpx 0 8rpx;
  color: #98a2b3;
  text-align: center;
  font-size: 26rpx;
}
</style>
