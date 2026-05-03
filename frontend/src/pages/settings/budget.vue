<script setup lang="ts">
import { ref } from 'vue'
import { request } from '../../api/request'
const amount = ref(3200)
async function save() { await request({ url: '/budgets/current', method: 'PUT', data: { amount: amount.value, enabled: true } }); uni.showToast({ title: '已保存' }) }
</script>
<template><view class="page"><text class="title">预算设置</text><view class="card"><input v-model.number="amount" class="input" type="digit" /><button class="btn" @tap="save">保存预算</button></view></view></template>
<style scoped>.input{height:88rpx;border:1px solid #e6eaf0;border-radius:16rpx;padding:0 24rpx;margin-bottom:20rpx}</style>
