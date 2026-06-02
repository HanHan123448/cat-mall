import { request } from './request'
import type { ProductVO, ProductDetailVO, PageResult, CategoryVO, BrandVO, BannerVO, AnnouncementVO } from './types'

// 商品
export function getProducts(params: {
  page?: number; pageSize?: number; keyword?: string
  categoryId?: number; brandId?: number; sort?: string
}): Promise<PageResult<ProductVO>> {
  return request({ url: '/products', params })
}

export function getHotProducts(): Promise<ProductVO[]> {
  return request({ url: '/products/hot' })
}

export function getNewProducts(): Promise<ProductVO[]> {
  return request({ url: '/products/new' })
}

export function getProductDetail(id: number): Promise<ProductDetailVO> {
  return request({ url: `/products/${id}` })
}

// 分类
export function getCategories(): Promise<CategoryVO[]> {
  return request({ url: '/categories' })
}

export function getBrandsByCategory(categoryId: number): Promise<BrandVO[]> {
  return request({ url: `/categories/${categoryId}/brands` })
}

// 品牌
export function getBrands(): Promise<BrandVO[]> {
  return request({ url: '/brands' })
}

// 轮播图
export function getBanners(): Promise<BannerVO[]> {
  return request({ url: '/banners' })
}

// 秒杀
export function getSeckillProducts(page = 1, pageSize = 6): Promise<PageResult<ProductVO>> {
  return request({ url: '/products', params: { isSeckill: 1, page, pageSize } })
}

// 猜你喜欢
export function getRecommendProducts(page = 1, pageSize = 6): Promise<PageResult<ProductVO>> {
  return request({ url: '/products', params: { page, pageSize, sort: 'sales' } })
}

// 公告
export function getAnnouncements(): Promise<AnnouncementVO[]> {
  return request({ url: '/announcements' })
}
