<template>
  <view class="address-edit-page">
    <view class="form-section">
      <view class="form-item">
        <text class="form-label">收货人</text>
        <input v-model="form.receiverName" placeholder="请输入收货人姓名" class="form-input" />
      </view>

      <view class="form-item">
        <text class="form-label">手机号</text>
        <input v-model="form.phone" placeholder="请输入11位手机号" type="number" maxlength="11" class="form-input" />
      </view>

      <!-- Province with autocomplete -->
      <view class="form-item">
        <text class="form-label">省份</text>
        <view class="autocomplete-wrap">
          <input
            v-model="provinceSearch"
            @input="onProvinceInput"
            @focus="showProvinceList = true"
            @blur="hideProvinceList"
            placeholder="输入首字筛选省份"
            class="form-input"
          />
          <view class="dropdown" v-if="showProvinceList && filteredProvinces.length">
            <view
              class="dropdown-item"
              v-for="p in filteredProvinces"
              :key="p.code"
              @click.stop="selectProvince(p)"
            >
              {{ p.name }}
            </view>
          </view>
        </view>
      </view>

      <!-- City picker -->
      <view class="form-item">
        <text class="form-label">城市</text>
        <picker
          mode="selector"
          :range="cityNames"
          :value="cityIndex"
          @change="onCityChange"
          :disabled="!form.province || cityNames.length <= 1"
        >
          <view class="form-input picker-val" :class="{ placeholder: !form.city, disabled: !form.province }">
            {{ form.city || '请选择城市' }}
          </view>
        </picker>
      </view>

      <!-- District -->
      <view class="form-item" v-if="isMunicipality">
        <text class="form-label">区/县</text>
        <picker mode="selector" :range="districtNames" @change="onDistrictChange">
          <view class="form-input picker-val" :class="{ placeholder: !form.district }">
            {{ form.district || '请选择区/县' }}
          </view>
        </picker>
      </view>
      <view class="form-item" v-else>
        <text class="form-label">区/县</text>
        <input v-model="form.district" placeholder="请输入区/县" class="form-input" />
      </view>

      <view class="form-item">
        <text class="form-label">详细地址</text>
        <input v-model="form.detail" placeholder="街道、门牌号等" class="form-input" />
      </view>

      <view class="form-item">
        <text class="form-label">设为默认</text>
        <switch :checked="isDefault" @change="isDefault = $event.detail.value" color="#FF6034" />
      </view>
    </view>

    <view class="submit-btn">
      <u-button type="primary" text="保存" shape="circle" @click="doSave" :loading="saving" />
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { getAddressDetail, addAddress, updateAddress } from '../../api/user'
import { regionData } from '../../data/region'
import type { AddressDTO } from '../../api/types'
import type { RegionData } from '../../data/region'

const MUNICIPALITIES = ['北京市', '天津市', '上海市', '重庆市']

const isEdit = ref(false)
const editId = ref(0)
const isDefault = ref(false)
const saving = ref(false)

const form = reactive<AddressDTO>({
  receiverName: '',
  phone: '',
  province: '',
  city: '',
  district: '',
  detail: '',
  isDefault: 0
})

const provinceSearch = ref('')
const showProvinceList = ref(false)
const selectedProvince = ref<RegionData | null>(null)
const selectedCity = ref<RegionData | null>(null)

const filteredProvinces = computed(() => {
  if (!provinceSearch.value) return regionData
  return regionData.filter(p => p.name.includes(provinceSearch.value))
})

const isMunicipality = computed(() => MUNICIPALITIES.includes(form.province))

const cityOptions = computed(() => {
  if (!selectedProvince.value) return []
  if (isMunicipality.value) return [{ name: '市辖区', code: selectedProvince.value.code }]
  return selectedProvince.value.children || []
})

const cityNames = computed(() => cityOptions.value.map(c => c.name))

const cityIndex = computed(() => {
  if (!form.city) return 0
  const idx = cityNames.value.indexOf(form.city)
  return idx >= 0 ? idx : 0
})

const districtOptions = computed(() => {
  if (isMunicipality.value && selectedProvince.value) {
    return selectedProvince.value.children || []
  }
  return []
})

const districtNames = computed(() => districtOptions.value.map(d => d.name))

function onProvinceInput() {
  showProvinceList.value = true
  if (form.province && !provinceSearch.value.includes(form.province)) {
    form.province = ''
    form.city = ''
    form.district = ''
    selectedProvince.value = null
    selectedCity.value = null
  }
}

function hideProvinceList() {
  setTimeout(() => { showProvinceList.value = false }, 200)
}

function selectProvince(p: RegionData) {
  form.province = p.name
  selectedProvince.value = p
  provinceSearch.value = p.name
  showProvinceList.value = false
  form.city = ''
  form.district = ''
  selectedCity.value = null
  if (MUNICIPALITIES.includes(p.name)) {
    form.city = '市辖区'
    selectedCity.value = p
  }
}

function onCityChange(e: any) {
  const idx = e.detail.value
  const city = cityOptions.value[idx]
  if (city) {
    form.city = city.name
    selectedCity.value = city
    form.district = ''
  }
}

function onDistrictChange(e: any) {
  const idx = e.detail.value
  const district = districtOptions.value[idx]
  if (district) {
    form.district = district.name
  }
}

onMounted(async () => {
  const pages = getCurrentPages()
  const options = pages[pages.length - 1].$route?.query || pages[pages.length - 1].options || {}
  const id = Number(options.id)
  if (id > 0) {
    isEdit.value = true
    editId.value = id
    try {
      const addr = await getAddressDetail(id)
      form.receiverName = addr.receiverName
      form.phone = addr.phone
      form.province = addr.province
      form.city = addr.city
      form.district = addr.district
      form.detail = addr.detail
      isDefault.value = addr.isDefault === 1

      provinceSearch.value = addr.province
      const prov = regionData.find(p => p.name === addr.province)
      if (prov) {
        selectedProvince.value = prov
        if (MUNICIPALITIES.includes(addr.province)) {
          selectedCity.value = prov
        } else {
          const city = prov.children?.find(c => c.name === addr.city)
          if (city) selectedCity.value = city
        }
      }
    } catch {}
  }
})

async function doSave() {
  if (!form.receiverName || !form.phone) {
    uni.showToast({ title: '请填写收货人和手机号', icon: 'none' })
    return
  }
  if (!/^1\d{10}$/.test(form.phone)) {
    uni.showToast({ title: '手机号格式不正确', icon: 'none' })
    return
  }
  if (!form.province || !form.city || !form.district) {
    uni.showToast({ title: '请选择所在地区', icon: 'none' })
    return
  }
  form.isDefault = isDefault.value ? 1 : 0
  saving.value = true
  try {
    if (isEdit.value) {
      await updateAddress(editId.value, form)
    } else {
      await addAddress(form)
    }
    uni.showToast({ title: '保存成功', icon: 'success' })
    setTimeout(() => uni.navigateBack(), 1000)
  } catch (err: any) {
    uni.showToast({ title: err.message || '保存失败', icon: 'none' })
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.form-section { background: #FFF; margin: 16rpx 0; padding: 0 24rpx; }
.form-item { display: flex; align-items: center; border-bottom: 1rpx solid #F5F5F5; min-height: 96rpx; }
.form-label { width: 140rpx; font-size: 28rpx; color: #333; flex-shrink: 0; }
.form-input { flex: 1; font-size: 28rpx; color: #333; height: 96rpx; line-height: 96rpx; }
.picker-val { display: flex; align-items: center; }
.picker-val.placeholder { color: #999; }
.picker-val.disabled { color: #CCC; }

.autocomplete-wrap { flex: 1; position: relative; }
.dropdown { position: absolute; top: 96rpx; left: 0; right: 0; background: #FFF; border: 1rpx solid #EEE; border-radius: 8rpx; max-height: 400rpx; overflow-y: auto; z-index: 100; box-shadow: 0 4rpx 16rpx rgba(0,0,0,0.1); }
.dropdown-item { padding: 24rpx; font-size: 28rpx; color: #333; border-bottom: 1rpx solid #F5F5F5; }
.dropdown-item:last-child { border-bottom: none; }
.dropdown-item:active { background: #FFF5F2; }

.submit-btn { padding: 24rpx; }
</style>
