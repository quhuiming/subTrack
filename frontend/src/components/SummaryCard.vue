<script setup lang="ts">
defineProps<{
  title: string
  value: string | number
  subText?: string
  tone?: 'primary' | 'warning' | 'danger' | 'blue' | 'green'
  icon?: string
}>()
</script>

<template>
  <view class="summary-card">
    <view v-if="icon" class="summary-icon" :class="`tone-${tone || 'primary'}`">{{ icon }}</view>
    <view class="summary-copy">
      <text class="summary-title">{{ title }}</text>
      <text class="summary-value" :class="`tone-${tone || 'primary'}`">{{ value }}</text>
      <text v-if="subText" class="summary-sub">{{ subText }}</text>
    </view>
  </view>
</template>

<style scoped>
.summary-card {
  min-height: 152rpx;
  box-sizing: border-box;
  display: flex;
  align-items: center;
  gap: 22rpx;
  background: #fff;
  border: 1px solid rgba(231, 235, 242, 0.92);
  border-radius: 16rpx;
  box-shadow: 0 10rpx 30rpx rgba(18, 32, 56, 0.08);
  padding: 28rpx;
}
.summary-icon {
  width: 76rpx;
  height: 76rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 34rpx;
  font-weight: 900;
}
.summary-copy {
  min-width: 0;
}
.summary-title {
  display: block;
  color: #475467;
  font-size: 26rpx;
  line-height: 1.2;
}
.summary-value {
  display: block;
  margin-top: 10rpx;
  font-size: 46rpx;
  line-height: 1;
  font-weight: 900;
}
.summary-sub {
  display: block;
  margin-top: 8rpx;
  color: #667085;
  font-size: 24rpx;
}
.tone-primary { color: #009f95; background: #dff8f4; }
.tone-warning { color: #ff6a00; background: #fff1e6; }
.tone-danger { color: #ec3f6b; background: #ffe7ef; }
.tone-blue { color: #1677ff; background: #e8f2ff; }
.tone-green { color: #12b76a; background: #e7f8ef; }
</style>
