<script setup lang="ts">
defineProps<{ title: string; subtitle?: string }>()
</script>

<template>
  <view class="cell">
    <view>
      <text class="cell-title">{{ title }}</text>
      <text v-if="subtitle" class="cell-sub">{{ subtitle }}</text>
    </view>
    <text class="arrow">›</text>
  </view>
</template>

<style scoped>
.cell { display: flex; align-items: center; justify-content: space-between; padding: 28rpx 0; border-bottom: 1px solid #e6eaf0; }
.cell-title { display: block; color: #101828; font-weight: 700; }
.cell-sub { display: block; color: #667085; font-size: 24rpx; margin-top: 6rpx; }
.arrow { color: #98a2b3; font-size: 44rpx; }
</style>
