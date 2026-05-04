<script setup lang="ts">
import { ref } from 'vue'
import { createOneTimeBill } from '../../api/bill'
import { listPaymentMethods } from '../../api/payment'
import type { PaymentMethod } from '../../types/models'
import { onShow } from '@dcloudio/uni-app'

const form = ref({
  billName: '',
  amount: 0,
  currency: 'CNY',
  dueDate: new Date().toISOString().slice(0, 10),
  paymentMethodId: undefined as number | undefined,
  remark: ''
})
const payments = ref<PaymentMethod[]>([])
const saving = ref(false)

onShow(async () => {
  try {
    payments.value = await listPaymentMethods()
    const defaultMethod = payments.value.find((item) => item.defaultMethod)
    if (!form.value.paymentMethodId && defaultMethod) form.value.paymentMethodId = defaultMethod.id
  } catch {
    payments.value = []
  }
})

function paymentNames() {
  return ['不指定支付方式', ...payments.value.map((item) => item.name)]
}

function changePayment(e: { detail: { value: string | number } }) {
  const index = Number(e.detail.value)
  form.value.paymentMethodId = index === 0 ? undefined : payments.value[index - 1]?.id
}

function changeDueDate(e: { detail: { value: string } }) {
  form.value.dueDate = e.detail.value
}

async function save() {
  if (!form.value.billName.trim()) {
    uni.showToast({ title: '请输入账单名称', icon: 'none' })
    return
  }
  if (!form.value.amount || Number(form.value.amount) <= 0) {
    uni.showToast({ title: '请输入有效金额', icon: 'none' })
    return
  }
  saving.value = true
  try {
    await createOneTimeBill(form.value)
    uni.navigateBack()
  } catch (error) {
    uni.showToast({ title: error instanceof Error ? error.message : '保存失败', icon: 'none' })
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <view class="page bill-edit-page">
    <view class="topbar">
      <text class="screen-title">添加账单</text>
      <view class="bell" @tap="save">✓</view>
    </view>
    <view class="card">
      <text class="form-label">账单名称</text>
      <input v-model="form.billName" class="input" placeholder="例如：房租、水电费、信用卡还款" />
      <text class="form-label">金额</text>
      <input v-model.number="form.amount" class="input" type="digit" placeholder="请输入金额" />
      <text class="form-label">到期日期</text>
      <picker mode="date" :value="form.dueDate" @change="changeDueDate">
        <view class="input picker-line">{{ form.dueDate || '请选择到期日期' }}</view>
      </picker>
      <text class="form-label">支付方式</text>
      <picker :range="paymentNames()" @change="changePayment">
        <view class="input picker-line">{{ payments.find((item) => item.id === form.paymentMethodId)?.name || '不指定支付方式' }}</view>
      </picker>
      <text class="form-label">备注</text>
      <input v-model="form.remark" class="input" placeholder="可选" />
      <button class="btn" :loading="saving" @tap="save">保存账单</button>
    </view>
  </view>
</template>

<style scoped>
.bill-edit-page {
  width: 100%;
  max-width: 430px;
  margin: 0 auto;
  box-sizing: border-box;
  padding: 54rpx 30rpx 170rpx;
  background:
    radial-gradient(circle at 12% 6%, rgba(0, 159, 149, 0.12), transparent 34%),
    linear-gradient(180deg, #fbfcfd 0%, #f4f7fb 100%);
}
.picker-line {
  display: flex;
  align-items: center;
}
</style>
