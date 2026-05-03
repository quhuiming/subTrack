import { request } from './request'
import type { UserProfile } from '../types/models'

export interface LoginResponse {
  token: string
  user: UserProfile
}

export function login(payload: { username: string; password: string }) {
  return request<LoginResponse>({ url: '/auth/login', method: 'POST', data: payload })
}

export function getCurrentUser() {
  return request<UserProfile>({ url: '/users/me' })
}
