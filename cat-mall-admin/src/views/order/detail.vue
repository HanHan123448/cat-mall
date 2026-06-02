<template>
  <div class="order-detail" v-loading="loading">
    <el-card shadow="never">
      <template #header>
        <div class="page-header">
          <el-button text @click="$router.back()">
            <el-icon><ArrowLeft /></el-icon>返回
          </el-button>
          <span>订单详情 #{{ order.orderNo }}</span>
          <el-tag :type="statusTagMap[order.status]" style="margin-left: 12px;" size="large">
            {{ statusTextMap[order.status] || '未知' }}
          </el-tag>
        </div>
      </template>

      <!-- Basic Info -->
      <el-descriptions :column="3" border>
        <el-descriptions-item label="订单号">{{ order.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="用户">{{ order.nickname || order.username }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ order.phone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ order.createTime }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ order.payTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="发货时间">{{ order.deliverTime || '-' }}</el-descriptions-item>
      </el-descriptions>

      <!-- Address -->
      <template v-if="order.address">
        <el-divider content-position="left">收货地址</el-divider>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="收货人">{{ order.address.name || order.address.receiverName }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ order.address.phone || order.address.receiverPhone }}</el-descriptions-item>
          <el-descriptions-item label="收货地址">
            {{ order.address.province }}{{ order.address.city }}{{ order.address.district }} {{ order.address.detail }}
          </el-descriptions-item>
        </el-descriptions>
      </template>

      <!-- Order Items -->
      <el-divider content-position="left">商品列表</el-divider>
      <el-table :data="order.items || []" border stripe style="width: 100%;">
        <el-table-column label="商品图" width="80" align="center">
          <template #default="{ row }">
            <el-image
              v-if="row.productImage || row.mainImage"
              :src="row.productImage || row.mainImage"
              fit="cover"
              style="width: 50px; height: 50px; border-radius: 4px;"
              preview-teleported
            />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="productName" label="商品名" min-width="180" show-overflow-tooltip />
        <el-table-column prop="specText" label="规格" width="120" show-overflow-tooltip />
        <el-table-column prop="price" label="单价" width="90" align="right">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="70" align="center" />
        <el-table-column label="小计" width="100" align="right">
          <template #default="{ row }">
            <span style="color: #f56c6c;">¥{{ (row.price * row.quantity).toFixed(2) }}</span>
          </template>
        </el-table-column>
      </el-table>

      <!-- Price Breakdown -->
      <el-divider content-position="left">价格明细</el-divider>
      <div class="price-breakdown">
        <div class="price-row">
          <span>商品总价</span>
          <span>¥{{ (order.goodsAmount || 0).toFixed(2) }}</span>
        </div>
        <div class="price-row">
          <span>运费</span>
          <span>¥{{ (order.freight || 0).toFixed(2) }}</span>
        </div>
        <div class="price-row">
          <span>优惠金额</span>
          <span>-¥{{ (order.discount || 0).toFixed(2) }}</span>
        </div>
        <el-divider />
        <div class="price-row total">
          <span>实付金额</span>
          <span>¥{{ (order.totalAmount || 0).toFixed(2) }}</span>
        </div>
      </div>

      <!-- Action Buttons -->
      <el-divider />
      <div class="action-bar">
        <el-button
          v-if="order.status === 1"
          type="primary"
          :loading="actionLoading"
          @click="handleAction(2)"
        >
          标记为已发货
        </el-button>
        <el-button
          v-if="order.status === 0"
          type="warning"
          :loading="actionLoading"
          @click="handleAction(1)"
        >
          标记为已付款
        </el-button>
        <el-button
          v-if="order.status === 0"
          type="danger"
          :loading="actionLoading"
          @click="handleAction(4)"
        >
          取消订单
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getOrderDetail, updateOrderStatus } from '@/api/admin'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const actionLoading = ref(false)

const order = reactive<any>({
  id: null,
  orderNo: '',
  status: 0,
  nickname: '',
  username: '',
  phone: '',
  createTime: '',
  payTime: '',
  deliverTime: '',
  goodsAmount: 0,
  freight: 0,
  discount: 0,
  totalAmount: 0,
  address: null,
  items: []
})

const statusTagMap: Record<number, string> = {
  0: 'info',
  1: 'warning',
  2: 'primary',
  3: 'success',
  4: 'danger',
  5: 'info'
}

const statusTextMap: Record<number, string> = {
  0: '待付款',
  1: '待发货',
  2: '待收货',
  3: '已完成',
  4: '已取消',
  5: '已退款'
}

async function loadDetail() {
  const id = route.params.id as string
  if (!id) return
  loading.value = true
  try {
    const res = await getOrderDetail(id)
    if (res.code === 200 && res.data) {
      Object.assign(order, res.data)
    }
  } catch (error) {
    console.error('加载订单详情失败', error)
    ElMessage.error('加载订单详情失败')
  } finally {
    loading.value = false
  }
}

async function handleAction(newStatus: number) {
  const actionText = statusTextMap[newStatus] || '更新状态'
  try {
    await ElMessageBox.confirm(
      `确定要将订单状态更新为"${actionText}"吗？`,
      '确认操作',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    actionLoading.value = true
    const res = await updateOrderStatus(order.id!, newStatus)
    if (res.code === 200) {
      ElMessage.success('操作成功')
      loadDetail()
    }
  } catch (error: any) {
    if (error !== 'cancel' && error?.message !== 'cancel') {
      ElMessage.error('操作失败')
    }
  } finally {
    actionLoading.value = false
  }
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.order-detail {
  padding: 0;
}

.page-header {
  display: flex;
  align-items: center;
  font-size: 16px;
  font-weight: bold;
}

.price-breakdown {
  width: 300px;
  margin-left: auto;
}

.price-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  font-size: 14px;
  color: #606266;
}

.price-row.total {
  font-size: 18px;
  font-weight: bold;
  color: #f56c6c;
}

.action-bar {
  display: flex;
  gap: 12px;
}
</style>
