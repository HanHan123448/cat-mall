<template>
  <view class="detail-page">
    <!-- Product images swiper -->
    <swiper v-if="images.length" class="image-swiper" indicator-dots>
      <swiper-item v-for="(img, idx) in images" :key="idx">
        <image :src="getImageUrl(img)" mode="aspectFill" class="swiper-image" />
      </swiper-item>
    </swiper>
    <image v-else-if="product.mainImage" :src="getImageUrl(product.mainImage)" mode="aspectFill" class="single-image" />

    <!-- Product info -->
    <view class="info-section">
      <view class="price-row">
        <text class="price">¥{{ selectedSku ? (selectedSku.vipPrice || selectedSku.price) : product.price }}</text>
        <text class="ori-price" v-if="product.vipPrice && product.vipPrice < product.price">¥{{ product.price }}</text>
        <text class="sales">已售{{ product.sales }}</text>
      </view>
      <text class="product-name">{{ product.name }}</text>
      <text class="subtitle" v-if="product.subtitle">{{ product.subtitle }}</text>
      <text class="freight">运费：¥{{ product.freight }}</text>
    </view>

    <!-- Spec selection -->
    <view class="spec-section" v-if="product.specs && product.specs.length">
      <view class="section-title">规格选择</view>
      <view class="spec-group" v-for="spec in product.specs" :key="spec.id">
        <text class="spec-name">{{ spec.name }}</text>
        <view class="spec-values">
          <view
            class="spec-val"
            v-for="val in spec.values"
            :key="val.id"
            :class="{ selected: selectedValues[spec.id] === val.id }"
            @click="selectSpec(spec.id, val.id)"
          >
            {{ val.value }}
          </view>
        </view>
      </view>
      <text class="stock-info">库存：{{ selectedSku ? selectedSku.stock : product.stock }}件</text>
    </view>

    <!-- Quantity -->
    <view class="qty-section">
      <text class="section-title">数量</text>
      <view class="cart-qty">
        <view class="qty-btn" @click="quantity > 1 && quantity--"><text>-</text></view>
        <text class="qty-num">{{ quantity }}</text>
        <view class="qty-btn" @click="quantity++"><text>+</text></view>
      </view>
    </view>

    <!-- Product detail -->
    <view class="detail-section" v-if="product.detail">
      <view class="section-title">商品详情</view>
      <view class="detail-content" v-html="product.detail" />
    </view>

    <!-- Bottom bar -->
    <view class="bottom-bar">
      <view class="bar-left">
        <view class="bar-icon" @click="toggleFavorite">
          <u-icon :name="isFav ? 'heart-fill' : 'heart'" :color="isFav ? '#FF6034' : '#666'" size="24" />
          <text>收藏</text>
        </view>
        <view class="bar-icon" @click="goCart">
          <u-icon name="shopping-cart-fill" size="24" color="#666" />
          <text>购物车</text>
        </view>
      </view>
      <view class="bar-right">
        <u-button type="warning" text="加入购物车" size="small" shape="circle" @click="addCart" />
        <u-button type="primary" text="立即购买" size="small" shape="circle" @click="buyNow" />
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { getProductDetail } from '../../api/product'
import { addToCart } from '../../api/cart'
import { addFavorite, removeFavorite, getFavorites } from '../../api/user'
import { useUserStore } from '../../store/user'
import { getImageUrl } from '../../utils/image'
import type { ProductDetailVO, ProductSku } from '../../api/types'

const userStore = useUserStore()
const product = ref<ProductDetailVO>({} as ProductDetailVO)
const quantity = ref(1)
const selectedValues = ref<Record<number, number>>({})
const isFav = ref(false)

onMounted(async () => {
  const pages = getCurrentPages()
  const options = pages[pages.length - 1].$route?.query || pages[pages.length - 1].options || {}
  const id = Number(options.id)
  if (!id) return
  try {
    product.value = await getProductDetail(id)
    // Initialize with default SKU if available
    if (product.value.skus?.length) {
      const defaultSku = product.value.skus.find(s => s.stock > 0) || product.value.skus[0]
      if (defaultSku.specValueIds) {
        const ids = defaultSku.specValueIds.split(',').map(Number)
        product.value.specs.forEach((spec, idx) => {
          if (ids[idx]) selectedValues.value[spec.id] = ids[idx]
        })
      }
    }
    // Check if favorited
    if (userStore.isLogin) {
      const favs = await getFavorites()
      isFav.value = favs.some(f => f.productId === id)
    }
  } catch {}
})

const images = computed(() => {
  if (!product.value.images) return []
  return product.value.images.split(',').filter(Boolean)
})

const selectedSku = computed((): ProductSku | undefined => {
  if (!product.value.skus?.length) return undefined
  const currentIds = Object.values(selectedValues.value).join(',')
  return product.value.skus.find(s => s.specValueIds === currentIds)
})

function selectSpec(specId: number, valId: number) {
  selectedValues.value[specId] = valId
}

function goLogin() { uni.navigateTo({ url: '/pages/login/login' }) }

async function addCart() {
  if (!userStore.isLogin) { goLogin(); return }
  if (product.value.skus && product.value.skus.length && !selectedSku.value?.id) {
    uni.showToast({ title: '请选择规格', icon: 'none' })
    return
  }
  const skuId = selectedSku.value?.id || 0
  const productId = product.value.id
  await addToCart(productId, skuId, quantity.value)
  uni.showToast({ title: '已加入购物车', icon: 'success' })
}

function buyNow() {
  if (!userStore.isLogin) { goLogin(); return }
  if (product.value.skus && product.value.skus.length && !selectedSku.value?.id) {
    uni.showToast({ title: '请选择规格', icon: 'none' })
    return
  }
  const items = [{
    productId: product.value.id,
    skuId: selectedSku.value?.id || 0,
    quantity: quantity.value,
    productName: product.value.name,
    productImage: getImageUrl(product.value.mainImage || (images.value.length ? images.value[0] : '')),
    price: selectedSku.value ? (selectedSku.value.vipPrice || selectedSku.value.price) : product.value.price,
    skuSpec: selectedSku.value?.specValues || ''
  }]
  const data = encodeURIComponent(JSON.stringify(items))
  uni.navigateTo({ url: `/pages/checkout/checkout?cartItems=${data}` })
}

async function toggleFavorite() {
  if (!userStore.isLogin) { goLogin(); return }
  if (isFav.value) {
    await removeFavorite(product.value.id)
    isFav.value = false
    uni.showToast({ title: '已取消收藏', icon: 'none' })
  } else {
    await addFavorite(product.value.id)
    isFav.value = true
    uni.showToast({ title: '已收藏', icon: 'success' })
  }
}

function goCart() {
  uni.switchTab({ url: '/pages/cart/cart' })
}
</script>

<style scoped>
.image-swiper { width: 100%; height: 700rpx; }
.swiper-image { width: 100%; height: 100%; }
.single-image { width: 100%; height: 700rpx; }

.info-section { background: #FFF; padding: 24rpx; margin-bottom: 16rpx; }
.price-row { display: flex; align-items: baseline; gap: 12rpx; }
.price { font-size: 44rpx; color: #FF6034; font-weight: bold; }
.ori-price { font-size: 26rpx; color: #999; text-decoration: line-through; }
.sales { font-size: 24rpx; color: #999; margin-left: auto; }
.product-name { font-size: 32rpx; color: #333; font-weight: bold; margin-top: 12rpx; }
.subtitle { font-size: 26rpx; color: #999; margin-top: 8rpx; display: block; }
.freight { font-size: 24rpx; color: #999; margin-top: 8rpx; display: block; }

.spec-section, .qty-section { background: #FFF; padding: 24rpx; margin-bottom: 16rpx; }
.section-title { font-size: 28rpx; color: #333; font-weight: bold; margin-bottom: 16rpx; }
.spec-group { margin-bottom: 16rpx; }
.spec-name { font-size: 26rpx; color: #666; margin-bottom: 8rpx; display: block; }
.spec-values { display: flex; flex-wrap: wrap; gap: 12rpx; }
.spec-val {
  padding: 10rpx 24rpx;
  border: 1rpx solid #DDD;
  border-radius: 8rpx;
  font-size: 26rpx;
  color: #333;
  background: #F5F5F5;
}
.spec-val.selected { border-color: #FF6034; color: #FF6034; background: #FFF5F2; }
.stock-info { font-size: 24rpx; color: #999; }
.cart-qty { display: flex; align-items: center; }
.qty-btn { width: 56rpx; height: 56rpx; border: 1rpx solid #DDD; display: flex; align-items: center; justify-content: center; font-size: 32rpx; color: #666; }
.qty-num { width: 100rpx; text-align: center; font-size: 32rpx; color: #333; }

.detail-section { background: #FFF; padding: 24rpx; margin-bottom: 120rpx; }
.detail-content { font-size: 28rpx; color: #333; line-height: 1.6; }

.bottom-bar { position: fixed; bottom: 0; left: 0; right: 0; background: #FFF; display: flex; align-items: center; padding: 16rpx 24rpx; box-shadow: 0 -4rpx 12rpx rgba(0,0,0,0.05); z-index: 100; }
.bar-left { display: flex; gap: 24rpx; margin-right: 24rpx; }
.bar-icon {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  font-size: 20rpx;
  color: #666;
  gap: 4rpx;
  min-width: 88rpx;
  min-height: 88rpx;
  padding: 12rpx;
}
.bar-right { display: flex; gap: 16rpx; flex: 1; justify-content: flex-end; }
</style>
