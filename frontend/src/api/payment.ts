import { request } from './request'
import type { PaymentMethod } from '../types/models'

export type PaymentPayload = Omit<PaymentMethod, 'id'>

export const listPaymentMethods = () => request<PaymentMethod[]>({ url: '/payment-methods' })
export const createPaymentMethod = (data: PaymentPayload) => request<PaymentMethod>({ url: '/payment-methods', method: 'POST', data })
export const updatePaymentMethod = (id: number, data: PaymentPayload) => request<PaymentMethod>({ url: `/payment-methods/${id}`, method: 'PUT', data })
export const deletePaymentMethod = (id: number) => request<void>({ url: `/payment-methods/${id}`, method: 'DELETE' })
export const setDefaultPaymentMethod = (id: number) => request<void>({ url: `/payment-methods/${id}/default`, method: 'POST' })
