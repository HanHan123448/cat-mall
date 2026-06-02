<script setup lang="ts">
import { onLaunch } from '@dcloudio/uni-app'
import { useUserStore } from './store/user'

onLaunch(() => {
  const userStore = useUserStore()
  userStore.initFromCache()
})
</script>

<style lang="scss">
@import 'uview-plus/index.scss';

page {
  background-color: #F5F5F5;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  font-size: 28rpx;
  color: #333333;
}

.flex-center { display: flex; align-items: center; justify-content: center; }
.flex-between { display: flex; align-items: center; justify-content: space-between; }
.text-primary { color: #FF6034; }
.text-secondary { color: #666666; }
.text-light { color: #999999; }
.text-ellipsis { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.text-ellipsis-2 { overflow: hidden; text-overflow: ellipsis; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; }
.bg-white { background-color: #FFFFFF; }
.radius-md { border-radius: 16rpx; }
.mt-md { margin-top: 24rpx; }
.p-md { padding: 24rpx; }

/* Product card (shared pattern) */
.product-card {
  background: #FFFFFF;
  border-radius: 16rpx;
  overflow: hidden;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.04);
}
.product-card:active { transform: scale(0.98); }
.product-card-image {
  width: 100%;
  height: 340rpx;
  display: block;
}
.product-card-body {
  padding: 16rpx 20rpx 20rpx;
}
.product-card-name {
  font-size: 26rpx;
  color: #333;
  line-height: 1.4;
}
.product-card-price {
  display: flex;
  align-items: baseline;
  margin-top: 8rpx;
}
.product-card-price-symbol {
  font-size: 22rpx;
  color: #FF6034;
  font-weight: bold;
}
.product-card-price-value {
  font-size: 32rpx;
  color: #FF6034;
  font-weight: bold;
}

/* Section header */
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
.section-bar-more {
  font-size: 24rpx;
  color: #999;
  display: flex;
  align-items: center;
}

/* Countdown */
.countdown-box {
  display: flex;
  align-items: center;
  gap: 4rpx;
}
.countdown-item {
  background: #333;
  color: #FFF;
  font-size: 20rpx;
  font-weight: bold;
  padding: 2rpx 8rpx;
  border-radius: 4rpx;
  min-width: 32rpx;
  text-align: center;
  line-height: 1.4;
}
.countdown-separator {
  font-size: 20rpx;
  color: #333;
  font-weight: bold;
}

/* Section block (white card) */
.section-block {
  background: #FFFFFF;
  margin: 0 24rpx 20rpx;
  border-radius: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.04);
  overflow: hidden;
}
</style>
