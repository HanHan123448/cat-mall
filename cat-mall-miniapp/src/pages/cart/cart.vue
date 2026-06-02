<template>
  <view class="cart-page">
    <template v-if="cartStore.items.length">
      <!-- Cart items -->
      <view class="cart-list">
        <view class="cart-item" v-for="item in cartStore.items" :key="item.id">
          <view class="cart-check" @click="toggleSelect(item)">
            <u-icon :name="item.selected === 1 ? 'checkbox-mark' : 'close-circle'" :color="item.selected === 1 ? '#FF6034' : '#CCCCCC'" size="22" />
          </view>
          <image :src="getImageUrl(item.productImage)" mode="aspectFill" class="cart-image" @click="goDetail(item.productId)" />
          <view class="cart-info">
            <text class="cart-name text-ellipsis-2">{{ item.productName }}</text>
            <text class="cart-spec" v-if="item.skuSpec">{{ item.skuSpec }}</text>
            <view class="cart-bottom">
              <text class="cart-price">¥{{ item.vipPrice || item.price }}</text>
              <view class="cart-qty">
                <view class="qty-btn" @click="decrease(item)"><text>-</text></view>
                <text class="qty-num">{{ item.quantity }}</text>
                <view class="qty-btn" @click="increase(item)"><text>+</text></view>
              </view>
            </view>
          </view>
        </view>
      </view>

      <!-- Bottom bar -->
      <view class="cart-footer">
        <view class="footer-left" @click="toggleAll">
          <u-icon :name="allSelected ? 'checkbox-mark' : 'close-circle'" :color="allSelected ? '#FF6034' : '#CCCCCC'" size="22" />
          <text>全选</text>
        </view>
        <view class="footer-right">
          <text class="footer-total">
            合计：<text class="total-price">¥{{ cartStore.totalPrice.toFixed(2) }}</text>
          </text>
          <u-button type="primary" size="small" text="结算" shape="circle" @click="goCheckout" :disabled="!cartStore.selectedItems.length" />
        </view>
      </view>
    </template>

    <EmptyState v-else text="购物车是空的" icon="shopping-cart-fill" showBtn btnText="去逛逛" @btnClick="goHome" />
  </view>

</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useCartStore } from '../../store/cart'
import { useUserStore } from '../../store/user'
import { getImageUrl } from '../../utils/image'
import EmptyState from '../../components/EmptyState.vue'

import type { CartVO } from '../../api/types'

const cartStore = useCartStore()
const userStore = useUserStore()

const allSelected = computed(() => cartStore.items.length > 0 && cartStore.items.every(i => i.selected === 1))

onMounted(() => {
  if (!userStore.isLogin) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    setTimeout(() => uni.navigateTo({ url: '/pages/login/login' }), 1000)
    return
  }
  cartStore.fetchCart()
})

async function toggleSelect(item: CartVO) {
  await cartStore.updateItem(item.id, undefined, item.selected === 1 ? 0 : 1)
}

async function toggleAll() {
  await cartStore.selectAll(!allSelected.value)
}

async function increase(item: CartVO) {
  if (item.quantity < item.stock) {
    await cartStore.updateItem(item.id, item.quantity + 1)
  }
}

async function decrease(item: CartVO) {
  if (item.quantity > 1) {
    await cartStore.updateItem(item.id, item.quantity - 1)
  }
}

function goDetail(id: number) {
  uni.navigateTo({ url: `/pages/product/detail?id=${id}` })
}

function goCheckout() {
  if (!userStore.isLogin) {
    uni.navigateTo({ url: '/pages/login/login' })
    return
  }
  const items = cartStore.selectedItems.map(i => ({
    productId: i.productId,
    skuId: i.skuId,
    quantity: i.quantity,
    productName: i.productName,
    productImage: getImageUrl(i.productImage),
    price: i.vipPrice || i.price,
    skuSpec: i.skuSpec
  }))
  const data = encodeURIComponent(JSON.stringify(items))
  uni.navigateTo({ url: `/pages/checkout/checkout?cartItems=${data}` })
}

function goHome() {
  uni.switchTab({ url: '/pages/index/index' })
}
</script>

<style scoped>
.cart-page { padding-bottom: 120rpx; }
.cart-list { background: #FFFFFF; margin: 16rpx 0; }
.cart-item { display: flex; padding: 20rpx 24rpx; border-bottom: 1rpx solid #F5F5F5; }
.cart-check { padding: 40rpx 16rpx 0 0; }
.cart-image { width: 160rpx; height: 160rpx; border-radius: 12rpx; margin-right: 20rpx; flex-shrink: 0; }
.cart-info { flex: 1; display: flex; flex-direction: column; justify-content: space-between; }
.cart-name { font-size: 28rpx; color: #333; }
.cart-spec { font-size: 24rpx; color: #999; background: #F5F5F5; padding: 4rpx 12rpx; border-radius: 4rpx; align-self: flex-start; }
.cart-bottom { display: flex; justify-content: space-between; align-items: center; }
.cart-price { font-size: 30rpx; color: #FF6034; font-weight: bold; }
.cart-qty { display: flex; align-items: center; }
.qty-btn { width: 48rpx; height: 48rpx; border: 1rpx solid #DDD; display: flex; align-items: center; justify-content: center; font-size: 28rpx; color: #666; }
.qty-num { width: 80rpx; text-align: center; font-size: 28rpx; color: #333; }

.cart-footer { position: fixed; bottom: 0; left: 0; right: 0; background: #FFF; display: flex; justify-content: space-between; align-items: center; padding: 20rpx 24rpx; box-shadow: 0 -4rpx 12rpx rgba(0,0,0,0.05); }
.footer-left { display: flex; align-items: center; font-size: 26rpx; color: #666; gap: 8rpx; }
.footer-right { display: flex; align-items: center; gap: 20rpx; }
.footer-total { font-size: 28rpx; color: #333; }
.total-price { font-size: 34rpx; color: #FF6034; font-weight: bold; }
</style>
