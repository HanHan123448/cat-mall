<template>
  <view class="checkin-page">
    <view class="checkin-header">
      <view class="header-bg" />
      <view class="header-content">
        <text class="days-label">已连续签到</text>
        <text class="days-value">{{ status.consecutiveDays || 0 }}</text>
        <text class="days-unit">天</text>
      </view>
    </view>

    <!-- Check-in button -->
    <view class="checkin-action">
      <view class="checkin-btn" :class="{ disabled: status.isCheckedIn }" @click="doCheckin">
        <text class="btn-text">{{ status.isCheckedIn ? '今日已签到' : '立即签到' }}</text>
        <text class="btn-points" v-if="!status.isCheckedIn">+{{ status.todayPoints || 10 }}积分</text>
      </view>
    </view>

    <!-- Check-in rewards -->
    <view class="section">
      <view class="section-title">连续签到奖励</view>
      <view class="reward-grid">
        <view
          class="reward-item"
          v-for="(item, idx) in rewardList"
          :key="idx"
          :class="{ earned: status.consecutiveDays > idx, today: status.consecutiveDays === idx + 1 && status.isCheckedIn }"
        >
          <text class="reward-day">Day {{ idx + 1 }}</text>
          <text class="reward-points">{{ item }}积分</text>
        </view>
      </view>
    </view>

    <!-- Points info -->
    <view class="section" v-if="status.pointsEarned">
      <view class="info-row">
        <text>今日获得积分</text>
        <text class="text-primary">+{{ status.pointsEarned }}</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getCheckinStatus, checkin } from '../../api/user'
import { useUserStore } from '../../store/user'
import type { CheckinVO } from '../../api/types'

const userStore = useUserStore()

const status = ref<CheckinVO>({
  isCheckedIn: false,
  consecutiveDays: 0,
  todayPoints: 10,
  checkinDate: '',
  pointsEarned: 0
})

const rewardList = [5, 10, 15, 20, 25, 30, 50]

onMounted(async () => {
  if (!userStore.isLogin) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    setTimeout(() => uni.navigateTo({ url: '/pages/login/login' }), 1000)
    return
  }
  try {
    status.value = await getCheckinStatus()
  } catch {}
})

async function doCheckin() {
  if (status.value.isCheckedIn) {
    uni.showToast({ title: '今日已签到', icon: 'none' })
    return
  }
  try {
    const result = await checkin()
    status.value = result
    await userStore.fetchProfile()
    uni.showToast({ title: `签到成功，获得${result.pointsEarned}积分`, icon: 'success' })
  } catch (err: any) {
    uni.showToast({ title: err.message || '签到失败', icon: 'none' })
  }
}
</script>

<style scoped>
.checkin-header { position: relative; overflow: hidden; }
.header-bg { position: absolute; top: 0; left: 0; right: 0; height: 300rpx; background: linear-gradient(135deg, #FF6034, #FF8A6A); }
.header-content { position: relative; z-index: 1; display: flex; flex-direction: column; align-items: center; padding: 50rpx 0 40rpx; }
.days-label { font-size: 26rpx; color: rgba(255,255,255,0.8); }
.days-value { font-size: 96rpx; color: #FFFFFF; font-weight: bold; margin: 8rpx 0; }
.days-unit { font-size: 28rpx; color: rgba(255,255,255,0.7); }

.checkin-action { display: flex; justify-content: center; margin: -40rpx auto 24rpx; position: relative; z-index: 2; }
.checkin-btn { width: 260rpx; height: 260rpx; border-radius: 50%; background: linear-gradient(135deg, #FF6034, #FF8A6A); display: flex; flex-direction: column; align-items: center; justify-content: center; box-shadow: 0 8rpx 32rpx rgba(255, 96, 52, 0.3); }
.checkin-btn.disabled { background: #CCCCCC; box-shadow: none; }
.btn-text { font-size: 32rpx; color: #FFF; font-weight: bold; }
.btn-points { font-size: 24rpx; color: rgba(255,255,255,0.8); margin-top: 6rpx; }

.section { background: #FFF; margin: 16rpx 24rpx; border-radius: 16rpx; padding: 24rpx; }
.section-title { font-size: 30rpx; font-weight: bold; color: #333; margin-bottom: 20rpx; }
.reward-grid { display: flex; flex-wrap: wrap; gap: 12rpx; }
.reward-item { width: calc(25% - 9rpx); padding: 16rpx 0; border-radius: 12rpx; background: #F5F5F5; text-align: center; }
.reward-item.earned { background: #FFF5F2; }
.reward-item.today { background: #FF6034; }
.reward-item.today .reward-day, .reward-item.today .reward-points { color: #FFF; }
.reward-day { font-size: 22rpx; color: #666; display: block; }
.reward-points { font-size: 26rpx; color: #333; font-weight: bold; display: block; margin-top: 4rpx; }
.reward-item.earned .reward-day { color: #FF6034; }
.reward-item.earned .reward-points { color: #FF6034; }

.info-row { display: flex; justify-content: space-between; font-size: 28rpx; color: #333; }
</style>
