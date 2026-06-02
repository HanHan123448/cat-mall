<template>
  <view class="home-page">
    <!-- 1. City selector -->
    <view class="city-bar">
      <view class="city-selector">
        <u-icon name="map-pin" size="24" color="#FF6034" />
        <text class="city-name">{{ cityName }}</text>
      </view>
    </view>

    <!-- 2. Search bar -->
    <view class="search-row" @click="goSearch">
      <view class="search-fake">
        <u-icon name="search" size="28" color="#999" />
        <text class="search-hint">搜索猫粮、猫砂、玩具...</text>
      </view>
    </view>

    <!-- 3. Banner swiper -->
    <swiper v-if="banners.length" class="banner-swiper" indicator-dots autoplay circular :interval="3000" indicator-active-color="#FF6034">
      <swiper-item v-for="item in banners" :key="item.id" @click="onBannerClick(item)">
        <image :src="getImageUrl(item.image)" mode="aspectFill" class="banner-image" />
      </swiper-item>
    </swiper>

    <!-- 4. Category icon navigation -->
    <view class="category-nav">
      <view class="category-nav-item" v-for="(cat, idx) in displayCategories" :key="cat.id" @click="goCategory(cat.id)">
        <view class="cat-icon-wrap">
          <image v-if="cat.icon" :src="getImageUrl(cat.icon)" mode="aspectFit" class="cat-nav-icon" />
          <u-icon v-else :name="catIcons[idx]" size="40" color="#FF6034" />
        </view>
        <text class="cat-nav-name">{{ cat.name }}</text>
      </view>
    </view>

    <!-- 5. Notice strip -->
    <view class="notice-strip" v-if="announcements.length" @click="showAnnouncements = true">
      <u-icon name="volume" size="26" color="#FF6034" />
      <text class="notice-text text-ellipsis">{{ announcements[0].title }}</text>
      <u-icon name="arrow-right" size="20" color="#CCC" />
    </view>

    <!-- 6. Flash sale / seckill section -->
    <view class="section-block seckill-section" v-if="seckillProducts.length">
      <view class="seckill-header">
        <view class="seckill-header-left">
          <text class="seckill-title">限时秒杀</text>
          <view class="countdown-box">
            <text class="countdown-label">距结束</text>
            <view class="countdown-item">{{ countdown.hours }}</view>
            <text class="countdown-separator">:</text>
            <view class="countdown-item">{{ countdown.minutes }}</view>
            <text class="countdown-separator">:</text>
            <view class="countdown-item">{{ countdown.seconds }}</view>
          </view>
        </view>
        <text class="section-bar-more" @click="goSeckillList">更多
          <u-icon name="arrow-right" size="20" color="#999" />
        </text>
      </view>
      <scroll-view scroll-x class="seckill-scroll">
        <view class="seckill-card" v-for="item in seckillProducts" :key="item.id" @click="goDetail(item.id)">
          <image :src="getImageUrl(item.mainImage)" mode="aspectFill" class="seckill-image" />
          <view class="seckill-info">
            <text class="seckill-name text-ellipsis">{{ item.name }}</text>
            <view class="seckill-price-row">
              <text class="seckill-price">¥{{ item.seckillPrice }}</text>
              <text class="seckill-original">¥{{ item.price }}</text>
            </view>
            <view class="seckill-progress">
              <view class="progress-bar">
                <view class="progress-fill" :style="{ width: (Math.min((item.sales / (item.stock + item.sales)) * 100, 90)) + '%' }" />
              </view>
              <text class="progress-text">已抢{{ Math.min(Math.round((item.sales / (item.stock + item.sales)) * 100), 90) }}%</text>
            </view>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- 7. Activity banner -->
    <view class="activity-banner" v-if="banners.length > 1" @click="onBannerClick(banners[1])">
      <image :src="getImageUrl(banners[1].image)" mode="aspectFill" class="activity-image" />
    </view>

    <!-- 8. Hot products -->
    <view class="section-block" v-if="hotProducts.length">
      <view class="section-bar">
        <text class="section-bar-title">爆款推荐</text>
        <text class="section-bar-more" @click="goProductList">更多
          <u-icon name="arrow-right" size="20" color="#999" />
        </text>
      </view>
      <scroll-view scroll-x class="product-scroll">
        <view class="hot-card" v-for="item in hotProducts" :key="item.id" @click="goDetail(item.id)">
          <image :src="getImageUrl(item.mainImage)" mode="aspectFill" class="hot-card-image" />
          <view class="hot-card-body">
            <text class="hot-card-name text-ellipsis-2">{{ item.name }}</text>
            <view class="hot-card-price">
              <text class="price-sym">¥</text>
              <text class="price-val">{{ item.price }}</text>
            </view>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- 9. New products -->
    <view class="section-block" v-if="newProducts.length">
      <view class="section-bar">
        <text class="section-bar-title">新品上市</text>
        <text class="section-bar-more" @click="goNewList">更多
          <u-icon name="arrow-right" size="20" color="#999" />
        </text>
      </view>
      <scroll-view scroll-x class="product-scroll">
        <view class="hot-card" v-for="item in newProducts" :key="item.id" @click="goDetail(item.id)">
          <image :src="getImageUrl(item.mainImage)" mode="aspectFill" class="hot-card-image" />
          <view class="hot-card-body">
            <text class="hot-card-name text-ellipsis-2">{{ item.name }}</text>
            <view class="hot-card-price">
              <text class="price-sym">¥</text>
              <text class="price-val">{{ item.price }}</text>
            </view>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- 10. Guess you like (2-col grid) -->
    <view class="section-block" v-if="recommendProducts.length">
      <view class="section-bar">
        <text class="section-bar-title">猜你喜欢</text>
      </view>
      <view class="recommend-grid">
        <view class="product-card" v-for="item in recommendProducts" :key="item.id" @click="goDetail(item.id)">
          <image :src="getImageUrl(item.mainImage)" mode="aspectFill" class="product-card-image" />
          <view class="product-card-body">
            <text class="product-card-name text-ellipsis-2">{{ item.name }}</text>
            <view class="product-card-price">
              <text class="product-card-price-symbol">¥</text>
              <text class="product-card-price-value">{{ item.price }}</text>
            </view>
            <text class="product-sales">已售{{ item.sales }}</text>
          </view>
        </view>
      </view>
      <view class="load-recommend" v-if="recommendHasMore" @click="loadMoreRecommend">
        <u-loadmore status="loading" />
      </view>
    </view>

    <!-- Announcement popup -->
    <u-popup :show="showAnnouncements" mode="bottom" @close="showAnnouncements = false" round>
      <view class="announce-popup">
        <view class="announce-title">商城公告</view>
        <scroll-view scroll-y class="announce-list">
          <view class="announce-item" v-for="item in announcements" :key="item.id">
            <text class="announce-item-title">{{ item.title }}</text>
            <text class="announce-item-content">{{ item.content }}</text>
          </view>
        </scroll-view>
      </view>
    </u-popup>
  </view>

</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { onShow, onReachBottom } from '@dcloudio/uni-app'
import { getBanners, getHotProducts, getNewProducts, getCategories, getAnnouncements, getSeckillProducts, getRecommendProducts } from '../../api/product'
import { getImageUrl } from '../../utils/image'

import type { BannerVO, ProductVO, CategoryVO, AnnouncementVO } from '../../api/types'

const banners = ref<BannerVO[]>([])
const hotProducts = ref<ProductVO[]>([])
const newProducts = ref<ProductVO[]>([])
const categories = ref<CategoryVO[]>([])
const announcements = ref<AnnouncementVO[]>([])
const seckillProducts = ref<ProductVO[]>([])
const recommendProducts = ref<ProductVO[]>([])
const recommendPage = ref(1)
const recommendHasMore = ref(true)
const showAnnouncements = ref(false)
const cityName = ref('定位中...')

const catIcons = ['shopping-cart', 'star', 'gift', 'heart', 'tags']

const displayCategories = ref<CategoryVO[]>([])

const countdown = reactive({ hours: '00', minutes: '00', seconds: '00' })
let countdownTimer: ReturnType<typeof setInterval> | null = null

function startCountdown() {
  if (!seckillProducts.value.length) return
  const endTimes = seckillProducts.value
    .map(p => p.seckillEndTime ? new Date(p.seckillEndTime).getTime() : 0)
    .filter(Boolean)
  if (!endTimes.length) return
  const endTime = Math.max(...endTimes)

  function tick() {
    const diff = endTime - Date.now()
    if (diff <= 0) {
      countdown.hours = '00'; countdown.minutes = '00'; countdown.seconds = '00'
      if (countdownTimer) { clearInterval(countdownTimer); countdownTimer = null }
      return
    }
    const h = Math.floor(diff / 3600000)
    const m = Math.floor((diff % 3600000) / 60000)
    const s = Math.floor((diff % 60000) / 1000)
    countdown.hours = String(h).padStart(2, '0')
    countdown.minutes = String(m).padStart(2, '0')
    countdown.seconds = String(s).padStart(2, '0')
  }
  tick()
  countdownTimer = setInterval(tick, 1000)
}

async function locateCity() {
  // #ifdef MP-WEIXIN
  try {
    const loc = await uni.getLocation({ type: 'gcj02' }) as any
    if (loc.latitude && loc.longitude) {
      const res = await uni.request({
        url: `https://nominatim.openstreetmap.org/reverse?format=json&lat=${loc.latitude}&lon=${loc.longitude}&accept-language=zh`,
        method: 'GET',
        timeout: 5000
      })
      const data = res.data as any
      if (data?.address) {
        const addr = data.address
        cityName.value = addr.city || addr.town || addr.county || addr.state || '已定位'
        return
      }
    }
  } catch {}
  // #endif
  // #ifdef H5
  try {
    const res = await uni.request({
      url: 'https://ipapi.co/json/',
      method: 'GET',
      timeout: 5000
    })
    const data = res.data as any
    if (data?.city) {
      cityName.value = data.city
      return
    }
  } catch {}
  // #endif
  cityName.value = '哈尔滨'
}

async function loadHomeData() {
  locateCity()
  try {
    const [b, h, n, c, a, s, r] = await Promise.all([
      getBanners(), getHotProducts(), getNewProducts(),
      getCategories(), getAnnouncements(),
      getSeckillProducts(),
      getRecommendProducts(1, 6)
    ])
    banners.value = b || []
    hotProducts.value = h || []
    newProducts.value = n || []
    categories.value = c || []
    announcements.value = a || []
    seckillProducts.value = (s as any)?.records || []
    recommendProducts.value = (r as any)?.records || []
    recommendPage.value = 1
    recommendHasMore.value = recommendProducts.value.length < ((r as any)?.total || 0)
    displayCategories.value = (c || []).slice(0, 5)
    startCountdown()
  } catch {}
}

async function loadMoreRecommend() {
  try {
    const r = await getRecommendProducts(recommendPage.value + 1, 6)
    const records = (r as any)?.records || []
    recommendProducts.value.push(...records)
    recommendPage.value++
    recommendHasMore.value = recommendProducts.value.length < ((r as any)?.total || 0)
  } catch {}
}

onMounted(() => { loadHomeData() })
onShow(() => { loadHomeData() })
onReachBottom(() => {
  if (recommendHasMore.value) loadMoreRecommend()
})
onUnmounted(() => {
  if (countdownTimer) { clearInterval(countdownTimer); countdownTimer = null }
})

function goSearch() { uni.navigateTo({ url: '/pages/search/search' }) }
function goDetail(id: number) { uni.navigateTo({ url: `/pages/product/detail?id=${id}` }) }
function goProductList() { uni.navigateTo({ url: '/pages/product/list' }) }
function goNewList() { uni.navigateTo({ url: '/pages/product/list?sort=new' }) }
function goSeckillList() { uni.navigateTo({ url: '/pages/product/list?seckill=1' }) }
function goCategory(id: number) {
  uni.setStorageSync('selectedCategoryId', id)
  uni.switchTab({ url: '/pages/category/category' })
}
function onBannerClick(item: BannerVO) {
  if (item.linkType === 'page' && item.linkValue) {
    uni.navigateTo({ url: item.linkValue })
  }
}
</script>

<style scoped>
.home-page {
  background: #F5F5F5;
  padding-bottom: 20rpx;
}

/* City bar */
.city-bar {
  padding: 10rpx 24rpx 0;
  background: #FFF;
}
.city-selector {
  display: inline-flex;
  align-items: center;
  gap: 6rpx;
  padding: 6rpx 16rpx;
  background: #FFF5F2;
  border-radius: 20rpx;
}
.city-name {
  font-size: 24rpx;
  color: #FF6034;
  font-weight: 500;
}

/* Search */
.search-row {
  padding: 12rpx 24rpx 16rpx;
  background: #FFF;
}
.search-fake {
  display: flex;
  align-items: center;
  height: 64rpx;
  background: #F5F5F5;
  border-radius: 32rpx;
  padding: 0 24rpx;
  gap: 12rpx;
}
.search-hint {
  font-size: 26rpx;
  color: #999;
}

/* Banner */
.banner-swiper {
  width: calc(100% - 48rpx);
  margin: 0 24rpx;
  height: 320rpx;
  border-radius: 16rpx;
  overflow: hidden;
}
.banner-image {
  width: 100%;
  height: 100%;
  border-radius: 16rpx;
}

/* Category nav */
.category-nav {
  display: flex;
  justify-content: space-around;
  background: #FFF;
  padding: 20rpx 16rpx;
  margin: 16rpx 24rpx;
  border-radius: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.04);
}
.category-nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
}
.cat-icon-wrap {
  width: 88rpx;
  height: 88rpx;
  border-radius: 50%;
  background: #FFF5F2;
  display: flex;
  align-items: center;
  justify-content: center;
}
.cat-nav-icon {
  width: 48rpx;
  height: 48rpx;
  border-radius: 50%;
}
.cat-nav-name {
  font-size: 22rpx;
  color: #333;
}

/* Notice strip */
.notice-strip {
  display: flex;
  align-items: center;
  margin: 0 24rpx 16rpx;
  padding: 14rpx 20rpx;
  background: #FFF;
  border-radius: 12rpx;
  gap: 12rpx;
  box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.04);
}
.notice-text {
  font-size: 24rpx;
  color: #666;
  flex: 1;
}

/* Seckill */
.seckill-section {
  margin: 0 24rpx 20rpx;
}
.seckill-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx 24rpx 12rpx;
  background: linear-gradient(135deg, #FFF5F2, #FFF0EC);
}
.seckill-header-left {
  display: flex;
  align-items: center;
  gap: 16rpx;
}
.seckill-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #FF6034;
}
.countdown-label {
  font-size: 20rpx;
  color: #999;
  margin-right: 4rpx;
}
.seckill-scroll {
  white-space: nowrap;
  padding: 16rpx 24rpx 20rpx;
}
.seckill-card {
  display: inline-block;
  width: 260rpx;
  margin-right: 16rpx;
  background: #FFF;
  border-radius: 12rpx;
  border: 1rpx solid #F0F0F0;
  overflow: hidden;
  vertical-align: top;
}
.seckill-card:last-child {
  margin-right: 0;
}
.seckill-image {
  width: 260rpx;
  height: 260rpx;
}
.seckill-info {
  padding: 12rpx 16rpx;
}
.seckill-name {
  font-size: 24rpx;
  color: #333;
}
.seckill-price-row {
  display: flex;
  align-items: baseline;
  gap: 8rpx;
  margin-top: 6rpx;
}
.seckill-price {
  font-size: 30rpx;
  color: #FF6034;
  font-weight: bold;
}
.seckill-original {
  font-size: 20rpx;
  color: #999;
  text-decoration: line-through;
}
.seckill-progress {
  display: flex;
  align-items: center;
  gap: 8rpx;
  margin-top: 8rpx;
}
.progress-bar {
  flex: 1;
  height: 8rpx;
  background: #FEE;
  border-radius: 4rpx;
  overflow: hidden;
}
.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #FF6034, #FF8A6A);
  border-radius: 4rpx;
  transition: width 0.3s;
}
.progress-text {
  font-size: 18rpx;
  color: #FF6034;
  white-space: nowrap;
}
.seckill-more {
  font-size: 24rpx;
  color: #999;
}

/* Activity banner */
.activity-banner {
  margin: 0 24rpx 20rpx;
  border-radius: 16rpx;
  overflow: hidden;
  height: 160rpx;
}
.activity-image {
  width: 100%;
  height: 100%;
}

/* Horizontal product scroll */
.product-scroll {
  white-space: nowrap;
  padding: 0 24rpx 20rpx;
}
.hot-card {
  display: inline-block;
  width: 240rpx;
  margin-right: 16rpx;
  vertical-align: top;
}
.hot-card:last-child {
  margin-right: 0;
}
.hot-card-image {
  width: 240rpx;
  height: 240rpx;
  border-radius: 12rpx;
}
.hot-card-body {
  padding-top: 10rpx;
}
.hot-card-name {
  font-size: 24rpx;
  color: #333;
  width: 240rpx;
  line-height: 1.4;
}
.hot-card-price {
  margin-top: 6rpx;
}
.price-sym {
  font-size: 20rpx;
  color: #FF6034;
  font-weight: bold;
}
.price-val {
  font-size: 30rpx;
  color: #FF6034;
  font-weight: bold;
}

/* Recommend grid */
.recommend-grid {
  display: flex;
  flex-wrap: wrap;
  padding: 0 16rpx 16rpx;
}
.recommend-grid .product-card {
  width: calc(50% - 12rpx);
  margin: 0 6rpx 12rpx;
}
.product-sales {
  font-size: 20rpx;
  color: #999;
  margin-top: 4rpx;
  display: block;
}
.load-recommend {
  padding: 16rpx;
  text-align: center;
}

/* Announce popup */
.announce-popup { padding: 32rpx; max-height: 600rpx; }
.announce-title { font-size: 32rpx; font-weight: bold; text-align: center; margin-bottom: 24rpx; }
.announce-item { padding: 16rpx 0; border-bottom: 1px solid #EEE; }
.announce-item-title { font-size: 28rpx; color: #333; font-weight: bold; }
.announce-item-content { font-size: 26rpx; color: #666; margin-top: 8rpx; display: block; }
</style>
