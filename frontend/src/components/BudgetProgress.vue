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
.progress { display: flex; align-items: center; gap: 0; }
.bar { flex: 1; height: 18rpx; border-radius: 999rpx; background: #e8ebf0; overflow: hidden; }
.fill { height: 100%; background: linear-gradient(90deg, #04aaa0 0%, #04aaa0 88%, #ff6a00 88%, #ff6a00 100%); }
.rate { display: none; }
</style>
