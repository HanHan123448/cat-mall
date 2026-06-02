<template>
  <div class="user-list">
    <el-card shadow="never">
      <div class="search-bar">
        <el-input
          v-model="searchForm.keyword"
          placeholder="昵称 / 手机号"
          clearable
          style="width: 240px;"
          @keyup.enter="handleSearch"
        />
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>搜索
        </el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>
    </el-card>

    <el-card shadow="never" style="margin-top: 16px;">
      <el-table :data="tableData" v-loading="loading" border stripe style="width: 100%;">
        <el-table-column prop="id" label="ID" width="60" align="center" />
        <el-table-column label="头像" width="70" align="center">
          <template #default="{ row }">
            <el-avatar v-if="row.avatar" :src="row.avatar" :size="40" />
            <el-avatar v-else :size="40">
              <el-icon><User /></el-icon>
            </el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="nickname" label="昵称" width="140" show-overflow-tooltip />
        <el-table-column prop="phone" label="手机" width="130" />
        <el-table-column label="VIP等级" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.vipLevel && row.vipLevel > 0" type="warning" size="small">
              VIP{{ row.vipLevel }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="余额" width="100" align="right">
          <template #default="{ row }">
            ¥{{ (row.balance || 0).toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="points" label="积分" width="80" align="center" />
        <el-table-column prop="createTime" label="注册时间" width="170" show-overflow-tooltip />
        <el-table-column label="操作" width="100" align="center" fixed="right">
          <template #default="{ row }">
            <el-button text type="warning" size="small" @click="handleRecharge(row)">
              充值
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap" v-if="total > 0">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSearch"
          @current-change="handleSearch"
        />
      </div>
    </el-card>

    <!-- Recharge Dialog -->
    <el-dialog
      v-model="rechargeDialogVisible"
      title="用户充值"
      width="400px"
      :close-on-click-modal="false"
    >
      <el-form label-width="80px">
        <el-form-item label="用户">
          {{ currentUser?.nickname || currentUser?.phone || '-' }}
        </el-form-item>
        <el-form-item label="当前余额">
          ¥{{ (currentUser?.balance || 0).toFixed(2) }}
        </el-form-item>
        <el-form-item label="充值金额" required>
          <el-input-number
            v-model="rechargeAmount"
            :min="0.01"
            :precision="2"
            :step="1"
            style="width: 100%;"
            controls-position="right"
            placeholder="请输入充值金额"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rechargeDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="recharging" @click="confirmRecharge">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, User } from '@element-plus/icons-vue'
import { getUsers, rechargeUser } from '@/api/admin'

const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)

const searchForm = reactive({
  keyword: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10
})

const rechargeDialogVisible = ref(false)
const recharging = ref(false)
const currentUser = ref<any>(null)
const rechargeAmount = ref(0)

async function loadData() {
  loading.value = true
  try {
    const res = await getUsers({
      ...searchForm,
      page: pagination.page,
      pageSize: pagination.pageSize
    })
    if (res.code === 200) {
      tableData.value = res.data?.list || res.data?.records || []
      total.value = res.data?.total || 0
    }
  } catch (error) {
    console.error('加载用户列表失败', error)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.page = 1
  loadData()
}

function handleReset() {
  searchForm.keyword = ''
  handleSearch()
}

function handleRecharge(row: any) {
  currentUser.value = row
  rechargeAmount.value = 0
  rechargeDialogVisible.value = true
}

async function confirmRecharge() {
  if (rechargeAmount.value <= 0) {
    ElMessage.warning('请输入有效的充值金额')
    return
  }
  recharging.value = true
  try {
    const res = await rechargeUser(currentUser.value.id, rechargeAmount.value)
    if (res.code === 200) {
      ElMessage.success(`已为「${currentUser.value.nickname}」充值 ¥${rechargeAmount.value.toFixed(2)}`)
      rechargeDialogVisible.value = false
      loadData()
    }
  } catch (error) {
    ElMessage.error('充值失败')
  } finally {
    recharging.value = false
  }
}

loadData()
</script>

<style scoped>
.search-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
