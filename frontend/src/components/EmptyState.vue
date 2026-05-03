<script setup lang="ts">
defineProps<{ title: string; description?: string; actionText?: string }>()
defineEmits<{ action: [] }>()
</script>

<template>
  <view class="empty card">
    <text class="empty-title">{{ title }}</text>
    <text v-if="description" class="empty-desc">{{ description }}</text>
    <button v-if="actionText" class="empty-btn" @tap="$emit('action')">{{ actionText }}</button>
  </view>
</template>

<style scoped>
.empty { text-align: center; padding: 48rpx 28rpx; }
.empty-title { display: block; font-size: 30rpx; font-weight: 800; color: #101828; }
.empty-desc { display: block; margin-top: 12rpx; color: #667085; font-size: 26rpx; }
.empty-btn { margin-top: 24rpx; background: #009f95; color: #fff; border-radius: 16rpx; }
</style>
