<script setup lang="ts">
import { ref } from 'vue'
import { createPaymentMethod } from '../../api/payment'
const form = ref({ name: '', type: 'OTHER', defaultMethod: false, remark: '' })
async function save() { await createPaymentMethod(form.value); uni.navigateBack() }
</script>
<template><view class="page"><text class="title">添加支付方式</text><view class="card"><input v-model="form.name" class="input" placeholder="支付方式名称" /><button class="btn" @tap="save">保存</button></view></view></template>
<style scoped>.input{height:88rpx;border:1px solid #e6eaf0;border-radius:16rpx;padding:0 24rpx;margin-bottom:20rpx}</style>
