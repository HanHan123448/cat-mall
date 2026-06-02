import { request } from './request'

export function login(code: string): Promise<{ token: string }> {
  return request({ url: '/auth/login', method: 'POST', data: { code } })
}

export function devLogin(userId: number): Promise<{ token: string }> {
  return request({ url: '/auth/dev-login', method: 'POST', data: { userId } })
}
