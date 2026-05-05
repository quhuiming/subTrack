<script setup lang="ts">
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import SummaryCard from '../../components/SummaryCard.vue'
import BudgetProgress from '../../components/BudgetProgress.vue'
import StatusBadge from '../../components/StatusBadge.vue'
import { getDashboard } from '../../api/statistics'
import type { Bill, Dashboard, Subscription } from '../../types/models'

const createDefaultDashboard = (): Dashboard => ({
  monthlyExpected: 0,
  monthlyPaid: 0,
  pendingBillCount: 0,
  upcomingSubscriptionCount: 0,
  monthlyBudget: 0,
  budgetUsageRate: 0,
  upcomingSubscriptions: [],
  recentBills: []
})
const normalizeDashboard = (data: Partial<Dashboard> | null | undefined): Dashboard => {
  const fallback = createDefaultDashboard()
  return {
    ...fallback,
    ...data,
    upcomingSubscriptions: Array.isArray(data?.upcomingSubscriptions) ? data.upcomingSubscriptions : [],
    recentBills: Array.isArray(data?.recentBills) ? data.recentBills : []
  }
}
const dashboard = ref<Dashboard>(createDefaultDashboard())
const loading = ref(false)

onShow(async () => {
  loading.value = true
  try {
    dashboard.value = normalizeDashboard(await getDashboard())
  } catch (error) {
    uni.showToast({ title: error instanceof Error ? error.message : '首页数据加载失败', icon: 'none' })
  } finally {
    loading.value = false
  }
})

const money = (amount: number | string) => {
  const value = Number(amount || 0)
  if (value >= 1_000_000) {
    return `¥${(value / 10_000).toFixed(1)}万`
  } else if (value >= 10_000) {
    return `¥${(value / 10_000).toFixed(2)}万`
  }
  return `¥${value.toLocaleString('zh-CN', { maximumFractionDigits: value % 1 === 0 ? 0 : 2 })}`
}
const cycleText = (cycleType: Subscription['cycleType']) => cycleType === 'YEARLY' ? '年' : '月'
const daysUntil = (dateText: string) => {
  const today = new Date()
  const target = new Date(`${dateText}T00:00:00`)
  today.setHours(0, 0, 0, 0)
  return Math.max(0, Math.ceil((target.getTime() - today.getTime()) / 86400000))
}
const budgetWarning = computed(() => dashboard.value.pendingBillCount
  ? `预计本月仍有 ${dashboard.value.pendingBillCount} 笔待支付，请注意控制支出`
  : '本月暂无待支付账单')
const budgetRateText = computed(() => `${Math.round(Number(dashboard.value.budgetUsageRate || 0))}%`)
const subscriptionIcon = (index: number) => ['☁', '◎', 'AI'][index] || '订'
const subscriptionIconClass = (index: number) => index === 1 ? 'icon-green' : index === 2 ? 'icon-purple' : 'icon-blue'
const subscriptionTag = (item: Subscription, index: number) => item.autoRenew ? '自动续费' : index === 1 ? '待处理' : '即将到期'
const subscriptionTagType = (item: Subscription, index: number) => item.autoRenew ? 'primary' : index === 1 ? 'warning' : 'warning'
const categoryText = (item: Subscription) => item.remark || (item.name.includes('域名') ? '域名' : item.name.includes('AI') ? '效率工具' : '云服务')
const billIcon = (bill: Bill) => bill.status === 'PAID' ? '⌂' : '▰'
const billIconClass = (bill: Bill) => {
  const text = `${bill.billName}${bill.billType || ''}`
  if (text.includes('网盘') || text.includes('订阅')) return 'bill-cloud'
  if (text.includes('信用') || text.includes('金融')) return 'bill-card'
  if (text.includes('保险') || text.includes('保障')) return 'bill-shield'
  return bill.status === 'PAID' ? 'bill-home' : 'bill-card'
}
const billStatusText = (status: Bill['status']) => {
  if (status === 'PAID') return '已支付'
  if (status === 'CANCELLED') return '已取消'
  if (status === 'OVERDUE') return '已逾期'
  return '待支付'
}
const billStatusType = (status: Bill['status']) => status === 'PAID' ? 'success' : status === 'CANCELLED' ? 'muted' : 'warning'
const go = (url: string) => uni.navigateTo({ url })
const goBillAdd = () => uni.navigateTo({ url: '/pages/bill/edit' })
const goSubscriptions = () => uni.switchTab({ url: '/pages/subscription/index' })
const goBills = () => uni.switchTab({ url: '/pages/bill/index' })
const goStats = () => uni.switchTab({ url: '/pages/statistics/index' })
const showCalendarToast = () => uni.showToast({ title: '日历将在后续版本提供', icon: 'none' })
</script>

<template>
  <view class="page home-page">
    <view class="topbar hero-panel">
      <view>
        <text class="screen-title">首页</text>
        <text class="subtitle">本月支出概览</text>
      </view>
      <view class="bell"><uni-icons type="notification" size="24" color="#101828" /></view>
    </view>

    <view class="summary-grid">
      <SummaryCard title="本月预计支出" :value="money(dashboard.monthlyExpected)" icon="wallet" />
      <SummaryCard title="本月已支付" :value="money(dashboard.monthlyPaid)" tone="green" icon="card" />
      <SummaryCard title="待支付账单数" :value="dashboard.pendingBillCount" tone="warning" icon="receipt" />
      <SummaryCard title="即将到期订阅" :value="dashboard.upcomingSubscriptionCount" tone="danger" icon="clock" />
    </view>

    <view class="card quick-card">
      <text class="section-title">快捷操作</text>
      <view class="quick-grid">
        <view class="quick-item quick-primary" @tap="go('/pages/subscription/edit')">
          <view class="quick-symbol plus-symbol"><text>+</text></view>
          <text class="quick-label">添加订阅</text>
        </view>
        <view class="quick-item quick-blue" @tap="goBillAdd">
          <view class="quick-symbol bill-symbol">
            <view class="bill-page"><view class="bill-line" /><view class="bill-line short" /></view>
            <text class="bill-plus">+</text>
          </view>
          <text class="quick-label">添加账单</text>
        </view>
        <view class="quick-item quick-green" @tap="showCalendarToast">
          <view class="quick-symbol calendar-symbol"></view>
          <text class="quick-label">查看日历</text>
        </view>
        <view class="quick-item quick-chart" @tap="goStats">
          <view class="quick-symbol chart-symbol"><view class="chart-cut" /></view>
          <text class="quick-label">查看统计</text>
        </view>
      </view>
    </view>

    <view class="card budget-card">
      <view class="section-head">
        <text class="section-title">本月预算使用率</text>
        <view class="remind-pill">预算提醒</view>
      </view>
      <view class="budget-row">
        <view class="budget-meta">
          <text>预算 {{ money(dashboard.monthlyBudget) }}</text>
          <text class="divider">|</text>
          <text>已使用 {{ money(dashboard.monthlyPaid) }}</text>
        </view>
        <text class="budget-rate">{{ budgetRateText }}</text>
      </view>
      <BudgetProgress :rate="dashboard.budgetUsageRate" />
      <view class="budget-warning"><text class="warn-icon">!</text><text>{{ budgetWarning }}</text></view>
    </view>

    <view class="card list-card">
      <view class="section-head">
        <text class="section-title">即将到期订阅</text>
        <text class="section-link" @tap="goSubscriptions">查看全部 ›</text>
      </view>
      <view v-for="(item, index) in dashboard.upcomingSubscriptions.slice(0, 3)" :key="item.id" class="row-line subscription-row">
        <view class="subscription-main">
          <view class="icon-box subscription-icon" :class="subscriptionIconClass(index)">{{ subscriptionIcon(index) }}</view>
          <view class="subscription-copy">
            <text class="item-title subscription-title">{{ item.name }}</text>
            <view class="subscription-meta">
              <text class="category-chip">{{ categoryText(item) }}</text>
              <text class="subscription-countdown">{{ daysUntil(item.nextBillingDate) }}天后到期</text>
              <text class="subscription-date">{{ item.nextBillingDate.slice(5) }}</text>
            </view>
          </view>
        </view>
        <view class="subscription-side">
          <text class="item-price">{{ money(item.amount) }}/{{ cycleText(item.cycleType) }}</text>
          <StatusBadge :text="subscriptionTag(item, index)" :type="subscriptionTagType(item, index)" />
        </view>
        <text class="row-chevron">›</text>
      </view>
      <view v-if="!loading && !dashboard.upcomingSubscriptions.length" class="empty-line">暂无即将到期订阅</view>
    </view>

    <view class="card list-card bill-table-card">
      <view class="section-head">
        <text class="section-title">最近账单</text>
        <text class="section-link" @tap="goBills">更多 ›</text>
      </view>
      <view v-for="bill in dashboard.recentBills" :key="bill.id" class="row-line bill-table-row">
        <view class="bill-icon" :class="billIconClass(bill)">{{ billIcon(bill) }}</view>
        <text class="bill-name-cell">{{ bill.billName }}</text>
        <text class="bill-type-cell">{{ bill.billType || '生活账单' }}</text>
        <text class="bill-date-cell">{{ bill.dueDate.slice(5) }}</text>
        <text class="bill-price-cell">{{ money(bill.amount) }}</text>
        <StatusBadge class="bill-status-cell" :text="billStatusText(bill.status)" :type="billStatusType(bill.status)" />
        <text class="bill-arrow">›</text>
      </view>
      <view v-if="!loading && !dashboard.recentBills.length" class="empty-line">暂无最近账单</view>
    </view>
  </view>
</template>

<style scoped>
.home-page {
  width: 100%;
  max-width: 430px;
  margin: 0 auto;
  box-sizing: border-box;
  padding: 54rpx 30rpx 170rpx;
  background:
    radial-gradient(circle at 12% 6%, rgba(0, 159, 149, 0.12), transparent 34%),
    linear-gradient(180deg, #fbfcfd 0%, #f4f7fb 100%);
}
.hero-panel {
  align-items: flex-start;
  margin-bottom: 30rpx;
}
.screen-title {
  margin-bottom: 12rpx;
  letter-spacing: 0;
}
.subtitle {
  display: block;
  color: #657083;
  font-size: 30rpx;
}
.summary-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 22rpx;
  margin-bottom: 22rpx;
}
.quick-card {
  padding: 26rpx 36rpx 30rpx;
  border-radius: 22rpx;
}
.quick-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 34rpx;
  justify-items: center;
  margin-top: 24rpx;
}
.quick-item {
  width: 132rpx;
  height: 104rpx;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 13rpx;
  border-radius: 16rpx;
  color: #101828;
  font-size: 25rpx;
  line-height: 1.15;
  font-weight: 800;
  box-shadow: inset 0 1rpx 0 rgba(255, 255, 255, 0.9);
}
.quick-primary { background: linear-gradient(135deg, #e4faf7 0%, #f2fffd 100%); }
.quick-blue { background: linear-gradient(135deg, #edf6ff 0%, #f8fbff 100%); }
.quick-green { background: linear-gradient(135deg, #e9faf2 0%, #f5fffb 100%); }
.quick-chart { background: linear-gradient(135deg, #eef6ff 0%, #f7fbff 100%); }
.quick-symbol {
  position: relative;
  width: 50rpx;
  height: 50rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 auto;
}
.quick-label {
  display: block;
  color: #101828;
  font-size: 25rpx;
  line-height: 1;
  font-weight: 800;
  white-space: nowrap;
}
.plus-symbol {
  border-radius: 50%;
  background: linear-gradient(135deg, #12bfb2, #008f87);
  color: #fff;
  font-size: 0;
  line-height: 1;
  font-weight: 900;
  box-shadow: 0 7rpx 14rpx rgba(0, 143, 135, 0.2);
}
.plus-symbol text {
  display: none;
}
.plus-symbol::before,
.plus-symbol::after {
  content: '';
  position: absolute;
  left: 14rpx;
  top: 23rpx;
  width: 22rpx;
  height: 5rpx;
  border-radius: 999rpx;
  background: #fff;
}
.plus-symbol::after {
  transform: rotate(90deg);
}
.bill-page {
  position: relative;
  width: 36rpx;
  height: 43rpx;
  border-radius: 5rpx;
  background: #1677ff;
  box-shadow: 0 7rpx 13rpx rgba(22, 119, 255, 0.18);
}
.bill-page::after {
  content: "";
  position: absolute;
  right: 0;
  top: 0;
  width: 14rpx;
  height: 14rpx;
  background: #e8f2ff;
  clip-path: polygon(0 0, 100% 100%, 0 100%);
}
.bill-line {
  position: absolute;
  left: 9rpx;
  top: 20rpx;
  width: 18rpx;
  height: 4rpx;
  border-radius: 999rpx;
  background: #fff;
}
.bill-line.short {
  top: 31rpx;
  width: 14rpx;
}
.bill-plus {
  position: absolute;
  right: -10rpx;
  bottom: 0;
  width: 24rpx;
  height: 24rpx;
  border-radius: 50%;
  border: 3rpx solid #e8f2ff;
  background: #1677ff;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 23rpx;
  line-height: 1;
  font-weight: 900;
}
.calendar-symbol {
  width: 44rpx;
  height: 44rpx;
  border-radius: 10rpx;
  background: #fff;
  box-shadow: 0 6rpx 14rpx rgba(18, 183, 106, 0.2);
  position: relative;
  overflow: hidden;
}
.calendar-symbol::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  right: 0;
  height: 13rpx;
  background: linear-gradient(135deg, #12b76a, #08a85b);
  border-radius: 10rpx 10rpx 0 0;
}
.calendar-symbol::after {
  content: '31';
  position: absolute;
  left: 0;
  right: 0;
  bottom: 5rpx;
  text-align: center;
  font-size: 18rpx;
  font-weight: 700;
  color: #12b76a;
  letter-spacing: 0;
  line-height: 1;
}
.chart-symbol {
  width: 48rpx;
  height: 48rpx;
  border-radius: 50%;
  background: conic-gradient(from 90deg, transparent 0 90deg, #1677ff 90deg 360deg);
  box-shadow: 0 7rpx 13rpx rgba(22, 119, 255, 0.16);
}
.chart-cut {
  position: absolute;
  right: 22rpx;
  top: 0;
  width: 5rpx;
  height: 48rpx;
  background: #edf5ff;
}
.chart-cut::after {
  content: "";
  position: absolute;
  left: -22rpx;
  top: 22rpx;
  width: 48rpx;
  height: 5rpx;
  background: #edf5ff;
}
.budget-card {
  padding: 30rpx 34rpx 28rpx;
}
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
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 18rpx;
}
.budget-meta {
  display: flex;
  align-items: center;
  gap: 18rpx;
  min-width: 0;
  color: #667085;
  font-size: 28rpx;
}
.divider {
  color: #98a2b3;
}
.budget-rate {
  color: #009f95;
  font-size: 48rpx;
  line-height: 1;
  font-weight: 900;
}
.budget-warning {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-top: 18rpx;
  color: #2f3948;
  font-size: 27rpx;
}
.warn-icon {
  width: 32rpx;
  height: 32rpx;
  border-radius: 50%;
  border: 3rpx solid #ff6a00;
  color: #ff6a00;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
  font-weight: 900;
  flex: 0 0 auto;
}
.list-card {
  padding: 28rpx 28rpx 6rpx;
}
.row-line {
  position: relative;
  gap: 18rpx;
  padding: 22rpx 20rpx 22rpx 0;
}
.subscription-row {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto 22rpx;
  align-items: center;
  column-gap: 16rpx;
  min-height: 104rpx;
  padding: 20rpx 0;
}
.subscription-main {
  display: flex;
  align-items: center;
  gap: 18rpx;
  min-width: 0;
}
.subscription-icon {
  width: 74rpx;
  height: 74rpx;
  border-radius: 16rpx;
  font-size: 30rpx;
}
.subscription-copy {
  min-width: 0;
}
.subscription-title {
  max-width: 290rpx;
}
.subscription-meta {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-top: 10rpx;
  min-width: 0;
}
.subscription-countdown {
  color: #667085;
  font-size: 24rpx;
  white-space: nowrap;
}
.subscription-date {
  color: #98a2b3;
  font-size: 24rpx;
  white-space: nowrap;
}
.subscription-side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10rpx;
  flex: 0 0 auto;
}
.bill-table-card {
  padding: 26rpx 24rpx 8rpx;
  overflow: hidden;
}
.bill-table-card .section-head {
  margin-bottom: 10rpx;
}
.bill-table-row {
  display: grid;
  grid-template-columns: 48rpx 126rpx 104rpx 72rpx 104rpx 96rpx 20rpx;
  align-items: center;
  column-gap: 0;
  justify-content: space-between;
  min-height: 76rpx;
  padding: 16rpx 0;
  border-bottom-color: #edf1f5;
}
.list-main {
  display: flex;
  align-items: center;
  gap: 20rpx;
  min-width: 0;
  flex: 1;
}
.item-title {
  display: block;
  max-width: 310rpx;
  color: #101828;
  font-size: 31rpx;
  font-weight: 900;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.item-meta {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-top: 8rpx;
  color: #667085;
  font-size: 24rpx;
}
.category-chip {
  height: 34rpx;
  padding: 0 11rpx;
  border-radius: 8rpx;
  background: #e5f8f6;
  color: #009f95;
  display: flex;
  align-items: center;
  font-size: 22rpx;
  font-weight: 800;
}
.bill-name-cell,
.bill-type-cell,
.bill-date-cell,
.bill-price-cell {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.bill-name-cell {
  color: #101828;
  font-size: 28rpx;
  font-weight: 900;
  letter-spacing: 0;
}
.bill-type-cell,
.bill-date-cell {
  color: #667085;
  font-size: 24rpx;
}
.bill-price-cell {
  color: #101828;
  font-size: 28rpx;
  font-weight: 900;
  text-align: right;
  justify-self: stretch;
  font-variant-numeric: tabular-nums;
}
.bill-status-cell {
  justify-self: end;
  min-width: 76rpx;
  height: 38rpx;
  padding: 0 12rpx;
  font-size: 22rpx;
}
.bill-arrow {
  color: #a4adba;
  font-size: 42rpx;
  line-height: 1;
  justify-self: end;
}
.list-side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10rpx;
  flex: 0 0 auto;
}
.item-price {
  color: #101828;
  font-size: 30rpx;
  font-weight: 800;
}
.row-chevron {
  color: #98a2b3;
  font-size: 50rpx;
  line-height: 1;
  flex: 0 0 auto;
}
.bill-icon {
  position: relative;
  width: 48rpx;
  height: 48rpx;
  border-radius: 12rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 0;
  font-weight: 900;
  flex: 0 0 auto;
  overflow: hidden;
  box-shadow: 0 8rpx 16rpx rgba(16, 24, 40, 0.08);
}
.bill-home { background: linear-gradient(135deg, #18c979, #0aae5e); }
.bill-cloud { background: linear-gradient(135deg, #2088ff, #0b66e4); }
.bill-card { background: linear-gradient(135deg, #ff7a1a, #ff5a00); }
.bill-shield { background: linear-gradient(135deg, #ff475e, #ef233c); }
.bill-home::before {
  content: '';
  position: absolute;
  left: 14rpx;
  bottom: 12rpx;
  width: 20rpx;
  height: 18rpx;
  border-radius: 4rpx 4rpx 3rpx 3rpx;
  background: #fff;
}
.bill-home::after {
  content: '';
  position: absolute;
  left: 11rpx;
  top: 11rpx;
  width: 26rpx;
  height: 26rpx;
  background: #fff;
  transform: rotate(45deg);
  border-radius: 4rpx;
}
.bill-cloud::before {
  content: '';
  position: absolute;
  left: 10rpx;
  top: 22rpx;
  width: 29rpx;
  height: 14rpx;
  border-radius: 12rpx;
  background: #fff;
}
.bill-cloud::after {
  content: '';
  position: absolute;
  left: 14rpx;
  top: 14rpx;
  width: 15rpx;
  height: 15rpx;
  border-radius: 999rpx;
  background: #fff;
  box-shadow: 12rpx 4rpx 0 1rpx #fff;
}
.bill-card::before {
  content: '';
  position: absolute;
  left: 10rpx;
  top: 14rpx;
  width: 28rpx;
  height: 20rpx;
  border-radius: 4rpx;
  background: #fff;
}
.bill-card::after {
  content: '';
  position: absolute;
  left: 10rpx;
  top: 19rpx;
  width: 28rpx;
  height: 4rpx;
  background: rgba(255, 90, 0, 0.85);
}
.bill-shield::before {
  content: '';
  position: absolute;
  left: 13rpx;
  top: 9rpx;
  width: 22rpx;
  height: 28rpx;
  background: #fff;
  clip-path: polygon(50% 0, 88% 12%, 88% 48%, 50% 100%, 12% 48%, 12% 12%);
}
.bill-shield::after {
  content: '';
  position: absolute;
  left: 20rpx;
  top: 20rpx;
  width: 10rpx;
  height: 6rpx;
  border-left: 3rpx solid #ef233c;
  border-bottom: 3rpx solid #ef233c;
  transform: rotate(-45deg);
}
.empty-line {
  padding: 34rpx 0 30rpx;
  color: #98a2b3;
  text-align: center;
  font-size: 26rpx;
}
</style>
