import { request } from './request'
import type { PageResponse } from '../types/models'

export interface NotificationItem {
  id: number
  type: string
  title: string
  content: string
  readStatus: string
  remindDate: string
}

export const listNotifications = () => request<PageResponse<NotificationItem>>({ url: '/notifications' })
export const getUnreadCount = () => request<number>({ url: '/notifications/unread-count' })
export const markNotificationRead = (id: number) => request<void>({ url: `/notifications/${id}/read`, method: 'POST' })
export const markAllNotificationsRead = () => request<void>({ url: '/notifications/read-all', method: 'POST' })
