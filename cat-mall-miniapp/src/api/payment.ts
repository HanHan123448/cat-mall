import { request } from './request'
import type { PaymentVO } from './types'

export function createPayment(orderId: number, balanceAmount: number): Promise<PaymentVO> {
  return request({
    url: '/payment/create',
    method: 'POST',
    data: { orderId, balanceAmount },
    showLoading: true
  })
}

export function paymentCallback(paymentNo: string): Promise<any> {
  return request({
    url: '/payment/callback',
    method: 'POST',
    data: { paymentNo }
  })
}

export function getPaymentStatus(orderId: number): Promise<PaymentVO> {
  return request({ url: `/payment/${orderId}/status` })
}
