<template>
  <div class="image-upload">
    <div class="upload-wrapper">
      <div v-if="modelValue" class="image-preview">
        <el-image
          :src="modelValue"
          fit="cover"
          style="width: 150px; height: 150px; border-radius: 4px;"
          :preview-src-list="[modelValue]"
          preview-teleported
        />
        <div class="image-mask">
          <el-icon class="mask-icon" @click.stop="handlePreview"><ZoomIn /></el-icon>
          <el-icon class="mask-icon" @click.stop="handleRemove"><Delete /></el-icon>
        </div>
      </div>
      <el-upload
        v-else
        class="upload-trigger"
        :show-file-list="false"
        :before-upload="beforeUpload"
        :http-request="customUpload"
        :disabled="disabled"
        drag
      >
        <el-icon class="upload-icon"><Plus /></el-icon>
        <div class="upload-text">将图片拖到此处或点击上传</div>
      </el-upload>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ElMessage } from 'element-plus'
import type { UploadProps, UploadRawFile, UploadRequestOptions } from 'element-plus'
import { uploadImage } from '@/api/admin'

const props = defineProps<{
  modelValue: string
  disabled?: boolean
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', value: string): void
}>()

const beforeUpload: UploadProps['beforeUpload'] = (rawFile: UploadRawFile) => {
  const allowedTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp']
  if (!allowedTypes.includes(rawFile.type)) {
    ElMessage.error('只能上传 JPG / PNG / GIF / WebP 格式的图片')
    return false
  }
  const maxSize = 5 * 1024 * 1024
  if (rawFile.size > maxSize) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}

const customUpload = async (options: UploadRequestOptions) => {
  try {
    const file = (options.file as any).raw || options.file
    const res = await uploadImage(file)
    if (res.code === 200 && res.data && res.data.url) {
      emit('update:modelValue', res.data.url)
      ElMessage.success('上传成功')
    } else {
      ElMessage.error(res.msg || '上传失败')
    }
  } catch (err: any) {
    ElMessage.error(err?.message || '上传失败，请检查网络')
  }
}

const handlePreview = () => {
  // preview is handled by el-image preview-src-list
}

const handleRemove = () => {
  emit('update:modelValue', '')
}
</script>

<style scoped>
.image-upload {
  display: inline-block;
}

.upload-wrapper {
  position: relative;
}

.image-preview {
  position: relative;
  display: inline-block;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
}

.image-mask {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  opacity: 0;
  transition: opacity 0.3s;
}

.image-preview:hover .image-mask {
  opacity: 1;
}

.mask-icon {
  color: #fff;
  font-size: 22px;
  cursor: pointer;
}

.mask-icon:hover {
  color: #409EFF;
}

.upload-trigger {
  width: 150px;
  height: 150px;
}

.upload-trigger :deep(.el-upload-dragger) {
  width: 150px;
  height: 150px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.upload-icon {
  font-size: 28px;
  color: #c0c4cc;
}

.upload-text {
  font-size: 12px;
  color: #c0c4cc;
  margin-top: 8px;
}
</style>
