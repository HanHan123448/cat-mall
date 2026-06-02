import { request } from './request'
import type { OrderVO, OrderDetailVO, PageResult, OrderCreateDTO } from './types'

export function createOrder(data: OrderCreateDTO): Promise<any> {
  return request({ url: '/orders', method: 'POST', data, showLoading: true })
}

export function getOrderList(params: { status?: number; page?: number; pageSize?: number }): Promise<PageResult<OrderVO>> {
  return request({ url: '/orders', params })
}

export function getOrderDetail(id: number): Promise<OrderDetailVO> {
  return request({ url: `/orders/${id}` })
}

export function cancelOrder(id: number): Promise<any> {
  return request({ url: `/orders/${id}/cancel`, method: 'PUT' })
}

export function confirmReceive(id: number): Promise<any> {
  return request({ url: `/orders/${id}/receive`, method: 'PUT' })
}
