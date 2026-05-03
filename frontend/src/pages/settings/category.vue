<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { deleteCategory, listCategories } from '../../api/category'
import type { Category } from '../../types/models'

const records = ref<Category[]>([])
async function load() { records.value = await listCategories() }
async function remove(id: number) { await deleteCategory(id); await load() }
const goAdd = () => uni.navigateTo({ url: '/pages/settings/category-edit' })
onShow(load)
</script>

<template>
  <view class="page">
    <text class="title">分类管理</text>
    <view v-for="item in records" :key="item.id" class="card row">
      <text>{{ item.name }}</text>
      <button @tap="remove(item.id)">删除</button>
    </view>
    <button class="btn" @tap="goAdd">添加分类</button>
  </view>
</template>

<style scoped>.row{display:flex;justify-content:space-between;align-items:center}</style>
