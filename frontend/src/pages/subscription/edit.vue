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

function changeCycle(e: { detail: { value: string | number } }) {
  form.value.cycleType = cycles[Number(e.detail.value)]
}

function changeCategory(e: { detail: { value: string | number } }) {
  form.value.categoryId = categories.value[Number(e.detail.value)]?.id || form.value.categoryId
}

function changePayment(e: { detail: { value: string | number } }) {
  const index = Number(e.detail.value)
  form.value.paymentMethodId = index === 0 ? undefined : payments.value[index - 1]?.id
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
</script>

<template>
  <view class="page">
    <view class="topbar">
      <text class="screen-title">{{ id ? '编辑订阅' : '添加订阅' }}</text>
      <view class="bell" @tap="save">✓</view>
    </view>
    <view class="card">
      <text class="form-label">订阅名称</text>
      <input v-model="form.name" class="input" placeholder="订阅名称" />
      <text class="form-label">分类</text>
      <picker :range="categories.map((item) => item.name)" @change="changeCategory">
        <view class="input picker-line">{{ categoryName() }}</view>
      </picker>
      <text class="form-label">金额</text>
      <input v-model.number="form.amount" class="input" type="digit" placeholder="金额" />
      <text class="form-label">周期</text>
      <picker :range="cycleLabels" @change="changeCycle">
        <view class="input picker-line">{{ cycleName() }}</view>
      </picker>
      <text class="form-label">下次扣费日期</text>
      <picker mode="date" :value="form.nextBillingDate" :start="today" @change="changeNextBillingDate">
        <view class="input picker-line">{{ form.nextBillingDate || '请选择下次扣费日期' }}</view>
      </picker>
      <text class="form-label">支付方式</text>
      <picker :range="['不指定支付方式', ...payments.map((item) => item.name)]" @change="changePayment">
        <view class="input picker-line">{{ paymentName() }}</view>
      </picker>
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
.picker-line { display: flex; align-items: center; }
.switch-row {
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20rpx;
  color: #101828;
  font-weight: 800;
}
</style>
