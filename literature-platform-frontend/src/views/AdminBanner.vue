<template>
  <div class="admin-banner">
    <div class="page-header">
      <h2>🎠 轮播图管理</h2>
      <el-tag type="info">共 {{ total }} 张</el-tag>
    </div>

    <div class="toolbar">
      <el-button type="primary" @click="openAddDialog">➕ 新增轮播图</el-button>
    </div>

    <el-table :data="tableData" v-loading="loading" border stripe style="width: 100%">
      <el-table-column prop="id" label="ID" width="70" align="center" />
      
      <el-table-column label="预览" width="120" align="center">
        <template #default="{ row }">
          <el-image
            v-if="row.imageUrl"
            :src="assetUrl(row.imageUrl)"
            fit="cover"
            style="width: 80px; height: 50px; border-radius: 4px;"
          >
            <template #error>
              <div style="width:80px;height:50px;background:#ece0cf;border-radius:4px;display:flex;align-items:center;justify-content:center;font-size:12px;color:#999">无图</div>
            </template>
          </el-image>
          <span v-else style="color:#a08e7c;font-size:12px;">无图片</span>
        </template>
      </el-table-column>

      <el-table-column prop="title" label="标题" min-width="150">
        <template #default="{ row }">
          <span v-if="row.title">{{ row.title }}</span>
          <span v-else style="color:#a08e7c;font-size:12px;">未设置标题</span>
        </template>
      </el-table-column>

      <el-table-column prop="linkType" label="链接类型" width="120" align="center">
        <template #default="{ row }">
          <el-tag size="small" :type="row.linkType === 'ARTICLE' ? 'success' : 'info'">
            {{ row.linkType === 'ARTICLE' ? '作品' : '外部链接' }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column prop="linkUrl" label="跳转链接" min-width="150" show-overflow-tooltip>
        <template #default="{ row }">
          <span v-if="row.linkUrl" style="font-size:12px;color:#b06a2c;">{{ row.linkUrl }}</span>
          <span v-else style="color:#a08e7c;font-size:12px;">未设置</span>
        </template>
      </el-table-column>

      <el-table-column prop="sortOrder" label="排序号" width="90" align="center" />

      <el-table-column prop="status" label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-switch
            v-model="row.status"
            :active-value="1"
            :inactive-value="0"
            @change="handleStatusChange(row)"
          />
        </template>
      </el-table-column>

      <el-table-column prop="createTime" label="创建时间" width="150" align="center">
        <template #default="{ row }">
          {{ formatDate(row.createTime) }}
        </template>
      </el-table-column>

      <el-table-column label="操作" width="200" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" plain @click="openEditDialog(row)">
            ✏️ 编辑
          </el-button>
          <el-button type="danger" size="small" plain @click="handleDelete(row.id)">
            🗑️ 删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" @close="resetForm">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="formData.title" placeholder="请输入轮播图标题（选填）" maxlength="50" show-word-limit />
        </el-form-item>

        <el-form-item label="图片地址" prop="imageUrl">
          <div class="image-upload-wrapper">
            <el-input v-model="formData.imageUrl" placeholder="请输入图片URL，或点击下方上传" style="margin-bottom:10px;" />
            <ImageUpload v-model="formData.imageUrl" @upload-success="handleUploadSuccess" />
          </div>
        </el-form-item>

        <el-form-item label="链接类型" prop="linkType">
          <el-radio-group v-model="formData.linkType">
            <el-radio value="ARTICLE">作品</el-radio>
            <el-radio value="URL">外部链接</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="跳转链接" prop="linkUrl">
          <el-input v-model="formData.linkUrl" placeholder="输入链接地址" />
          <div style="font-size:12px;color:#7a6552;margin-top:4px;">
            <template v-if="formData.linkType === 'ARTICLE'">
              示例：/article/1（跳转到作品详情页）
            </template>
            <template v-else>
              示例：https://example.com（跳转到外部链接）
            </template>
          </div>
        </el-form-item>

        <el-form-item label="排序号" prop="sortOrder">
          <el-input-number v-model="formData.sortOrder" :min="0" :max="999" controls-position="right" style="width: 100%" />
          <div style="font-size:12px;color:#7a6552;margin-top:4px;">数字越小越靠前</div>
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { assetUrl } from '@/utils/asset'
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getBannerList,
  addBanner,
  updateBanner,
  deleteBanner,
  updateBannerStatus
} from '@/api/banner'
import ImageUpload from '@/components/ImageUpload.vue'

export default {
  name: 'AdminBanner',
  components: { ImageUpload },
  setup() {
    const loading = ref(false)
    const submitting = ref(false)
    const tableData = ref([])
    const total = ref(0)
    const dialogVisible = ref(false)
    const dialogTitle = ref('新增轮播图')
    const isEdit = ref(false)
    const formRef = ref(null)

    const formData = reactive({
      id: null,
      title: '',
      imageUrl: '',
      linkType: 'ARTICLE',
      linkUrl: '',
      sortOrder: 0,
      status: 1
    })

    const formRules = {
      imageUrl: [{ required: true, message: '请上传图片', trigger: 'blur' }],
      linkType: [{ required: true, message: '请选择链接类型', trigger: 'change' }]
    }

    const fetchData = async () => {
      loading.value = true
      try {
        const res = await getBannerList()
        const list = Array.isArray(res) ? res : (res?.list || res?.data || [])
        tableData.value = list
        total.value = list.length
      } catch (error) {
        console.error('加载轮播图失败:', error)
        ElMessage.error('加载失败')
      } finally {
        loading.value = false
      }
    }

    const openAddDialog = () => {
      isEdit.value = false
      dialogTitle.value = '➕ 新增轮播图'
      dialogVisible.value = true
      resetFormData()
      if (formRef.value) formRef.value.clearValidate()
    }

    const openEditDialog = (row) => {
      isEdit.value = true
      dialogTitle.value = '✏️ 编辑轮播图'
      dialogVisible.value = true
      resetFormData()
      nextTick(() => {
        formData.id = row.id
        formData.title = row.title || ''
        formData.imageUrl = row.imageUrl || ''
        formData.linkType = row.linkType || 'ARTICLE'
        formData.linkUrl = row.linkUrl || ''
        formData.sortOrder = row.sortOrder || 0
        formData.status = row.status
      })
      if (formRef.value) formRef.value.clearValidate()
    }

    const resetFormData = () => {
      formData.id = null
      formData.title = ''
      formData.imageUrl = ''
      formData.linkType = 'ARTICLE'
      formData.linkUrl = ''
      formData.sortOrder = 0
      formData.status = 1
    }

    const handleUploadSuccess = (url) => {
      formData.imageUrl = url
      ElMessage.success('图片上传成功')
    }

    const submitForm = async () => {
      if (!formRef.value) return
      try {
        await formRef.value.validate()
        submitting.value = true

        let linkUrl = formData.linkUrl
        if (formData.linkType === 'ARTICLE' && linkUrl && !linkUrl.startsWith('/article/')) {
          linkUrl = `/article/${linkUrl}`
        }

        const submitData = {
          id: formData.id,
          title: formData.title,
          imageUrl: formData.imageUrl,
          linkType: formData.linkType,
          linkUrl: linkUrl,
          sortOrder: formData.sortOrder,
          status: formData.status
        }

        let res
        if (isEdit.value) {
          res = await updateBanner(submitData)
        } else {
          res = await addBanner(submitData)
        }

        // ✅ 兼容字符串和对象
        if (res === '更新成功' || res === '添加成功' || res?.code === 200) {
          ElMessage.success(isEdit.value ? '更新成功 ✅' : '添加成功 ✅')
          dialogVisible.value = false
          fetchData()
        } else {
          ElMessage.error(res?.msg || (isEdit.value ? '更新失败' : '添加失败'))
        }
      } catch (error) {
        if (error !== false) {
          console.error('提交失败:', error)
          ElMessage.error('操作失败')
        }
      } finally {
        submitting.value = false
      }
    }

    const resetForm = () => {
      resetFormData()
      if (formRef.value) formRef.value.resetFields()
    }

    const handleDelete = async (id) => {
      try {
        await ElMessageBox.confirm('确定要删除该轮播图吗？', '确认删除', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        const res = await deleteBanner(id)
        // ✅ 兼容字符串和对象
        if (res === '删除成功' || res?.code === 200) {
          ElMessage.success('删除成功 🗑️')
          fetchData()
        } else {
          ElMessage.error(res?.msg || '删除失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除失败:', error)
          ElMessage.error('删除失败')
        }
      }
    }

    const handleStatusChange = async (row) => {
      try {
        const res = await updateBannerStatus(row.id, row.status)
        // ✅ 兼容字符串和对象
        if (res === '状态更新成功' || res?.code === 200) {
          ElMessage.success('状态更新成功')
        } else {
          ElMessage.error(res?.msg || '状态更新失败')
          row.status = row.status === 1 ? 0 : 1
        }
      } catch (error) {
        console.error('状态更新失败:', error)
        ElMessage.error('状态更新失败')
        row.status = row.status === 1 ? 0 : 1
      }
    }

    const formatDate = (dateStr) => {
      if (!dateStr) return '-'
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    }

    onMounted(() => {
      fetchData()
    })

    return {
      assetUrl,
      loading,
      submitting,
      tableData,
      total,
      dialogVisible,
      dialogTitle,
      isEdit,
      formRef,
      formData,
      formRules,
      fetchData,
      openAddDialog,
      openEditDialog,
      handleUploadSuccess,
      submitForm,
      resetForm,
      handleDelete,
      handleStatusChange,
      formatDate
    }
  }
}
</script>

<style scoped>
.admin-banner {
  padding: 20px;
  background: #fffdf9;
  border-radius: 8px;
  min-height: calc(100vh - 120px);
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 2px solid #ece0cf;
}
.page-header h2 {
  margin: 0;
  color: #2c1810;
}
.toolbar {
  margin-bottom: 16px;
}
/* 操作列按钮不换行：两个按钮紧凑排列 */
:deep(.el-table__fixed-right) .el-button + .el-button {
  margin-left: 8px;
}
:deep(.el-table .cell) {
  white-space: nowrap;
}
.image-upload-wrapper {
  width: 100%;
}
:deep(.el-form-item:last-child) {
  margin-bottom: 0;
}
</style>