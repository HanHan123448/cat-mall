import request from './request'

// ================== Auth ==================
export function login(username: string, password: string) {
  return request.post('/admin/login', { username, password })
}

// ================== Dashboard ==================
export function getDashboardStats() {
  return request.get('/admin/dashboard')
}

// ================== Products ==================
export function getProducts(params: any) {
  return request.get('/admin/products', { params })
}

export function getProductDetail(id: number) {
  return request.get(`/admin/products/${id}`)
}

export function saveProduct(data: any) {
  return request.post('/admin/products', data)
}

export function deleteProduct(id: number) {
  return request.delete(`/admin/products/${id}`)
}

export function updateProductStatus(id: number, status: number) {
  return request.put(`/admin/products/${id}/status`, { status })
}

// ================== Categories ==================
export function getCategories() {
  return request.get('/admin/categories')
}

export function saveCategory(data: any) {
  return request.post('/admin/categories', data)
}

export function deleteCategory(id: number) {
  return request.delete(`/admin/categories/${id}`)
}

// ================== Brands ==================
export function getBrands() {
  return request.get('/admin/brands')
}

export function saveBrand(data: any) {
  return request.post('/admin/brands', data)
}

export function deleteBrand(id: number) {
  return request.delete(`/admin/brands/${id}`)
}

// ================== Orders ==================
export function getOrders(params: any) {
  return request.get('/admin/orders', { params })
}

export function getOrderDetail(id: number | string) {
  return request.get(`/admin/orders/${id}`)
}

export function updateOrderStatus(id: number | string, status: number) {
  return request.put(`/admin/orders/${id}/status`, { status })
}

// ================== Users ==================
export function getUsers(params: any) {
  return request.get('/admin/users', { params })
}

export function rechargeUser(userId: number, amount: number) {
  return request.post(`/admin/users/${userId}/recharge`, { amount })
}

// ================== Banners ==================
export function getBanners() {
  return request.get('/admin/banners')
}

export function saveBanner(data: any) {
  return request.post('/admin/banners', data)
}

export function deleteBanner(id: number) {
  return request.delete(`/admin/banners/${id}`)
}

// ================== Announcements ==================
export function getAnnouncements() {
  return request.get('/admin/announcements')
}

export function saveAnnouncement(data: any) {
  return request.post('/admin/announcements', data)
}

export function deleteAnnouncement(id: number) {
  return request.delete(`/admin/announcements/${id}`)
}

// ================== Points Mall ==================
export function getPointsProducts(params: any) {
  return request.get('/admin/points-products', { params })
}

export function savePointsProduct(data: any) {
  return request.post('/admin/points-products', data)
}

export function deletePointsProduct(id: number) {
  return request.delete(`/admin/points-products/${id}`)
}

// ================== Upload ==================
export function uploadImage(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/upload/image', formData)
}
