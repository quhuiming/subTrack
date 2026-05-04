<script setup lang="ts">
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import StatusBadge from '../../components/StatusBadge.vue'
import { getSubscription } from '../../api/subscription'
import { listCategories } from '../../api/category'
import { listPaymentMethods } from '../../api/payment'
import type { Category, PaymentMethod, Subscription } from '../../types/models'

const subscription = ref<Subscription | null>(null)
const categories = ref<Category[]>([])
const payments = ref<PaymentMethod[]>([])

onLoad(async (query) => {
  try {
    categories.value = await listCategories()
    payments.value = await listPaymentMethods()
    if (query?.id) subscription.value = await getSubscription(Number(query.id))
  } catch (error) {
    uni.showToast({ title: error instanceof Error ? error.message : '订阅加载失败', icon: 'none' })
  }
})

const categoryName = (id?: number) => categories.value.find((item) => item.id === id)?.name || '未分类'
const paymentName = (id?: number) => payments.value.find((item) => item.id === id)?.name || '未指定'
const goEdit = () => subscription.value && uni.navigateTo({ url: `/pages/subscription/edit?id=${subscription.value.id}` })
</script>

<template>
  <view class="page subscription-detail-page">
    <view class="topbar">
      <text class="screen-title">订阅详情</text>
      <view class="bell" @tap="goEdit">✎</view>
    </view>

    <view v-if="subscription" class="card detail-card">
      <view class="title-line">
        <text class="name">{{ subscription.name }}</text>
        <StatusBadge :text="subscription.status" :type="subscription.status === 'ACTIVE' ? 'success' : 'warning'" />
      </view>
      <text class="amount">¥{{ subscription.amount }}/{{ subscription.cycleType === 'YEARLY' ? '年' : '月' }}</text>
      <view class="info-row"><text>分类</text><text>{{ categoryName(subscription.categoryId) }}</text></view>
      <view class="info-row"><text>下次扣费</text><text>{{ subscription.nextBillingDate }}</text></view>
      <view class="info-row"><text>支付方式</text><text>{{ paymentName(subscription.paymentMethodId) }}</text></view>
      <view class="info-row"><text>自动续费</text><text>{{ subscription.autoRenew ? '已开启' : '已关闭' }}</text></view>
      <view class="info-row"><text>备注</text><text>{{ subscription.remark || '无' }}</text></view>
      <button class="btn" @tap="goEdit">编辑订阅</button>
    </view>
  </view>
</template>

<style scoped>
.subscription-detail-page {
  width: 100%;
  max-width: 430px;
  margin: 0 auto;
  box-sizing: border-box;
  padding: 54rpx 30rpx 170rpx;
  background:
    radial-gradient(circle at 12% 6%, rgba(0, 159, 149, 0.12), transparent 34%),
    linear-gradient(180deg, #fbfcfd 0%, #f4f7fb 100%);
}
.detail-card { padding: 36rpx; }
.title-line { display: flex; align-items: center; justify-content: space-between; gap: 20rpx; margin-bottom: 22rpx; }
.name { color: #101828; font-size: 40rpx; font-weight: 900; }
.amount { display: block; color: #009f95; font-size: 58rpx; line-height: 1; font-weight: 900; margin-bottom: 28rpx; }
.info-row { display: flex; align-items: center; justify-content: space-between; padding: 24rpx 0; border-top: 1px solid #e7ebf2; color: #475467; font-size: 28rpx; }
.info-row text:last-child { color: #101828; font-weight: 800; text-align: right; }
.btn { margin-top: 28rpx; }
</style>
