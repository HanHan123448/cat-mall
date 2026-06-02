<template>
  <div class="points-list">
    <el-card shadow="never">
      <div class="toolbar">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增积分商品
        </el-button>
      </div>

      <el-table :data="tableData" v-loading="loading" border stripe style="width: 100%; margin-top: 16px;">
        <el-table-column prop="id" label="ID" width="60" align="center" />
        <el-table-column prop="productName" label="商品名" min-width="180" show-overflow-tooltip />
        <el-table-column label="积分价" width="100" align="right">
          <template #default="{ row }">
            <span style="color: #409eff;">{{ row.pointsPrice }}积分</span>
          </template>
        </el-table-column>
        <el-table-column label="现金价" width="100" align="right">
          <template #default="{ row }">
            <span style="color: #f56c6c;">¥{{ (row.cashPrice || 0).toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" align="center" />
        <el-table-column prop="exchangeCount" label="兑换次数" width="90" align="center" />
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.isShow === 1 ? 'success' : 'info'" size="small">
              {{ row.isShow === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button text type="danger" size="small" @click="handleDelete(row)">删除</el-button>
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

    <!-- Edit Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑积分商品' : '新增积分商品'"
      width="560px"
      :close-on-click-modal="false"
      @close="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="关联商品" prop="productId">
          <el-select
            v-model="form.productId"
            filterable
            remote
            :remote-method="searchProducts"
            :loading="productSearchLoading"
            placeholder="请搜索并选择商品"
            style="width: 100%;"
          >
            <el-option
              v-for="item in productOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="积分价格" prop="pointsPrice">
          <el-input-number
            v-model="form.pointsPrice"
            :min="1"
            style="width: 100%;"
            controls-position="right"
          />
        </el-form-item>
        <el-form-item label="现金价格" prop="cashPrice">
          <el-input-number
            v-model="form.cashPrice"
            :min="0"
            :precision="2"
            :step="0.01"
            style="width: 100%;"
            controls-position="right"
          />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number
            v-model="form.stock"
            :min="0"
            style="width: 100%;"
            controls-position="right"
          />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number
            v-model="form.sortOrder"
            :min="0"
            style="width: 100%;"
            controls-position="right"
          />
        </el-form-item>
        <el-form-item label="是否上架">
          <el-switch v-model="form.isShow" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getPointsProducts, savePointsProduct, deletePointsProduct, getProducts } from '@/api/admin'

const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const dialogVisible = ref(false)
const saving = ref(false)
const formRef = ref<FormInstance>()
const isEdit = ref(false)

const productOptions = ref<any[]>([])
const productSearchLoading = ref(false)

const pagination = reactive({
  page: 1,
  pageSize: 10
})

const form = reactive({
  id: null as number | null,
  productId: null as number | null,
  pointsPrice: 100,
  cashPrice: 0,
  stock: 0,
  sortOrder: 0,
  isShow: 1
})

const rules: FormRules = {
  productId: [{ required: true, message: '请选择商品', trigger: 'change' }],
  pointsPrice: [{ required: true, message: '请输入积分价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try {
    const res = await getPointsProducts({
      page: pagination.page,
      pageSize: pagination.pageSize
    })
    if (res.code === 200) {
      tableData.value = res.data?.list || res.data?.records || []
      total.value = res.data?.total || 0
    }
  } catch (error) {
    console.error('加载积分商品列表失败', error)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.page = 1
  loadData()
}

async function searchProducts(query: string) {
  if (!query) {
    productOptions.value = []
    return
  }
  productSearchLoading.value = true
  try {
    const res = await getProducts({ keyword: query, page: 1, pageSize: 20 })
    if (res.code === 200) {
      productOptions.value = res.data?.list || res.data?.records || []
    }
  } catch (error) {
    console.error('搜索商品失败', error)
  } finally {
    productSearchLoading.value = false
  }
}

function handleAdd() {
  isEdit.value = false
  form.id = null
  form.productId = null
  form.pointsPrice = 100
  form.cashPrice = 0
  form.stock = 0
  form.sortOrder = 0
  form.isShow = 1
  productOptions.value = []
  dialogVisible.value = true
}

function handleEdit(row: any) {
  isEdit.value = true
  form.id = row.id
  form.productId = row.productId
  form.pointsPrice = row.pointsPrice
  form.cashPrice = row.cashPrice || 0
  form.stock = row.stock || 0
  form.sortOrder = row.sortOrder || 0
  form.isShow = row.isShow ?? 1
  productOptions.value = row.productId ? [{ id: row.productId, name: row.productName }] : []
  dialogVisible.value = true
}

async function handleSave() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    const res = await savePointsProduct({ ...form })
    if (res.code === 200) {
      ElMessage.success(isEdit.value ? '修改成功' : '添加成功')
      dialogVisible.value = false
      loadData()
    }
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

async function handleDelete(row: any) {
  try {
    await ElMessageBox.confirm(
      `确定要删除积分商品「${row.productName}」吗？`,
      '确认删除',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    await deletePointsProduct(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error: any) {
    if (error !== 'cancel' && error?.message !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

function resetForm() {
  formRef.value?.resetFields()
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
