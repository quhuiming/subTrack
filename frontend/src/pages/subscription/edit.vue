<script setup lang="ts">
import { onLoad } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { createSubscription, getSubscription, updateSubscription } from '../../api/subscription'
import type { CycleType } from '../../types/models'

const id = ref<number | null>(null)
const form = ref({
  name: '',
  categoryId: 1,
  amount: 0,
  currency: 'CNY',
  cycleType: 'MONTHLY' as CycleType,
  startDate: new Date().toISOString().slice(0, 10),
  nextBillingDate: new Date().toISOString().slice(0, 10),
  billingDay: new Date().getDate(),
  autoRenew: true,
  remark: ''
})

onLoad(async (query) => {
  if (query?.id) {
    id.value = Number(query.id)
    Object.assign(form.value, await getSubscription(id.value))
  }
})

async function save() {
  if (id.value) await updateSubscription(id.value, form.value)
  else await createSubscription(form.value)
  uni.navigateBack()
}

function changeCycle(e: { detail: { value: string | number } }) {
  form.value.cycleType = ['MONTHLY','QUARTERLY','HALF_YEARLY','YEARLY','CUSTOM_DAYS','ONCE'][Number(e.detail.value)] as CycleType
}
</script>

<template>
  <view class="page">
    <text class="title">{{ id ? '编辑订阅' : '添加订阅' }}</text>
    <view class="card">
      <input v-model="form.name" class="input" placeholder="订阅名称" />
      <input v-model.number="form.amount" class="input" type="digit" placeholder="金额" />
      <picker :range="['MONTHLY','QUARTERLY','HALF_YEARLY','YEARLY','CUSTOM_DAYS','ONCE']" @change="changeCycle">
        <view class="input">{{ form.cycleType }}</view>
      </picker>
      <input v-model="form.nextBillingDate" class="input" placeholder="下次扣费日期 yyyy-MM-dd" />
      <input v-model="form.remark" class="input" placeholder="备注" />
      <button class="btn" @tap="save">保存</button>
    </view>
  </view>
</template>

<style scoped>
.input { height: 88rpx; border: 1px solid #e6eaf0; border-radius: 16rpx; padding: 0 24rpx; margin-bottom: 20rpx; background: #fff; display: flex; align-items: center; }
</style>
