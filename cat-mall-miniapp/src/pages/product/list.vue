<template>
  <view class="product-list-page">
    <!-- Search header -->
    <view class="search-header">
      <u-search placeholder="搜索商品" v-model="keyword" @search="onSearch" @custom="onSearch" />
    </view>

    <!-- Sort bar -->
    <view class="sort-bar">
      <view class="sort-item" :class="{ active: sortType === 'default' }" @click="setSort('default')">综合</view>
      <view class="sort-item" :class="{ active: sortType === 'sales' }" @click="setSort('sales')">销量</view>
      <view class="sort-item" :class="{ active: sortType === 'price_asc' || sortType === 'price_desc' }" @click="togglePriceSort">
        价格
        <text v-if="sortType === 'price_asc'">↑</text>
        <text v-else-if="sortType === 'price_desc'">↓</text>
      </view>
    </view>

    <!-- Product grid -->
    <view class="product-grid" v-if="products.length">
      <view class="product-card" v-for="item in products" :key="item.id" @click="goDetail(item.id)">
        <image :src="getImageUrl(item.mainImage)" mode="aspectFill" class="product-image" />
        <text class="product-name text-ellipsis-2">{{ item.name }}</text>
        <view class="product-footer">
          <view class="price-row">
            <text class="price">¥{{ item.price }}</text>
            <text class="sales">已售{{ item.sales }}</text>
          </view>
        </view>
      </view>
    </view>

    <EmptyState v-else-if="!loading" text="暂无商品" />

    <view class="load-more" v-if="hasMore && products.length">
      <u-loadmore status="loading" />
    </view>
    <view v-if="loading" class="load-more"><PageLoading /></view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { onReachBottom } from '@dcloudio/uni-app'
import { getProducts } from '../../api/product'
import { getImageUrl } from '../../utils/image'
import type { ProductVO } from '../../api/types'
import EmptyState from '../../components/EmptyState.vue'
import PageLoading from '../../components/PageLoading.vue'

const keyword = ref('')
const sortType = ref('default')
const categoryId = ref<number>(0)
const brandId = ref<number>(0)
const products = ref<ProductVO[]>([])
const page = ref(1)
const hasMore = ref(true)
const loading = ref(false)

onMounted(() => {
  const pages = getCurrentPages()
  const options = pages[pages.length - 1].$route?.query || pages[pages.length - 1].options || {}
  if (options.keyword) keyword.value = options.keyword
  if (options.categoryId) categoryId.value = Number(options.categoryId)
  if (options.brandId) brandId.value = Number(options.brandId)
  loadProducts()
})

onReachBottom(() => {
  if (hasMore.value && !loading.value) {
    page.value++
    loadProducts(true)
  }
})

function getSortParam(): string | undefined {
  switch (sortType.value) {
    case 'sales': return 'sales'
    case 'price_asc': return 'price_asc'
    case 'price_desc': return 'price_desc'
    default: return undefined
  }
}

async function loadProducts(append = false) {
  loading.value = true
  try {
    const res = await getProducts({
      page: page.value,
      pageSize: 10,
      keyword: keyword.value || undefined,
      categoryId: categoryId.value || undefined,
      brandId: brandId.value || undefined,
      sort: getSortParam()
    })
    if (append) {
      products.value.push(...res.records)
    } else {
      products.value = res.records
    }
    hasMore.value = products.value.length < res.total
  } catch {
    // ignore
  } finally {
    loading.value = false
  }
}

function onSearch() {
  page.value = 1
  loadProducts()
}

function setSort(type: string) {
  sortType.value = type
  page.value = 1
  loadProducts()
}

function togglePriceSort() {
  sortType.value = sortType.value === 'price_asc' ? 'price_desc' : 'price_asc'
  page.value = 1
  loadProducts()
}

function goDetail(id: number) {
  uni.navigateTo({ url: `/pages/product/detail?id=${id}` })
}
</script>

<style scoped>
.search-header { padding: 16rpx 24rpx; background: #FFF; }
.sort-bar { display: flex; background: #FFF; padding: 0 24rpx; border-bottom: 1rpx solid #EEE; }
.sort-item { flex: 1; text-align: center; padding: 20rpx 0; font-size: 26rpx; color: #666; }
.sort-item.active { color: #FF6034; font-weight: bold; }

.product-grid { display: flex; flex-wrap: wrap; padding: 16rpx; }
.product-card { width: calc(50% - 16rpx); margin: 0 8rpx 16rpx; background: #FFF; border-radius: 16rpx; overflow: hidden; }
.product-image { width: 100%; height: 340rpx; }
.product-name { font-size: 26rpx; color: #333; padding: 12rpx 16rpx 0; }
.product-footer { padding: 12rpx 16rpx 16rpx; }
.price-row { display: flex; justify-content: space-between; align-items: baseline; }
.price { font-size: 32rpx; color: #FF6034; font-weight: bold; }
.sales { font-size: 22rpx; color: #999; }

.load-more { padding: 20rpx; text-align: center; }
</style>
