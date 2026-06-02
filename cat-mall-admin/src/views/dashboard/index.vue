<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :xs="24" :sm="12" :lg="6" v-for="card in statsCards" :key="card.label">
        <el-card class="stats-card" shadow="hover">
          <div class="stats-content">
            <div class="stats-icon" :style="{ backgroundColor: card.bg }">
              <el-icon :size="32" color="#fff">
                <component :is="card.icon" />
              </el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-number">{{ card.value }}</div>
              <div class="stats-label">{{ card.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>最近订单</span>
              <el-button text type="primary" @click="$router.push('/orders')">查看全部</el-button>
            </div>
          </template>
          <div v-if="recentOrders.length === 0" class="empty-state">
            <el-empty description="暂无最近订单" :image-size="80" />
          </div>
          <el-table v-else :data="recentOrders" style="width: 100%" size="small">
            <el-table-column prop="orderNo" label="订单号" min-width="160" show-overflow-tooltip />
            <el-table-column prop="username" label="用户" width="100" />
            <el-table-column prop="totalAmount" label="金额" width="100">
              <template #default="{ row }">
                <span style="color: #f56c6c;">¥{{ row.totalAmount }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="statusText" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.statusTag" size="small">{{ row.statusText }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>快捷操作</span>
            </div>
          </template>
          <div class="quick-actions">
            <el-button type="primary" @click="$router.push('/products/edit')">
              <el-icon><Plus /></el-icon>新增商品
            </el-button>
            <el-button type="success" @click="$router.push('/categories')">
              <el-icon><Grid /></el-icon>管理分类
            </el-button>
            <el-button type="warning" @click="$router.push('/brands')">
              <el-icon><Medal /></el-icon>管理品牌
            </el-button>
            <el-button type="info" @click="$router.push('/orders')">
              <el-icon><Document /></el-icon>查看订单
            </el-button>
            <el-button type="danger" @click="$router.push('/banners')">
              <el-icon><Picture /></el-icon>管理轮播图
            </el-button>
            <el-button @click="$router.push('/announcements')">
              <el-icon><ChatLineSquare /></el-icon>发布公告
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import {
  User, ShoppingCartFull, Money, Tickets,
  Plus, Grid, Medal, Document, Picture, ChatLineSquare
} from '@element-plus/icons-vue'
import { getDashboardStats } from '@/api/admin'

interface StatCard {
  label: string
  value: string | number
  icon: any
  bg: string
}

const statsCards = ref<StatCard[]>([
  { label: '总用户数', value: 0, icon: User, bg: '#409EFF' },
  { label: '总订单数', value: 0, icon: ShoppingCartFull, bg: '#67C23A' },
  { label: '总交易额', value: '¥0.00', icon: Money, bg: '#E6A23C' },
  { label: '今日订单', value: 0, icon: Tickets, bg: '#F56C6C' },
  { label: '今日交易额', value: '¥0.00', icon: Money, bg: '#909399' }
])

const recentOrders = ref<any[]>([])

async function loadStats() {
  try {
    const res = await getDashboardStats()
    if (res.code === 200 && res.data) {
      const d = res.data
      statsCards.value[0].value = d.totalUsers || 0
      statsCards.value[1].value = d.totalOrders || 0
      statsCards.value[2].value = `¥${(d.totalRevenue || 0).toFixed(2)}`
      statsCards.value[3].value = d.todayOrders || 0
      statsCards.value[4].value = `¥${(d.todayRevenue || 0).toFixed(2)}`
      if (d.recentOrders) {
        recentOrders.value = d.recentOrders.map((o: any) => ({
          ...o,
          statusTag: getStatusTag(o.status),
          statusText: getStatusText(o.status)
        }))
      }
    }
  } catch (error) {
    console.error('加载仪表盘数据失败', error)
  }
}

function getStatusTag(status: number): string {
  const map: Record<number, string> = {
    0: 'info',
    1: 'warning',
    2: 'primary',
    3: 'success',
    4: 'danger',
    5: 'info'
  }
  return map[status] || 'info'
}

function getStatusText(status: number): string {
  const map: Record<number, string> = {
    0: '待付款',
    1: '待发货',
    2: '待收货',
    3: '已完成',
    4: '已取消',
    5: '已退款'
  }
  return map[status] || '未知'
}

onMounted(() => {
  loadStats()
})
</script>

<style scoped>
.dashboard {
  padding: 0;
}

.stats-card {
  margin-bottom: 0;
}

.stats-card :deep(.el-card__body) {
  padding: 24px;
}

.stats-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stats-icon {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stats-info {
  flex: 1;
}

.stats-number {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stats-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.empty-state {
  padding: 20px 0;
}

.quick-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.quick-actions .el-button {
  flex: 0 0 auto;
}
</style>
