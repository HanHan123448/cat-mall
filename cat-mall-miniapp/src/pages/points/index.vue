<template>
  <view class="points-page">
    <!-- Enhanced gradient header -->
    <view class="points-header">
      <view class="header-bg" />
      <view class="header-decor decor-1" />
      <view class="header-decor decor-2" />

      <view class="header-content">
        <text class="points-label">我的积分</text>
        <text class="points-value">{{ userStore.profile?.points || 0 }}</text>
        <text class="points-total">累计获得：{{ userStore.profile?.totalPointsEarned || 0 }}</text>

        <!-- Glass checkin card -->
        <view class="checkin-card" @click="handleCheckin">
          <view class="checkin-card-left">
            <text class="checkin-card-title">{{ checkinStatus.isCheckedIn ? '今日已签到' : '每日签到' }}</text>
            <text class="checkin-card-sub" v-if="!checkinStatus.isCheckedIn">
              连续{{ checkinStatus.consecutiveDays }}天，签到领积分
            </text>
            <text class="checkin-card-sub" v-else>
              已连续{{ checkinStatus.consecutiveDays }}天签到
            </text>
          </view>
          <view class="checkin-card-right">
            <view class="checkin-btn" :class="{ checked: checkinStatus.isCheckedIn }">
              <u-icon v-if="checkinStatus.isCheckedIn" name="checkmark-circle" size="24" color="#FFF" />
              <text>{{ checkinStatus.isCheckedIn ? '已签到' : '签到领积分' }}</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- Quick actions -->
    <view class="quick-actions">
      <view class="quick-action-item" @click="goRecords">
        <view class="qa-icon-wrap">
          <u-icon name="list" size="32" color="#FF6034" />
        </view>
        <text class="quick-action-text">兑换记录</text>
      </view>
      <view class="quick-action-divider" />
      <view class="quick-action-item" @click="goCheckinPage">
        <view class="qa-icon-wrap">
          <u-icon name="calendar" size="32" color="#FF6034" />
        </view>
        <text class="quick-action-text">签到详情</text>
      </view>
      <view class="quick-action-divider" />
      <view class="quick-action-item" @click="goMall">
        <view class="qa-icon-wrap">
          <u-icon name="shopping-cart" size="32" color="#FF6034" />
        </view>
        <text class="quick-action-text">逛商城</text>
      </view>
    </view>

    <!-- Title -->
    <view class="section-bar">
      <text class="section-bar-title">积分兑换</text>
    </view>

    <!-- Products grid -->
    <view class="product-grid" v-if="products.length">
      <view class="points-product-card" v-for="item in products" :key="item.id" @click="goDetail(item.id)">
        <view class="ppc-image-wrap">
          <image :src="getImageUrl(item.productImage)" mode="aspectFill" class="ppc-image" />
        </view>
        <view class="ppc-body">
          <text class="ppc-name text-ellipsis-2">{{ item.productName }}</text>
          <view class="ppc-bottom">
            <view class="ppc-price">
              <text class="ppc-points">{{ item.pointsPrice }}</text>
              <text class="ppc-points-unit">积分</text>
              <text class="ppc-cash" v-if="item.cashPrice > 0">+¥{{ item.cashPrice }}</text>
            </view>
            <view class="ppc-exchange-btn">兑换</view>
          </view>
        </view>
      </view>
    </view>

    <EmptyState v-else text="暂无积分商品" />

    <view class="load-more" v-if="hasMore">
      <u-loadmore status="loading" @click="loadMore" />
    </view>
  </view>

</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getPointsProducts } from '../../api/points'
import { useUserStore } from '../../store/user'
import { getCheckinStatus, checkin } from '../../api/user'
import { getImageUrl } from '../../utils/image'
import type { PointsProductVO, CheckinVO } from '../../api/types'
import EmptyState from '../../components/EmptyState.vue'



const userStore = useUserStore()
const products = ref<PointsProductVO[]>([])
const page = ref(1)
const hasMore = ref(true)
const checkinStatus = ref<CheckinVO>({
  isCheckedIn: false,
  consecutiveDays: 0,
  todayPoints: 10,
  checkinDate: '',
  pointsEarned: 0
})

async function loadCheckinStatus() {
  if (!userStore.isLogin) return
  try {
    checkinStatus.value = await getCheckinStatus()
  } catch {}
}

async function handleCheckin() {
  if (!userStore.isLogin) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    setTimeout(() => uni.navigateTo({ url: '/pages/login/login' }), 1000)
    return
  }
  if (checkinStatus.value.isCheckedIn) {
    uni.showToast({ title: '今日已签到', icon: 'none' })
    return
  }
  try {
    const result = await checkin()
    checkinStatus.value = result
    await userStore.fetchProfile()
    uni.showToast({ title: `签到成功，获得${result.pointsEarned}积分`, icon: 'success' })
  } catch {}
}

onMounted(() => {
  if (userStore.isLogin) {
    userStore.fetchProfile()
    loadCheckinStatus()
  }
  loadProducts()
})

onShow(() => {
  if (userStore.isLogin) {
    userStore.fetchProfile()
    loadCheckinStatus()
  }
})

async function loadProducts(reset = false) {
  if (reset) { page.value = 1; products.value = [] }
  try {
    const res = await getPointsProducts(page.value, 10)
    if (reset) {
      products.value = res.records
    } else {
      products.value.push(...res.records)
    }
    hasMore.value = products.value.length < res.total
  } catch {}
}

function loadMore() {
  page.value++
  loadProducts()
}

function goDetail(id: number) {
  uni.navigateTo({ url: `/pages/points/detail?id=${id}` })
}

function goRecords() {
  if (!userStore.isLogin) {
    uni.navigateTo({ url: '/pages/login/login' })
    return
  }
  uni.navigateTo({ url: '/pages/points/records' })
}

function goCheckinPage() {
  uni.navigateTo({ url: '/pages/checkin/checkin' })
}

function goMall() {
  uni.switchTab({ url: '/pages/index/index' })
}
</script>

<style scoped>
.points-page {
  background: #F5F5F5;
  min-height: 100vh;
  padding-bottom: 40rpx;
}

/* Header */
.points-header {
  position: relative;
  overflow: hidden;
  padding-bottom: 40rpx;
}
.header-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 380rpx;
  background: linear-gradient(135deg, #FF6034 0%, #FF8A6A 100%);
  border-radius: 0 0 40rpx 40rpx;
}
.header-decor {
  position: absolute;
  border-radius: 50%;
  background: rgba(255,255,255,0.08);
}
.decor-1 {
  width: 200rpx;
  height: 200rpx;
  top: -60rpx;
  right: -40rpx;
}
.decor-2 {
  width: 120rpx;
  height: 120rpx;
  bottom: 50rpx;
  left: -30rpx;
}

.header-content {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 50rpx 32rpx 0;
}
.points-label {
  font-size: 26rpx;
  color: rgba(255,255,255,0.85);
}
.points-value {
  font-size: 80rpx;
  color: #FFFFFF;
  font-weight: bold;
  line-height: 1.2;
  margin: 4rpx 0;
}
.points-total {
  font-size: 24rpx;
  color: rgba(255,255,255,0.7);
}

/* Glass checkin card */
.checkin-card {
  width: 100%;
  margin-top: 28rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: rgba(255,255,255,0.15);
  backdrop-filter: blur(10px);
  border: 1rpx solid rgba(255,255,255,0.25);
  border-radius: 20rpx;
  padding: 20rpx 24rpx;
  box-sizing: border-box;
}
.checkin-card-left {
  flex: 1;
}
.checkin-card-title {
  font-size: 28rpx;
  color: #FFFFFF;
  font-weight: 600;
  display: block;
}
.checkin-card-sub {
  font-size: 22rpx;
  color: rgba(255,255,255,0.8);
  margin-top: 4rpx;
  display: block;
}
.checkin-btn {
  display: flex;
  align-items: center;
  gap: 6rpx;
  padding: 12rpx 28rpx;
  border-radius: 32rpx;
  background: #FFFFFF;
  font-size: 24rpx;
  color: #FF6034;
  font-weight: bold;
}
.checkin-btn.checked {
  background: rgba(255,255,255,0.3);
  color: #FFFFFF;
}

/* Quick actions */
.quick-actions {
  display: flex;
  margin: -20rpx 24rpx 16rpx;
  position: relative;
  z-index: 2;
  background: #FFF;
  border-radius: 20rpx;
  box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.06);
  padding: 8rpx 0;
}
.quick-action-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20rpx 0;
  gap: 10rpx;
}
.qa-icon-wrap {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  background: #FFF5F2;
  display: flex;
  align-items: center;
  justify-content: center;
}
.quick-action-text {
  font-size: 24rpx;
  color: #333;
}
.quick-action-divider {
  width: 1rpx;
  height: 60rpx;
  background: #F0F0F0;
  align-self: center;
}

/* Section bar */
.section-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 24rpx 16rpx;
}
.section-bar-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #333;
  position: relative;
  padding-left: 16rpx;
}
.section-bar-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 6rpx;
  height: 28rpx;
  background: linear-gradient(180deg, #FF6034, #FF8A6A);
  border-radius: 3rpx;
}

/* Product grid */
.product-grid {
  display: flex;
  flex-wrap: wrap;
  padding: 0 16rpx 20rpx;
}
.points-product-card {
  width: calc(50% - 12rpx);
  margin: 0 6rpx 16rpx;
  background: #FFF;
  border-radius: 16rpx;
  overflow: hidden;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.04);
}
.points-product-card:active {
  transform: scale(0.98);
}
.ppc-image-wrap {
  width: 100%;
  height: 340rpx;
  overflow: hidden;
}
.ppc-image {
  width: 100%;
  height: 100%;
}
.ppc-body {
  padding: 12rpx 16rpx 16rpx;
}
.ppc-name {
  font-size: 26rpx;
  color: #333;
  line-height: 1.4;
}
.ppc-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10rpx;
}
.ppc-price {
  display: flex;
  align-items: baseline;
  gap: 2rpx;
}
.ppc-points {
  font-size: 30rpx;
  color: #FF6034;
  font-weight: bold;
}
.ppc-points-unit {
  font-size: 22rpx;
  color: #FF6034;
  margin-right: 6rpx;
}
.ppc-cash {
  font-size: 22rpx;
  color: #FF6034;
}
.ppc-exchange-btn {
  padding: 8rpx 20rpx;
  background: linear-gradient(135deg, #FF6034, #FF8A6A);
  color: #FFF;
  font-size: 22rpx;
  border-radius: 24rpx;
  font-weight: 500;
}

.load-more {
  padding: 20rpx;
  text-align: center;
}
</style>
