<script setup lang="ts">
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { createOneTimeBill } from '../../api/bill'
import { listPaymentMethods } from '../../api/payment'
import type { PaymentMethod } from '../../types/models'

const today = localDateString()
const payments = ref<PaymentMethod[]>([])
const saving = ref(false)
const openMenu = ref(false)

const form = ref({
  billName: '',
  amount: 0,
  currency: 'CNY',
  status: 'PAID' as 'PAID' | 'PENDING',
  dueDate: today,
  paidDate: today,
  paymentMethodId: undefined as number | undefined,
  remark: ''
})

function localDateString(date = new Date()) {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

onShow(async () => {
  try {
    payments.value = await listPaymentMethods()
    const defaultMethod = payments.value.find((item) => item.defaultMethod)
    if (!form.value.paymentMethodId && defaultMethod) form.value.paymentMethodId = defaultMethod.id
  } catch {
    payments.value = []
  }
})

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
    const billDate = form.value.status === 'PAID' ? form.value.paidDate : form.value.dueDate
    await createOneTimeBill({
      billName: form.value.billName.trim(),
      amount: Number(form.value.amount),
      currency: form.value.currency,
      dueDate: billDate,
      paidDate: form.value.status === 'PAID' ? billDate : undefined,
      paymentMethodId: form.value.paymentMethodId,
      status: form.value.status,
      remark: form.value.remark
    })
    uni.navigateBack()
  } catch (error) {
    uni.showToast({ title: error instanceof Error ? error.message : '保存失败', icon: 'none' })
  } finally {
    saving.value = false
  }
}

function changeBillDate(e: { detail: { value: string } }) {
  if (form.value.status === 'PAID') {
    form.value.paidDate = e.detail.value
  } else {
    form.value.dueDate = e.detail.value
  }
}

const billDate = computed(() => form.value.status === 'PAID' ? form.value.paidDate : form.value.dueDate)
const dateLabel = computed(() => form.value.status === 'PAID' ? '支付日期' : '到期日期')
const dateHint = computed(() => form.value.status === 'PAID' ? '默认今天，记录已支付账单' : '用于提醒后续支付')
const paymentName = computed(() => payments.value.find((item) => item.id === form.value.paymentMethodId)?.name || '不指定支付方式')
const toggleMenu = () => { openMenu.value = !openMenu.value }
const closeMenu = () => { openMenu.value = false }
const choosePayment = (id?: number) => {
  form.value.paymentMethodId = id
  closeMenu()
}
const setStatus = (status: 'PAID' | 'PENDING') => { form.value.status = status }
</script>

<template>
  <view class="page bill-edit-page">
    <view class="topbar">
      <text class="screen-title">添加账单</text>
      <view class="save-btn" @tap="save"><uni-icons type="checkmarkempty" size="24" color="#101828" /></view>
    </view>
    <view v-if="openMenu" class="dropdown-mask" @tap="closeMenu" />
    <view class="card form-card">
      <text class="form-label">账单名称</text>
      <input v-model="form.billName" class="form-control" placeholder="例如：房租、水电费、信用卡还款" />
      <text class="form-label">金额</text>
      <view class="amount-control">
        <text class="currency">¥</text>
        <input v-model.number="form.amount" class="amount-input" type="digit" placeholder="0" />
      </view>
      <text class="form-label">账单状态</text>
      <view class="status-switch">
        <view class="status-option" :class="{ active: form.status === 'PAID' }" @tap="setStatus('PAID')">已支付</view>
        <view class="status-option" :class="{ active: form.status === 'PENDING' }" @tap="setStatus('PENDING')">待支付</view>
      </view>
      <text class="form-label">{{ dateLabel }}</text>
      <picker mode="date" :value="billDate" :start="form.status === 'PENDING' ? today : undefined" @change="changeBillDate">
        <view class="date-control">
          <view class="calendar-icon"><uni-icons type="calendar-filled" size="24" color="#12b76a" /></view>
          <view>
            <text class="date-value">{{ billDate || `请选择${dateLabel}` }}</text>
            <text class="date-hint">{{ dateHint }}</text>
          </view>
        </view>
      </picker>
      <view class="field-block">
        <text class="form-label">支付方式</text>
        <view class="select-control" :class="{ open: openMenu }" @tap="toggleMenu">
          <view class="select-left"><text>{{ paymentName }}</text></view>
          <uni-icons class="down-icon" type="down" size="16" :color="openMenu ? '#009f95' : '#667085'" />
        </view>
        <view v-if="openMenu" class="dropdown-menu">
          <view class="dropdown-option" :class="{ active: !form.paymentMethodId }" @tap.stop="choosePayment(undefined)">
            <text>不指定支付方式</text>
            <uni-icons class="check-icon" type="checkmarkempty" size="18" color="#009f95" />
          </view>
          <view v-for="item in payments" :key="item.id" class="dropdown-option" :class="{ active: form.paymentMethodId === item.id }" @tap.stop="choosePayment(item.id)">
            <text>{{ item.name }}</text>
            <uni-icons class="check-icon" type="checkmarkempty" size="18" color="#009f95" />
          </view>
        </view>
      </view>
      <text class="form-label">备注</text>
      <input v-model="form.remark" class="form-control" placeholder="可选" />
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
.form-card {
  position: relative;
  z-index: 12;
  padding: 30rpx 28rpx 32rpx;
  border-radius: 22rpx;
}
.form-control,
.amount-control,
.select-control,
.date-control {
  min-height: 86rpx;
  box-sizing: border-box;
  border: 1px solid #dfe5ee;
  border-radius: 18rpx;
  background: #fff;
  color: #101828;
  font-size: 28rpx;
  font-weight: 700;
  margin-bottom: 22rpx;
  box-shadow: inset 0 1rpx 0 rgba(255, 255, 255, 0.9);
}
.form-control {
  width: 100%;
  padding: 0 24rpx;
}
.field-block {
  position: relative;
}
.amount-control {
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 0 24rpx;
}
.currency {
  color: #009f95;
  font-size: 34rpx;
  font-weight: 900;
}
.amount-input {
  flex: 1;
  height: 84rpx;
  min-width: 0;
  color: #101828;
  font-size: 34rpx;
  font-weight: 900;
}
.status-switch {
  height: 78rpx;
  box-sizing: border-box;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8rpx;
  padding: 6rpx;
  margin-bottom: 22rpx;
  border: 1px solid #dfe5ee;
  border-radius: 18rpx;
  background: #f7f9fc;
}
.status-option {
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 13rpx;
  color: #667085;
  font-size: 27rpx;
  font-weight: 850;
}
.status-option.active {
  background: #009f95;
  color: #fff;
  box-shadow: 0 8rpx 18rpx rgba(0, 159, 149, 0.18);
}
.select-control {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18rpx;
  padding: 0 24rpx;
}
.select-control.open {
  border-color: rgba(0, 159, 149, 0.45);
  background: #f2fffc;
  box-shadow: 0 10rpx 22rpx rgba(0, 159, 149, 0.08);
}
.select-left {
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 12rpx;
}
.select-left text {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.down-icon {
  width: 28rpx;
  height: 28rpx;
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: transform 160ms ease;
}
.select-control.open .down-icon {
  transform: rotate(180deg);
}
.dropdown-mask {
  position: fixed;
  inset: 0;
  z-index: 10;
  background: transparent;
}
.dropdown-menu {
  position: absolute;
  left: 0;
  right: 0;
  top: 118rpx;
  z-index: 14;
  max-height: 410rpx;
  box-sizing: border-box;
  padding: 10rpx;
  border: 1px solid rgba(224, 231, 240, 0.95);
  border-radius: 18rpx;
  background: rgba(255, 255, 255, 0.98);
  box-shadow: 0 18rpx 42rpx rgba(18, 32, 56, 0.15);
  overflow-y: auto;
}
.dropdown-option {
  height: 62rpx;
  box-sizing: border-box;
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 0 18rpx;
  border-radius: 13rpx;
  color: #344054;
  font-size: 26rpx;
  font-weight: 750;
  white-space: nowrap;
}
.dropdown-option.active {
  background: #e5f8f6;
  color: #008b83;
}
.check-icon {
  width: 24rpx;
  height: 24rpx;
  margin-left: auto;
  opacity: 0;
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  justify-content: center;
}
.dropdown-option.active .check-icon {
  opacity: 1;
}
.date-control {
  display: flex;
  align-items: center;
  gap: 18rpx;
  padding: 16rpx 22rpx;
}
.calendar-icon {
  width: 48rpx;
  height: 46rpx;
  border-radius: 8rpx;
  flex: 0 0 auto;
  background: #e9faf2;
  display: flex;
  align-items: center;
  justify-content: center;
}
.date-value {
  display: block;
  color: #101828;
  font-size: 28rpx;
  font-weight: 850;
  line-height: 1.15;
}
.date-hint {
  display: block;
  margin-top: 6rpx;
  color: #98a2b3;
  font-size: 22rpx;
  font-weight: 600;
}
.btn {
  margin-top: 8rpx;
}
</style>
