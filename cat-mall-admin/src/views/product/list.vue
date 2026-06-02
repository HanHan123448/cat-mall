<template>
  <div class="product-list">
    <el-card shadow="never">
      <div class="search-bar">
        <el-input
          v-model="searchForm.keyword"
          placeholder="商品名称 / 关键词"
          clearable
          style="width: 200px;"
          @keyup.enter="handleSearch"
        />
        <el-select
          v-model="searchForm.categoryId"
          placeholder="选择分类"
          clearable
          style="width: 160px;"
        >
          <el-option
            v-for="cat in categoryOptions"
            :key="cat.id"
            :label="cat.name"
            :value="cat.id"
          />
        </el-select>
        <el-select
          v-model="searchForm.brandId"
          placeholder="选择品牌"
          clearable
          style="width: 160px;"
        >
          <el-option
            v-for="brand in brandOptions"
            :key="brand.id"
            :label="brand.name"
            :value="brand.id"
          />
        </el-select>
        <el-select
          v-model="searchForm.status"
          placeholder="商品状态"
          clearable
          style="width: 140px;"
        >
          <el-option label="上架" :value="1" />
          <el-option label="下架" :value="0" />
        </el-select>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>搜索
        </el-button>
        <el-button @click="handleReset">重置</el-button>
        <el-button type="success" class="add-btn" @click="$router.push('/products/edit')">
          <el-icon><Plus /></el-icon>新增商品
        </el-button>
      </div>
    </el-card>

    <el-card shadow="never" style="margin-top: 16px;">
      <el-table
        :data="tableData"
        v-loading="loading"
        border
        stripe
        style="width: 100%;"
      >
        <el-table-column prop="id" label="ID" width="60" align="center" />
        <el-table-column label="商品图" width="80" align="center">
          <template #default="{ row }">
            <el-image
              v-if="row.mainImage"
              :src="row.mainImage"
              fit="cover"
              style="width: 50px; height: 50px; border-radius: 4px;"
              preview-teleported
              :preview-src-list="[row.mainImage]"
            />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column prop="brandName" label="品牌" width="100" />
        <el-table-column prop="price" label="价格" width="100" align="right">
          <template #default="{ row }">
            <span style="color: #f56c6c;">¥{{ row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="vipPrice" label="VIP价" width="100" align="right">
          <template #default="{ row }">
            <span style="color: #e6a23c;">¥{{ row.vipPrice || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="70" align="center" />
        <el-table-column prop="sales" label="销量" width="70" align="center" />
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-switch
              :model-value="row.isShow === 1"
              :active-value="true"
              :inactive-value="false"
              @change="(val: boolean) => handleStatusChange(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button text type="danger" size="small" @click="handleDelete(row)">
              删除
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { getProducts, deleteProduct, updateProductStatus, getCategories, getBrands } from '@/api/admin'

const router = useRouter()
const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const categoryOptions = ref<any[]>([])
const brandOptions = ref<any[]>([])

const searchForm = reactive({
  keyword: '',
  categoryId: null as number | null,
  brandId: null as number | null,
  status: null as number | null
})

const pagination = reactive({
  page: 1,
  pageSize: 10
})

async function loadData() {
  loading.value = true
  try {
    const res = await getProducts({
      ...searchForm,
      page: pagination.page,
      pageSize: pagination.pageSize
    })
    if (res.code === 200) {
      tableData.value = res.data?.list || res.data?.records || []
      total.value = res.data?.total || 0
    }
  } catch (error) {
    console.error('加载商品列表失败', error)
  } finally {
    loading.value = false
  }
}

async function loadOptions() {
  try {
    const [catRes, brandRes] = await Promise.all([getCategories(), getBrands()])
    if (catRes.code === 200) {
      categoryOptions.value = catRes.data || []
    }
    if (brandRes.code === 200) {
      brandOptions.value = brandRes.data || []
    }
  } catch (error) {
    console.error('加载选项失败', error)
  }
}

function handleSearch() {
  pagination.page = 1
  loadData()
}

function handleReset() {
  searchForm.keyword = ''
  searchForm.categoryId = null
  searchForm.brandId = null
  searchForm.status = null
  handleSearch()
}

function handleEdit(row: any) {
  router.push(`/products/edit/${row.id}`)
}

async function handleStatusChange(row: any, val: boolean) {
  try {
    await updateProductStatus(row.id, val ? 1 : 0)
    row.isShow = val ? 1 : 0
    ElMessage.success(val ? '已上架' : '已下架')
  } catch (error) {
    ElMessage.error('状态更新失败')
  }
}

async function handleDelete(row: any) {
  try {
    await ElMessageBox.confirm(`确定要删除商品「${row.name}」吗？此操作不可恢复。`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteProduct(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error: any) {
    if (error !== 'cancel' && error?.message !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadOptions()
  loadData()
})
</script>

<style scoped>
.product-list {
  padding: 0;
}

.search-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.add-btn {
  margin-left: auto;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
