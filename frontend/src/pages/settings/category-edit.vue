<script setup lang="ts">
import { ref } from 'vue'
import { createCategory } from '../../api/category'
const form = ref({ name: '', icon: 'grid', color: '#009f95', monthlyBudget: 0, sortOrder: 0 })
async function save() { await createCategory(form.value); uni.navigateBack() }
</script>
<template><view class="page"><text class="title">添加分类</text><view class="card"><input v-model="form.name" class="input" placeholder="分类名称" /><button class="btn" @tap="save">保存</button></view></view></template>
<style scoped>.input{height:88rpx;border:1px solid #e6eaf0;border-radius:16rpx;padding:0 24rpx;margin-bottom:20rpx}</style>
