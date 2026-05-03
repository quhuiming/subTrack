import { request } from './request'
import type { Category } from '../types/models'

export type CategoryPayload = Omit<Category, 'id'>

export const listCategories = () => request<Category[]>({ url: '/categories' })
export const createCategory = (data: CategoryPayload) => request<Category>({ url: '/categories', method: 'POST', data })
export const updateCategory = (id: number, data: CategoryPayload) => request<Category>({ url: `/categories/${id}`, method: 'PUT', data })
export const deleteCategory = (id: number) => request<void>({ url: `/categories/${id}`, method: 'DELETE' })
