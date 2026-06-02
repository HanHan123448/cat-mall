// ============ 通用分页 ============
export interface PageResult<T> {
  records: T[]
  total: number
  page: number
  pageSize: number
}

// ============ 用户 ============
export interface UserVO {
  id: number
  openid: string
  nickname: string
  avatar: string
  phone: string
  gender: number
  status: number
  vipLevel: number
  vipExpireTime: string
  balance: number
  points: number
  totalPointsEarned: number
  lastLoginTime: string
  createTime: string
}

// ============ 商品 ============
export interface ProductVO {
  id: number
  categoryId: number
  brandId: number
  name: string
  subtitle: string
  mainImage: string
  images: string
  detail: string
  price: number
  vipPrice: number
  costPrice: number
  stock: number
  sales: number
  freight: number
  keywords: string
  isHot: number
  isNew: number
  isSeckill: number
  seckillPrice: number
  seckillStartTime: string
  seckillEndTime: string
  status: number
  sort: number
}

export interface ProductSku {
  id: number
  productId: number
  specValueIds: string
  specValues: string
  price: number
  vipPrice: number
  stock: number
  sales: number
  image: string
}

export interface SpecValue {
  id: number
  specId: number
  value: string
  sort: number
}

export interface SpecVO {
  id: number
  productId: number
  name: string
  sort: number
  values: SpecValue[]
}

export interface ProductDetailVO extends ProductVO {
  brandName: string
  categoryName: string
  specs: SpecVO[]
  skus: ProductSku[]
}

// ============ 分类 ============
export interface CategoryVO {
  id: number
  parentId: number
  name: string
  icon: string
  sort: number
  isShow: number
  children: CategoryVO[]
}

// ============ 品牌 ============
export interface BrandVO {
  id: number
  name: string
  logo: string
  description: string
  sort: number
}

// ============ 轮播图 ============
export interface BannerVO {
  id: number
  title: string
  image: string
  linkType: string
  linkValue: string
  sort: number
}

// ============ 公告 ============
export interface AnnouncementVO {
  id: number
  title: string
  content: string
  type: string
  sort: number
  createTime: string
}

// ============ 购物车 ============
export interface CartVO {
  id: number
  userId: number
  productId: number
  skuId: number
  quantity: number
  selected: number
  productName: string
  productImage: string
  price: number
  vipPrice: number
  skuSpec: string
  stock: number
  available: boolean
}

// ============ 地址 ============
export interface AddressVO {
  id: number
  userId: number
  receiverName: string
  phone: string
  province: string
  city: string
  district: string
  detail: string
  isDefault: number
}

export interface AddressDTO {
  receiverName: string
  phone: string
  province: string
  city: string
  district: string
  detail: string
  isDefault: number
}

// ============ 订单 ============
export interface OrderItem {
  id: number
  orderId: number
  productId: number
  skuId: number
  productName: string
  productImage: string
  skuSpec: string
  price: number
  quantity: number
  totalPrice: number
}

export interface OrderLog {
  id: number
  orderId: number
  content: string
  createTime: string
}

export interface OrderVO {
  id: number
  orderNo: string
  userId: number
  totalAmount: number
  freight: number
  discountAmount: number
  payAmount: number
  status: number
  statusName: string
  payTime: string
  deliverTime: string
  receiveTime: string
  createTime: string
  items: OrderItem[]
}

export interface OrderDetailVO extends OrderVO {
  addressSnapshot: string
  balancePay: number
  wechatPay: number
  remark: string
  logs: OrderLog[]
}

export interface OrderCreateDTO {
  addressId: number
  items: { productId: number; skuId: number; quantity: number }[]
  remark: string
}

// ============ 支付 ============
export interface PaymentVO {
  id: number
  paymentNo: string
  orderId: number
  userId: number
  amount: number
  payMethod: string
  status: number
  transactionId: string
  payTime: string
  createTime: string
}

// ============ 签到 ============
export interface CheckinVO {
  isCheckedIn: boolean
  consecutiveDays: number
  todayPoints: number
  checkinDate: string
  pointsEarned: number
}

// ============ 收藏 ============
export interface FavoriteVO {
  id: number
  userId: number
  productId: number
  productName: string
  productImage: string
  price: number
  createTime: string
}

// ============ 足迹 ============
export interface FootprintVO {
  id: number
  userId: number
  productId: number
  productName: string
  productImage: string
  price: number
  createTime: string
}

// ============ 积分 ============
export interface PointsProductVO {
  id: number
  productId: number
  pointsPrice: number
  cashPrice: number
  stock: number
  exchangeCount: number
  sort: number
  productName: string
  productImage: string
  price: number
}

export interface PointsRecordVO {
  id: number
  userId: number
  type: string
  amount: number
  balance: number
  orderId: number
  remark: string
  createTime: string
}
