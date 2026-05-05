<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { deleteCategory, listCategories } from '../../api/category'
import CategoryIcon from '../../components/CategoryIcon.vue'
import type { Category } from '../../types/models'

const records = ref<Category[]>([])
async function load() { records.value = await listCategories() }
async function remove(id: number) { await deleteCategory(id); await load() }
const goAdd = () => uni.navigateTo({ url: '/pages/settings/category-edit' })
const goEdit = (item: Category) => uni.navigateTo({ url: `/pages/settings/category-edit?id=${item.id}&name=${encodeURIComponent(item.name)}&icon=${encodeURIComponent(item.icon)}&color=${encodeURIComponent(item.color)}&monthlyBudget=${item.monthlyBudget || ''}&sortOrder=${item.sortOrder}` })
onShow(load)
</script>

<template>
  <view class="page settings-page">
    <text class="title">分类管理</text>
    <view v-for="item in records" :key="item.id" class="card row">
      <view class="category-main">
        <CategoryIcon :type="item.icon" :color="item.color" size="54rpx" />
        <view>
          <text class="category-name">{{ item.name }}</text>
          <text class="category-meta">月预算 ¥{{ item.monthlyBudget || 0 }}</text>
        </view>
      </view>
      <view class="actions"><button @tap="goEdit(item)">编辑</button><button @tap="remove(item.id)">删除</button></view>
    </view>
    <button class="btn" @tap="goAdd">添加分类</button>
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
.row{display:flex;justify-content:space-between;align-items:center}.actions{display:flex;gap:16rpx}.actions button{height:56rpx;padding:0 18rpx;border-radius:12rpx;background:#f6f8fb;color:#475467;font-size:24rpx}
.category-main{display:flex;align-items:center;gap:18rpx;min-width:0}.category-name{display:block;color:#101828;font-size:29rpx;font-weight:850}.category-meta{display:block;margin-top:6rpx;color:#98a2b3;font-size:22rpx}
</style>
