<script setup lang="ts">
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import EmptyState from '../../components/EmptyState.vue'
import StatusBadge from '../../components/StatusBadge.vue'
import { listCategories } from '../../api/category'
import { cancelSubscription, listSubscriptions, pauseSubscription, resumeSubscription } from '../../api/subscription'
import { useBillStore } from '../../store/bill'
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
const goBills = (id: number) => {
  const billStore = useBillStore()
  billStore.setFilterSubscriptionId(id)
  uni.switchTab({ url: '/pages/bill/index' })
}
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
      <view class="bell"><uni-icons type="notification" size="24" color="#101828" /></view>
    </view>

    <view class="search-shell">
      <uni-icons class="search-icon" type="search" size="18" color="#98a2b3" />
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
          <text>{{ filter }}</text>
        </view>
      </view>
    </scroll-view>

    <view v-if="showCategoryMenu || showSortMenu" class="dropdown-mask" @tap="closeMenus" />
    <view class="sub-toolbar">
      <view class="category-select">
        <view class="category-filter" :class="{ open: showCategoryMenu }" @tap="toggleCategoryMenu">
          <text>{{ activeCategoryName() }}</text>
          <uni-icons class="down-icon" type="down" size="16" :color="showCategoryMenu ? '#009f95' : '#303848'" />
        </view>
        <view v-if="showCategoryMenu" class="category-menu">
          <view class="category-option" :class="{ active: categoryId === null }" @tap.stop="chooseCategory(null)">
            <text>全部分类</text>
            <uni-icons class="check-icon" type="checkmarkempty" size="18" color="#009f95" />
          </view>
          <view v-for="item in categories" :key="item.id" class="category-option" :class="{ active: categoryId === item.id }" @tap.stop="chooseCategory(item.id)">
            <view class="category-dot" :style="{ background: item.color || '#009f95' }" />
            <text>{{ item.name }}</text>
            <uni-icons class="check-icon" type="checkmarkempty" size="18" color="#009f95" />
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
              <uni-icons class="check-icon" type="checkmarkempty" size="18" color="#009f95" />
            </view>
          </view>
        </view>
      </view>
    </view>

    <view v-for="(item, index) in records" :key="item.id" class="subscription-card">
      <view class="sub-body" @tap="goDetail(item.id)">
        <view class="sub-icon" :class="iconClass(index)">
          <svg v-if="index % 5 === 0" viewBox="0 0 24 24" fill="none"><path d="M18 10h-1.26A8 8 0 1 0 9 20h9a5 5 0 0 0 0-10z" fill="#fff" opacity=".9"/></svg>
          <svg v-else-if="index % 5 === 1" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2" stroke-linecap="round"><circle cx="12" cy="12" r="10"/><line x1="2" y1="12" x2="22" y2="12"/><path d="M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z"/></svg>
          <svg v-else-if="index % 5 === 2" viewBox="0 0 24 24" fill="none"><rect x="4" y="4" width="16" height="16" rx="4" fill="#fff" opacity=".85"/><circle cx="9" cy="9" r="1.5" fill="#7657ff"/><circle cx="15" cy="15" r="1.5" fill="#7657ff"/><path d="M9 15h6M12 9v6" stroke="#7657ff" stroke-width="1.5" stroke-linecap="round"/></svg>
          <svg v-else-if="index % 5 === 3" viewBox="0 0 24 24" fill="none"><path d="M18 10h-1.26A8 8 0 1 0 9 20h9a5 5 0 0 0 0-10z" fill="#fff" opacity=".9"/><text x="12" y="14" text-anchor="middle" font-size="10" font-weight="700" fill="#1271e8" font-family="sans-serif">+</text></svg>
          <svg v-else viewBox="0 0 24 24" fill="none"><rect x="2" y="2" width="20" height="20" rx="5" fill="#fff" opacity=".85"/><polygon points="10,8 16,12 10,16" fill="#ff7a1a"/></svg>
        </view>
        <view class="sub-info">
          <view class="sub-title-row">
            <text class="sub-name">{{ item.name }}</text>
            <text class="category-pill">{{ categoryName(index) }}</text>
          </view>
          <view class="sub-price-row">
            <text class="sub-price">¥{{ money(item.amount) }}/{{ cycleUnit(item) }}</text>
          </view>
          <text class="sub-date">下次扣费 {{ item.nextBillingDate }}</text>
          <view class="sub-renew-line">
            <text>自动续费</text>
            <StatusBadge class="status-chip renew-chip" :text="item.autoRenew ? '已开启' : '已关闭'" :type="item.autoRenew ? 'primary' : 'muted'" />
          </view>
        </view>
        <view class="sub-status">
          <StatusBadge class="status-chip" :class="{ 'active-status': item.status === 'ACTIVE' }" :text="item.status" :type="item.status === 'ACTIVE' ? 'success' : item.status === 'PAUSED' ? 'warning' : 'muted'" />
          <text v-if="Number(item.totalPaidAmount) > 0" class="spent-amount">累计 ¥{{ Number(item.totalPaidAmount).toLocaleString('zh-CN', { minimumFractionDigits: 0, maximumFractionDigits: 2 }) }}</text>
        </view>
      </view>
      <view class="sub-actions">
        <button class="action-btn action-edit" @tap="goEdit(item.id)">
          <uni-icons class="action-icon" type="compose" size="17" color="#5e6978" />
          <text>编辑</text>
        </button>
        <button class="action-btn action-bills" @tap="goBills(item.id)">
          <uni-icons class="action-icon" type="list" size="17" color="#5a7189" />
          <text>账单</text>
        </button>
        <button class="action-btn toggle-action" @tap="toggle(item)">
          <uni-icons v-if="item.status === 'PAUSED'" class="action-icon" type="paperplane-filled" size="17" color="#009f95" />
          <uni-icons v-else class="action-icon" type="minus-filled" size="17" color="#c8752b" />
          <text>{{ item.status === 'PAUSED' ? '恢复' : '暂停' }}</text>
        </button>
        <button class="action-btn danger" @tap="cancel(item)">
          <uni-icons class="action-icon" type="trash" size="17" color="#e11d48" />
          <text>{{ item.status === 'CANCELLED' ? '删除' : '取消' }}</text>
        </button>
      </view>
    </view>

    <EmptyState v-if="!loading && !records.length" title="暂无订阅" description="添加第一个订阅后，这里会显示真实后端数据。" action-text="添加订阅" @action="goAdd" />

    <view class="fab add-fab" @tap="goAdd"><uni-icons type="plus" size="28" color="#fff" /></view>
  </view>
</template>

<style scoped>
.subscription-page {
  width: 100%;
  max-width: 430px;
  margin: 0 auto;
  box-sizing: border-box;
  padding: 42rpx 28rpx calc(280rpx + env(safe-area-inset-bottom));
  background:
    radial-gradient(circle at 12% 6%, rgba(0, 159, 149, 0.12), transparent 34%),
    linear-gradient(180deg, #fbfcfd 0%, #f4f7fb 100%);
}
.subscription-page .topbar {
  margin-bottom: 18rpx;
}
.subscription-page .screen-title {
  margin-bottom: 0;
  font-size: 46rpx;
  letter-spacing: 0;
}
.search-shell {
  height: 76rpx;
  box-sizing: border-box;
  background: #fff;
  border: 1px solid #d8dee9;
  border-radius: 18rpx;
  display: flex;
  align-items: center;
  gap: 14rpx;
  padding: 0 22rpx;
  margin-bottom: 14rpx;
  box-shadow: inset 0 1rpx 0 rgba(255, 255, 255, 0.9);
}
.search-icon {
  width: 30rpx;
  height: 30rpx;
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  justify-content: center;
}
.search-input {
  flex: 1;
  height: 72rpx;
  min-width: 0;
  color: #101828;
  font-size: 27rpx;
  font-weight: 600;
}
.filter-scroll {
  width: 100%;
  height: 52rpx;
  white-space: nowrap;
  margin-bottom: 12rpx;
}
.filter-scroll ::-webkit-scrollbar {
  display: none;
  width: 0;
  height: 0;
}
.filter-row {
  width: max-content;
  height: 52rpx;
  display: flex;
  gap: 12rpx;
}
.filter-chip {
  height: 48rpx;
  box-sizing: border-box;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 0 18rpx;
  border-radius: 999rpx;
  background: #fff;
  border: 1px solid #e3e8f0;
  color: #475467;
  font-size: 23rpx;
  line-height: 1;
  font-weight: 800;
  white-space: nowrap;
  flex: 0 0 auto;
  box-shadow: none;
}
.filter-chip.active {
  background: linear-gradient(135deg, #11b9ac, #009f95);
  border-color: transparent;
  color: #fff;
  box-shadow: 0 8rpx 18rpx rgba(0, 159, 149, 0.18);
}
.sub-toolbar {
  position: relative;
  z-index: 12;
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12rpx;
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
  height: 48rpx;
  box-sizing: border-box;
  display: inline-flex;
  align-items: center;
  gap: 8rpx;
  padding: 0 18rpx;
  border-radius: 999rpx;
  background: #f1f3f6;
  color: #303848;
  font-size: 24rpx;
  font-weight: 700;
  box-shadow: none;
  transition: background 160ms ease, box-shadow 160ms ease;
}
.category-filter.open {
  background: #e5f8f6;
  color: #009f95;
  box-shadow: 0 6rpx 16rpx rgba(0, 159, 149, 0.1);
}
.down-icon {
  width: 24rpx;
  height: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: transform 160ms ease;
}
.category-filter.open .down-icon {
  transform: rotate(180deg);
}
.category-menu {
  position: absolute;
  left: 0;
  top: 60rpx;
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
  width: 24rpx;
  height: 24rpx;
  margin-left: auto;
  opacity: 0;
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  justify-content: center;
}
.category-option.active .check-icon {
  opacity: 1;
}
.toolbar-right {
  display: flex;
  align-items: center;
  gap: 12rpx;
  color: #667085;
  font-size: 23rpx;
  font-weight: 700;
}
.toolbar-divider {
  width: 1px;
  height: 24rpx;
  background: #d7dde7;
}
.sort-control {
  height: 48rpx;
  box-sizing: border-box;
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 0 6rpx;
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
  width: 24rpx;
  height: 22rpx;
}
.sort-icon::before {
  content: '';
  position: absolute;
  left: 0;
  top: 3rpx;
  width: 18rpx;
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
  top: 60rpx;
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
  border: 1px solid rgba(231, 235, 242, 0.86);
  border-radius: 18rpx;
  box-shadow: 0 8rpx 22rpx rgba(18, 32, 56, 0.055);
  overflow: hidden;
  margin-bottom: 16rpx;
}
.sub-body {
  position: relative;
  display: grid;
  grid-template-columns: 76rpx minmax(0, 1fr) auto;
  align-items: start;
  gap: 16rpx;
  padding: 22rpx 22rpx 18rpx;
}
.sub-icon {
  position: relative;
  width: 76rpx;
  height: 76rpx;
  border-radius: 15rpx;
  overflow: hidden;
  box-shadow: 0 8rpx 16rpx rgba(18, 32, 56, 0.08);
  display: flex;
  align-items: center;
  justify-content: center;
}
.sub-icon svg {
  width: 43rpx;
  height: 43rpx;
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
.sub-icon-drive::before,
.sub-icon-domain::before,
.sub-icon-domain::after,
.sub-icon-ai::before,
.sub-icon-ai::after,
.sub-icon-drive::after,
.sub-icon-video::before,
.sub-icon-video::after {
  display: none;
}
.sub-info { min-width: 0; padding-top: 1rpx; }
.sub-title-row { display: flex; align-items: center; gap: 10rpx; min-width: 0; padding-right: 0; }
.sub-name {
  max-width: 220rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: #101828;
  font-size: 29rpx;
  font-weight: 850;
  line-height: 1.15;
}
.category-pill {
  height: 30rpx;
  padding: 0 10rpx;
  border-radius: 8rpx;
  background: #f0f6f7;
  color: #537078;
  font-size: 20rpx;
  font-weight: 700;
  display: inline-flex;
  align-items: center;
  white-space: nowrap;
  flex: 0 0 auto;
}
.sub-price-row { display: flex; align-items: baseline; gap: 16rpx; margin-top: 10rpx; }
.sub-price { color: #009f95; font-size: 33rpx; line-height: 1.05; font-weight: 900; }
.sub-date { display: block; color: #7b8494; font-size: 23rpx; margin-top: 9rpx; line-height: 1.2; white-space: nowrap; }
.sub-status {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  justify-content: flex-start;
  gap: 8rpx;
  min-width: 100rpx;
  padding-top: 0;
  text-align: right;
}
.status-chip {
  height: 34rpx;
  min-width: 64rpx;
  padding: 0 12rpx;
  font-size: 20rpx;
}
.active-status {
  color: #53786f;
  background: #edf7f4;
  font-weight: 700;
}
.sub-status :deep(.active-status) {
  color: #53786f;
  background: #edf7f4;
  font-weight: 700;
}
.sub-renew-line :deep(.renew-chip) {
  height: 30rpx;
  min-width: 58rpx;
  padding: 0 10rpx;
  color: #60766f;
  background: #eef7f4;
  font-size: 19rpx;
  font-weight: 700;
}
.spent-amount {
  color: #8a94a3;
  font-size: 21rpx;
  font-weight: 650;
  line-height: 1.2;
  white-space: nowrap;
  text-align: right;
}
.sub-renew-line {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-top: 10rpx;
  color: #7b8494;
  font-size: 22rpx;
  font-weight: 650;
  white-space: nowrap;
}
.sub-actions {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 0;
  border-top: 1px solid rgba(231, 235, 242, 0.78);
  background: #fff;
  padding: 8rpx 12rpx 10rpx;
}
.sub-actions button {
  min-width: 0;
  height: 58rpx;
  box-sizing: border-box;
  background: transparent;
  color: #475467;
  font-size: 21rpx;
  font-weight: 700;
  border: 0;
  border-radius: 12rpx;
  box-shadow: none;
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: center;
  gap: 6rpx;
  padding: 0 6rpx;
  line-height: 1;
  transition: background 140ms ease, color 140ms ease, opacity 140ms ease;
}
.sub-actions button:active {
  background: #f3f6f8;
  opacity: 0.88;
}
.sub-actions .action-edit { color: #5e6978; }
.sub-actions .action-bills {
  color: #5a7189;
  background: transparent;
}
.sub-actions .toggle-action {
  color: #c8752b;
  background: transparent;
}
.sub-actions .danger {
  color: #e11d48;
  background: transparent;
}
.sub-actions button text {
  min-width: 0;
  font-size: 21rpx;
  line-height: 1;
  white-space: nowrap;
}
.action-icon {
  width: 28rpx;
  height: 28rpx;
  border-radius: 50%;
  background: transparent;
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 auto;
}
.action-bills .action-icon,
.toggle-action .action-icon,
.danger .action-icon { background: transparent; }
.subscription-page .fab {
  position: fixed;
  left: calc(50% + 126px);
  right: auto;
  bottom: calc(112rpx + env(safe-area-inset-bottom));
  width: 86rpx;
  height: 86rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #11b9ac, #009f95);
  box-shadow: 0 16rpx 32rpx rgba(0, 159, 149, 0.34);
}
@media (max-width: 430px) {
  .subscription-page .fab {
    left: auto;
    right: 28rpx;
  }
}
</style>
