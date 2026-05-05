import { request } from './request'
import type { Dashboard, SubscriptionMonthlyCost } from '../types/models'

export const getDashboard = (month?: string) => request<Dashboard>({ url: '/home/dashboard', params: { month } })
export const getOverview = (month?: string) => request<{ monthlyTotal: number; annualTotal: number; budgetUsageRate: number }>({ url: '/statistics/overview', params: { month } })
export const getCategoryShare = (month?: string) => request<Array<{ categoryName: string; amount: number; percentage: number }>>({ url: '/statistics/category-share', params: { month } })
export const getMonthlyTrend = () => request<Array<{ month: string; amount: number }>>({ url: '/statistics/monthly-trend' })
export const getTopSpending = (month?: string) => request<Array<{ name: string; amount: number; percentage: number }>>({ url: '/statistics/top-spending', params: { month } })
export const getSubscriptionMonthlyCost = () => request<SubscriptionMonthlyCost>({ url: '/statistics/subscription-monthly-cost' })
