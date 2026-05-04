<script setup lang="ts">
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { createCategory, updateCategory } from '../../api/category'

const id = ref<number | null>(null)
const form = ref({ name: '', icon: 'grid', color: '#009f95', monthlyBudget: 0, sortOrder: 0 })

onLoad((query) => {
  if (!query?.id) return
  id.value = Number(query.id)
  form.value = {
    name: String(query.name || ''),
    icon: String(query.icon || 'grid'),
    color: String(query.color || '#009f95'),
    monthlyBudget: Number(query.monthlyBudget || 0),
    sortOrder: Number(query.sortOrder || 0)
  }
})

async function save() {
  if (!form.value.name.trim()) {
    uni.showToast({ title: '请输入分类名称', icon: 'none' })
    return
  }
  if (id.value) await updateCategory(id.value, form.value)
  else await createCategory(form.value)
  uni.navigateBack()
}
</script>

<template>
  <view class="page">
    <text class="title">{{ id ? '编辑分类' : '添加分类' }}</text>
    <view class="card">
      <text class="form-label">分类名称</text>
      <input v-model="form.name" class="input" placeholder="分类名称" />
      <text class="form-label">月预算</text>
      <input v-model.number="form.monthlyBudget" class="input" type="digit" placeholder="可选" />
      <button class="btn" @tap="save">保存</button>
    </view>
  </view>
</template>
