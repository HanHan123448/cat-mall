<template>
  <view class="address-list-page">
    <view v-if="addresses.length" class="addr-list">
      <view
        class="addr-card"
        v-for="item in addresses"
        :key="item.id"
        :class="{ selected: isSelectMode }"
        @click="onSelect(item)"
      >
        <view class="addr-top">
          <text class="addr-name">{{ item.receiverName }}</text>
          <text class="addr-phone">{{ item.phone }}</text>
          <text class="addr-default" v-if="item.isDefault === 1">默认</text>
        </view>
        <text class="addr-detail">{{ item.province }}{{ item.city }}{{ item.district }}{{ item.detail }}</text>
        <view class="addr-actions" v-if="!isSelectMode">
          <u-button size="mini" text="编辑" @click.stop="goEdit(item.id)" />
          <u-button size="mini" text="删除" type="warning" @click.stop="doDelete(item.id)" />
        </view>
      </view>
    </view>
    <EmptyState v-else text="暂无收货地址" icon="map" />

    <view class="add-btn">
      <u-button type="primary" text="新增地址" shape="circle" @click="goEdit(0)" />
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getAddressList, deleteAddress } from '../../api/user'
import { useUserStore } from '../../store/user'
import type { AddressVO } from '../../api/types'
import EmptyState from '../../components/EmptyState.vue'

const userStore = useUserStore()
const addresses = ref<AddressVO[]>([])
const isSelectMode = ref(false)

onMounted(() => {
  if (!userStore.isLogin) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    setTimeout(() => uni.navigateTo({ url: '/pages/login/login' }), 1000)
    return
  }
  const pages = getCurrentPages()
  const options = pages[pages.length - 1].$route?.query || pages[pages.length - 1].options || {}
  isSelectMode.value = options.select === 'true'
  loadAddresses()
})

async function loadAddresses() {
  try {
    addresses.value = await getAddressList()
  } catch {}
}

async function doDelete(id: number) {
  const res = await uni.showModal({ title: '提示', content: '确定删除该地址？' })
  if (!res.confirm) return
  await deleteAddress(id)
  addresses.value = addresses.value.filter(a => a.id !== id)
  uni.showToast({ title: '已删除', icon: 'success' })
}

function onSelect(item: AddressVO) {
  if (!isSelectMode.value) return
  uni.setStorageSync('selectedAddress', item)
  uni.$emit('addressSelected', item)
  uni.navigateBack()
}

function goEdit(id: number) {
  uni.navigateTo({ url: `/pages/address/edit?id=${id}` })
}
</script>

<style scoped>
.addr-list { padding: 16rpx 0; }
.addr-card { background: #FFF; margin: 0 24rpx 16rpx; border-radius: 16rpx; padding: 24rpx; }
.addr-top { display: flex; align-items: center; gap: 16rpx; margin-bottom: 12rpx; }
.addr-name { font-size: 30rpx; color: #333; font-weight: bold; }
.addr-phone { font-size: 26rpx; color: #666; }
.addr-default { font-size: 22rpx; color: #FF6034; border: 1rpx solid #FF6034; padding: 2rpx 12rpx; border-radius: 4rpx; }
.addr-detail { font-size: 26rpx; color: #666; line-height: 1.5; }
.addr-actions { display: flex; gap: 12rpx; justify-content: flex-end; margin-top: 16rpx; padding-top: 16rpx; border-top: 1rpx solid #F5F5F5; }

.add-btn { padding: 24rpx; }
</style>
