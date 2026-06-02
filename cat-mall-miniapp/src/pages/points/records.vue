<template>
  <view class="records-page">
    <view class="record-list" v-if="records.length">
      <view class="record-item" v-for="item in records" :key="item.id">
        <view class="record-left">
          <text class="record-title">{{ item.remark || getTypeText(item.type) }}</text>
          <text class="record-time">{{ item.createTime }}</text>
        </view>
        <text class="record-amount" :class="item.amount > 0 ? 'positive' : 'negative'">
          {{ item.amount > 0 ? '+' : '' }}{{ item.amount }}
        </text>
      </view>
    </view>
    <EmptyState v-else text="暂无积分记录" />
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getPointsRecords } from '../../api/points'
import type { PointsRecordVO } from '../../api/types'
import EmptyState from '../../components/EmptyState.vue'

const records = ref<PointsRecordVO[]>([])

function getTypeText(type: string): string {
  const map: Record<string, string> = {
    RECHARGE: '充值赠送',
    CHECKIN: '每日签到',
    EXCHANGE: '积分兑换',
    ORDER: '购物奖励',
    REFUND: '退款扣除',
    ADMIN: '系统调整'
  }
  return map[type] || type
}

onMounted(async () => {
  try {
    records.value = await getPointsRecords()
  } catch {
    uni.showToast({ title: '加载失败', icon: 'none' })
  }
})
</script>

<style scoped>
.records-page {
  min-height: 100vh;
  background: #F5F5F5;
  padding: 16rpx 24rpx;
}

.record-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #FFF;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 12rpx;
}

.record-title {
  font-size: 28rpx;
  color: #333;
  font-weight: 500;
  display: block;
}

.record-time {
  font-size: 24rpx;
  color: #999;
  margin-top: 6rpx;
  display: block;
}

.record-amount {
  font-size: 32rpx;
  font-weight: bold;
}

.record-amount.positive {
  color: #FF6034;
}

.record-amount.negative {
  color: #999;
}
</style>
