<template>
  <view class="member-page">
    <!-- User info -->
    <view class="member-header" v-if="userStore.isLogin && userStore.profile">
      <view class="header-bg" />
      <view class="header-content">
        <image :src="getImageUrl(userStore.profile?.avatar) || getImageUrl('/uploads/default-avatar.png')" mode="aspectFill" class="avatar" />
        <view class="user-info">
          <text class="nickname">{{ userStore.profile.nickname || '用户' + userStore.profile.id }}</text>
          <text class="level">VIP {{ userStore.profile.vipLevel }}</text>
        </view>
      </view>
      <view class="asset-row">
        <view class="asset-item" @click="goBalance">
          <text class="asset-value">{{ userStore.profile.balance.toFixed(2) }}</text>
          <text class="asset-label">余额</text>
        </view>
        <view class="asset-item" @click="goPoints">
          <text class="asset-value">{{ userStore.profile.points }}</text>
          <text class="asset-label">积分</text>
        </view>
        <view class="asset-item" @click="goCoupons">
          <text class="asset-value">0</text>
          <text class="asset-label">优惠券</text>
        </view>
      </view>
    </view>

    <view class="member-header" v-else>
      <view class="header-bg" />
      <view class="header-content login-tip" @click="goLogin">
        <u-icon name="account" size="60" color="#FFFFFF" />
        <text class="login-text">点击登录</text>
      </view>
    </view>

    <!-- Order section -->
    <view class="section">
      <view class="section-header">
        <text class="section-title">我的订单</text>
        <text class="section-more" @click="goOrders()">全部订单</text>
      </view>
      <view class="order-icons">
        <view class="order-icon-item" v-for="item in orderStatuses" :key="item.status" @click="goOrders(item.status)">
          <u-icon :name="item.icon" size="24" color="#666" />
          <text>{{ item.label }}</text>
        </view>
      </view>
    </view>

    <!-- Menu list -->
    <view class="section menu-section">
      <view class="menu-item" @click="goCheckin">
        <text class="menu-text">每日签到</text>
      </view>
      <view class="menu-item" @click="goFavorites">
        <text class="menu-text">我的收藏</text>
      </view>
      <view class="menu-item" @click="goFootprints">
        <text class="menu-text">我的足迹</text>
      </view>
      <view class="menu-item" @click="goAddresses">
        <text class="menu-text">收货地址</text>
      </view>
      <view class="menu-item" @click="goPointsRecords">
        <text class="menu-text">积分商城</text>
      </view>
    </view>

    <!-- Logout -->
    <view class="logout-btn" v-if="userStore.isLogin">
      <u-button type="error" text="退出登录" @click="doLogout" />
    </view>
  </view>

</template>

<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { useUserStore } from '../../store/user'
import { getImageUrl } from '../../utils/image'



const userStore = useUserStore()

onShow(() => {
  if (userStore.isLogin) userStore.fetchProfile()
})

const orderStatuses = [
  { status: 0, label: '待付款', icon: 'rmb-circle' },
  { status: 1, label: '待发货', icon: 'car' },
  { status: 2, label: '待收货', icon: 'order' },
  { status: 3, label: '已完成', icon: 'checkmark-circle' }
]

function goLogin() { uni.navigateTo({ url: '/pages/login/login' }) }
function goOrders(status?: number) {
  if (!userStore.isLogin) { goLogin(); return }
  const url = status !== undefined ? `/pages/order/list?status=${status}` : '/pages/order/list'
  uni.navigateTo({ url })
}
function goCheckin() { if (!userStore.isLogin) { goLogin(); return } uni.navigateTo({ url: '/pages/checkin/checkin' }) }
function goFavorites() { if (!userStore.isLogin) { goLogin(); return } uni.navigateTo({ url: '/pages/favorites/favorites' }) }
function goFootprints() { if (!userStore.isLogin) { goLogin(); return } uni.navigateTo({ url: '/pages/footprints/footprints' }) }
function goAddresses() { if (!userStore.isLogin) { goLogin(); return } uni.navigateTo({ url: '/pages/address/list' }) }
function goPointsRecords() { uni.switchTab({ url: '/pages/points/index' }) }
function goBalance() { if (!userStore.isLogin) { goLogin(); return } uni.navigateTo({ url: '/pages/points/records' }) }
function goPoints() { uni.switchTab({ url: '/pages/points/index' }) }
function goCoupons() { uni.showToast({ title: '暂无优惠券', icon: 'none' }) }
function doLogout() { userStore.logout() }
</script>

<style scoped>
.member-header { position: relative; overflow: hidden; }
.header-bg { position: absolute; top: 0; left: 0; right: 0; height: 300rpx; background: linear-gradient(135deg, #FF6034, #FF8A6A); }
.header-content { position: relative; z-index: 1; display: flex; align-items: center; padding: 40rpx 32rpx 0; }
.avatar { width: 120rpx; height: 120rpx; border-radius: 50%; border: 4rpx solid rgba(255,255,255,0.5); }
.user-info { margin-left: 24rpx; }
.nickname { font-size: 34rpx; color: #FFFFFF; font-weight: bold; }
.level { font-size: 24rpx; color: rgba(255,255,255,0.8); margin-top: 4rpx; display: block; }

.asset-row { position: relative; z-index: 1; display: flex; background: rgba(255,255,255,0.15); margin: 20rpx 32rpx 24rpx; border-radius: 16rpx; padding: 20rpx 0; }
.asset-item { flex: 1; display: flex; flex-direction: column; align-items: center; }
.asset-value { font-size: 32rpx; color: #FFFFFF; font-weight: bold; }
.asset-label { font-size: 24rpx; color: rgba(255,255,255,0.8); margin-top: 4rpx; }

.login-tip { flex-direction: column; align-items: center; padding: 60rpx 0 40rpx; }
.login-text { font-size: 28rpx; color: #FFFFFF; margin-top: 16rpx; }

.section { background: #FFFFFF; margin: 16rpx 24rpx; border-radius: 16rpx; padding: 24rpx; }
.section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20rpx; }
.section-title { font-size: 30rpx; font-weight: bold; color: #333; }
.section-more { font-size: 26rpx; color: #FF6034; }

.order-icons { display: flex; justify-content: space-around; }
.order-icon-item { display: flex; flex-direction: column; align-items: center; font-size: 24rpx; color: #666; gap: 8rpx; }

.logout-btn { margin: 32rpx 24rpx; }

.menu-section { padding: 0; }
.menu-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 28rpx 24rpx;
  border-bottom: 1rpx solid #F5F5F5;
}
.menu-item:last-child { border-bottom: none; }
.menu-text { font-size: 28rpx; color: #333; }
</style>
