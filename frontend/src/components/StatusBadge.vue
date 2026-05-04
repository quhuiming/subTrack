<script setup lang="ts">
const props = defineProps<{ text: string; type?: 'success' | 'warning' | 'danger' | 'muted' | 'primary' }>()

const labelMap: Record<string, string> = {
  ACTIVE: '正常',
  PAUSED: '已暂停',
  CANCELLED: '已取消',
  PENDING: '待支付',
  PAID: '已支付',
  OVERDUE: '已逾期'
}
</script>

<template>
  <view class="badge" :class="props.type || 'muted'">{{ labelMap[text] || text }}</view>
</template>

<style scoped>
.badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 82rpx;
  height: 44rpx;
  padding: 0 18rpx;
  border-radius: 999rpx;
  font-size: 24rpx;
  font-weight: 800;
  white-space: nowrap;
}
.success { color: #079455; background: #dcfae6; }
.warning { color: #f05a00; background: #fff0e4; }
.danger { color: #d92d59; background: #ffe4ec; }
.primary { color: #008b83; background: #dff8f4; }
.muted { color: #667085; background: #eef2f7; }
</style>
