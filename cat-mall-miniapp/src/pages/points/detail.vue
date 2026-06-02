<template>
  <view class="points-detail-page" v-if="product.id">
    <image :src="getImageUrl(product.productImage)" mode="aspectFill" class="detail-image" />

    <view class="section">
      <text class="product-name">{{ product.productName }}</text>
      <view class="price-row">
        <text class="points-price">{{ product.pointsPrice }}积分</text>
        <text class="cash-price" v-if="product.cashPrice > 0">+ ¥{{ product.cashPrice }}</text>
        <text class="ori-price" v-if="product.price > 0">原价 ¥{{ product.price }}</text>
      </view>
      <text class="stock-info">库存：{{ product.stock }} | 已兑换：{{ product.exchangeCount }}</text>
    </view>

    <view class="section">
      <text class="section-title">收货地址</text>
      <view class="address-card" @click="goAddresses">
        <template v-if="selectedAddress">
          <text class="addr-line">{{ selectedAddress.receiverName }} {{ selectedAddress.phone }}</text>
          <text class="addr-line">{{ selectedAddress.province }}{{ selectedAddress.city }}{{ selectedAddress.district }}{{ selectedAddress.detail }}</text>
        </template>
        <text v-else class="no-addr">请选择收货地址</text>
        <u-icon name="arrow-right" size="16" color="#999" />
      </view>
    </view>

    <view class="submit-btn">
      <u-button type="primary" text="立即兑换" shape="circle" @click="doExchange" :loading="exchanging" />
    </view>
  </view>
  <PageLoading v-else />
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getPointsProductDetail, exchangePointsProduct } from '../../api/points'
import { getAddressList } from '../../api/user'
import { getImageUrl } from '../../utils/image'
import { useUserStore } from '../../store/user'
import type { PointsProductVO, AddressVO } from '../../api/types'
import PageLoading from '../../components/PageLoading.vue'

const userStore = useUserStore()
const product = ref<PointsProductVO>({} as PointsProductVO)
const selectedAddress = ref<AddressVO | null>(null)
const exchanging = ref(false)

onMounted(async () => {
  if (!userStore.isLogin) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    setTimeout(() => uni.navigateTo({ url: '/pages/login/login' }), 1000)
    return
  }
  const pages = getCurrentPages()
  const options = pages[pages.length - 1].$route?.query || pages[pages.length - 1].options || {}
  const id = Number(options.id)
  if (!id) return

  try {
    product.value = await getPointsProductDetail(id)
    const addrs = await getAddressList()
    selectedAddress.value = addrs.find(a => a.isDefault === 1) || addrs[0] || null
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

async function doExchange() {
  if (!userStore.isLogin) {
    uni.navigateTo({ url: '/pages/login/login' })
    return
  }
  if (!selectedAddress.value) {
    uni.showToast({ title: '请选择收货地址', icon: 'none' })
    return
  }
  if (userStore.profile && userStore.profile.points < product.value.pointsPrice) {
    uni.showToast({ title: '积分不足', icon: 'none' })
    return
  }

  exchanging.value = true
  try {
    await exchangePointsProduct(product.value.id, selectedAddress.value.id, 1)
    await userStore.fetchProfile()
    uni.showToast({ title: '兑换成功', icon: 'success', duration: 2000 })
    setTimeout(() => uni.navigateBack(), 2000)
  } catch (err: any) {
    uni.showToast({ title: err.message || '兑换失败', icon: 'none' })
  } finally {
    exchanging.value = false
  }
}
</script>

<style scoped>
.detail-image { width: 100%; height: 600rpx; }
.section { background: #FFF; margin: 16rpx 24rpx; border-radius: 16rpx; padding: 24rpx; }
.product-name { font-size: 32rpx; color: #333; font-weight: bold; }
.price-row { display: flex; align-items: baseline; gap: 12rpx; margin-top: 16rpx; }
.points-price { font-size: 36rpx; color: #FF6034; font-weight: bold; }
.cash-price { font-size: 30rpx; color: #FF6034; }
.ori-price { font-size: 26rpx; color: #999; text-decoration: line-through; }
.stock-info { font-size: 24rpx; color: #999; margin-top: 8rpx; display: block; }

.section-title { font-size: 28rpx; color: #333; font-weight: bold; margin-bottom: 16rpx; }
.address-card { display: flex; justify-content: space-between; align-items: center; }
.addr-line { font-size: 26rpx; color: #666; display: block; line-height: 1.6; }
.no-addr { font-size: 26rpx; color: #999; }

.submit-btn { padding: 24rpx; }
</style>
