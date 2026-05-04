<script setup lang="ts">
import { computed, ref } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import EmptyState from '../../components/EmptyState.vue'
import StatusBadge from '../../components/StatusBadge.vue'
import { cancelBill, listBills, markBillPaid } from '../../api/bill'
import type { Bill, BillStatus } from '../../types/models'

const bills = ref<Bill[]>([])
const activeTab = ref<'PENDING' | 'PAID' | 'ALL'>('PENDING')
const currentMonth = ref(new Date().toISOString().slice(0, 7))
const subscriptionId = ref<number | null>(null)
const loading = ref(false)

onLoad((query) => {
  if (query?.subscriptionId) subscriptionId.value = Number(query.subscriptionId)
})

async function load() {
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
  if (activeTab.value === 'ALL') return bills.value
  if (activeTab.value === 'PENDING') return bills.value.filter((bill) => bill.status === 'PENDING' || bill.status === 'OVERDUE')
  return bills.value.filter((bill) => bill.status === activeTab.value)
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
  const date = new Date(`${currentMonth.value}-01T00:00:00`)
  date.setMonth(date.getMonth() + offset)
  currentMonth.value = date.toISOString().slice(0, 7)
  load()
}

const goAdd = () => uni.navigateTo({ url: '/pages/bill/edit' })
const goDetail = (id: number) => uni.navigateTo({ url: `/pages/bill/detail?id=${id}` })
const chooseTab = (tab: 'PENDING' | 'PAID' | 'ALL') => { activeTab.value = tab; load() }
</script>

<template>
  <view class="page bill-page">
    <view class="topbar">
      <text class="screen-title">账单</text>
      <view class="bell" @tap="goAdd">+</view>
    </view>

    <view class="bill-head">
      <view class="filter-button" @tap="changeMonth(-1)">‹</view>
      <view class="month-pill">{{ monthText }}</view>
      <view class="filter-button" @tap="changeMonth(1)">›</view>
    </view>

    <view class="status-tabs">
      <view class="tab" :class="{ active: activeTab === 'PENDING' }" @tap="chooseTab('PENDING')">待支付</view>
      <view class="tab" :class="{ active: activeTab === 'PAID' }" @tap="chooseTab('PAID')">已支付</view>
      <view class="tab" :class="{ active: activeTab === 'ALL' }" @tap="chooseTab('ALL')">全部</view>
    </view>

    <scroll-view scroll-x class="filter-scroll">
      <view class="filter-row">
        <view class="pill active">全部类型</view>
        <view class="pill">即将到期</view>
        <view class="pill">自动扣费</view>
        <view class="pill">大额优先</view>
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
          <text class="bill-amount" :class="item.status === 'PAID' ? 'paid' : ''">¥{{ item.amount }}</text>
          <button v-if="item.status !== 'PAID'" class="pay-btn" @tap.stop="pay(item)">标记已支付</button>
          <button v-if="item.status !== 'PAID'" class="cancel-btn" @tap.stop="cancel(item)">取消</button>
        </view>
      </view>
    </view>

    <EmptyState v-if="!loading && !visibleBills.length" title="暂无账单" description="创建一次性账单，或等待订阅自动生成账单。" action-text="添加账单" @action="goAdd" />

    <view class="summary-strip">
      <view><text class="dot orange"></text><text class="strip-label">本月待支付汇总</text><text class="strip-value warning">¥{{ pendingTotal }}</text></view>
      <view><text class="dot green"></text><text class="strip-label">已支付</text><text class="strip-value primary">¥{{ paidTotal }}</text></view>
      <view><text class="strip-label">本月总账单</text><text class="strip-value">¥{{ total }}</text></view>
    </view>
  </view>
</template>

<style scoped>
.bill-page {
  width: 100%;
  max-width: 430px;
  margin: 0 auto;
  box-sizing: border-box;
  padding: 54rpx 30rpx 170rpx;
  background:
    radial-gradient(circle at 12% 6%, rgba(0, 159, 149, 0.12), transparent 34%),
    linear-gradient(180deg, #fbfcfd 0%, #f4f7fb 100%);
}
.bill-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24rpx;
}
.month-pill, .filter-button {
  height: 72rpx;
  padding: 0 28rpx;
  border-radius: 999rpx;
  background: #fff;
  border: 1px solid #e7ebf2;
  display: flex;
  align-items: center;
  font-weight: 800;
  color: #101828;
  box-shadow: 0 8rpx 24rpx rgba(18,32,56,.06);
}
.status-tabs {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  background: #fff;
  border: 1px solid #e7ebf2;
  border-radius: 14rpx;
  overflow: hidden;
  margin-bottom: 24rpx;
}
.tab {
  height: 72rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #475467;
  font-weight: 800;
}
.tab.active {
  background: #009f95;
  color: #fff;
}
.filter-scroll { width: 100%; height: 58rpx; white-space: nowrap; margin-bottom: 24rpx; }
.filter-row { height: 58rpx; display: flex; gap: 18rpx; }
.bill-card {
  background: #fff;
  border: 1px solid #e7ebf2;
  border-radius: 18rpx;
  box-shadow: 0 10rpx 30rpx rgba(18,32,56,.08);
  padding: 28rpx;
  margin-bottom: 22rpx;
}
.bill-card.pending { border-color: #ffd3ad; }
.bill-main {
  display: grid;
  grid-template-columns: 92rpx 1fr auto;
  gap: 22rpx;
}
.bill-copy { min-width: 0; }
.bill-title-line { display: flex; align-items: center; gap: 14rpx; }
.bill-name { max-width: 250rpx; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; font-size: 32rpx; font-weight: 900; }
.bill-meta, .bill-source { display: block; color: #667085; font-size: 24rpx; margin-top: 10rpx; }
.bill-side { display: flex; flex-direction: column; align-items: flex-end; justify-content: center; gap: 18rpx; }
.bill-amount { color: #ff6a00; font-size: 44rpx; line-height: 1; font-weight: 900; }
.bill-amount.paid { color: #009f95; }
.pay-btn {
  height: 62rpx;
  min-width: 166rpx;
  padding: 0 20rpx;
  border-radius: 12rpx;
  border: 1px solid #ff6a00;
  background: #fff7ed;
  color: #ff6a00;
  font-size: 24rpx;
  font-weight: 800;
}
.cancel-btn {
  height: 54rpx;
  min-width: 128rpx;
  padding: 0 18rpx;
  border-radius: 12rpx;
  background: #fff1f2;
  color: #e11d48;
  font-size: 24rpx;
  font-weight: 800;
}
.summary-strip {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  gap: 18rpx;
  background: #fff;
  border-radius: 18rpx;
  box-shadow: 0 10rpx 30rpx rgba(18,32,56,.08);
  padding: 24rpx;
}
.strip-label { display: block; color: #667085; font-size: 22rpx; }
.strip-value { display: block; margin-top: 10rpx; color: #101828; font-size: 30rpx; font-weight: 900; }
.strip-value.warning { color: #ff6a00; }
.strip-value.primary { color: #009f95; }
.dot { width: 14rpx; height: 14rpx; display: inline-block; border-radius: 50%; margin-right: 8rpx; }
.dot.orange { background: #ff6a00; }
.dot.green { background: #12b76a; }
</style>
