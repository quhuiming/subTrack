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
<template><view class="page"><text class="title">通知中心</text><button class="btn" @tap="readAll">全部已读</button><view v-for="item in records" :key="item.id" class="card" @tap="read(item.id)"><text>{{ item.title }}</text><text>{{ item.content }}</text></view></view></template>
