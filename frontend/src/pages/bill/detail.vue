<script setup lang="ts">
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import StatusBadge from '../../components/StatusBadge.vue'
import { getBill, markBillPaid } from '../../api/bill'
import type { Bill } from '../../types/models'

const bill = ref<Bill | null>(null)

onLoad(async (query) => {
  if (!query?.id) return
  try {
    bill.value = await getBill(Number(query.id))
  } catch (error) {
    uni.showToast({ title: error instanceof Error ? error.message : '账单加载失败', icon: 'none' })
  }
})

async function pay() {
  if (!bill.value) return
  try {
    bill.value = await markBillPaid(bill.value.id, {
      paidDate: new Date().toISOString().slice(0, 10),
      amount: Number(bill.value.amount),
      paymentMethodId: bill.value.paymentMethodId
    })
  } catch (error) {
    uni.showToast({ title: error instanceof Error ? error.message : '标记失败', icon: 'none' })
  }
}
</script>

<template>
  <view class="page">
    <view class="topbar">
      <text class="screen-title">账单详情</text>
      <view class="bell">单</view>
    </view>

    <view v-if="bill" class="card detail-card">
      <view class="amount-line">
        <text class="amount">¥{{ bill.amount }}</text>
        <StatusBadge :text="bill.status" :type="bill.status === 'PAID' ? 'success' : 'warning'" />
      </view>
      <text class="name">{{ bill.billName }}</text>
      <view class="info-row"><text>到期日期</text><text>{{ bill.dueDate }}</text></view>
      <view class="info-row"><text>支付日期</text><text>{{ bill.paidDate || '未支付' }}</text></view>
      <view class="info-row"><text>账单来源</text><text>{{ bill.subscriptionId ? '订阅自动生成' : '一次性账单' }}</text></view>
      <view class="info-row"><text>备注</text><text>{{ bill.remark || '无' }}</text></view>
      <button v-if="bill.status !== 'PAID'" class="btn" @tap="pay">标记已支付</button>
    </view>
  </view>
</template>

<style scoped>
.detail-card { padding: 36rpx; }
.amount-line { display: flex; align-items: center; justify-content: space-between; margin-bottom: 18rpx; }
.amount { color: #009f95; font-size: 64rpx; line-height: 1; font-weight: 900; }
.name { display: block; color: #101828; font-size: 36rpx; font-weight: 900; margin-bottom: 28rpx; }
.info-row { display: flex; align-items: center; justify-content: space-between; padding: 24rpx 0; border-top: 1px solid #e7ebf2; color: #475467; font-size: 28rpx; }
.info-row text:last-child { color: #101828; font-weight: 800; text-align: right; }
.btn { margin-top: 28rpx; }
</style>
