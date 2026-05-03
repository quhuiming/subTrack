<script setup lang="ts">
defineProps<{ visible: boolean; title: string; message?: string; confirmText?: string; danger?: boolean }>()
defineEmits<{ confirm: []; cancel: [] }>()
</script>

<template>
  <view v-if="visible" class="mask">
    <view class="sheet">
      <text class="sheet-title">{{ title }}</text>
      <text v-if="message" class="sheet-msg">{{ message }}</text>
      <view class="sheet-actions">
        <button class="cancel" @tap="$emit('cancel')">取消</button>
        <button class="confirm" :class="{ danger }" @tap="$emit('confirm')">{{ confirmText || '确认' }}</button>
      </view>
    </view>
  </view>
</template>

<style scoped>
.mask { position: fixed; inset: 0; background: rgba(16,24,40,.36); display: flex; align-items: flex-end; z-index: 99; }
.sheet { width: 100%; background: #fff; border-radius: 28rpx 28rpx 0 0; padding: 36rpx; }
.sheet-title { display: block; font-size: 34rpx; font-weight: 800; }
.sheet-msg { display: block; margin-top: 16rpx; color: #667085; }
.sheet-actions { display: grid; grid-template-columns: 1fr 1fr; gap: 20rpx; margin-top: 32rpx; }
.cancel { background: #eef2f7; color: #101828; }
.confirm { background: #009f95; color: #fff; }
.danger { background: #ff2d2d; }
</style>
