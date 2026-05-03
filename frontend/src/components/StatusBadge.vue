<script setup lang="ts">
defineProps<{ text: string; type?: 'success' | 'warning' | 'danger' | 'muted' }>()
</script>

<template>
  <view class="badge" :class="type || 'muted'">{{ text }}</view>
</template>

<style scoped>
.badge {
  display: inline-flex;
  align-items: center;
  height: 44rpx;
  padding: 0 18rpx;
  border-radius: 999rpx;
  font-size: 24rpx;
  font-weight: 700;
}
.success { color: #047857; background: #dcfce7; }
.warning { color: #ea580c; background: #ffedd5; }
.danger { color: #dc2626; background: #fee2e2; }
.muted { color: #667085; background: #eef2f7; }
</style>
