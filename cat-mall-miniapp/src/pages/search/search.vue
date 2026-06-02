<template>
  <view class="search-page">
    <view class="search-bar">
      <u-search placeholder="搜索商品" v-model="keyword" @search="doSearch" @custom="doSearch" :show-action="false" focus />
    </view>

    <view class="search-result" v-if="searched">
      <view v-if="products.length" class="product-grid">
        <view class="product-card" v-for="item in products" :key="item.id" @click="goDetail(item.id)">
          <image :src="getImageUrl(item.mainImage)" mode="aspectFill" class="product-image" />
          <text class="product-name text-ellipsis-2">{{ item.name }}</text>
          <view class="price-row">
            <text class="price">¥{{ item.price }}</text>
            <text class="sales">已售{{ item.sales }}</text>
          </view>
        </view>
      </view>
      <EmptyState v-else text="没有找到相关商品" />
    </view>

    <view class="hot-search" v-else>
      <text class="hot-title">热门搜索</text>
      <view class="hot-tags">
        <text class="hot-tag" v-for="tag in hotTags" :key="tag" @click="keyword = tag; doSearch()">{{ tag }}</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { getProducts } from '../../api/product'
import { getImageUrl } from '../../utils/image'
import type { ProductVO } from '../../api/types'
import EmptyState from '../../components/EmptyState.vue'

const keyword = ref('')
const products = ref<ProductVO[]>([])
const searched = ref(false)
const hotTags = ['猫粮', '猫砂', '猫零食', '猫玩具', '猫窝', '猫抓板']

async function doSearch() {
  if (!keyword.value.trim()) return
  searched.value = true
  try {
    const res = await getProducts({ keyword: keyword.value, pageSize: 20 })
    products.value = res.records
  } catch {}
}

function goDetail(id: number) {
  uni.navigateTo({ url: `/pages/product/detail?id=${id}` })
}
</script>

<style scoped>
.search-bar { padding: 16rpx 24rpx; background: #FFF; }

.product-grid { display: flex; flex-wrap: wrap; padding: 16rpx; }
.product-card { width: calc(50% - 16rpx); margin: 0 8rpx 16rpx; background: #FFF; border-radius: 16rpx; overflow: hidden; }
.product-image { width: 100%; height: 340rpx; }
.product-name { font-size: 26rpx; color: #333; padding: 12rpx 16rpx 0; }
.price-row { display: flex; justify-content: space-between; align-items: baseline; padding: 12rpx 16rpx 16rpx; }
.price { font-size: 32rpx; color: #FF6034; font-weight: bold; }
.sales { font-size: 22rpx; color: #999; }

.hot-search { padding: 32rpx 24rpx; }
.hot-title { font-size: 30rpx; color: #333; font-weight: bold; }
.hot-tags { display: flex; flex-wrap: wrap; gap: 16rpx; margin-top: 24rpx; }
.hot-tag { padding: 12rpx 28rpx; background: #F5F5F5; border-radius: 32rpx; font-size: 26rpx; color: #666; }
</style>
