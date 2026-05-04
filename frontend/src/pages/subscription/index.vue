<script setup lang="ts">
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import EmptyState from '../../components/EmptyState.vue'
import StatusBadge from '../../components/StatusBadge.vue'
import { listCategories } from '../../api/category'
import { cancelSubscription, listSubscriptions, pauseSubscription, resumeSubscription } from '../../api/subscription'
import type { Category, Subscription } from '../../types/models'

const records = ref<Subscription[]>([])
const categories = ref<Category[]>([])
const keyword = ref('')
const activeFilter = ref('全部')
const categoryId = ref<number | null>(null)
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const filterParams: Record<string, unknown> = { keyword: keyword.value, categoryId: categoryId.value, pageNo: 1, pageSize: 50 }
    if (activeFilter.value === '即将到期') filterParams.dueInDays = 7
    if (activeFilter.value === '自动续费') filterParams.autoRenew = true
    if (activeFilter.value === '已暂停') filterParams.status = 'PAUSED'
    if (activeFilter.value === '已取消') filterParams.status = 'CANCELLED'
    const page = await listSubscriptions(filterParams)
    records.value = page.records
  } catch (error) {
    uni.showToast({ title: error instanceof Error ? error.message : '订阅加载失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

async function bootstrap() {
  try {
    categories.value = await listCategories()
  } catch {
    categories.value = []
  }
  await load()
}

onShow(bootstrap)

function iconClass(index: number) {
  return ['icon-blue', 'icon-green', 'icon-purple', 'icon-blue', 'icon-orange'][index % 5]
}

function iconText(index: number) {
  return ['云', '域', 'AI', '盘', '影'][index % 5]
}

function categoryName(index: number) {
  return categories.value.find((item) => item.id === records.value[index]?.categoryId)?.name || '未分类'
}

async function toggle(item: Subscription) {
  try {
    if (item.status === 'PAUSED') await resumeSubscription(item.id)
    else await pauseSubscription(item.id)
    await load()
  } catch {
    item.status = item.status === 'PAUSED' ? 'ACTIVE' : 'PAUSED'
  }
}

async function cancel(item: Subscription) {
  try {
    await cancelSubscription(item.id)
    await load()
  } catch {
    item.status = 'CANCELLED'
  }
}

const goAdd = () => uni.navigateTo({ url: '/pages/subscription/edit' })
const goEdit = (id: number) => uni.navigateTo({ url: `/pages/subscription/edit?id=${id}` })
const goBills = (id: number) => uni.navigateTo({ url: `/pages/bill/index?subscriptionId=${id}` })
const goDetail = (id: number) => uni.navigateTo({ url: `/pages/subscription/detail?id=${id}` })
const chooseFilter = (filter: string) => { activeFilter.value = filter; load() }
const categoryNames = () => ['全部分类', ...categories.value.map((item) => item.name)]
const changeCategory = (e: { detail: { value: string | number } }) => {
  const index = Number(e.detail.value)
  categoryId.value = index === 0 ? null : categories.value[index - 1]?.id || null
  load()
}
</script>

<template>
  <view class="page">
    <view class="topbar">
      <text class="screen-title">订阅</text>
      <view class="bell">⌾</view>
    </view>

    <input v-model="keyword" class="search" placeholder="搜索订阅名称、分类" @confirm="load" />

    <scroll-view scroll-x class="filter-scroll">
      <view class="filter-row">
        <view v-for="filter in ['全部', '即将到期', '自动续费', '已暂停', '已取消']" :key="filter" class="pill" :class="{ active: activeFilter === filter }" @tap="chooseFilter(filter)">{{ filter }}</view>
      </view>
    </scroll-view>

    <view class="sub-toolbar">
      <picker :range="categoryNames()" @change="changeCategory">
        <view class="pill">{{ categoryId ? categories.find((item) => item.id === categoryId)?.name : '全部分类' }} ⌄</view>
      </picker>
      <text class="muted">共 {{ records.length }} 个订阅  |  排序</text>
    </view>

    <view v-for="(item, index) in records" :key="item.id" class="subscription-card">
      <view class="sub-body" @tap="goDetail(item.id)">
        <view class="icon-box" :class="iconClass(index)">{{ iconText(index) }}</view>
        <view class="sub-info">
          <view class="sub-title-row">
            <text class="sub-name">{{ item.name }}</text>
            <text class="category-pill">{{ categoryName(index) }}</text>
          </view>
          <view class="sub-price-row">
            <text class="sub-price">¥{{ item.amount }}/{{ item.cycleType === 'YEARLY' ? '年' : '月' }}</text>
            <text class="sub-cycle">{{ item.cycleType === 'YEARLY' ? '每年' : '每月' }}</text>
          </view>
          <text class="sub-date">下次扣费 {{ item.nextBillingDate }}</text>
        </view>
        <view class="sub-status">
          <StatusBadge :text="item.status" :type="item.status === 'ACTIVE' ? 'success' : item.status === 'PAUSED' ? 'warning' : 'muted'" />
          <StatusBadge :text="item.autoRenew ? '已开启' : '已关闭'" :type="item.autoRenew ? 'primary' : 'muted'" />
        </view>
      </view>
      <view class="sub-actions">
        <button @tap="goEdit(item.id)">编辑</button>
        <button @tap="goBills(item.id)">查看账单</button>
        <button @tap="toggle(item)">{{ item.status === 'PAUSED' ? '恢复' : '暂停' }}</button>
        <button class="danger" @tap="cancel(item)">{{ item.status === 'CANCELLED' ? '删除' : '取消' }}</button>
      </view>
    </view>

    <EmptyState v-if="!loading && !records.length" title="暂无订阅" description="添加第一个订阅后，这里会显示真实后端数据。" action-text="添加订阅" @action="goAdd" />

    <view class="fab" @tap="goAdd">+</view>
  </view>
</template>

<style scoped>
.search {
  height: 88rpx;
  box-sizing: border-box;
  background: #fff;
  border: 1px solid #dce3ee;
  border-radius: 24rpx;
  padding: 0 28rpx;
  margin-bottom: 24rpx;
  color: #101828;
}
.filter-scroll { width: 100%; height: 58rpx; white-space: nowrap; margin-bottom: 24rpx; }
.filter-row { height: 58rpx; display: flex; gap: 18rpx; }
.sub-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20rpx;
}
.subscription-card {
  background: #fff;
  border: 1px solid rgba(231,235,242,.95);
  border-radius: 18rpx;
  box-shadow: 0 10rpx 30rpx rgba(18,32,56,.08);
  overflow: hidden;
  margin-bottom: 24rpx;
}
.sub-body {
  display: grid;
  grid-template-columns: 92rpx 1fr auto;
  gap: 22rpx;
  padding: 30rpx 28rpx;
}
.sub-info { min-width: 0; }
.sub-title-row { display: flex; align-items: center; gap: 12rpx; min-width: 0; }
.sub-name {
  max-width: 280rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 32rpx;
  font-weight: 900;
}
.category-pill {
  height: 40rpx;
  padding: 0 14rpx;
  border-radius: 10rpx;
  background: #eaf2ff;
  color: #1677ff;
  font-size: 22rpx;
  font-weight: 700;
  display: inline-flex;
  align-items: center;
}
.sub-price-row { display: flex; align-items: baseline; gap: 20rpx; margin-top: 16rpx; }
.sub-price { color: #009f95; font-size: 42rpx; font-weight: 900; }
.sub-cycle { color: #667085; font-size: 24rpx; }
.sub-date { display: block; color: #667085; font-size: 24rpx; margin-top: 10rpx; }
.sub-status { display: flex; flex-direction: column; align-items: flex-end; gap: 12rpx; }
.sub-actions {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  border-top: 1px solid #e7ebf2;
}
.sub-actions button {
  height: 76rpx;
  background: #fff;
  color: #475467;
  font-size: 24rpx;
  border-right: 1px solid #e7ebf2;
}
.sub-actions .danger { color: #ff2d2d; }
</style>
