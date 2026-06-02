<template>
  <view class="order-detail-page" v-if="order.orderNo">
    <!-- Status -->
    <view class="status-bar" :style="{ background: statusBgColor }">
      <text class="status-text">{{ order.statusName }}</text>
    </view>

    <!-- Items -->
    <view class="section">
      <view class="order-item" v-for="item in order.items" :key="item.id">
        <image :src="getImageUrl(item.productImage)" mode="aspectFill" class="item-image" />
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

    <!-- Price info -->
    <view class="section">
      <view class="info-row">
        <text>商品总价</text>
        <text>¥{{ order.totalAmount }}</text>
      </view>
      <view class="info-row">
        <text>运费</text>
        <text>¥{{ order.freight }}</text>
      </view>
      <view class="info-row" v-if="order.discountAmount > 0">
        <text>优惠</text>
        <text class="text-primary">-¥{{ order.discountAmount }}</text>
      </view>
      <view class="info-row" v-if="orderDetail.balancePay > 0">
        <text>余额支付</text>
        <text>¥{{ orderDetail.balancePay }}</text>
      </view>
      <view class="info-row" v-if="orderDetail.wechatPay > 0">
        <text>微信支付</text>
        <text>¥{{ orderDetail.wechatPay }}</text>
      </view>
      <view class="info-row total-row">
        <text>实付款</text>
        <text class="total-price">¥{{ order.payAmount }}</text>
      </view>
    </view>

    <!-- Order info -->
    <view class="section">
      <view class="info-row">
        <text>订单编号</text>
        <text class="copy-text">{{ order.orderNo }}</text>
      </view>
      <view class="info-row">
        <text>创建时间</text>
        <text>{{ order.createTime }}</text>
      </view>
      <view class="info-row" v-if="order.payTime">
        <text>支付时间</text>
        <text>{{ order.payTime }}</text>
      </view>
      <view class="info-row" v-if="orderDetail.addressSnapshot">
        <text>收货地址</text>
        <text class="copy-text">{{ orderDetail.addressSnapshot }}</text>
      </view>
      <view class="info-row" v-if="orderDetail.remark">
        <text>备注</text>
        <text>{{ orderDetail.remark }}</text>
      </view>
    </view>

    <!-- Bottom actions -->
    <view class="bottom-bar" v-if="order.status === 0">
      <u-button type="primary" text="去支付" shape="circle" @click="goPay" />
    </view>
    <view class="bottom-bar" v-if="order.status === 2">
      <u-button type="primary" text="确认收货" shape="circle" @click="doReceive" />
    </view>
    <view class="bottom-bar" v-if="order.status === 0">
      <u-button type="warning" text="取消订单" shape="circle" @click="doCancel" />
    </view>
  </view>

  <PageLoading v-else />
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getOrderDetail, cancelOrder, confirmReceive } from '../../api/order'
import { getPaymentStatus, paymentCallback } from '../../api/payment'
import { getImageUrl } from '../../utils/image'
import type { OrderDetailVO } from '../../api/types'
import PageLoading from '../../components/PageLoading.vue'

const order = ref<OrderDetailVO>({} as OrderDetailVO)
const orderDetail = ref<OrderDetailVO>({} as OrderDetailVO)

onMounted(async () => {
  const pages = getCurrentPages()
  const options = pages[pages.length - 1].$route?.query || pages[pages.length - 1].options || {}
  const id = Number(options.id)
  if (!id) return
  try {
    const detail = await getOrderDetail(id)
    order.value = detail
    orderDetail.value = detail
  } catch {}
})

const statusBgColor = 'linear-gradient(135deg, #FF6034, #FF8A6A)'

async function goPay() {
  try {
    const payment = await getPaymentStatus(order.value.id)
    if (payment && payment.paymentNo) {
      await paymentCallback(payment.paymentNo)
      uni.showToast({ title: '支付成功', icon: 'success' })
      setTimeout(() => {
        uni.redirectTo({ url: `/pages/order/detail?id=${order.value.id}` })
      }, 1000)
    }
  } catch (err: any) {
    uni.showToast({ title: err.message || '支付失败', icon: 'none' })
  }
}

async function doCancel() {
  const res = await uni.showModal({ title: '提示', content: '确定取消该订单吗？' })
  if (!res.confirm) return
  await cancelOrder(order.value.id)
  uni.showToast({ title: '已取消', icon: 'success' })
  setTimeout(() => uni.navigateBack(), 1500)
}

async function doReceive() {
  const res = await uni.showModal({ title: '提示', content: '确认已收到商品？' })
  if (!res.confirm) return
  await confirmReceive(order.value.id)
  uni.showToast({ title: '已确认收货', icon: 'success' })
  setTimeout(() => uni.navigateBack(), 1500)
}
</script>

<style scoped>
.status-bar { padding: 32rpx 24rpx; color: #FFF; }
.status-text { font-size: 34rpx; font-weight: bold; }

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

.info-row { display: flex; justify-content: space-between; padding: 12rpx 0; font-size: 26rpx; color: #333; }
.info-row + .info-row { border-top: 1rpx solid #F5F5F5; }
.total-row { font-size: 30rpx; font-weight: bold; }
.total-price { color: #FF6034; font-size: 34rpx; }
.copy-text { color: #666; font-size: 24rpx; max-width: 400rpx; text-align: right; }

.bottom-bar { display: flex; gap: 16rpx; padding: 20rpx 24rpx; justify-content: flex-end; }
</style>
