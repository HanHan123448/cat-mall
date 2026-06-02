import { request } from './request'
import type { CartVO } from './types'

export function getCartList(): Promise<CartVO[]> {
  return request({ url: '/cart' })
}

export function addToCart(productId: number, skuId: number, quantity: number): Promise<any> {
  return request({ url: '/cart', method: 'POST', data: { productId, skuId, quantity } })
}

export function updateCartItem(id: number, quantity?: number, selected?: number): Promise<any> {
  return request({ url: `/cart/${id}`, method: 'PUT', data: { quantity, selected } })
}

export function deleteCartItem(id: number): Promise<any> {
  return request({ url: `/cart/${id}`, method: 'DELETE' })
}

export function clearCart(): Promise<any> {
  return request({ url: '/cart', method: 'DELETE' })
}

export function selectAllCart(selected: boolean): Promise<any> {
  return request({ url: '/cart/select-all', method: 'PUT', params: { selected } })
}
