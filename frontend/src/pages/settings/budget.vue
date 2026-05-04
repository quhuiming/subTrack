<script setup lang="ts">
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { request } from '../../api/request'

const amount = ref(0)
const enabled = ref(true)
const period = ref(new Date().toISOString().slice(0, 7))

onShow(async () => {
  try {
    const budget = await request<{ amount: number; enabled: boolean; period: string }>({ url: '/budgets/current' })
    amount.value = Number(budget.amount || 0)
    enabled.value = budget.enabled
    period.value = budget.period || period.value
  } catch (error) {
    uni.showToast({ title: error instanceof Error ? error.message : '预算加载失败', icon: 'none' })
  }
})

async function save() {
  await request({ url: '/budgets/current', method: 'PUT', data: { amount: amount.value, enabled: enabled.value, period: period.value } })
  uni.showToast({ title: '已保存' })
}

function changeEnabled(e: Event) {
  enabled.value = (e as unknown as { detail: { value: boolean } }).detail.value
}
</script>

<template>
  <view class="page">
    <text class="title">预算设置</text>
    <view class="card">
      <text class="form-label">预算月份</text>
      <input v-model="period" class="input" placeholder="yyyy-MM" />
      <text class="form-label">月度总预算</text>
      <input v-model.number="amount" class="input" type="digit" />
      <label class="switch-row">
        <text>启用预算提醒</text>
        <switch :checked="enabled" color="#009f95" @change="changeEnabled" />
      </label>
      <button class="btn" @tap="save">保存预算</button>
    </view>
  </view>
</template>

<style scoped>
.switch-row { height: 88rpx; display: flex; align-items: center; justify-content: space-between; margin-bottom: 20rpx; font-weight: 800; }
</style>
