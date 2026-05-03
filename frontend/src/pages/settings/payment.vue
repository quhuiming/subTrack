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
onShow(load)
</script>
<template><view class="page"><text class="title">支付方式</text><view v-for="item in records" :key="item.id" class="card"><text>{{ item.name }} {{ item.defaultMethod ? '默认' : '' }}</text><button @tap="setDefault(item.id)">设为默认</button><button @tap="remove(item.id)">删除</button></view><button class="btn" @tap="goAdd">添加支付方式</button></view></template>
