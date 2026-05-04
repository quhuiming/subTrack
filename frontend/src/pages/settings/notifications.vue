<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { listNotifications, markAllNotificationsRead, markNotificationRead, type NotificationItem } from '../../api/notification'
const records = ref<NotificationItem[]>([])
async function load() { records.value = (await listNotifications()).records }
async function read(id: number) { await markNotificationRead(id); await load() }
async function readAll() { await markAllNotificationsRead(); await load() }
onShow(load)
</script>
<template><view class="page settings-page"><text class="title">通知中心</text><button class="btn" @tap="readAll">全部已读</button><view v-for="item in records" :key="item.id" class="card" @tap="read(item.id)"><text>{{ item.title }}</text><text>{{ item.content }}</text></view></view></template>

<style scoped>
.settings-page {
  width: 100%;
  max-width: 430px;
  margin: 0 auto;
  box-sizing: border-box;
  padding: 54rpx 30rpx 170rpx;
  background:
    radial-gradient(circle at 12% 6%, rgba(0, 159, 149, 0.12), transparent 34%),
    linear-gradient(180deg, #fbfcfd 0%, #f4f7fb 100%);
}
</style>
