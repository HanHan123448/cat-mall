import { request } from './request'
import type { PointsProductVO, PointsRecordVO, PageResult } from './types'

export function getPointsProducts(page?: number, pageSize?: number): Promise<PageResult<PointsProductVO>> {
  return request({ url: '/points/products', params: { page, pageSize } })
}

export function getPointsProductDetail(id: number): Promise<PointsProductVO> {
  return request({ url: `/points/products/${id}` })
}

export function exchangePointsProduct(productId: number, addressId: number, quantity?: number): Promise<any> {
  return request({
    url: '/points/exchange',
    method: 'POST',
    data: { productId, addressId, quantity: quantity || 1 },
    showLoading: true
  })
}

export function getPointsRecords(): Promise<PointsRecordVO[]> {
  return request({ url: '/points/records' })
}
