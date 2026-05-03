<script setup lang="ts">
import { ref } from 'vue'
import { useAuthStore } from '../../store/auth'

const auth = useAuthStore()
const username = ref('demo')
const password = ref('password123')
const loading = ref(false)

async function submit() {
  loading.value = true
  try {
    await auth.login(username.value, password.value)
    uni.switchTab({ url: '/pages/home/index' })
  } catch (error) {
    uni.showToast({ title: error instanceof Error ? error.message : '登录失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <view class="page login">
    <text class="title">SubTrack</text>
    <text class="subtitle">管理你的订阅与周期账单</text>
    <view class="card form">
      <input v-model="username" class="input" placeholder="账号" />
      <input v-model="password" class="input" password placeholder="密码" />
      <button class="btn" :loading="loading" @tap="submit">登录</button>
    </view>
  </view>
</template>

<style scoped>
.login { padding-top: 180rpx; }
.subtitle { display: block; color: #667085; margin-bottom: 56rpx; }
.input { height: 88rpx; padding: 0 24rpx; border: 1px solid #e6eaf0; border-radius: 16rpx; margin-bottom: 24rpx; background: #fff; }
</style>
