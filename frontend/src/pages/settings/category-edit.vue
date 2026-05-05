<script setup lang="ts">
import { ref, watch } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { createCategory, updateCategory } from '../../api/category'
import CategoryIcon from '../../components/CategoryIcon.vue'
import { categoryIconOptions, inferCategoryIcon, normalizeCategoryIcon } from '../../utils/categoryIcon'

const id = ref<number | null>(null)
const iconTouched = ref(false)
const form = ref({ name: '', icon: 'grid', color: '#009f95', monthlyBudget: 0, sortOrder: 0 })

onLoad((query) => {
  if (!query?.id) return
  id.value = Number(query.id)
  form.value = {
    name: String(query.name || ''),
    icon: normalizeCategoryIcon(String(query.icon || 'grid')),
    color: String(query.color || '#009f95'),
    monthlyBudget: Number(query.monthlyBudget || 0),
    sortOrder: Number(query.sortOrder || 0)
  }
  iconTouched.value = true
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

watch(() => form.value.name, (value) => {
  if (!iconTouched.value) form.value.icon = inferCategoryIcon(value)
})

function chooseIcon(icon: string, color: string) {
  form.value.icon = icon
  form.value.color = color
  iconTouched.value = true
}
</script>

<template>
  <view class="page settings-page">
    <text class="title">{{ id ? '编辑分类' : '添加分类' }}</text>
    <view class="card">
      <text class="form-label">分类名称</text>
      <input v-model="form.name" class="input" placeholder="例如：影音娱乐、云资源、AI 工具" />
      <text class="form-label">分类图标</text>
      <view class="icon-grid">
        <view
          v-for="item in categoryIconOptions"
          :key="item.key"
          class="icon-option"
          :class="{ active: form.icon === item.key }"
          @tap="chooseIcon(item.key, item.color)"
        >
          <CategoryIcon :type="item.key" :color="item.color" size="46rpx" />
          <text>{{ item.label }}</text>
        </view>
      </view>
      <text class="form-label">月预算</text>
      <input v-model.number="form.monthlyBudget" class="input" type="digit" placeholder="可选" />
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
.icon-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14rpx;
  margin-bottom: 24rpx;
}
.icon-option {
  height: 104rpx;
  box-sizing: border-box;
  border: 1px solid #e3e8f0;
  border-radius: 16rpx;
  background: #fff;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  color: #667085;
  font-size: 22rpx;
  font-weight: 800;
}
.icon-option.active {
  border-color: rgba(0, 159, 149, 0.45);
  background: #f2fffc;
  color: #009f95;
}
</style>
