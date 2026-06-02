<template>
  <view class="login-page">
    <view class="login-header">
      <image src="/static/images/tabbar/home.png" mode="aspectFit" class="logo" />
      <text class="app-name">猫猫商城</text>
      <text class="app-desc">为猫咪提供最好的商品</text>
    </view>

    <!-- WeChat Mini-Program login -->
    <!-- #ifdef MP-WEIXIN -->
    <view class="login-form">
      <view class="form-title">微信授权登录</view>
      <view class="wx-login-desc">授权登录后即可使用全部功能</view>
      <button class="wx-login-btn" @click="doWxLogin" :loading="loading" :disabled="loading">
        <u-icon name="weixin-fill" size="36" color="#FFFFFF" />
        <text>微信一键登录</text>
      </button>
      <text class="login-tip">点击登录即表示同意《用户协议》和《隐私政策》</text>
    </view>
    <!-- #endif -->

    <!-- Dev login fallback (H5 / non-WeChat) -->
    <!-- #ifndef MP-WEIXIN -->
    <view class="login-form">
      <view class="form-title">开发环境登录</view>
      <view class="form-item">
        <text class="form-label">用户ID</text>
        <u-input v-model="userId" placeholder="请输入用户ID（默认：1）" type="number" />
      </view>
      <u-button type="primary" text="一键登录" shape="circle" @click="doDevLogin" :loading="loading" />
      <text class="login-tip">开发环境使用模拟登录，生产环境将使用微信授权</text>
    </view>
    <!-- #endif -->
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useUserStore } from '../../store/user'
import { useCartStore } from '../../store/cart'

const userStore = useUserStore()
const cartStore = useCartStore()
const userId = ref('1')
const loading = ref(false)

async function doWxLogin() {
  loading.value = true
  try {
    const res = await uni.login({ provider: 'weixin' })
    if (!res.code) {
      uni.showToast({ title: '获取微信授权失败', icon: 'none' })
      return
    }
    await userStore.loginByCode(res.code)
    uni.showToast({ title: '登录成功', icon: 'success' })
    cartStore.fetchCart()
    setTimeout(() => {
      const pages = getCurrentPages()
      if (pages.length > 1) {
        uni.navigateBack()
      } else {
        uni.switchTab({ url: '/pages/index/index' })
      }
    }, 1000)
  } catch (err: any) {
    uni.showToast({ title: err.message || '登录失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

async function doDevLogin() {
  if (!userId.value) {
    uni.showToast({ title: '请输入用户ID', icon: 'none' })
    return
  }
  loading.value = true
  try {
    await userStore.loginByDev(Number(userId.value))
    uni.showToast({ title: '登录成功', icon: 'success' })
    cartStore.fetchCart()
    setTimeout(() => {
      const pages = getCurrentPages()
      if (pages.length > 1) {
        uni.navigateBack()
      } else {
        uni.switchTab({ url: '/pages/index/index' })
      }
    }, 1000)
  } catch (err: any) {
    uni.showToast({ title: err.message || '登录失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #FF6034 0%, #FFFFFF 50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 120rpx;
}
.login-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 60rpx;
}
.logo { width: 160rpx; height: 160rpx; border-radius: 50%; border: 6rpx solid rgba(255,255,255,0.5); }
.app-name { font-size: 40rpx; color: #FFFFFF; font-weight: bold; margin-top: 16rpx; }
.app-desc { font-size: 26rpx; color: rgba(255,255,255,0.8); margin-top: 8rpx; }

.login-form { width: 630rpx; background: #FFF; border-radius: 24rpx; padding: 48rpx 40rpx; box-shadow: 0 8rpx 32rpx rgba(0,0,0,0.1); }
.form-title { font-size: 32rpx; color: #333; font-weight: bold; text-align: center; margin-bottom: 32rpx; }
.form-item { margin-bottom: 32rpx; }
.form-label { font-size: 28rpx; color: #333; margin-bottom: 12rpx; display: block; }
.login-tip { font-size: 22rpx; color: #999; text-align: center; margin-top: 20rpx; display: block; }

/* WeChat login */
.wx-login-desc { font-size: 26rpx; color: #999; text-align: center; margin-bottom: 40rpx; }
.wx-login-btn {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  height: 88rpx;
  background: linear-gradient(135deg, #07C160, #06AD56);
  border-radius: 44rpx;
  border: none;
  font-size: 32rpx;
  color: #FFFFFF;
  font-weight: bold;
}
.wx-login-btn::after { border: none; }
</style>
