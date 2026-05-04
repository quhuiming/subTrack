<script setup lang="ts">
import { onLoad } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { listCategories } from '../../api/category'
import { listPaymentMethods } from '../../api/payment'
import { createSubscription, getSubscription, updateSubscription } from '../../api/subscription'
import type { Category, CycleType, PaymentMethod } from '../../types/models'

const id = ref<number | null>(null)
const categories = ref<Category[]>([])
const payments = ref<PaymentMethod[]>([])
const saving = ref(false)
const openMenu = ref<'' | 'category' | 'cycle' | 'payment'>('')
const today = localDateString()
const form = ref({
  name: '',
  categoryId: 1,
  amount: 0,
  currency: 'CNY',
  cycleType: 'MONTHLY' as CycleType,
  startDate: today,
  nextBillingDate: today,
  billingDay: new Date().getDate(),
  paymentMethodId: undefined as number | undefined,
  autoRenew: true,
  remark: ''
})
const cycles: CycleType[] = ['MONTHLY','QUARTERLY','HALF_YEARLY','YEARLY','CUSTOM_DAYS','ONCE']
const cycleLabels = ['每月','每季度','每半年','每年','自定义天数','一次性']

function localDateString(date = new Date()) {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

onLoad(async (query) => {
  try {
    categories.value = await listCategories()
    payments.value = await listPaymentMethods()
    if (!form.value.categoryId && categories.value[0]) form.value.categoryId = categories.value[0].id
    if (query?.id) {
      id.value = Number(query.id)
      Object.assign(form.value, await getSubscription(id.value))
    } else if (categories.value[0]) {
      form.value.categoryId = categories.value[0].id
    }
  } catch (error) {
    uni.showToast({ title: error instanceof Error ? error.message : '表单初始化失败', icon: 'none' })
  }
})

async function save() {
  if (!form.value.name.trim()) {
    uni.showToast({ title: '请输入订阅名称', icon: 'none' })
    return
  }
  if (form.value.nextBillingDate < today) {
    uni.showToast({ title: '下次扣费日期不能早于今天', icon: 'none' })
    return
  }
  saving.value = true
  try {
    if (id.value) await updateSubscription(id.value, form.value)
    else await createSubscription(form.value)
    uni.navigateBack()
  } catch (error) {
    uni.showToast({ title: error instanceof Error ? error.message : '保存失败', icon: 'none' })
  } finally {
    saving.value = false
  }
}

function changeNextBillingDate(e: { detail: { value: string } }) {
  form.value.nextBillingDate = e.detail.value
}

function changeAutoRenew(e: Event) {
  form.value.autoRenew = (e as unknown as { detail: { value: boolean } }).detail.value
}

const categoryName = () => categories.value.find((item) => item.id === form.value.categoryId)?.name || '请选择分类'
const paymentName = () => payments.value.find((item) => item.id === form.value.paymentMethodId)?.name || '不指定支付方式'
const cycleName = () => cycleLabels[cycles.indexOf(form.value.cycleType)] || form.value.cycleType
const toggleMenu = (name: typeof openMenu.value) => { openMenu.value = openMenu.value === name ? '' : name }
const closeMenu = () => { openMenu.value = '' }
const chooseCategory = (id: number) => {
  form.value.categoryId = id
  closeMenu()
}
const chooseCycle = (cycle: CycleType) => {
  form.value.cycleType = cycle
  closeMenu()
}
const choosePayment = (id?: number) => {
  form.value.paymentMethodId = id
  closeMenu()
}
</script>

<template>
  <view class="page subscription-edit-page">
    <view class="topbar">
      <text class="screen-title">{{ id ? '编辑订阅' : '添加订阅' }}</text>
      <view class="bell" @tap="save">✓</view>
    </view>
    <view v-if="openMenu" class="dropdown-mask" @tap="closeMenu" />
    <view class="card form-card">
      <text class="form-label">订阅名称</text>
      <input v-model="form.name" class="form-control" placeholder="例如：云服务器 Pro" />
      <view class="field-block">
        <text class="form-label">分类</text>
        <view class="select-control" :class="{ open: openMenu === 'category' }" @tap="toggleMenu('category')">
          <view class="select-left">
            <view class="select-dot" :style="{ background: categories.find((item) => item.id === form.categoryId)?.color || '#009f95' }" />
            <text>{{ categoryName() }}</text>
          </view>
          <text class="down-icon" />
        </view>
        <view v-if="openMenu === 'category'" class="dropdown-menu">
          <view v-for="item in categories" :key="item.id" class="dropdown-option" :class="{ active: form.categoryId === item.id }" @tap.stop="chooseCategory(item.id)">
            <view class="select-dot" :style="{ background: item.color || '#009f95' }" />
            <text>{{ item.name }}</text>
            <text class="check-icon" />
          </view>
        </view>
      </view>
      <text class="form-label">金额</text>
      <view class="amount-control">
        <text class="currency">¥</text>
        <input v-model.number="form.amount" class="amount-input" type="digit" placeholder="0" />
      </view>
      <view class="field-block">
        <text class="form-label">周期</text>
        <view class="select-control" :class="{ open: openMenu === 'cycle' }" @tap="toggleMenu('cycle')">
          <view class="select-left"><text>{{ cycleName() }}</text></view>
          <text class="down-icon" />
        </view>
        <view v-if="openMenu === 'cycle'" class="dropdown-menu">
          <view v-for="(label, index) in cycleLabels" :key="cycles[index]" class="dropdown-option" :class="{ active: form.cycleType === cycles[index] }" @tap.stop="chooseCycle(cycles[index])">
            <text>{{ label }}</text>
            <text class="check-icon" />
          </view>
        </view>
      </view>
      <text class="form-label">下次扣费日期</text>
      <picker mode="date" :value="form.nextBillingDate" :start="today" @change="changeNextBillingDate">
        <view class="date-control">
          <view class="calendar-icon"><view class="calendar-head" /></view>
          <view>
            <text class="date-value">{{ form.nextBillingDate || '请选择下次扣费日期' }}</text>
            <text class="date-hint">点击选择日期</text>
          </view>
        </view>
      </picker>
      <view class="field-block">
        <text class="form-label">支付方式</text>
        <view class="select-control" :class="{ open: openMenu === 'payment' }" @tap="toggleMenu('payment')">
          <view class="select-left"><text>{{ paymentName() }}</text></view>
          <text class="down-icon" />
        </view>
        <view v-if="openMenu === 'payment'" class="dropdown-menu">
          <view class="dropdown-option" :class="{ active: !form.paymentMethodId }" @tap.stop="choosePayment(undefined)">
            <text>不指定支付方式</text>
            <text class="check-icon" />
          </view>
          <view v-for="item in payments" :key="item.id" class="dropdown-option" :class="{ active: form.paymentMethodId === item.id }" @tap.stop="choosePayment(item.id)">
            <text>{{ item.name }}</text>
            <text class="check-icon" />
          </view>
        </view>
      </view>
      <label class="switch-row">
        <text>自动续费</text>
        <switch :checked="form.autoRenew" color="#009f95" @change="changeAutoRenew" />
      </label>
      <text class="form-label">备注</text>
      <input v-model="form.remark" class="input" placeholder="备注" />
      <button class="btn" :loading="saving" @tap="save">保存</button>
    </view>
  </view>
</template>

<style scoped>
.subscription-edit-page {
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
.select-dot {
  width: 18rpx;
  height: 18rpx;
  border-radius: 50%;
  flex: 0 0 auto;
}
.down-icon {
  width: 14rpx;
  height: 14rpx;
  border-right: 3rpx solid #667085;
  border-bottom: 3rpx solid #667085;
  transform: rotate(45deg);
  margin-top: -6rpx;
  flex: 0 0 auto;
}
.select-control.open .down-icon {
  border-color: #009f95;
  transform: rotate(225deg);
  margin-top: 5rpx;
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
  position: relative;
  width: 18rpx;
  height: 18rpx;
  margin-left: auto;
  opacity: 0;
  flex: 0 0 auto;
}
.dropdown-option.active .check-icon {
  opacity: 1;
}
.check-icon::before {
  content: '';
  position: absolute;
  left: 3rpx;
  top: 3rpx;
  width: 11rpx;
  height: 7rpx;
  border-left: 3rpx solid #009f95;
  border-bottom: 3rpx solid #009f95;
  transform: rotate(-45deg);
}
.date-control {
  display: flex;
  align-items: center;
  gap: 18rpx;
  padding: 16rpx 22rpx;
}
.calendar-icon {
  position: relative;
  width: 48rpx;
  height: 46rpx;
  border-radius: 8rpx;
  background: #12b76a;
  overflow: hidden;
  flex: 0 0 auto;
}
.calendar-head {
  width: 100%;
  height: 12rpx;
  background: #08a85b;
}
.calendar-icon::after {
  content: '';
  position: absolute;
  left: 12rpx;
  top: 22rpx;
  width: 6rpx;
  height: 6rpx;
  border-radius: 50%;
  background: #fff;
  box-shadow: 12rpx 0 0 #fff, 24rpx 0 0 #fff, 0 12rpx 0 #fff, 12rpx 12rpx 0 #fff, 24rpx 12rpx 0 #fff;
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
.switch-row {
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20rpx;
  color: #101828;
  font-weight: 800;
}
.btn {
  margin-top: 8rpx;
}
</style>
