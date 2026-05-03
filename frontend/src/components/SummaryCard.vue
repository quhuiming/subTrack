<script setup lang="ts">
defineProps<{ title: string; value: string | number; subText?: string; tone?: 'primary' | 'warning' | 'danger' | 'blue' }>()
</script>

<template>
  <view class="summary card">
    <text class="summary-title">{{ title }}</text>
    <text class="summary-value" :class="tone || 'primary'">{{ value }}</text>
    <text v-if="subText" class="summary-sub">{{ subText }}</text>
  </view>
</template>

<style scoped>
.summary { min-height: 150rpx; }
.summary-title { color: #667085; font-size: 26rpx; }
.summary-value { display: block; margin-top: 12rpx; font-size: 46rpx; font-weight: 800; }
.summary-sub { display: block; margin-top: 8rpx; color: #667085; font-size: 24rpx; }
.primary { color: #009f95; }
.warning { color: #ff6a00; }
.danger { color: #ff2d2d; }
.blue { color: #1677ff; }
</style>
