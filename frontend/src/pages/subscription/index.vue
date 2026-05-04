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
const showCategoryMenu = ref(false)
const showSortMenu = ref(false)
const sortKey = ref<'dateAsc' | 'amountDesc' | 'amountAsc' | 'nameAsc'>('dateAsc')
const loading = ref(false)
const sortOptions = [
  { key: 'dateAsc', label: '到期最近' },
  { key: 'amountDesc', label: '金额高到低' },
  { key: 'amountAsc', label: '金额低到高' },
  { key: 'nameAsc', label: '名称 A-Z' }
] as const

async function load() {
  loading.value = true
  try {
    const filterParams: Record<string, unknown> = { keyword: keyword.value, categoryId: categoryId.value, pageNo: 1, pageSize: 50 }
    if (activeFilter.value === '即将到期') filterParams.dueInDays = 7
    if (activeFilter.value === '自动续费') filterParams.autoRenew = true
    if (activeFilter.value === '已暂停') filterParams.status = 'PAUSED'
    if (activeFilter.value === '已取消') filterParams.status = 'CANCELLED'
    const page = await listSubscriptions(filterParams)
    records.value = sortRecords(page.records)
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
  return ['sub-icon-cloud', 'sub-icon-domain', 'sub-icon-ai', 'sub-icon-drive', 'sub-icon-video'][index % 5]
}

function iconText(index: number) {
  return ['云', '域', 'AI', '盘', '影'][index % 5]
}

function money(amount: number | string) {
  const value = Number(amount || 0)
  return value.toLocaleString('zh-CN', { maximumFractionDigits: value % 1 === 0 ? 0 : 2 })
}

function cycleUnit(item: Subscription) {
  if (item.cycleType === 'YEARLY') return '年'
  if (item.cycleType === 'QUARTERLY') return '季'
  if (item.cycleType === 'HALF_YEARLY') return '半年'
  if (item.cycleType === 'ONCE') return '次'
  return '月'
}

function cycleLabel(item: Subscription) {
  if (item.cycleType === 'YEARLY') return '每年'
  if (item.cycleType === 'QUARTERLY') return '每季'
  if (item.cycleType === 'HALF_YEARLY') return '每半年'
  if (item.cycleType === 'CUSTOM_DAYS') return '自定义'
  if (item.cycleType === 'ONCE') return '一次性'
  return '每月'
}

function filterClass(filter: string) {
  if (filter === '即将到期') return 'filter-due'
  if (filter === '自动续费') return 'filter-renew'
  if (filter === '已暂停') return 'filter-paused'
  if (filter === '已取消') return 'filter-cancelled'
  return 'filter-all'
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
const activeCategoryName = () => categories.value.find((item) => item.id === categoryId.value)?.name || '全部分类'
const activeSortName = () => sortOptions.find((item) => item.key === sortKey.value)?.label || '排序'
const toggleCategoryMenu = () => { showCategoryMenu.value = !showCategoryMenu.value }
const toggleSortMenu = () => { showSortMenu.value = !showSortMenu.value }
const closeMenus = () => {
  showCategoryMenu.value = false
  showSortMenu.value = false
}
const chooseCategory = (id: number | null) => {
  categoryId.value = id
  showCategoryMenu.value = false
  load()
}
function sortRecords(items: Subscription[]) {
  const next = [...items]
  if (sortKey.value === 'amountDesc') return next.sort((a, b) => Number(b.amount) - Number(a.amount))
  if (sortKey.value === 'amountAsc') return next.sort((a, b) => Number(a.amount) - Number(b.amount))
  if (sortKey.value === 'nameAsc') return next.sort((a, b) => a.name.localeCompare(b.name, 'zh-CN'))
  return next.sort((a, b) => a.nextBillingDate.localeCompare(b.nextBillingDate))
}
function chooseSort(key: typeof sortOptions[number]['key']) {
  sortKey.value = key
  records.value = sortRecords(records.value)
  showSortMenu.value = false
}
</script>

<template>
  <view class="page subscription-page">
    <view class="topbar">
      <text class="screen-title">订阅</text>
      <view class="bell">⌾</view>
    </view>

    <view class="search-shell">
      <view class="search-icon" />
      <input v-model="keyword" class="search-input" placeholder="搜索订阅名称、分类" @confirm="load" />
    </view>

    <scroll-view scroll-x class="filter-scroll">
      <view class="filter-row">
        <view
          v-for="filter in ['全部', '即将到期', '自动续费', '已暂停', '已取消']"
          :key="filter"
          class="filter-chip"
          :class="[filterClass(filter), { active: activeFilter === filter }]"
          @tap="chooseFilter(filter)"
        >
          <text class="filter-icon" />
          <text>{{ filter }}</text>
        </view>
      </view>
    </scroll-view>

    <view v-if="showCategoryMenu || showSortMenu" class="dropdown-mask" @tap="closeMenus" />
    <view class="sub-toolbar">
      <view class="category-select">
        <view class="category-filter" :class="{ open: showCategoryMenu }" @tap="toggleCategoryMenu">
          <text>{{ activeCategoryName() }}</text>
          <text class="down-icon" />
        </view>
        <view v-if="showCategoryMenu" class="category-menu">
          <view class="category-option" :class="{ active: categoryId === null }" @tap.stop="chooseCategory(null)">
            <text>全部分类</text>
            <text class="check-icon" />
          </view>
          <view v-for="item in categories" :key="item.id" class="category-option" :class="{ active: categoryId === item.id }" @tap.stop="chooseCategory(item.id)">
            <view class="category-dot" :style="{ background: item.color || '#009f95' }" />
            <text>{{ item.name }}</text>
            <text class="check-icon" />
          </view>
        </view>
      </view>
      <view class="toolbar-right">
        <text class="toolbar-count">共 {{ records.length }} 个订阅</text>
        <view class="toolbar-divider" />
        <view class="sort-select">
          <view class="sort-control" :class="{ open: showSortMenu }" @tap="toggleSortMenu"><view class="sort-icon" /><text>{{ activeSortName() }}</text></view>
          <view v-if="showSortMenu" class="sort-menu">
            <view v-for="option in sortOptions" :key="option.key" class="sort-option" :class="{ active: sortKey === option.key }" @tap.stop="chooseSort(option.key)">
              <text>{{ option.label }}</text>
              <text class="check-icon" />
            </view>
          </view>
        </view>
      </view>
    </view>

    <view v-for="(item, index) in records" :key="item.id" class="subscription-card">
      <view class="sub-body" @tap="goDetail(item.id)">
        <view class="sub-icon" :class="iconClass(index)">{{ iconText(index) }}</view>
        <view class="sub-info">
          <view class="sub-title-row">
            <text class="sub-name">{{ item.name }}</text>
            <text class="category-pill">{{ categoryName(index) }}</text>
          </view>
          <view class="sub-price-row">
            <text class="sub-price">¥{{ money(item.amount) }}/{{ cycleUnit(item) }}</text>
            <text class="sub-cycle">{{ cycleLabel(item) }}</text>
          </view>
          <text class="sub-date">下次扣费 {{ item.nextBillingDate }}</text>
          <view class="sub-renew-line">
            <text>自动续费</text>
            <StatusBadge class="status-chip renew-chip" :text="item.autoRenew ? '已开启' : '已关闭'" :type="item.autoRenew ? 'primary' : 'muted'" />
          </view>
        </view>
        <view class="sub-status">
          <StatusBadge class="status-chip" :text="item.status" :type="item.status === 'ACTIVE' ? 'success' : item.status === 'PAUSED' ? 'warning' : 'muted'" />
        </view>
      </view>
      <view class="sub-actions">
        <button @tap="goEdit(item.id)"><text class="action-icon action-edit" /><text>编辑</text></button>
        <button @tap="goBills(item.id)"><text class="action-icon action-bill" /><text>查看账单</text></button>
        <button class="toggle-action" @tap="toggle(item)"><text class="action-icon" :class="item.status === 'PAUSED' ? 'action-play' : 'action-pause'" /><text>{{ item.status === 'PAUSED' ? '恢复' : '暂停' }}</text></button>
        <button class="danger" @tap="cancel(item)"><text class="action-icon action-delete" /><text>{{ item.status === 'CANCELLED' ? '删除' : '取消' }}</text></button>
      </view>
    </view>

    <EmptyState v-if="!loading && !records.length" title="暂无订阅" description="添加第一个订阅后，这里会显示真实后端数据。" action-text="添加订阅" @action="goAdd" />

    <view class="fab add-fab" @tap="goAdd" />
  </view>
</template>

<style scoped>
.subscription-page {
  width: 100%;
  max-width: 430px;
  margin: 0 auto;
  box-sizing: border-box;
  padding: 48rpx 28rpx 170rpx;
  background:
    radial-gradient(circle at 12% 6%, rgba(0, 159, 149, 0.12), transparent 34%),
    linear-gradient(180deg, #fbfcfd 0%, #f4f7fb 100%);
}
.subscription-page .topbar {
  margin-bottom: 26rpx;
}
.subscription-page .screen-title {
  margin-bottom: 0;
  font-size: 50rpx;
  letter-spacing: 0;
}
.search-shell {
  height: 92rpx;
  box-sizing: border-box;
  background: #fff;
  border: 1px solid #d8dee9;
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  gap: 18rpx;
  padding: 0 28rpx;
  margin-bottom: 24rpx;
  box-shadow: inset 0 1rpx 0 rgba(255, 255, 255, 0.9);
}
.search-icon {
  position: relative;
  width: 34rpx;
  height: 34rpx;
  border: 4rpx solid #98a2b3;
  border-radius: 50%;
  box-sizing: border-box;
  flex: 0 0 auto;
}
.search-icon::after {
  content: '';
  position: absolute;
  right: -9rpx;
  bottom: -7rpx;
  width: 14rpx;
  height: 4rpx;
  border-radius: 999rpx;
  background: #98a2b3;
  transform: rotate(45deg);
}
.search-input {
  flex: 1;
  height: 88rpx;
  min-width: 0;
  color: #101828;
  font-size: 30rpx;
  font-weight: 600;
}
.filter-scroll {
  width: 100%;
  height: 62rpx;
  white-space: nowrap;
  margin-bottom: 20rpx;
  overflow: hidden;
}
.filter-scroll ::-webkit-scrollbar {
  display: none;
  width: 0;
  height: 0;
}
.filter-row {
  width: max-content;
  height: 62rpx;
  display: flex;
  gap: 16rpx;
}
.filter-chip {
  height: 60rpx;
  box-sizing: border-box;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 10rpx;
  padding: 0 22rpx;
  border-radius: 999rpx;
  background: #fff;
  border: 1px solid #e3e8f0;
  color: #475467;
  font-size: 24rpx;
  line-height: 1;
  font-weight: 800;
  white-space: nowrap;
  flex: 0 0 auto;
  box-shadow: 0 6rpx 18rpx rgba(18, 32, 56, 0.04);
}
.filter-chip.active {
  background: linear-gradient(135deg, #11b9ac, #009f95);
  border-color: transparent;
  color: #fff;
  box-shadow: 0 12rpx 24rpx rgba(0, 159, 149, 0.24);
}
.filter-icon {
  position: relative;
  width: 22rpx;
  height: 22rpx;
  border-radius: 50%;
  flex: 0 0 auto;
}
.filter-all .filter-icon {
  display: none;
}
.filter-due .filter-icon {
  border: 3rpx solid #ff6a00;
}
.filter-due .filter-icon::before,
.filter-paused .filter-icon::before,
.filter-paused .filter-icon::after {
  content: '';
  position: absolute;
  top: 5rpx;
  width: 4rpx;
  height: 10rpx;
  border-radius: 999rpx;
  background: #ff6a00;
}
.filter-due .filter-icon::before {
  left: 8rpx;
}
.filter-renew .filter-icon::before {
  content: '';
  position: absolute;
  left: 2rpx;
  top: 4rpx;
  width: 16rpx;
  height: 13rpx;
  border: 3rpx solid #12b76a;
  border-right-color: transparent;
  border-radius: 50%;
}
.filter-renew .filter-icon::after {
  content: '';
  position: absolute;
  right: 1rpx;
  top: 2rpx;
  width: 0;
  height: 0;
  border-left: 8rpx solid #12b76a;
  border-top: 5rpx solid transparent;
  border-bottom: 5rpx solid transparent;
}
.filter-paused .filter-icon {
  background: #ff6a00;
}
.filter-paused .filter-icon::before {
  left: 7rpx;
  background: #fff;
}
.filter-paused .filter-icon::after {
  right: 7rpx;
  background: #fff;
}
.filter-cancelled .filter-icon {
  background: #667085;
}
.filter-cancelled .filter-icon::before,
.filter-cancelled .filter-icon::after {
  content: '';
  position: absolute;
  left: 6rpx;
  top: 10rpx;
  width: 12rpx;
  height: 4rpx;
  border-radius: 999rpx;
  background: #fff;
  transform: rotate(45deg);
}
.filter-cancelled .filter-icon::after {
  transform: rotate(-45deg);
}
.filter-chip.active.filter-renew .filter-icon::before {
  border-color: #fff;
  border-right-color: transparent;
}
.filter-chip.active.filter-renew .filter-icon::after {
  border-left-color: #fff;
}
.sub-toolbar {
  position: relative;
  z-index: 12;
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18rpx;
}
.dropdown-mask {
  position: fixed;
  inset: 0;
  z-index: 10;
  background: transparent;
}
.category-select {
  position: relative;
  flex: 0 0 auto;
}
.category-filter {
  height: 56rpx;
  box-sizing: border-box;
  display: inline-flex;
  align-items: center;
  gap: 12rpx;
  padding: 0 24rpx;
  border-radius: 999rpx;
  background: #f1f3f6;
  color: #303848;
  font-size: 26rpx;
  font-weight: 700;
  box-shadow: 0 8rpx 18rpx rgba(18, 32, 56, 0.04);
  transition: background 160ms ease, box-shadow 160ms ease;
}
.category-filter.open {
  background: #e5f8f6;
  color: #009f95;
  box-shadow: 0 10rpx 24rpx rgba(0, 159, 149, 0.12);
}
.down-icon {
  width: 13rpx;
  height: 13rpx;
  border-right: 3rpx solid #303848;
  border-bottom: 3rpx solid #303848;
  transform: rotate(45deg);
  margin-top: -5rpx;
}
.category-filter.open .down-icon {
  border-color: #009f95;
  transform: rotate(225deg);
  margin-top: 5rpx;
}
.category-menu {
  position: absolute;
  left: 0;
  top: 68rpx;
  z-index: 13;
  width: 270rpx;
  max-height: 420rpx;
  box-sizing: border-box;
  padding: 10rpx;
  border: 1px solid rgba(224, 231, 240, 0.95);
  border-radius: 18rpx;
  background: rgba(255, 255, 255, 0.98);
  box-shadow: 0 18rpx 42rpx rgba(18, 32, 56, 0.14);
  overflow-y: auto;
}
.category-option {
  height: 58rpx;
  box-sizing: border-box;
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 0 16rpx;
  border-radius: 13rpx;
  color: #344054;
  font-size: 25rpx;
  font-weight: 750;
  white-space: nowrap;
}
.category-option.active {
  background: #e5f8f6;
  color: #008b83;
}
.category-dot {
  width: 16rpx;
  height: 16rpx;
  border-radius: 50%;
  flex: 0 0 auto;
}
.check-icon {
  position: relative;
  width: 18rpx;
  height: 18rpx;
  margin-left: auto;
  opacity: 0;
  flex: 0 0 auto;
}
.category-option.active .check-icon {
  opacity: 1;
}
.check-icon::before {
  content: '';
  position: absolute;
  left: 3rpx;
  top: 3rpx;
  width: 11rpx;
  height: 7rpx;
  border-left: 3rpx solid #009f95;
  border-bottom: 3rpx solid #009f95;
  transform: rotate(-45deg);
}
.toolbar-right {
  display: flex;
  align-items: center;
  gap: 20rpx;
  color: #667085;
  font-size: 25rpx;
  font-weight: 700;
}
.toolbar-divider {
  width: 1px;
  height: 30rpx;
  background: #d7dde7;
}
.sort-control {
  height: 56rpx;
  box-sizing: border-box;
  display: flex;
  align-items: center;
  gap: 10rpx;
  padding: 0 8rpx;
  border-radius: 14rpx;
  color: #667085;
  white-space: nowrap;
}
.sort-control.open {
  background: #eef2f7;
  color: #303848;
}
.sort-select {
  position: relative;
}
.sort-icon {
  position: relative;
  width: 28rpx;
  height: 24rpx;
}
.sort-icon::before {
  content: '';
  position: absolute;
  left: 0;
  top: 3rpx;
  width: 20rpx;
  height: 3rpx;
  border-radius: 999rpx;
  background: #667085;
  box-shadow: 0 9rpx 0 #667085, 0 18rpx 0 #667085;
}
.sort-icon::after {
  content: '';
  position: absolute;
  right: 0;
  top: 15rpx;
  width: 10rpx;
  height: 10rpx;
  border-right: 3rpx solid #667085;
  border-bottom: 3rpx solid #667085;
  transform: rotate(45deg);
}
.sort-menu {
  position: absolute;
  right: 0;
  top: 68rpx;
  z-index: 13;
  width: 230rpx;
  box-sizing: border-box;
  padding: 10rpx;
  border: 1px solid rgba(224, 231, 240, 0.95);
  border-radius: 18rpx;
  background: rgba(255, 255, 255, 0.98);
  box-shadow: 0 18rpx 42rpx rgba(18, 32, 56, 0.14);
}
.sort-option {
  height: 58rpx;
  box-sizing: border-box;
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 0 16rpx;
  border-radius: 13rpx;
  color: #344054;
  font-size: 25rpx;
  font-weight: 750;
  white-space: nowrap;
}
.sort-option.active {
  background: #e5f8f6;
  color: #008b83;
}
.subscription-card {
  background: #fff;
  border: 1px solid rgba(231, 235, 242, 0.95);
  border-radius: 20rpx;
  box-shadow: 0 10rpx 26rpx rgba(18, 32, 56, 0.07);
  overflow: hidden;
  margin-bottom: 18rpx;
}
.sub-body {
  position: relative;
  display: grid;
  grid-template-columns: 84rpx minmax(0, 1fr);
  gap: 18rpx;
  padding: 24rpx 24rpx 22rpx;
}
.sub-icon {
  position: relative;
  width: 84rpx;
  height: 84rpx;
  border-radius: 16rpx;
  color: transparent;
  font-size: 0;
  overflow: hidden;
  box-shadow: 0 10rpx 20rpx rgba(18, 32, 56, 0.09);
}
.sub-icon-cloud,
.sub-icon-drive {
  background: linear-gradient(135deg, #248dff, #1271e8);
}
.sub-icon-domain {
  background: linear-gradient(135deg, #12c7ac, #009f95);
}
.sub-icon-ai {
  background: linear-gradient(135deg, #7657ff, #5a38dc);
}
.sub-icon-video {
  background: linear-gradient(135deg, #ff7a1a, #ff5a00);
}
.sub-icon-cloud::before,
.sub-icon-drive::before {
  content: '';
  position: absolute;
  left: 18rpx;
  top: 43rpx;
  width: 48rpx;
  height: 22rpx;
  border-radius: 18rpx;
  background: #fff;
}
.sub-icon-cloud::after {
  content: '';
  position: absolute;
  left: 25rpx;
  top: 30rpx;
  width: 24rpx;
  height: 24rpx;
  border-radius: 50%;
  background: #fff;
  box-shadow: 19rpx 7rpx 0 2rpx #fff;
}
.sub-icon-domain::before {
  content: '';
  position: absolute;
  left: 18rpx;
  top: 18rpx;
  width: 48rpx;
  height: 48rpx;
  border: 6rpx solid #fff;
  border-radius: 50%;
  box-sizing: border-box;
}
.sub-icon-domain::after {
  content: '';
  position: absolute;
  left: 24rpx;
  top: 21rpx;
  width: 36rpx;
  height: 42rpx;
  border-left: 5rpx solid #fff;
  border-right: 5rpx solid #fff;
  border-radius: 50%;
  box-shadow: 0 14rpx 0 -11rpx #fff, 0 28rpx 0 -11rpx #fff;
}
.sub-icon-ai::before {
  content: '';
  position: absolute;
  left: 25rpx;
  top: 28rpx;
  width: 35rpx;
  height: 31rpx;
  border-radius: 9rpx;
  background: #fff;
}
.sub-icon-ai::after {
  content: '';
  position: absolute;
  left: 18rpx;
  top: 39rpx;
  width: 48rpx;
  height: 11rpx;
  border-left: 8rpx solid #fff;
  border-right: 8rpx solid #fff;
  box-sizing: border-box;
  box-shadow: 16rpx -20rpx 0 -12rpx #fff, 16rpx 20rpx 0 -12rpx #fff;
}
.sub-icon-drive::after {
  content: '+';
  position: absolute;
  left: 33rpx;
  top: 20rpx;
  color: #1271e8;
  background: #fff;
  width: 24rpx;
  height: 24rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
  font-weight: 900;
}
.sub-icon-video::before {
  content: '';
  position: absolute;
  left: 22rpx;
  top: 22rpx;
  width: 40rpx;
  height: 40rpx;
  border-radius: 9rpx;
  border: 6rpx solid #fff;
  box-sizing: border-box;
}
.sub-icon-video::after {
  content: '';
  position: absolute;
  left: 38rpx;
  top: 34rpx;
  width: 0;
  height: 0;
  border-left: 15rpx solid #fff;
  border-top: 9rpx solid transparent;
  border-bottom: 9rpx solid transparent;
}
.sub-info { min-width: 0; }
.sub-title-row { display: flex; align-items: center; gap: 12rpx; min-width: 0; padding-right: 92rpx; }
.sub-name {
  max-width: 210rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: #101828;
  font-size: 30rpx;
  font-weight: 900;
}
.category-pill {
  height: 32rpx;
  padding: 0 12rpx;
  border-radius: 8rpx;
  background: #eaf2ff;
  color: #1677ff;
  font-size: 20rpx;
  font-weight: 800;
  display: inline-flex;
  align-items: center;
  white-space: nowrap;
  flex: 0 0 auto;
}
.sub-price-row { display: flex; align-items: baseline; gap: 20rpx; margin-top: 12rpx; }
.sub-price { color: #009f95; font-size: 35rpx; line-height: 1; font-weight: 900; }
.sub-cycle { color: #667085; font-size: 24rpx; font-weight: 700; }
.sub-date { display: block; color: #667085; font-size: 24rpx; margin-top: 11rpx; white-space: nowrap; }
.sub-status {
  position: absolute;
  right: 24rpx;
  top: 24rpx;
  display: flex;
  align-items: center;
}
.status-chip {
  height: 38rpx;
  min-width: 72rpx;
  padding: 0 14rpx;
  font-size: 22rpx;
}
.sub-renew-line {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-top: 12rpx;
  color: #667085;
  font-size: 23rpx;
  font-weight: 700;
  white-space: nowrap;
}
.sub-actions {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  border-top: 1px solid #e7ebf2;
  background: #fbfcfe;
}
.sub-actions button {
  height: 68rpx;
  background: transparent;
  color: #475467;
  font-size: 23rpx;
  font-weight: 700;
  border-right: 1px solid #edf1f5;
  border-radius: 0;
  box-shadow: none;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 9rpx;
}
.sub-actions button:last-child { border-right: 0; }
.sub-actions .toggle-action { color: #ff6a00; }
.sub-actions .danger { color: #ff2d2d; }
.action-icon {
  position: relative;
  width: 24rpx;
  height: 24rpx;
  flex: 0 0 auto;
  display: inline-flex;
}
.action-edit::before {
  content: '';
  position: absolute;
  left: 4rpx;
  top: 2rpx;
  width: 8rpx;
  height: 22rpx;
  border: 3rpx solid #667085;
  border-top: 0;
  transform: rotate(42deg);
  border-radius: 2rpx;
}
.action-edit::after {
  content: '';
  position: absolute;
  left: 1rpx;
  bottom: 0;
  width: 20rpx;
  height: 3rpx;
  border-radius: 999rpx;
  background: #667085;
}
.action-bill::before {
  content: '';
  position: absolute;
  left: 5rpx;
  top: 2rpx;
  width: 15rpx;
  height: 20rpx;
  border: 3rpx solid #667085;
  border-radius: 3rpx;
}
.action-bill::after {
  content: '';
  position: absolute;
  left: 10rpx;
  top: 9rpx;
  width: 8rpx;
  height: 3rpx;
  background: #667085;
  box-shadow: 0 7rpx 0 #667085;
}
.action-pause::before,
.action-pause::after {
  content: '';
  position: absolute;
  top: 5rpx;
  width: 5rpx;
  height: 14rpx;
  border-radius: 999rpx;
  background: #ff6a00;
}
.action-pause::before { left: 7rpx; }
.action-pause::after { right: 7rpx; }
.action-play::before {
  content: '';
  position: absolute;
  left: 6rpx;
  top: 3rpx;
  width: 18rpx;
  height: 18rpx;
  border: 3rpx solid #009f95;
  border-radius: 50%;
}
.action-play::after {
  content: '';
  position: absolute;
  left: 14rpx;
  top: 9rpx;
  width: 0;
  height: 0;
  border-left: 8rpx solid #009f95;
  border-top: 5rpx solid transparent;
  border-bottom: 5rpx solid transparent;
}
.action-delete::before {
  content: '';
  position: absolute;
  left: 7rpx;
  top: 8rpx;
  width: 12rpx;
  height: 14rpx;
  border: 3rpx solid #ff2d2d;
  border-top: 0;
  border-radius: 0 0 3rpx 3rpx;
}
.action-delete::after {
  content: '';
  position: absolute;
  left: 5rpx;
  top: 4rpx;
  width: 16rpx;
  height: 3rpx;
  border-radius: 999rpx;
  background: #ff2d2d;
  box-shadow: 5rpx -4rpx 0 -1rpx #ff2d2d;
}
.subscription-page .fab {
  position: fixed;
  left: calc(50% + 126px);
  right: auto;
  bottom: 128rpx;
  width: 88rpx;
  height: 88rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #11b9ac, #009f95);
  box-shadow: 0 16rpx 32rpx rgba(0, 159, 149, 0.34);
}
.add-fab::before,
.add-fab::after {
  content: '';
  position: absolute;
  left: 27rpx;
  top: 42rpx;
  width: 34rpx;
  height: 6rpx;
  border-radius: 999rpx;
  background: #fff;
}
.add-fab::after {
  transform: rotate(90deg);
}
@media (max-width: 430px) {
  .subscription-page .fab {
    left: auto;
    right: 28rpx;
  }
}
</style>
