import { request } from './request'
import type { PageResponse, Subscription } from '../types/models'

export type SubscriptionPayload = Omit<Subscription, 'id' | 'status'>

export const listSubscriptions = (params?: Record<string, unknown>) => request<PageResponse<Subscription>>({ url: '/subscriptions', params: params as Record<string, string | number | boolean> })
export const getSubscription = (id: number) => request<Subscription>({ url: `/subscriptions/${id}` })
export const createSubscription = (data: SubscriptionPayload) => request<Subscription>({ url: '/subscriptions', method: 'POST', data })
export const updateSubscription = (id: number, data: SubscriptionPayload) => request<Subscription>({ url: `/subscriptions/${id}`, method: 'PUT', data })
export const pauseSubscription = (id: number) => request<void>({ url: `/subscriptions/${id}/pause`, method: 'POST' })
export const resumeSubscription = (id: number) => request<void>({ url: `/subscriptions/${id}/resume`, method: 'POST' })
export const cancelSubscription = (id: number) => request<void>({ url: `/subscriptions/${id}/cancel`, method: 'POST' })
