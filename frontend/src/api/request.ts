import type { ApiResponse } from '../types/models'

export interface RequestOptions {
  url: string
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  data?: unknown
  params?: Record<string, string | number | boolean | undefined | null>
}

function buildUrl(url: string, params?: RequestOptions['params']) {
  const query = Object.entries(params || {})
    .filter(([, value]) => value !== undefined && value !== null && value !== '')
    .map(([key, value]) => `${encodeURIComponent(key)}=${encodeURIComponent(String(value))}`)
    .join('&')
  return `/api${url}${query ? `?${query}` : ''}`
}

export function request<T>(options: RequestOptions): Promise<T> {
  const token = uni.getStorageSync('token')
  return new Promise((resolve, reject) => {
    uni.request({
      url: buildUrl(options.url, options.params),
      method: options.method || 'GET',
      data: options.data as UniApp.RequestOptions['data'],
      header: token ? { Authorization: `Bearer ${token}` } : {},
      success: (res) => {
        const body = res.data as ApiResponse<T>
        if (res.statusCode === 401 || body?.code === 'UNAUTHORIZED') {
          uni.removeStorageSync('token')
          uni.reLaunch({ url: '/pages/login/index' })
          reject(new Error(body?.message || '请重新登录'))
          return
        }
        if (body?.code && body.code !== 'OK') {
          reject(new Error(body.message))
          return
        }
        resolve(body?.data ?? (res.data as T))
      },
      fail: (err) => reject(err)
    })
  })
}
