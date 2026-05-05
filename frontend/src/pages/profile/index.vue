<script setup lang="ts">
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import SettingsCell from '../../components/SettingsCell.vue'
import { listSubscriptions } from '../../api/subscription'
import { getDashboard } from '../../api/statistics'
import { useAuthStore } from '../../store/auth'

const auth = useAuthStore()
const managedCount = ref(0)
const monthlyExpected = ref(0)
const go = (url: string) => uni.navigateTo({ url })
const later = () => uni.showToast({ title: '将在后续版本提供', icon: 'none' })

onShow(async () => {
  try {
    const [subs, dashboard] = await Promise.all([
      listSubscriptions({ pageNo: 1, pageSize: 1 }),
      getDashboard()
    ])
    managedCount.value = subs.total
    monthlyExpected.value = Number(dashboard.monthlyExpected)
  } catch {
    managedCount.value = 0
    monthlyExpected.value = 0
  }
})
</script>

<template>
  <view class="page profile-page">
    <view class="topbar">
      <text class="screen-title">我的</text>
      <view class="bell"><uni-icons type="notification" size="24" color="#101828" /></view>
    </view>

    <view class="profile-card">
      <view class="avatar">{{ auth.user?.nickname?.slice(0, 1) || '林' }}</view>
      <view class="profile-copy">
        <view class="profile-line">
          <text class="profile-name">{{ auth.user?.nickname || '林然' }}</text>
          <view class="version-pill">标准版</view>
        </view>
        <text class="profile-sub">早上好，继续管理你的订阅与账单</text>
        <view class="profile-stats">
          <view><text class="stat-label">已管理订阅</text><text class="stat-value primary">{{ managedCount }} 项</text></view>
          <view><text class="stat-label">本月预计支出</text><text class="stat-value warning">¥{{ monthlyExpected }}</text></view>
        </view>
      </view>
    </view>

    <view class="card">
      <text class="section-title">常用功能</text>
      <view class="settings-grid">
        <SettingsCell title="分类管理" subtitle="管理支出类型" @tap="go('/pages/settings/category')" />
        <SettingsCell title="支付方式管理" subtitle="银行卡与扣费方式" @tap="go('/pages/settings/payment')" />
        <SettingsCell title="预算设置" subtitle="控制月度预算" @tap="go('/pages/settings/budget')" />
        <SettingsCell title="提醒设置" subtitle="到期与扣费提醒" @tap="go('/pages/settings/reminder')" />
      </view>
    </view>

    <view class="card">
      <text class="section-title">数据与报表</text>
      <SettingsCell title="数据导出" subtitle="导出订阅与账单数据" @tap="later" />
      <SettingsCell title="导入订阅" subtitle="从文件导入订阅" @tap="later" />
      <SettingsCell title="年度报告" subtitle="查看年度消费报告" @tap="later" />
      <SettingsCell title="数据备份" subtitle="备份与恢复数据" @tap="later" />
    </view>

    <view class="card">
      <text class="section-title">安全与隐私</text>
      <SettingsCell title="账号安全" subtitle="密码与登录设备" @tap="later" />
      <SettingsCell title="通知中心" subtitle="消息与提醒偏好" @tap="go('/pages/settings/notifications')" />
      <SettingsCell title="隐私设置" subtitle="数据权限与隐私保护" @tap="later" />
      <SettingsCell title="数据同步" subtitle="iCloud / 微信小程序同步" @tap="later" />
    </view>

    <view class="footer-card">
      <view><text class="footer-value">v1.2.6</text><text class="footer-label">当前版本</text></view>
      <view><text class="footer-value">已开启本地加密</text><text class="footer-label">本地数据安全提示</text></view>
      <view><text class="footer-value">86 天</text><text class="footer-label">已连续使用</text></view>
    </view>

    <button class="logout" @tap="auth.logout">退出登录</button>
  </view>
</template>

<style scoped>
.profile-page {
  width: 100%;
  max-width: 430px;
  margin: 0 auto;
  box-sizing: border-box;
  padding: 54rpx 30rpx 170rpx;
  background:
    radial-gradient(circle at 12% 6%, rgba(0, 159, 149, 0.12), transparent 34%),
    linear-gradient(180deg, #fbfcfd 0%, #f4f7fb 100%);
}
.profile-card {
  display: grid;
  grid-template-columns: 128rpx 1fr;
  gap: 28rpx;
  background: #fff;
  border-radius: 18rpx;
  box-shadow: 0 10rpx 30rpx rgba(18,32,56,.08);
  padding: 34rpx;
  margin-bottom: 24rpx;
}
.avatar {
  width: 128rpx;
  height: 128rpx;
  border-radius: 50%;
  background: #dff8f4;
  color: #009f95;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 52rpx;
  font-weight: 900;
}
.profile-line { display: flex; justify-content: space-between; align-items: center; gap: 20rpx; }
.profile-name { font-size: 40rpx; font-weight: 900; }
.version-pill { height: 48rpx; padding: 0 20rpx; border-radius: 12rpx; background: #dcfae6; color: #079455; display: flex; align-items: center; font-size: 24rpx; font-weight: 800; }
.profile-sub { display: block; margin-top: 12rpx; color: #667085; font-size: 26rpx; }
.profile-stats { display: grid; grid-template-columns: 1fr 1fr; gap: 24rpx; border-top: 1px solid #e7ebf2; margin-top: 28rpx; padding-top: 24rpx; }
.stat-label, .footer-label { display: block; color: #667085; font-size: 24rpx; }
.stat-value { display: block; margin-top: 8rpx; font-size: 34rpx; font-weight: 900; }
.stat-value.primary { color: #009f95; }
.stat-value.warning { color: #ff6a00; }
.settings-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16rpx; margin-top: 20rpx; }
.settings-grid :deep(.cell) { border: 1px solid #e7ebf2; border-radius: 14rpx; padding: 22rpx; }
.footer-card { display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 16rpx; background: #fff; border-radius: 18rpx; box-shadow: 0 10rpx 30rpx rgba(18,32,56,.08); padding: 24rpx; margin-bottom: 24rpx; }
.footer-value { display: block; color: #101828; font-weight: 900; font-size: 26rpx; min-height: 62rpx; }
.logout { background: #fff1f2; color: #e11d48; border-radius: 16rpx; }
</style>
