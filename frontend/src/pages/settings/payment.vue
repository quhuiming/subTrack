<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { deletePaymentMethod, listPaymentMethods, setDefaultPaymentMethod } from '../../api/payment'
import type { PaymentMethod } from '../../types/models'

const records = ref<PaymentMethod[]>([])
async function load() { records.value = await listPaymentMethods() }
async function setDefault(id: number) { await setDefaultPaymentMethod(id); await load() }
async function remove(id: number) { await deletePaymentMethod(id); await load() }
const goAdd = () => uni.navigateTo({ url: '/pages/settings/payment-edit' })
const goEdit = (item: PaymentMethod) => uni.navigateTo({ url: `/pages/settings/payment-edit?id=${item.id}&name=${encodeURIComponent(item.name)}&type=${encodeURIComponent(item.type)}&defaultMethod=${item.defaultMethod ? '1' : '0'}&remark=${encodeURIComponent(item.remark || '')}` })
onShow(load)
</script>

<template>
  <view class="page settings-page">
    <text class="title">支付方式</text>
    <view v-for="item in records" :key="item.id" class="card payment-row">
      <view>
        <text class="payment-name">{{ item.name }}</text>
        <text class="muted">{{ item.type }} {{ item.defaultMethod ? ' · 默认' : '' }}</text>
      </view>
      <view class="actions">
        <button @tap="goEdit(item)">编辑</button>
        <button v-if="!item.defaultMethod" @tap="setDefault(item.id)">设为默认</button>
        <button @tap="remove(item.id)">删除</button>
      </view>
    </view>
    <button class="btn" @tap="goAdd">添加支付方式</button>
  </view>
</template>

<style scoped>
.settings-page {
  width: 100%;
  max-width: 430px;
  margin: 0 auto;
  box-sizing: border-box;
  padding: 54rpx 30rpx 170rpx;
  background:
    radial-gradient(circle at 12% 6%, rgba(0, 159, 149, 0.12), transparent 34%),
    linear-gradient(180deg, #fbfcfd 0%, #f4f7fb 100%);
}
.payment-row { display: flex; justify-content: space-between; align-items: center; gap: 20rpx; }
.payment-name { display: block; font-size: 30rpx; font-weight: 900; margin-bottom: 8rpx; }
.actions { display: flex; flex-wrap: wrap; justify-content: flex-end; gap: 12rpx; }
.actions button { height: 56rpx; padding: 0 16rpx; border-radius: 12rpx; background: #f6f8fb; color: #475467; font-size: 22rpx; }
</style>
