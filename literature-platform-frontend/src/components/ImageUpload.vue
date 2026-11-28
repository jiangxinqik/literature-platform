<template>
  <div class="image-upload">
    <!-- 预览 -->
    <div v-if="modelValue" class="preview">
      <img :src="assetUrl(modelValue)" alt="封面预览" />
      <div class="mask" @click="removeImage">
        <el-icon><Delete /></el-icon>
        <span>移除</span>
      </div>
    </div>
    <!-- 上传按钮 -->
    <div v-else class="upload-box" @click="triggerUpload">
      <el-icon><Plus /></el-icon>
      <span>点击上传封面</span>
    </div>
    <!-- 隐藏 file input -->
    <input
      ref="fileInput"
      type="file"
      accept="image/*"
      style="display: none"
      @change="handleFileChange"
    />
  </div>
</template>

<script>
import { assetUrl } from '@/utils/asset'
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Delete } from '@element-plus/icons-vue'
import { uploadFile } from '@/api/file.js'

export default {
  name: 'ImageUpload',
  components: { Plus, Delete },
  props: {
    modelValue: {
      type: String,
      default: ''
    }
  },
  emits: ['update:modelValue', 'change'],
  setup(props, { emit }) {
    const fileInput = ref(null)

    const triggerUpload = () => {
      fileInput.value?.click()
    }

    const handleFileChange = async (e) => {
      const file = e.target.files[0]
      if (!file) return

      if (!file.type.startsWith('image/')) {
        ElMessage.error('请上传图片文件')
        return
      }

      if (file.size > 5 * 1024 * 1024) {
        ElMessage.error('图片不能超过5MB')
        return
      }

      try {
        const res = await uploadFile(file)
        console.log('📸 上传返回:', res)
        if (res) {
          emit('update:modelValue', res)
          emit('change', res)
          ElMessage.success('上传成功')
        }
      } catch (error) {
        console.error('上传失败:', error)
        ElMessage.error('上传失败，请稍后重试')
      }

      e.target.value = ''
    }

    const removeImage = () => {
      emit('update:modelValue', '')
      emit('change', '')
    }

    return {
      assetUrl,
      fileInput,
      triggerUpload,
      handleFileChange,
      removeImage,
    }
  }
}
</script>

<style scoped>
.image-upload {
  width: 200px;
  height: 150px;
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  overflow: hidden;
  position: relative;
  cursor: pointer;
  transition: border-color 0.3s;
}
.image-upload:hover {
  border-color: #409EFF;
}

.upload-box {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #8c939d;
  font-size: 14px;
}
.upload-box .el-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.preview {
  width: 100%;
  height: 100%;
  position: relative;
}
.preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.preview .mask {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
  opacity: 0;
  transition: opacity 0.3s;
}
.preview:hover .mask {
  opacity: 1;
}
.preview .mask .el-icon {
  font-size: 24px;
}
.preview .mask span {
  font-size: 13px;
  margin-top: 4px;
}
</style>