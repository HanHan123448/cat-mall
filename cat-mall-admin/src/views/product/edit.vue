<template>
  <div class="product-edit">
    <el-card shadow="never">
      <template #header>
        <div class="page-header">
          <el-button text @click="$router.back()">
            <el-icon><ArrowLeft /></el-icon>返回
          </el-button>
          <span>{{ isEdit ? '编辑商品' : '新增商品' }}</span>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        class="product-form"
        v-loading="pageLoading"
      >
        <!-- Basic Info -->
        <el-divider content-position="left">基本信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="商品名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入商品名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="副标题" prop="subtitle">
              <el-input v-model="form.subtitle" placeholder="请输入副标题" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="商品分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%;">
                <el-option
                  v-for="cat in categoryOptions"
                  :key="cat.id"
                  :label="cat.name"
                  :value="cat.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="品牌" prop="brandId">
              <el-select v-model="form.brandId" placeholder="请选择品牌" style="width: 100%;">
                <el-option
                  v-for="brand in brandOptions"
                  :key="brand.id"
                  :label="brand.name"
                  :value="brand.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="关键词" prop="keywords">
              <el-input v-model="form.keywords" placeholder="逗号分隔" />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- Images -->
        <el-divider content-position="left">商品图片</el-divider>
        <el-form-item label="商品主图">
          <ImageUpload v-model="form.mainImage" />
        </el-form-item>
        <el-form-item label="轮播图">
          <div class="image-list">
            <div v-for="(img, idx) in form.bannerImages" :key="idx" class="image-item">
              <ImageUpload v-model="form.bannerImages[idx]" />
              <el-button
                type="danger"
                size="small"
                circle
                class="remove-img-btn"
                @click="form.bannerImages.splice(idx, 1)"
              >
                <el-icon><Close /></el-icon>
              </el-button>
            </div>
            <el-button
              v-if="form.bannerImages.length < 6"
              class="add-img-btn"
              @click="form.bannerImages.push('')"
            >
              <el-icon><Plus /></el-icon>添加轮播图
            </el-button>
          </div>
        </el-form-item>
        <el-form-item label="详情图">
          <div class="image-list">
            <div v-for="(img, idx) in form.detailImages" :key="idx" class="image-item">
              <ImageUpload v-model="form.detailImages[idx]" />
              <el-button
                type="danger"
                size="small"
                circle
                class="remove-img-btn"
                @click="form.detailImages.splice(idx, 1)"
              >
                <el-icon><Close /></el-icon>
              </el-button>
            </div>
            <el-button
              class="add-img-btn"
              @click="form.detailImages.push('')"
            >
              <el-icon><Plus /></el-icon>添加详情图
            </el-button>
          </div>
        </el-form-item>

        <!-- Price & Stock -->
        <el-divider content-position="left">价格与库存</el-divider>
        <div v-if="skuEnabled">
          <el-form-item label="规格管理">
            <div class="spec-manager">
              <div
                v-for="(spec, specIdx) in specGroups"
                :key="specIdx"
                class="spec-group"
              >
                <el-input
                  v-model="spec.name"
                  placeholder="规格名（如：颜色）"
                  style="width: 120px;"
                  size="default"
                />
                <el-input
                  v-model="spec.valuesStr"
                  placeholder="规格值（逗号分隔，如：红,蓝,黑）"
                  style="width: 240px;"
                  size="default"
                />
                <el-button
                  type="danger"
                  size="small"
                  circle
                  @click="specGroups.splice(specIdx, 1)"
                >
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
              <el-button type="primary" size="small" @click="addSpecGroup">
                <el-icon><Plus /></el-icon>添加规格组
              </el-button>
              <el-button
                type="success"
                size="small"
                :disabled="specGroups.length === 0"
                @click="generateSkus"
              >
                生成SKU
              </el-button>
            </div>
          </el-form-item>
          <el-form-item label="SKU列表" v-if="skuList.length > 0">
            <el-table :data="skuList" border size="small" style="width: 100%;">
              <el-table-column prop="specText" label="规格" min-width="150" />
              <el-table-column label="价格" width="140">
                <template #default="{ row, $index }">
                  <el-input-number
                    v-model="skuList[$index].price"
                    :min="0"
                    :precision="2"
                    :step="0.01"
                    size="small"
                    controls-position="right"
                  />
                </template>
              </el-table-column>
              <el-table-column label="VIP价格" width="140">
                <template #default="{ row, $index }">
                  <el-input-number
                    v-model="skuList[$index].vipPrice"
                    :min="0"
                    :precision="2"
                    :step="0.01"
                    size="small"
                    controls-position="right"
                  />
                </template>
              </el-table-column>
              <el-table-column label="库存" width="120">
                <template #default="{ row, $index }">
                  <el-input-number
                    v-model="skuList[$index].stock"
                    :min="0"
                    size="small"
                    controls-position="right"
                  />
                </template>
              </el-table-column>
            </el-table>
          </el-form-item>
        </div>

        <el-row v-if="!skuEnabled" :gutter="20">
          <el-col :span="8">
            <el-form-item label="价格" prop="price">
              <el-input-number
                v-model="form.price"
                :min="0"
                :precision="2"
                :step="0.01"
                style="width: 100%;"
                controls-position="right"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="VIP价格">
              <el-input-number
                v-model="form.vipPrice"
                :min="0"
                :precision="2"
                :step="0.01"
                style="width: 100%;"
                controls-position="right"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="库存" prop="stock">
              <el-input-number
                v-model="form.stock"
                :min="0"
                style="width: 100%;"
                controls-position="right"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="运费" prop="freight">
              <el-input-number
                v-model="form.freight"
                :min="0"
                :precision="2"
                :step="0.01"
                style="width: 100%;"
                controls-position="right"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="排序" prop="sortOrder">
              <el-input-number
                v-model="form.sortOrder"
                :min="0"
                style="width: 100%;"
                controls-position="right"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- Status flags -->
        <el-divider content-position="left">商品状态</el-divider>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="是否上架">
              <el-switch
                v-model="form.isShow"
                :active-value="1"
                :inactive-value="0"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="是否热门">
              <el-switch
                v-model="form.isHot"
                :active-value="1"
                :inactive-value="0"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="是否新品">
              <el-switch
                v-model="form.isNew"
                :active-value="1"
                :inactive-value="0"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- SKU Toggle -->
        <el-divider content-position="left">
          SKU模式
          <el-switch v-model="skuEnabled" size="small" style="margin-left: 12px;" />
        </el-divider>

        <!-- Detail -->
        <el-divider content-position="left">商品详情</el-divider>
        <el-form-item label="商品详情">
          <el-input
            v-model="form.detail"
            type="textarea"
            :rows="8"
            placeholder="请输入商品详情描述（支持HTML）"
          />
        </el-form-item>

        <!-- Actions -->
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="handleSave">
            {{ saving ? '保存中...' : '保存' }}
          </el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { ArrowLeft, Plus, Close, Delete } from '@element-plus/icons-vue'
import { saveProduct, getProductDetail, getCategories, getBrands } from '@/api/admin'
import ImageUpload from '@/components/ImageUpload.vue'

const route = useRoute()
const router = useRouter()
const formRef = ref<FormInstance>()
const saving = ref(false)
const pageLoading = ref(false)
const isEdit = computed(() => !!route.params.id)

const categoryOptions = ref<any[]>([])
const brandOptions = ref<any[]>([])

const skuEnabled = ref(false)

interface SpecGroup {
  name: string
  valuesStr: string
}

const specGroups = ref<SpecGroup[]>([])
const skuList = ref<any[]>([])

const form = reactive<any>({
  id: null,
  name: '',
  subtitle: '',
  categoryId: null,
  brandId: null,
  keywords: '',
  mainImage: '',
  bannerImages: [] as string[],
  detailImages: [] as string[],
  price: 0,
  vipPrice: 0,
  stock: 0,
  freight: 0,
  sortOrder: 0,
  isShow: 1,
  isHot: 0,
  isNew: 0,
  detail: '',
  skus: [] as any[]
})

const rules: FormRules = {
  name: [
    { required: true, message: '请输入商品名称', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  price: [
    { required: true, message: '请输入价格', trigger: 'blur' }
  ],
  stock: [
    { required: true, message: '请输入库存', trigger: 'blur' }
  ]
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

async function loadProduct() {
  if (!isEdit.value) return
  pageLoading.value = true
  try {
    const res = await getProductDetail(Number(route.params.id))
    if (res.code === 200 && res.data) {
      const d = res.data
      Object.keys(form).forEach(key => {
        if (key in d) {
          form[key] = d[key]
        }
      })
      if (d.bannerImages) form.bannerImages = [...d.bannerImages]
      if (d.detailImages) form.detailImages = [...d.detailImages]
      if (d.skus && d.skus.length > 0) {
        skuEnabled.value = true
        skuList.value = d.skus
        buildSpecGroupsFromSkus(d.skus)
      }
    }
  } catch (error) {
    ElMessage.error('加载商品信息失败')
  } finally {
    pageLoading.value = false
  }
}

function buildSpecGroupsFromSkus(skus: any[]) {
  if (skus.length === 0) return
  const sample = skus[0]
  if (!sample.specs) return
  const groups: SpecGroup[] = []
  sample.specs.forEach((spec: any) => {
    // Collect all distinct values for this spec across all skus
    const values = new Set<string>()
    skus.forEach(sku => {
      if (sku.specs) {
        const s = sku.specs.find((x: any) => x.name === spec.name)
        if (s) values.add(s.value)
      }
    })
    groups.push({ name: spec.name, valuesStr: Array.from(values).join(',') })
  })
  specGroups.value = groups
}

function addSpecGroup() {
  specGroups.value.push({ name: '', valuesStr: '' })
}

function generateSkus() {
  const validGroups = specGroups.value.filter(g => g.name.trim() && g.valuesStr.trim())
  if (validGroups.length === 0) {
    ElMessage.warning('请先添加有效的规格组')
    return
  }

  const specArrays = validGroups.map(g => ({
    name: g.name.trim(),
    values: g.valuesStr.split(',').map(v => v.trim()).filter(Boolean)
  }))

  const combinations = cartesianProduct(specArrays)
  skuList.value = combinations.map(combo => {
    const specText = combo.map((s: any) => `${s.name}:${s.value}`).join(' / ')
    return {
      specs: combo.map((s: any) => ({ name: s.name, value: s.value })),
      specText,
      price: 0,
      vipPrice: 0,
      stock: 0
    }
  })
  ElMessage.success(`已生成 ${skuList.value.length} 个SKU`)
}

function cartesianProduct(specs: { name: string; values: string[] }[]): any[] {
  if (specs.length === 0) return []
  let result: any[] = specs[0].values.map(v => [{ name: specs[0].name, value: v }])
  for (let i = 1; i < specs.length; i++) {
    const next: any[] = []
    for (const combo of result) {
      for (const v of specs[i].values) {
        next.push([...combo, { name: specs[i].name, value: v }])
      }
    }
    result = next
  }
  return result
}

async function handleSave() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    const payload = { ...form }
    if (skuEnabled.value) {
      payload.skus = skuList.value.map(sku => ({
        specs: sku.specs,
        price: sku.price,
        vipPrice: sku.vipPrice,
        stock: sku.stock
      }))
    }

    const res = await saveProduct(payload)
    if (res.code === 200) {
      ElMessage.success(isEdit.value ? '保存成功' : '新增成功')
      router.push('/products')
    }
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  loadOptions()
  loadProduct()
})
</script>

<style scoped>
.product-edit {
  padding: 0;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: bold;
}

.product-form {
  max-width: 1000px;
}

.image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: flex-start;
}

.image-item {
  position: relative;
}

.remove-img-btn {
  position: absolute;
  top: -8px;
  right: -8px;
  z-index: 10;
}

.add-img-btn {
  width: 150px;
  height: 150px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.spec-group {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.spec-manager {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
}
</style>
