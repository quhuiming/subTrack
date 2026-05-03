<script setup lang="ts">
import SettingsCell from '../../components/SettingsCell.vue'
import { useAuthStore } from '../../store/auth'

const auth = useAuthStore()
const go = (url: string) => uni.navigateTo({ url })
const later = () => uni.showToast({ title: '将在后续版本提供', icon: 'none' })
</script>

<template>
  <view class="page">
    <text class="title">我的</text>
    <view class="card profile">
      <view class="avatar">{{ auth.user?.nickname?.slice(0, 1) || 'S' }}</view>
      <view>
        <text class="name">{{ auth.user?.nickname || '林然' }}</text>
        <text class="hello">继续管理你的订阅与账单</text>
      </view>
    </view>
    <view class="card">
      <SettingsCell title="分类管理" subtitle="管理支出类型" @tap="go('/pages/settings/category')" />
      <SettingsCell title="支付方式管理" subtitle="银行卡与扣费方式" @tap="go('/pages/settings/payment')" />
      <SettingsCell title="预算设置" subtitle="控制月度预算" @tap="go('/pages/settings/budget')" />
      <SettingsCell title="提醒设置" subtitle="到期与扣费提醒" @tap="go('/pages/settings/reminder')" />
    </view>
    <view class="card">
      <SettingsCell title="通知中心" subtitle="消息与提醒偏好" @tap="go('/pages/settings/notifications')" />
      <SettingsCell title="数据导出" subtitle="导出订阅与账单数据" @tap="later" />
      <SettingsCell title="年度报告" subtitle="查看年度消费报告" @tap="later" />
    </view>
    <button class="logout" @tap="auth.logout">退出登录</button>
  </view>
</template>

<style scoped>
.profile { display: flex; gap: 24rpx; align-items: center; }
.avatar { width: 112rpx; height: 112rpx; border-radius: 50%; background: #dff8f4; color: #009f95; display: flex; align-items: center; justify-content: center; font-size: 44rpx; font-weight: 800; }
.name { display: block; font-size: 38rpx; font-weight: 800; }
.hello { display: block; color: #667085; margin-top: 8rpx; }
.logout { margin-top: 24rpx; background: #fff1f2; color: #e11d48; }
</style>
