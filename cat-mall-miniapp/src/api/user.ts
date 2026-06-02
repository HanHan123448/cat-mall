import { request } from './request'
import type { UserVO, AddressVO, AddressDTO, CheckinVO, FavoriteVO, FootprintVO } from './types'

// 用户信息
export function getProfile(): Promise<UserVO> {
  return request({ url: '/user/profile' })
}

export function updateProfile(data: Partial<UserVO>): Promise<any> {
  return request({ url: '/user/profile', method: 'PUT', data })
}

// 签到
export function checkin(): Promise<CheckinVO> {
  return request({ url: '/user/checkin', method: 'POST' })
}

export function getCheckinStatus(): Promise<CheckinVO> {
  return request({ url: '/user/checkin/status' })
}

// 地址
export function getAddressList(): Promise<AddressVO[]> {
  return request({ url: '/user/addresses' })
}

export function getAddressDetail(id: number): Promise<AddressVO> {
  return request({ url: `/user/addresses/${id}` })
}

export function addAddress(data: AddressDTO): Promise<any> {
  return request({ url: '/user/addresses', method: 'POST', data })
}

export function updateAddress(id: number, data: AddressDTO): Promise<any> {
  return request({ url: `/user/addresses/${id}`, method: 'PUT', data })
}

export function deleteAddress(id: number): Promise<any> {
  return request({ url: `/user/addresses/${id}`, method: 'DELETE' })
}

export function setDefaultAddress(id: number): Promise<any> {
  return request({ url: `/user/addresses/${id}/default`, method: 'PUT' })
}

// 收藏
export function getFavorites(): Promise<FavoriteVO[]> {
  return request({ url: '/user/favorites' })
}

export function addFavorite(productId: number): Promise<any> {
  return request({ url: `/user/favorites/${productId}`, method: 'POST' })
}

export function removeFavorite(productId: number): Promise<any> {
  return request({ url: `/user/favorites/${productId}`, method: 'DELETE' })
}

// 足迹
export function getFootprints(): Promise<FootprintVO[]> {
  return request({ url: '/user/footprints' })
}

export function clearFootprints(): Promise<any> {
  return request({ url: '/user/footprints', method: 'DELETE' })
}
