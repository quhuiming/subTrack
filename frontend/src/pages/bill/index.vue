<script setup lang="ts">
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import EmptyState from '../../components/EmptyState.vue'
import StatusBadge from '../../components/StatusBadge.vue'
import { cancelBill, listBills, markBillPaid } from '../../api/bill'
import { useBillStore } from '../../store/bill'
import type { Bill, BillStatus } from '../../types/models'

const bills = ref<Bill[]>([])
const activeTab = ref<'PENDING' | 'PAID' | 'ALL'>('PENDING')
const activeFilter = ref<'ALL' | 'DUE_SOON' | 'AUTO_DEBIT' | 'HIGH_AMOUNT'>('ALL')
const currentMonth = ref(new Date().toISOString().slice(0, 7))
const subscriptionId = ref<number | null>(null)
const loading = ref(false)
const filterOptions = [
  { key: 'ALL', label: '全部类型' },
  { key: 'DUE_SOON', label: '即将到期' },
  { key: 'AUTO_DEBIT', label: '自动扣费' },
  { key: 'HIGH_AMOUNT', label: '大额优先' }
] as const

async function load() {
  const billStore = useBillStore()
  const filterId = billStore.filterSubscriptionId
  subscriptionId.value = filterId
  billStore.setFilterSubscriptionId(null)
  loading.value = true
  try {
    const page = await listBills({ status: activeTab.value, month: currentMonth.value, subscriptionId: subscriptionId.value, pageNo: 1, pageSize: 50 })
    bills.value = page.records
  } catch (error) {
    uni.showToast({ title: error instanceof Error ? error.message : '账单加载失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

onShow(load)

const visibleBills = computed(() => {
  const statusFiltered = activeTab.value === 'ALL'
    ? bills.value
    : activeTab.value === 'PENDING'
      ? bills.value.filter((bill) => bill.status === 'PENDING' || bill.status === 'OVERDUE')
      : bills.value.filter((bill) => bill.status === activeTab.value)

  const filtered = activeFilter.value === 'DUE_SOON'
    ? statusFiltered.filter((bill) => {
        const days = daysUntil(bill.dueDate)
        return bill.status !== 'PAID' && days >= 0 && days <= 7
      })
    : activeFilter.value === 'AUTO_DEBIT'
      ? statusFiltered.filter((bill) => !!bill.subscriptionId)
      : statusFiltered

  if (activeFilter.value === 'HIGH_AMOUNT') {
    return [...filtered].sort((a, b) => Number(b.amount) - Number(a.amount))
  }
  return filtered
})
const pendingTotal = computed(() => bills.value.filter((bill) => bill.status === 'PENDING' || bill.status === 'OVERDUE').reduce((sum, bill) => sum + Number(bill.amount), 0))
const paidTotal = computed(() => bills.value.filter((bill) => bill.status === 'PAID').reduce((sum, bill) => sum + Number(bill.amount), 0))
const total = computed(() => bills.value.reduce((sum, bill) => sum + Number(bill.amount), 0))
const monthText = computed(() => {
  const [year, month] = currentMonth.value.split('-')
  return `${year}年${Number(month)}月`
})

function iconClass(index: number, status: BillStatus) {
  if (status === 'PAID') return 'icon-green'
  return ['icon-red', 'icon-orange', 'icon-green', 'icon-blue'][index % 4]
}

function iconText(index: number) {
  return ['卡', '房', '保', '云'][index % 4]
}

function daysUntil(dateText: string) {
  const today = new Date()
  const target = new Date(`${dateText}T00:00:00`)
  today.setHours(0, 0, 0, 0)
  return Math.ceil((target.getTime() - today.getTime()) / 86400000)
}

function money(amount: number | string) {
  const value = Number(amount || 0)
  return value.toLocaleString('zh-CN', { maximumFractionDigits: value % 1 === 0 ? 0 : 2 })
}

async function pay(item: Bill) {
  try {
    await markBillPaid(item.id, { paidDate: new Date().toISOString().slice(0, 10), amount: Number(item.amount), paymentMethodId: item.paymentMethodId })
    await load()
  } catch (error) {
    uni.showToast({ title: error instanceof Error ? error.message : '标记失败', icon: 'none' })
  }
}

async function cancel(item: Bill) {
  try {
    await cancelBill(item.id)
    await load()
  } catch (error) {
    uni.showToast({ title: error instanceof Error ? error.message : '取消失败', icon: 'none' })
  }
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

const goAdd = () => uni.navigateTo({ url: '/pages/bill/edit' })
const goDetail = (id: number) => uni.navigateTo({ url: `/pages/bill/detail?id=${id}` })
const chooseTab = (tab: 'PENDING' | 'PAID' | 'ALL') => { activeTab.value = tab; load() }
const chooseFilter = (filter: typeof filterOptions[number]['key']) => { activeFilter.value = filter }
</script>

<template>
  <view class="page bill-page">
    <view class="topbar">
      <text class="screen-title">账单</text>
      <view class="bell" @tap="goAdd"><uni-icons type="plus" size="24" color="#101828" /></view>
    </view>

    <view class="bill-head">
      <view class="month-arrow" @tap="changeMonth(-1)">
        <uni-icons type="left" size="20" color="#101828" />
      </view>
      <view class="month-pill">{{ monthText }}</view>
      <view class="month-arrow" @tap="changeMonth(1)">
        <uni-icons type="right" size="20" color="#101828" />
      </view>
    </view>

    <view class="status-tabs">
      <view class="tab" :class="{ active: activeTab === 'PENDING' }" @tap="chooseTab('PENDING')">待支付</view>
      <view class="tab" :class="{ active: activeTab === 'PAID' }" @tap="chooseTab('PAID')">已支付</view>
      <view class="tab" :class="{ active: activeTab === 'ALL' }" @tap="chooseTab('ALL')">全部</view>
    </view>

    <scroll-view scroll-x class="filter-scroll">
      <view class="filter-row">
        <view
          v-for="filter in filterOptions"
          :key="filter.key"
          class="pill"
          :class="{ active: activeFilter === filter.key }"
          @tap="chooseFilter(filter.key)"
        >
          {{ filter.label }}
        </view>
      </view>
    </scroll-view>

    <view v-for="(item, index) in visibleBills" :key="item.id" class="bill-card" :class="{ pending: item.status === 'PENDING' }" @tap="goDetail(item.id)">
      <view class="bill-main">
        <view class="icon-box" :class="iconClass(index, item.status)">{{ iconText(index) }}</view>
        <view class="bill-copy">
          <view class="bill-title-line">
            <text class="bill-name">{{ item.billName }}</text>
            <StatusBadge :text="item.status" :type="item.status === 'PAID' ? 'success' : 'warning'" />
          </view>
          <text class="bill-meta">{{ item.status === 'PAID' ? '支付日期' : '到期' }}：{{ (item.paidDate || item.dueDate).slice(5) }}</text>
          <text class="bill-source">来源：{{ item.subscriptionId ? '订阅服务' : '固定账单' }}</text>
        </view>
        <view class="bill-side">
          <text class="bill-amount" :class="item.status === 'PAID' ? 'paid' : ''">¥{{ money(item.amount) }}</text>
          <button v-if="item.status !== 'PAID'" class="pay-btn" @tap.stop="pay(item)">标记已支付</button>
          <button v-if="item.status !== 'PAID'" class="cancel-btn" @tap.stop="cancel(item)">取消</button>
        </view>
      </view>
    </view>

    <EmptyState v-if="!loading && !visibleBills.length" title="暂无账单" description="创建一次性账单，或等待订阅自动生成账单。" action-text="添加账单" @action="goAdd" />

    <view class="summary-strip">
      <view class="summary-item summary-pending">
        <view class="summary-dot" />
        <text class="strip-label">待支付</text>
        <text class="strip-value warning">¥{{ money(pendingTotal) }}</text>
      </view>
      <view class="summary-item summary-paid">
        <view class="summary-dot" />
        <text class="strip-label">已支付</text>
        <text class="strip-value primary">¥{{ money(paidTotal) }}</text>
      </view>
      <view class="summary-item summary-total">
        <view class="summary-dot" />
        <text class="strip-label">总账单</text>
        <text class="strip-value">¥{{ money(total) }}</text>
      </view>
    </view>
  </view>
</template>

<style scoped>
.bill-page {
  width: 100%;
  max-width: 430px;
  margin: 0 auto;
  box-sizing: border-box;
  padding: 42rpx 28rpx calc(250rpx + env(safe-area-inset-bottom));
  background:
    radial-gradient(circle at 12% 6%, rgba(0, 159, 149, 0.12), transparent 34%),
    linear-gradient(180deg, #fbfcfd 0%, #f4f7fb 100%);
}
.bill-page .topbar {
  margin-bottom: 18rpx;
}
.bill-page .screen-title {
  margin-bottom: 0;
  font-size: 46rpx;
  letter-spacing: 0;
}
.bill-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14rpx;
}
.month-pill {
  height: 58rpx;
  padding: 0 24rpx;
  border-radius: 999rpx;
  background: #fff;
  border: 1px solid rgba(231, 235, 242, 0.9);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 800;
  color: #101828;
  box-shadow: 0 6rpx 18rpx rgba(18, 32, 56, 0.05);
}
.month-arrow {
  width: 58rpx;
  height: 58rpx;
  border-radius: 50%;
  background: #fff;
  border: 1px solid rgba(231, 235, 242, 0.9);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 6rpx 18rpx rgba(18, 32, 56, 0.05);
}
.status-tabs {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  background: #fff;
  border: 1px solid rgba(231, 235, 242, 0.9);
  border-radius: 14rpx;
  overflow: hidden;
  margin-bottom: 14rpx;
  padding: 4rpx;
}
.tab {
  height: 52rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #475467;
  font-size: 24rpx;
  font-weight: 800;
  border-radius: 11rpx;
}
.tab.active {
  background: #009f95;
  color: #fff;
}
.filter-scroll {
  width: 100%;
  height: 52rpx;
  white-space: nowrap;
  margin-bottom: 12rpx;
}
.filter-scroll ::-webkit-scrollbar {
  display: none;
  width: 0;
  height: 0;
}
.filter-row { height: 52rpx; display: flex; gap: 12rpx; }
.bill-page .pill {
  height: 48rpx;
  padding: 0 18rpx;
  border-color: #e3e8f0;
  color: #5d6675;
  font-size: 23rpx;
  font-weight: 750;
  box-shadow: none;
}
.bill-page .pill.active {
  background: #e5f8f6;
  border-color: transparent;
  color: #008b83;
}
.bill-card {
  background: #fff;
  border: 1px solid rgba(231, 235, 242, 0.86);
  border-radius: 18rpx;
  box-shadow: 0 8rpx 22rpx rgba(18, 32, 56, 0.055);
  padding: 22rpx;
  margin-bottom: 16rpx;
}
.bill-card.pending { border-color: rgba(255, 214, 171, 0.9); }
.bill-main {
  display: grid;
  grid-template-columns: 76rpx minmax(0, 1fr) auto;
  align-items: start;
  gap: 16rpx;
}
.bill-card .icon-box {
  width: 76rpx;
  height: 76rpx;
  border-radius: 15rpx;
  font-size: 28rpx;
  box-shadow: 0 8rpx 16rpx rgba(18, 32, 56, 0.08);
}
.bill-copy { min-width: 0; padding-top: 1rpx; }
.bill-title-line {
  display: flex;
  align-items: center;
  gap: 10rpx;
  min-width: 0;
}
.bill-title-line :deep(.badge) {
  height: 34rpx;
  min-width: 64rpx;
  padding: 0 12rpx;
  font-size: 20rpx;
  font-weight: 700;
}
.bill-title-line :deep(.success) {
  color: #53786f;
  background: #edf7f4;
}
.bill-title-line :deep(.warning) {
  color: #b96b27;
  background: #fff4e8;
}
.bill-name {
  max-width: 210rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: #101828;
  font-size: 29rpx;
  line-height: 1.15;
  font-weight: 850;
}
.bill-meta,
.bill-source {
  display: block;
  color: #7b8494;
  font-size: 23rpx;
  line-height: 1.2;
  margin-top: 9rpx;
  white-space: nowrap;
}
.bill-side {
  min-width: 128rpx;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  justify-content: flex-start;
  gap: 10rpx;
  text-align: right;
}
.bill-amount { color: #c8752b; font-size: 36rpx; line-height: 1.05; font-weight: 900; font-variant-numeric: tabular-nums; }
.bill-amount.paid { color: #009f95; }
.pay-btn {
  height: 48rpx;
  min-width: 132rpx;
  padding: 0 16rpx;
  border-radius: 999rpx;
  border: 0;
  background: #fff4e8;
  color: #b96b27;
  font-size: 22rpx;
  font-weight: 800;
  line-height: 1;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  vertical-align: middle;
}
.cancel-btn {
  height: 42rpx;
  min-width: 92rpx;
  padding: 0 14rpx;
  border-radius: 999rpx;
  background: transparent;
  color: #e11d48;
  font-size: 22rpx;
  font-weight: 750;
  line-height: 1;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
}
.summary-strip {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  gap: 12rpx;
  margin: 12rpx 0 8rpx;
}
.summary-item {
  position: relative;
  min-width: 0;
  min-height: 116rpx;
  box-sizing: border-box;
  border-radius: 18rpx;
  border: 1px solid rgba(231, 235, 242, 0.86);
  background: rgba(255, 255, 255, 0.96);
  box-shadow: 0 8rpx 22rpx rgba(18, 32, 56, 0.045);
  padding: 18rpx 16rpx 16rpx;
  overflow: hidden;
}
.summary-item::after {
  content: '';
  position: absolute;
  right: -18rpx;
  top: -22rpx;
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  background: currentColor;
  opacity: 0.08;
}
.summary-dot {
  width: 18rpx;
  height: 6rpx;
  border-radius: 999rpx;
  background: currentColor;
  margin-bottom: 12rpx;
  opacity: 0.9;
}
.summary-pending { color: #c8752b; }
.summary-paid { color: #009f95; }
.summary-total { color: #516174; }
.strip-label {
  display: block;
  color: #7b8494;
  font-size: 21rpx;
  line-height: 1.2;
  font-weight: 700;
  white-space: nowrap;
}
.strip-value {
  display: block;
  margin-top: 8rpx;
  color: #101828;
  font-size: 27rpx;
  line-height: 1.12;
  font-weight: 900;
  word-break: break-all;
}
.strip-value.warning { color: #c8752b; }
.strip-value.primary { color: #009f95; }
</style>
