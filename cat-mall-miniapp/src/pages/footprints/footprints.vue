<template>
  <view class="footprints-page">
    <view class="footprint-header" v-if="footprints.length">
      <text class="fp-count">共{{ footprints.length }}条足迹</text>
      <text class="fp-clear" @click="doClear">清空</text>
    </view>
    <view v-if="footprints.length" class="fp-list">
      <view class="fp-item" v-for="item in footprints" :key="item.id" @click="goDetail(item.productId)">
        <image :src="getImageUrl(item.productImage)" mode="aspectFill" class="fp-image" />
        <view class="fp-info">
          <text class="fp-name text-ellipsis-2">{{ item.productName }}</text>
          <text class="fp-price">¥{{ item.price }}</text>
          <text class="fp-time">{{ item.createTime }}</text>
        </view>
      </view>
    </view>
    <EmptyState v-else text="暂无足迹" icon="eye" />
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getFootprints, clearFootprints } from '../../api/user'
import { useUserStore } from '../../store/user'
import { getImageUrl } from '../../utils/image'
import type { FootprintVO } from '../../api/types'
import EmptyState from '../../components/EmptyState.vue'

const userStore = useUserStore()
const footprints = ref<FootprintVO[]>([])

onMounted(async () => {
  if (!userStore.isLogin) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    setTimeout(() => uni.navigateTo({ url: '/pages/login/login' }), 1000)
    return
  }
  try {
    footprints.value = await getFootprints()
  } catch {}
})

async function doClear() {
  const res = await uni.showModal({ title: '提示', content: '确定清空所有足迹？' })
  if (!res.confirm) return
  await clearFootprints()
  footprints.value = []
  uni.showToast({ title: '已清空', icon: 'success' })
}

function goDetail(productId: number) {
  uni.navigateTo({ url: `/pages/product/detail?id=${productId}` })
}
</script>

<style scoped>
.footprint-header { display: flex; justify-content: space-between; padding: 16rpx 24rpx; background: #FFF; border-bottom: 1rpx solid #EEE; }
.fp-count { font-size: 26rpx; color: #666; }
.fp-clear { font-size: 26rpx; color: #FF6034; }

.fp-list { background: #FFF; }
.fp-item { display: flex; padding: 20rpx 24rpx; border-bottom: 1rpx solid #F5F5F5; }
.fp-image { width: 160rpx; height: 160rpx; border-radius: 12rpx; margin-right: 20rpx; flex-shrink: 0; }
.fp-info { flex: 1; display: flex; flex-direction: column; justify-content: space-between; }
.fp-name { font-size: 28rpx; color: #333; }
.fp-price { font-size: 30rpx; color: #FF6034; font-weight: bold; }
.fp-time { font-size: 22rpx; color: #CCC; }
</style>
