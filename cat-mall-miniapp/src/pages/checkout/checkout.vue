<template>
  <view class="checkout-page">
    <!-- Address -->
    <view class="address-card" @click="goAddresses">
      <template v-if="selectedAddress">
        <view class="addr-top">
          <text class="addr-name">{{ selectedAddress.receiverName }}</text>
          <text class="addr-phone">{{ selectedAddress.phone }}</text>
        </view>
        <text class="addr-detail">{{ selectedAddress.province }}{{ selectedAddress.city }}{{ selectedAddress.district }}{{ selectedAddress.detail }}</text>
      </template>
      <template v-else>
        <text class="no-addr">请选择收货地址</text>
      </template>
      <u-icon name="arrow-right" size="18" color="#999" />
    </view>

    <!-- Order items -->
    <view class="section">
      <view class="order-item" v-for="item in orderItems" :key="item.skuId">
        <image :src="getImageUrl(item.productImage || '')" mode="aspectFill" class="item-image" />
        <view class="item-info">
          <text class="item-name text-ellipsis-2">{{ item.productName }}</text>
          <text class="item-spec" v-if="item.skuSpec">{{ item.skuSpec }}</text>
        </view>
        <view class="item-right">
          <text class="item-price">¥{{ item.price }}</text>
          <text class="item-qty">x{{ item.quantity }}</text>
        </view>
      </view>
    </view>

    <!-- Payment method -->
    <view class="section">
      <view class="pay-method">
        <text>余额支付</text>
        <text class="balance">余额：¥{{ profile?.balance?.toFixed(2) || '0.00' }}</text>
      </view>
      <view class="pay-input">
        <text>使用余额</text>
        <u-input v-model="balancePay" type="number" placeholder="输入金额" :disabled="!profile?.balance" />
      </view>
      <text class="pay-hint">剩余 ¥{{ wechatPay.toFixed(2) }} 将通过微信支付</text>
    </view>

    <!-- Price summary -->
    <view class="section">
      <view class="info-row">
        <text>商品合计</text>
        <text>¥{{ totalAmount.toFixed(2) }}</text>
      </view>
      <view class="info-row total-row">
        <text>实付款</text>
        <text class="total-price">¥{{ totalAmount.toFixed(2) }}</text>
      </view>
    </view>

    <!-- Remark -->
    <view class="section">
      <u-input v-model="remark" placeholder="订单备注（选填）" />
    </view>

    <!-- Submit -->
    <view class="submit-bar">
      <view class="submit-left">
        <text>合计：</text>
        <text class="submit-price">¥{{ totalAmount.toFixed(2) }}</text>
      </view>
      <u-button type="primary" text="提交订单" shape="circle" @click="submitOrder" :loading="submitting" />
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getAddressList } from '../../api/user'
import { createOrder } from '../../api/order'
import { createPayment } from '../../api/payment'
import { getImageUrl } from '../../utils/image'
import { useUserStore } from '../../store/user'
import type { AddressVO } from '../../api/types'

interface CheckoutItem {
  productId: number
  skuId: number
  quantity: number
  productName?: string
  productImage?: string
  skuSpec?: string
  price?: number
}

const userStore = useUserStore()
const profile = computed(() => userStore.profile)

const addresses = ref<AddressVO[]>([])
const selectedAddress = ref<AddressVO | null>(null)
const orderItems = ref<CheckoutItem[]>([])
const balancePay = ref('0')
const remark = ref('')
const submitting = ref(false)
const existingOrderId = ref(0)
const cartItemsData = ref('')

const totalAmount = computed(() => {
  return orderItems.value.reduce((sum, item) => sum + (item.price || 0) * item.quantity, 0)
})

const wechatPay = computed(() => {
  const bp = parseFloat(balancePay.value) || 0
  return Math.max(0, totalAmount.value - bp)
})

onMounted(async () => {
  if (!userStore.isLogin) {
    uni.navigateTo({ url: '/pages/login/login' })
    return
  }

  const pages = getCurrentPages()
  const options = pages[pages.length - 1].$route?.query || pages[pages.length - 1].options || {}

  if (options.cartItems) {
    try {
      orderItems.value = JSON.parse(decodeURIComponent(options.cartItems))
    } catch {}
  } else if (options.orderId) {
    existingOrderId.value = Number(options.orderId)
  }

  try {
    addresses.value = await getAddressList()
    selectedAddress.value = addresses.value.find(a => a.isDefault === 1) || addresses.value[0] || null
  } catch {}
})

onShow(async () => {
  const saved = uni.getStorageSync('selectedAddress')
  if (saved) {
    selectedAddress.value = saved
    uni.removeStorageSync('selectedAddress')
  }
})

function goAddresses() {
  uni.navigateTo({ url: '/pages/address/list?select=true' })
}

async function submitOrder() {
  if (!selectedAddress.value) {
    uni.showToast({ title: '请选择收货地址', icon: 'none' })
    return
  }
  if (!orderItems.value.length) {
    uni.showToast({ title: '商品列表为空', icon: 'none' })
    return
  }

  submitting.value = true
  try {
    const order = await createOrder({
      addressId: selectedAddress.value.id,
      items: orderItems.value.map(i => ({ productId: i.productId, skuId: i.skuId, quantity: i.quantity })),
      remark: remark.value
    })

    const bp = parseFloat(balancePay.value) || 0
    try {
      const payment = await createPayment(order.id, bp)

      if (payment.payMethod === 'balance') {
        // Fully paid by balance
        uni.showToast({ title: '下单成功', icon: 'success' })
        setTimeout(() => {
          uni.switchTab({ url: '/pages/member/member' })
        }, 1500)
      } else {
        // Wechat or combo payment needed — navigate to order detail for payment
        uni.showToast({ title: '订单已生成，请完成支付', icon: 'none' })
        setTimeout(() => {
          uni.navigateTo({ url: `/pages/order/detail?id=${order.id}` })
        }, 1500)
      }
    } catch (err: any) {
      uni.showToast({ title: err.message || '支付失败，订单已生成请稍后支付', icon: 'none' })
      setTimeout(() => {
        uni.navigateTo({ url: `/pages/order/detail?id=${order.id}` })
      }, 1500)
    }
  } catch (err: any) {
    uni.showToast({ title: err.message || '下单失败', icon: 'none' })
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.address-card { background: #FFF; margin: 16rpx 24rpx; border-radius: 16rpx; padding: 24rpx; display: flex; justify-content: space-between; align-items: center; }
.addr-top { display: flex; gap: 16rpx; margin-bottom: 8rpx; }
.addr-name { font-size: 30rpx; color: #333; font-weight: bold; }
.addr-phone { font-size: 26rpx; color: #666; }
.addr-detail { font-size: 26rpx; color: #666; }
.no-addr { font-size: 28rpx; color: #999; }

.section { background: #FFF; margin: 16rpx 24rpx; border-radius: 16rpx; padding: 24rpx; }

.order-item { display: flex; padding: 12rpx 0; }
.order-item + .order-item { border-top: 1rpx solid #F5F5F5; }
.item-image { width: 120rpx; height: 120rpx; border-radius: 8rpx; margin-right: 16rpx; flex-shrink: 0; }
.item-info { flex: 1; }
.item-name { font-size: 28rpx; color: #333; }
.item-spec { font-size: 24rpx; color: #999; }
.item-right { display: flex; flex-direction: column; align-items: flex-end; justify-content: center; }
.item-price { font-size: 28rpx; color: #FF6034; font-weight: bold; }
.item-qty { font-size: 24rpx; color: #999; }

.pay-method { display: flex; justify-content: space-between; font-size: 28rpx; color: #333; margin-bottom: 16rpx; }
.balance { font-size: 26rpx; color: #FF6034; }
.pay-input { display: flex; align-items: center; gap: 16rpx; font-size: 28rpx; color: #333; }
.pay-hint { font-size: 24rpx; color: #999; margin-top: 12rpx; display: block; }

.info-row { display: flex; justify-content: space-between; padding: 12rpx 0; font-size: 28rpx; color: #333; }
.info-row + .info-row { border-top: 1rpx solid #F5F5F5; }
.total-row { font-weight: bold; }
.total-price { color: #FF6034; font-size: 34rpx; }

.submit-bar { position: fixed; bottom: 0; left: 0; right: 0; background: #FFF; display: flex; justify-content: space-between; align-items: center; padding: 16rpx 24rpx; box-shadow: 0 -4rpx 12rpx rgba(0,0,0,0.05); }
.submit-price { font-size: 36rpx; color: #FF6034; font-weight: bold; }
</style>
