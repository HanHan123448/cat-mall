<template>
  <view class="favorites-page">
    <view v-if="favorites.length" class="fav-list">
      <view class="fav-item" v-for="item in favorites" :key="item.id">
        <image :src="getImageUrl(item.productImage)" mode="aspectFill" class="fav-image" @click="goDetail(item.productId)" />
        <view class="fav-info" @click="goDetail(item.productId)">
          <text class="fav-name text-ellipsis-2">{{ item.productName }}</text>
          <text class="fav-price">¥{{ item.price }}</text>
        </view>
        <view class="fav-delete" @click="doRemove(item.productId)">
          <u-icon name="close" size="16" color="#999" />
        </view>
      </view>
    </view>
    <EmptyState v-else text="暂无收藏" icon="heart" />
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getFavorites, removeFavorite } from '../../api/user'
import { useUserStore } from '../../store/user'
import { getImageUrl } from '../../utils/image'
import type { FavoriteVO } from '../../api/types'
import EmptyState from '../../components/EmptyState.vue'

const userStore = useUserStore()
const favorites = ref<FavoriteVO[]>([])

onMounted(async () => {
  if (!userStore.isLogin) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    setTimeout(() => uni.navigateTo({ url: '/pages/login/login' }), 1000)
    return
  }
  try {
    favorites.value = await getFavorites()
  } catch {}
})

async function doRemove(productId: number) {
  await removeFavorite(productId)
  favorites.value = favorites.value.filter(f => f.productId !== productId)
  uni.showToast({ title: '已取消收藏', icon: 'none' })
}

function goDetail(productId: number) {
  uni.navigateTo({ url: `/pages/product/detail?id=${productId}` })
}
</script>

<style scoped>
.fav-list { background: #FFF; }
.fav-item { display: flex; padding: 20rpx 24rpx; border-bottom: 1rpx solid #F5F5F5; align-items: center; }
.fav-image { width: 160rpx; height: 160rpx; border-radius: 12rpx; margin-right: 20rpx; flex-shrink: 0; }
.fav-info { flex: 1; }
.fav-name { font-size: 28rpx; color: #333; }
.fav-price { font-size: 30rpx; color: #FF6034; font-weight: bold; margin-top: 8rpx; display: block; }
.fav-delete { padding: 10rpx; }
</style>
