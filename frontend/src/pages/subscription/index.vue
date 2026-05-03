<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { ref } from 'vue'
import StatusBadge from '../../components/StatusBadge.vue'
import EmptyState from '../../components/EmptyState.vue'
import { cancelSubscription, listSubscriptions, pauseSubscription, resumeSubscription } from '../../api/subscription'
import type { Subscription } from '../../types/models'

const records = ref<Subscription[]>([])
const keyword = ref('')

async function load() {
  const page = await listSubscriptions({ keyword: keyword.value, pageNo: 1, pageSize: 50 })
  records.value = page.records
}

onShow(load)

async function toggle(item: Subscription) {
  if (item.status === 'PAUSED') await resumeSubscription(item.id)
  else await pauseSubscription(item.id)
  await load()
}

async function cancel(item: Subscription) {
  await cancelSubscription(item.id)
  await load()
}

const goAdd = () => uni.navigateTo({ url: '/pages/subscription/edit' })
const goEdit = (id: number) => uni.navigateTo({ url: `/pages/subscription/edit?id=${id}` })
</script>

<template>
  <view class="page">
    <text class="title">订阅</text>
    <input v-model="keyword" class="search" placeholder="搜索订阅名称、分类" @confirm="load" />
    <EmptyState v-if="!records.length" title="还没有订阅" action-text="添加订阅" @action="goAdd" />
    <view v-for="item in records" :key="item.id" class="card sub">
      <view class="row"><text class="name">{{ item.name }}</text><StatusBadge :text="item.status" :type="item.status === 'ACTIVE' ? 'success' : 'muted'" /></view>
      <text class="amount">¥{{ item.amount }}/{{ item.cycleType }}</text>
      <text class="meta">下次扣费 {{ item.nextBillingDate }}</text>
      <view class="actions">
        <button @tap="goEdit(item.id)">编辑</button>
        <button @tap="toggle(item)">{{ item.status === 'PAUSED' ? '恢复' : '暂停' }}</button>
        <button @tap="cancel(item)">取消</button>
      </view>
    </view>
    <view class="fab" @tap="goAdd">+</view>
  </view>
</template>

<style scoped>
.search { height: 88rpx; background: #fff; border: 1px solid #e6eaf0; border-radius: 18rpx; padding: 0 24rpx; margin-bottom: 24rpx; }
.row { display: flex; justify-content: space-between; align-items: center; }
.name { font-size: 34rpx; font-weight: 800; }
.amount { display: block; color: #009f95; font-size: 40rpx; font-weight: 800; margin-top: 14rpx; }
.meta { display: block; color: #667085; margin-top: 10rpx; }
.actions { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12rpx; margin-top: 24rpx; }
.actions button { font-size: 24rpx; background: #f2f4f7; }
.fab { position: fixed; right: 32rpx; bottom: 148rpx; width: 112rpx; height: 112rpx; border-radius: 50%; background: #009f95; color: #fff; display: flex; align-items: center; justify-content: center; font-size: 64rpx; }
</style>
