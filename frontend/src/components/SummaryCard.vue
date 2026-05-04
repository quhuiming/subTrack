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
    <view v-if="icon" class="summary-icon" :class="[`tone-${tone || 'primary'}`, `summary-icon-${icon}`]">
      <text class="summary-icon-text">{{ icon }}</text>
    </view>
    <view class="summary-copy">
      <text class="summary-title">{{ title }}</text>
      <text class="summary-value" :class="`tone-${tone || 'primary'}`">{{ value }}</text>
      <text v-if="subText" class="summary-sub">{{ subText }}</text>
    </view>
  </view>
</template>

<style scoped>
.summary-card {
  min-height: 172rpx;
  box-sizing: border-box;
  display: flex;
  align-items: center;
  gap: 28rpx;
  background: #fff;
  border: 1px solid rgba(231, 235, 242, 0.92);
  border-radius: 20rpx;
  box-shadow: 0 14rpx 34rpx rgba(18, 32, 56, 0.1);
  padding: 30rpx 30rpx;
}
.summary-icon {
  position: relative;
  width: 96rpx;
  height: 96rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 38rpx;
  font-weight: 900;
  flex: 0 0 auto;
  overflow: hidden;
}
.summary-icon-text {
  display: none;
}
.summary-copy {
  min-width: 0;
}
.summary-title {
  display: block;
  color: #3f4858;
  font-size: 30rpx;
  line-height: 1.2;
  font-weight: 500;
  white-space: nowrap;
}
.summary-value {
  display: block;
  margin-top: 12rpx;
  font-size: 56rpx;
  line-height: 1;
  font-weight: 900;
  letter-spacing: 0;
  font-variant-numeric: tabular-nums;
}
.summary-sub {
  display: block;
  margin-top: 8rpx;
  color: #667085;
  font-size: 24rpx;
}
.tone-primary { color: #009f95; }
.tone-warning { color: #ff6a00; }
.tone-danger { color: #ec3f6b; }
.tone-blue { color: #1677ff; }
.tone-green { color: #12b76a; }
.summary-icon.tone-primary { background: #dff8f4; }
.summary-icon.tone-warning { background: #fff1e6; }
.summary-icon.tone-danger { background: #ffe7ef; }
.summary-icon.tone-blue { background: #e8f2ff; }
.summary-icon.tone-green { background: #e7f8ef; }
.summary-icon-wallet::before {
  content: '';
  position: absolute;
  left: 27rpx;
  top: 36rpx;
  width: 45rpx;
  height: 34rpx;
  border-radius: 8rpx;
  background: linear-gradient(135deg, #08b8a9, #008d83);
  box-shadow: 0 4rpx 9rpx rgba(0, 143, 135, 0.24);
}
.summary-icon-wallet::after {
  content: '';
  position: absolute;
  left: 50rpx;
  top: 44rpx;
  width: 25rpx;
  height: 19rpx;
  border-radius: 8rpx 0 0 8rpx;
  border: 4rpx solid #b7fff6;
  border-right: 0;
  background: #009f95;
}
.summary-icon-wallet {
  background-image:
    linear-gradient(135deg, transparent 35rpx, #009f95 36rpx 48rpx, transparent 49rpx),
    linear-gradient(135deg, #dff8f4, #c9f3ee);
}
.summary-icon-card::before {
  content: '';
  position: absolute;
  left: 25rpx;
  top: 34rpx;
  width: 48rpx;
  height: 34rpx;
  border-radius: 7rpx;
  background: linear-gradient(135deg, #18bf66, #08a85b);
  box-shadow: 0 4rpx 9rpx rgba(8, 168, 91, 0.22);
}
.summary-icon-card::after {
  content: '';
  position: absolute;
  left: 31rpx;
  top: 44rpx;
  width: 36rpx;
  height: 6rpx;
  border-radius: 999rpx;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 13rpx 0 -1rpx rgba(255, 255, 255, 0.92);
}
.summary-icon-receipt::before {
  content: '';
  position: absolute;
  left: 32rpx;
  top: 27rpx;
  width: 36rpx;
  height: 48rpx;
  border-radius: 7rpx;
  background: linear-gradient(135deg, #ff7a1a, #ff5a00);
  clip-path: polygon(0 0, 100% 0, 100% 100%, 82% 88%, 66% 100%, 50% 88%, 34% 100%, 18% 88%, 0 100%);
}
.summary-icon-receipt::after {
  content: '';
  position: absolute;
  left: 41rpx;
  top: 39rpx;
  width: 18rpx;
  height: 5rpx;
  border-radius: 999rpx;
  background: #fff;
  box-shadow: 0 13rpx 0 #fff, 0 26rpx 0 #fff;
}
.summary-icon-clock::before {
  content: '';
  position: absolute;
  left: 28rpx;
  top: 28rpx;
  width: 42rpx;
  height: 42rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #f04468, #e62d5e);
}
.summary-icon-clock::after {
  content: '';
  position: absolute;
  left: 48rpx;
  top: 39rpx;
  width: 15rpx;
  height: 20rpx;
  border-left: 5rpx solid #fff;
  border-bottom: 5rpx solid #fff;
  border-radius: 0 0 0 4rpx;
}
</style>
