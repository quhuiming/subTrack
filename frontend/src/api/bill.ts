import { request } from './request'
import type { Bill, PageResponse } from '../types/models'

export const listBills = (params?: Record<string, unknown>) => request<PageResponse<Bill>>({ url: '/bills', params: params as Record<string, string | number | boolean> })
export const getBill = (id: number) => request<Bill>({ url: `/bills/${id}` })
export const createOneTimeBill = (data: { billName: string; amount: number; currency?: string; dueDate: string; paidDate?: string; paymentMethodId?: number; status?: 'PAID' | 'PENDING'; remark?: string }) => request<Bill>({ url: '/bills/one-time', method: 'POST', data })
export const markBillPaid = (id: number, data: { paidDate: string; amount: number; paymentMethodId?: number }) => request<Bill>({ url: `/bills/${id}/mark-paid`, method: 'POST', data })
export const cancelBill = (id: number) => request<void>({ url: `/bills/${id}/cancel`, method: 'POST' })
