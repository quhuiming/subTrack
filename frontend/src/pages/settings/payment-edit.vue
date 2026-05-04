<script setup lang="ts">
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { createPaymentMethod, updatePaymentMethod } from '../../api/payment'

const id = ref<number | null>(null)
const form = ref({ name: '', type: 'OTHER', defaultMethod: false, remark: '' })
const types = ['WECHAT', 'ALIPAY', 'BANK_CARD', 'CREDIT_CARD', 'OTHER']

onLoad((query) => {
  if (!query?.id) return
  id.value = Number(query.id)
  form.value = {
    name: String(query.name || ''),
    type: String(query.type || 'OTHER'),
    defaultMethod: query.defaultMethod === '1',
    remark: String(query.remark || '')
  }
})

function changeType(e: { detail: { value: string | number } }) {
  form.value.type = types[Number(e.detail.value)]
}

function changeDefault(e: Event) {
  form.value.defaultMethod = (e as unknown as { detail: { value: boolean } }).detail.value
}

async function save() {
  if (!form.value.name.trim()) {
    uni.showToast({ title: '请输入支付方式名称', icon: 'none' })
    return
  }
  if (id.value) await updatePaymentMethod(id.value, form.value)
  else await createPaymentMethod(form.value)
  uni.navigateBack()
}
</script>

<template>
  <view class="page settings-page">
    <text class="title">{{ id ? '编辑支付方式' : '添加支付方式' }}</text>
    <view class="card">
      <text class="form-label">名称</text>
      <input v-model="form.name" class="input" placeholder="支付方式名称" />
      <text class="form-label">类型</text>
      <picker :range="types" @change="changeType">
        <view class="input picker-line">{{ form.type }}</view>
      </picker>
      <label class="switch-row">
        <text>设为默认</text>
        <switch :checked="form.defaultMethod" color="#009f95" @change="changeDefault" />
      </label>
      <text class="form-label">备注</text>
      <input v-model="form.remark" class="input" placeholder="可选" />
      <button class="btn" @tap="save">保存</button>
    </view>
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
.picker-line { display: flex; align-items: center; }
.switch-row { height: 88rpx; display: flex; align-items: center; justify-content: space-between; margin-bottom: 20rpx; font-weight: 800; }
</style>
