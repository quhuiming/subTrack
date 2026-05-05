<script setup lang="ts">
const props = defineProps<{
  title: string
  value: string | number
  subText?: string
  tone?: 'primary' | 'warning' | 'danger' | 'blue' | 'green'
  icon?: string
}>()

const uniIconMap: Record<string, string> = {
  'stat-month': 'wallet-filled',
  'stat-year': 'calendar-filled',
  'stat-budget': 'tune-filled'
}

const uniIconType = () => props.icon ? uniIconMap[props.icon] : ''
const uniIconColor = () => {
  if (props.tone === 'blue') return '#1677ff'
  if (props.tone === 'warning') return '#ff6a00'
  if (props.tone === 'danger') return '#ec3f6b'
  if (props.tone === 'green') return '#12b76a'
  return '#009f95'
}
</script>

<template>
  <view class="summary-card">
    <view v-if="icon" class="summary-icon" :class="[`tone-${tone || 'primary'}`, `summary-icon-${icon}`]">
      <uni-icons v-if="uniIconType()" class="summary-uni-icon" :type="uniIconType()" size="28" :color="uniIconColor()" />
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
  overflow: hidden;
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
.summary-uni-icon {
  position: relative;
  z-index: 2;
  width: 54rpx;
  height: 54rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.summary-copy {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-width: 0;
}
.summary-title {
  display: block;
  max-width: 100%;
  color: #3f4858;
  font-size: 30rpx;
  line-height: 1.2;
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.summary-value {
  display: block;
  max-width: 100%;
  margin-top: 12rpx;
  font-size: 48rpx;
  line-height: 1.12;
  font-weight: 900;
  letter-spacing: 0;
  font-variant-numeric: tabular-nums;
  white-space: normal;
  word-break: break-all;
  overflow-wrap: anywhere;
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
.summary-icon-stat-month,
.summary-icon-stat-year,
.summary-icon-stat-budget {
  overflow: hidden;
  box-shadow:
    inset 0 0 0 1px rgba(255, 255, 255, 0.86),
    inset 0 -10rpx 20rpx rgba(255, 255, 255, 0.45),
    0 12rpx 24rpx rgba(18, 32, 56, 0.08);
}
.summary-icon-stat-month::before,
.summary-icon-stat-year::before,
.summary-icon-stat-budget::before {
  content: '';
  position: absolute;
  inset: 17rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.78);
  box-shadow: 0 4rpx 12rpx rgba(18, 32, 56, 0.06);
}
.summary-icon-stat-month::after,
.summary-icon-stat-year::after,
.summary-icon-stat-budget::after {
  content: '';
  position: absolute;
  right: 18rpx;
  top: 18rpx;
  width: 14rpx;
  height: 14rpx;
  border-radius: 50%;
  background: currentColor;
  opacity: 0.18;
}
.summary-icon-stat-month {
  background:
    radial-gradient(circle at 28% 22%, rgba(255, 255, 255, 0.92), transparent 32%),
    linear-gradient(145deg, #dff8f4 0%, #c7f0ec 100%);
}
.summary-icon-stat-year {
  background:
    radial-gradient(circle at 28% 22%, rgba(255, 255, 255, 0.92), transparent 32%),
    linear-gradient(145deg, #e8f2ff 0%, #d6e9ff 100%);
}
.summary-icon-stat-budget {
  background:
    radial-gradient(circle at 28% 22%, rgba(255, 255, 255, 0.92), transparent 32%),
    linear-gradient(145deg, #fff1e6 0%, #ffe4cf 100%);
}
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
  left: 44rpx;
  top: 29rpx;
  width: 15rpx;
  height: 20rpx;
  border-left: 5rpx solid #fff;
  border-bottom: 5rpx solid #fff;
  border-radius: 0 0 0 4rpx;
}
</style>
