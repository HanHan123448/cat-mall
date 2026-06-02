<template>
  <view class="category-page">
    <!-- Search bar -->
    <view class="cat-search-bar" @click="goSearch">
      <view class="cat-search-fake">
        <u-icon name="search" size="28" color="#999" />
        <text class="cat-search-hint">搜索商品</text>
      </view>
    </view>

    <view class="cat-container">
      <!-- Left sidebar -->
      <scroll-view scroll-y class="cat-sidebar">
        <view
          v-for="cat in categories"
          :key="cat.id"
          class="sidebar-item"
          :class="{ active: activeId === cat.id }"
          @click="selectCategory(cat.id)"
        >
          <view class="sidebar-icon" :class="{ 'icon-active': activeId === cat.id }">
            <image v-if="cat.icon" :src="getImageUrl(cat.icon)" mode="aspectFit" class="sidebar-cat-icon" />
            <u-icon v-else name="grid" size="32" :color="activeId === cat.id ? '#FF6034' : '#999'" />
          </view>
          <text class="sidebar-text">{{ cat.name }}</text>
        </view>
      </scroll-view>

      <!-- Right content -->
      <scroll-view scroll-y class="cat-content">
        <view class="sub-header" v-if="subCategories.length">
          <text class="sub-header-title">{{ activeCategoryName }}</text>
        </view>

        <view v-if="subCategories.length" class="sub-cat-grid">
          <view
            v-for="sub in subCategories"
            :key="sub.id"
            class="sub-cat-item"
            @click="goProductList(sub.id)"
          >
            <view class="sub-cat-icon-wrap">
              <image v-if="sub.icon" :src="getImageUrl(sub.icon)" mode="aspectFit" class="sub-cat-icon" />
              <u-icon v-else name="grid" size="44" color="#FF6034" />
            </view>
            <text class="sub-cat-name">{{ sub.name }}</text>
          </view>
        </view>

        <!-- Brand section -->
        <view class="brand-section" v-if="brands.length">
          <view class="brand-header">
            <text class="brand-title">推荐品牌</text>
          </view>
          <view class="brand-grid">
            <view
              v-for="brand in brands"
              :key="brand.id"
              class="brand-item"
              @click="goBrandProducts(brand.id)"
            >
              <image v-if="brand.logo" :src="getImageUrl(brand.logo)" mode="aspectFit" class="brand-logo" />
              <view v-else class="brand-logo-placeholder">
                <u-icon name="tags" size="28" color="#CCC" />
              </view>
              <view class="brand-info">
                <text class="brand-name">{{ brand.name }}</text>
                <text class="brand-sub" v-if="brand.description">{{ brand.description }}</text>
              </view>
            </view>
          </view>
        </view>

        <EmptyState v-if="!subCategories.length && !brands.length && activeId" text="该分类暂无子分类" />
      </scroll-view>
    </view>
  </view>

</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getCategories, getBrandsByCategory } from '../../api/product'
import { getImageUrl } from '../../utils/image'
import type { CategoryVO, BrandVO } from '../../api/types'
import EmptyState from '../../components/EmptyState.vue'



const categories = ref<CategoryVO[]>([])
const brands = ref<BrandVO[]>([])
const activeId = ref<number>(0)
const subCategories = ref<CategoryVO[]>([])

const activeCategoryName = computed(() => {
  const cat = categories.value.find(c => c.id === activeId.value)
  return cat?.name || ''
})

onMounted(async () => {
  try {
    const cats = await getCategories()
    categories.value = cats || []
    if (cats.length) {
      const savedId = uni.getStorageSync('selectedCategoryId')
      const targetId = savedId && cats.find(c => c.id === savedId) ? savedId : cats[0].id
      selectCategory(targetId)
      uni.removeStorageSync('selectedCategoryId')
    }
  } catch {}
})

onShow(() => {
  const savedId = uni.getStorageSync('selectedCategoryId')
  if (savedId && categories.value.length) {
    const cat = categories.value.find(c => c.id === savedId)
    if (cat) {
      selectCategory(savedId)
      uni.removeStorageSync('selectedCategoryId')
    }
  }
})

function selectCategory(id: number) {
  activeId.value = id
  const cat = categories.value.find(c => c.id === id)
  subCategories.value = cat?.children || []
  getBrandsByCategory(id).then(b => { brands.value = b || [] }).catch(() => {})
}

function goSearch() { uni.navigateTo({ url: '/pages/search/search' }) }
function goProductList(categoryId: number) {
  uni.navigateTo({ url: `/pages/product/list?categoryId=${categoryId}` })
}
function goBrandProducts(brandId: number) {
  uni.navigateTo({ url: `/pages/product/list?brandId=${brandId}` })
}
</script>

<style scoped>
.category-page {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #F5F5F5;
}

/* Search bar */
.cat-search-bar {
  padding: 16rpx 24rpx;
  background: #FFF;
}
.cat-search-fake {
  display: flex;
  align-items: center;
  height: 60rpx;
  background: #F5F5F5;
  border-radius: 30rpx;
  padding: 0 24rpx;
  gap: 12rpx;
}
.cat-search-hint {
  font-size: 26rpx;
  color: #999;
}

/* Container */
.cat-container {
  display: flex;
  flex: 1;
  overflow: hidden;
}

/* Left sidebar */
.cat-sidebar {
  width: 180rpx;
  background: #F8F8F8;
  height: 100%;
}
.sidebar-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24rpx 12rpx;
  gap: 8rpx;
  position: relative;
}
.sidebar-item.active {
  background: #FFFFFF;
}
.sidebar-item.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 6rpx;
  height: 36rpx;
  background: #FF6034;
  border-radius: 0 3rpx 3rpx 0;
}
.sidebar-icon {
  width: 60rpx;
  height: 60rpx;
  border-radius: 50%;
  background: #FFF;
  display: flex;
  align-items: center;
  justify-content: center;
}
.sidebar-icon.icon-active {
  background: #FFF5F2;
}
.sidebar-cat-icon {
  width: 36rpx;
  height: 36rpx;
  border-radius: 50%;
}
.sidebar-text {
  font-size: 22rpx;
  color: #666;
  text-align: center;
}
.sidebar-item.active .sidebar-text {
  color: #FF6034;
  font-weight: bold;
}

/* Right content */
.cat-content {
  flex: 1;
  background: #FFFFFF;
  padding: 20rpx 0;
  height: 100%;
}

/* Sub-category */
.sub-header {
  padding: 0 20rpx 16rpx;
}
.sub-header-title {
  font-size: 28rpx;
  font-weight: bold;
  color: #333;
  position: relative;
  padding-left: 16rpx;
}
.sub-header-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 6rpx;
  height: 24rpx;
  background: linear-gradient(180deg, #FF6034, #FF8A6A);
  border-radius: 3rpx;
}

.sub-cat-grid {
  display: flex;
  flex-wrap: wrap;
  padding: 0 8rpx;
}
.sub-cat-item {
  width: 33.33%;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20rpx 0;
}
.sub-cat-icon-wrap {
  width: 100rpx;
  height: 100rpx;
  border-radius: 50%;
  background: #FFF5F2;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 10rpx;
}
.sub-cat-icon {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
}
.sub-cat-name {
  font-size: 24rpx;
  color: #333;
}

/* Brand section */
.brand-section {
  margin-top: 32rpx;
  padding: 0 20rpx;
}
.brand-header {
  padding: 0 0 16rpx;
}
.brand-title {
  font-size: 28rpx;
  font-weight: bold;
  color: #333;
  position: relative;
  padding-left: 16rpx;
}
.brand-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 6rpx;
  height: 24rpx;
  background: linear-gradient(180deg, #FF6034, #FF8A6A);
  border-radius: 3rpx;
}
.brand-grid {
  display: flex;
  flex-wrap: wrap;
}
.brand-item {
  width: 50%;
  display: flex;
  align-items: center;
  padding: 12rpx 8rpx;
  gap: 12rpx;
}
.brand-logo {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  border: 1rpx solid #EEE;
  flex-shrink: 0;
}
.brand-logo-placeholder {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  background: #F5F5F5;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.brand-info {
  flex: 1;
  min-width: 0;
}
.brand-name {
  font-size: 26rpx;
  color: #333;
  font-weight: 500;
  display: block;
}
.brand-sub {
  font-size: 20rpx;
  color: #999;
  display: block;
  margin-top: 2rpx;
}
</style>
