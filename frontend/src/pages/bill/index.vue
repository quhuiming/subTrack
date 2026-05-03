<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { ref } from 'vue'
import StatusBadge from '../../components/StatusBadge.vue'
import EmptyState from '../../components/EmptyState.vue'
import { listBills, markBillPaid } from '../../api/bill'
import type { Bill } from '../../types/models'

const bills = ref<Bill[]>([])
const status = ref('PENDING')

async function load() {
  const page = await listBills({ status: status.value, pageNo: 1, pageSize: 50 })
  bills.value = page.records
}

async function pay(item: Bill) {
  await markBillPaid(item.id, { paidDate: new Date().toISOString().slice(0, 10), amount: item.amount, paymentMethodId: item.paymentMethodId })
  await load()
}

onShow(load)
</script>

<template>
  <view class="page">
    <text class="title">账单</text>
    <view class="tabs">
      <button @tap="status='PENDING';load()">待支付</button>
      <button @tap="status='PAID';load()">已支付</button>
      <button @tap="status='ALL';load()">全部</button>
    </view>
    <EmptyState v-if="!bills.length" title="暂无账单" />
    <view v-for="item in bills" :key="item.id" class="card bill">
      <view class="row"><text class="name">{{ item.billName }}</text><StatusBadge :text="item.status" :type="item.status === 'PAID' ? 'success' : 'warning'" /></view>
      <text class="amount">¥{{ item.amount }}</text>
      <text class="meta">到期：{{ item.dueDate }}</text>
      <button v-if="item.status !== 'PAID'" class="outline" @tap="pay(item)">标记已支付</button>
    </view>
  </view>
</template>

<style scoped>
.tabs { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12rpx; margin-bottom: 24rpx; }
.tabs button { background: #fff; color: #009f95; }
.row { display: flex; justify-content: space-between; }
.name { font-weight: 800; font-size: 32rpx; }
.amount { display: block; color: #ff6a00; font-size: 44rpx; font-weight: 800; margin-top: 14rpx; }
.meta { display: block; color: #667085; margin-top: 8rpx; }
.outline { margin-top: 20rpx; color: #ff6a00; background: #fff7ed; border: 1px solid #ff6a00; }
</style>
