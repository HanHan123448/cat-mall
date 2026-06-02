<template>
  <view class="order-list-page">
    <!-- Status tabs -->
    <u-tabs :list="statusTabs" :current="currentTab" @change="onTabChange" />

    <!-- Order list -->
    <view class="order-list" v-if="orders.length">
      <view class="order-card" v-for="order in orders" :key="order.id" @click="goDetail(order.id)">
        <view class="order-header">
          <text class="order-no">订单号：{{ order.orderNo }}</text>
          <text class="order-status" :style="{ color: statusColor(order.status) }">{{ order.statusName }}</text>
        </view>
        <view class="order-items">
          <view class="order-item" v-for="item in order.items" :key="item.id">
            <image :src="getImageUrl(item.productImage)" mode="aspectFill" class="item-image" />
            <view class="item-info">
              <text class="item-name text-ellipsis-2">{{ item.productName }}</text>
              <text class="item-spec" v-if="item.skuSpec">{{ item.skuSpec }}</text>
              <view class="item-bottom">
                <text class="item-price">¥{{ item.price }}</text>
                <text class="item-qty">x{{ item.quantity }}</text>
              </view>
            </view>
          </view>
        </view>
        <view class="order-footer">
          <text class="order-total">共{{ order.items?.length || 0 }}件 合计：¥{{ order.payAmount }}</text>
          <view class="order-actions">
            <u-button v-if="order.status === 0" type="primary" size="mini" text="去支付" @click.stop="goPay(order)" />
            <u-button v-if="order.status === 0" type="warning" size="mini" text="取消" @click.stop="doCancel(order)" />
            <u-button v-if="order.status === 2" type="primary" size="mini" text="确认收货" @click.stop="doReceive(order)" />
          </view>
        </view>
      </view>
    </view>

    <EmptyState v-else text="暂无订单" icon="order" />

    <view v-if="hasMore" class="load-more">
      <u-loadmore status="loading" />
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { onReachBottom } from '@dcloudio/uni-app'
import { getOrderList, cancelOrder, confirmReceive } from '../../api/order'
import { useUserStore } from '../../store/user'
import { getImageUrl } from '../../utils/image'
import type { OrderVO } from '../../api/types'
import EmptyState from '../../components/EmptyState.vue'

const userStore = useUserStore()
const currentTab = ref(-1)
const orders = ref<OrderVO[]>([])
const page = ref(1)
const hasMore = ref(true)

const statusTabs = [
  { name: '全部' },
  { name: '待付款' },
  { name: '待发货' },
  { name: '待收货' },
  { name: '已完成' }
]

// Maps tab index to backend OrderStatusEnum: 全部=null, 待付款=1, 待发货=2, 待收货=3, 已完成=5
const STATUS_MAP: (number | null)[] = [null, 1, 2, 3, 5]

onMounted(() => {
  if (!userStore.isLogin) {
    uni.navigateTo({ url: '/pages/login/login' })
    return
  }
  const pages = getCurrentPages()
  const options = pages[pages.length - 1].$route?.query || pages[pages.length - 1].options || {}
  if (options.status !== undefined) currentTab.value = Number(options.status) + 1
  loadOrders()
})

onReachBottom(() => {
  if (hasMore.value) { page.value++; loadOrders(true) }
})

function onTabChange(e: { index: number }) {
  currentTab.value = e.index
  page.value = 1
  loadOrders()
}

async function loadOrders(append = false) {
  const params: any = { page: page.value, pageSize: 10 }
  if (currentTab.value > 0) params.status = STATUS_MAP[currentTab.value]
  try {
    const res = await getOrderList(params)
    orders.value = append ? [...orders.value, ...res.records] : res.records
    hasMore.value = orders.value.length < res.total
  } catch {}
}

function statusColor(status: number): string {
  const colors = ['#FF6034', '#FF8A6A', '#FF8A6A', '#52C41A', '#999']
  return colors[status] || '#999'
}

function goDetail(id: number) {
  uni.navigateTo({ url: `/pages/order/detail?id=${id}` })
}

function goPay(order: OrderVO) {
  uni.navigateTo({ url: `/pages/checkout/checkout?orderId=${order.id}` })
}

async function doCancel(order: OrderVO) {
  const res = await uni.showModal({ title: '提示', content: '确定取消该订单吗？' })
  if (!res.confirm) return
  await cancelOrder(order.id)
  uni.showToast({ title: '已取消', icon: 'success' })
  page.value = 1
  loadOrders()
}

async function doReceive(order: OrderVO) {
  const res = await uni.showModal({ title: '提示', content: '确认已收到商品？' })
  if (!res.confirm) return
  await confirmReceive(order.id)
  uni.showToast({ title: '已确认收货', icon: 'success' })
  page.value = 1
  loadOrders()
}
</script>

<style scoped>
.order-card { background: #FFF; margin: 16rpx 24rpx; border-radius: 16rpx; padding: 24rpx; }
.order-header { display: flex; justify-content: space-between; margin-bottom: 16rpx; }
.order-no { font-size: 26rpx; color: #666; }
.order-status { font-size: 26rpx; font-weight: bold; }
.order-item { display: flex; padding: 16rpx 0; border-top: 1rpx solid #F5F5F5; }
.item-image { width: 120rpx; height: 120rpx; border-radius: 8rpx; margin-right: 16rpx; flex-shrink: 0; }
.item-info { flex: 1; display: flex; flex-direction: column; justify-content: space-between; }
.item-name { font-size: 28rpx; color: #333; }
.item-spec { font-size: 24rpx; color: #999; }
.item-bottom { display: flex; justify-content: space-between; }
.item-price { font-size: 28rpx; color: #FF6034; font-weight: bold; }
.item-qty { font-size: 24rpx; color: #999; }
.order-footer { display: flex; justify-content: space-between; align-items: center; margin-top: 16rpx; padding-top: 16rpx; border-top: 1rpx solid #F5F5F5; }
.order-total { font-size: 26rpx; color: #333; }
.order-actions { display: flex; gap: 12rpx; }

.load-more { padding: 20rpx; text-align: center; }
</style>
