<script setup lang="ts">
defineProps<{ rate: number }>()
</script>

<template>
  <view class="progress">
    <view class="bar"><view class="fill" :style="{ width: `${Math.min(rate, 100)}%` }" /></view>
    <text class="rate">{{ rate }}%</text>
  </view>
</template>

<style scoped>
.progress { display: flex; align-items: center; gap: 20rpx; }
.bar { flex: 1; height: 18rpx; border-radius: 999rpx; background: #e6eaf0; overflow: hidden; }
.fill { height: 100%; background: linear-gradient(90deg, #009f95, #ff6a00); }
.rate { width: 96rpx; color: #009f95; font-weight: 800; text-align: right; }
</style>
