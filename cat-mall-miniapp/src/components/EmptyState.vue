<template>
  <view class="empty-state">
    <u-icon :name="icon" size="100" color="#CCCCCC" />
    <text class="empty-text">{{ text }}</text>
    <u-button
      v-if="showBtn"
      type="primary"
      size="small"
      :text="btnText"
      @click="$emit('btnClick')"
    />
  </view>
</template>

<script setup lang="ts">
defineProps<{
  text?: string
  icon?: string
  showBtn?: boolean
  btnText?: string
}>()
defineEmits<{ btnClick: [] }>()
</script>

<style scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 60rpx;
}
.empty-text {
  color: #999999;
  font-size: 28rpx;
  margin-top: 24rpx;
  margin-bottom: 32rpx;
}
</style>
