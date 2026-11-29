<template>
  <div class="admin-categories">
    <!-- 标题 -->
    <div class="page-header">
      <h2>🏷️ 分类管理</h2>
      <el-tag type="info">共 {{ total }} 个分类</el-tag>
    </div>

    <!-- 工具栏：新增 + 导出 -->
    <div class="toolbar">
      <el-button type="primary" @click="openAddDialog">➕ 新增分类</el-button>
      <el-button type="success" @click="handleExport">📊 导出Excel</el-button>
    </div>

    <!-- 分类表格 -->
    <el-table
      :data="tableData"
      v-loading="loading"
      border
      stripe
      style="width: 100%"
    >
      <el-table-column prop="id" label="ID" width="80" align="center" sortable />
      <el-table-column prop="name" label="分类名称" width="200" sortable />
      <el-table-column prop="description" label="描述" min-width="200">
        <template #default="{ row }">
          <span v-if="row.description">{{ row.description }}</span>
          <span v-else style="color:#a08e7c;font-size:12px">暂无描述</span>
        </template>
      </el-table-column>
      <el-table-column prop="sortOrder" label="排序号" width="120" align="center" sortable />
      <el-table-column prop="status" label="状态" width="120" align="center" sortable>
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180" align="center" sortable>
        <template #default="{ row }">
          {{ formatDate(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" plain @click="openEditDialog(row)">
            ✏️ 编辑
          </el-button>
          <el-button type="danger" size="small" plain @click="handleDelete(row.id, row.name)">
            🗑️ 删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      v-model:current-page="pageNum"
      v-model:page-size="pageSize"
      :total="total"
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next"
      @size-change="fetchData"
      @current-change="fetchData"
      style="margin-top: 16px; justify-content: flex-end"
    />

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      @close="resetForm"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="80px"
      >
        <el-form-item label="分类名称" prop="name">
          <el-input
            v-model="formData.name"
            placeholder="请输入分类名称"
            maxlength="20"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入分类描述（选填）"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="排序号" prop="sortOrder">
          <el-input-number
            v-model="formData.sortOrder"
            :min="0"
            :max="999"
            controls-position="right"
            style="width: 100%"
          />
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
        <el-button type="primary" @click="submitForm" :loading="submitting">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getCategoryList,
  addCategory,
  updateCategory,
  deleteCategory
} from '@/api/category'
import { exportCategories } from '@/api/export'  // 🆕 导入导出方法

export default {
  name: 'AdminCategories',
  setup() {
    const loading = ref(false)
    const submitting = ref(false)
    const tableData = ref([])
    const total = ref(0)
    const pageNum = ref(1)
    const pageSize = ref(10)
    const dialogVisible = ref(false)
    const dialogTitle = ref('新增分类')
    const isEdit = ref(false)
    const formRef = ref(null)

    const formData = reactive({
      id: null,
      name: '',
      description: '',
      sortOrder: 0,
      status: 1
    })

    const formRules = {
      name: [
        { required: true, message: '请输入分类名称', trigger: 'blur' },
        { min: 1, max: 20, message: '分类名称长度在 1-20 个字符', trigger: 'blur' }
      ],
      sortOrder: [
        { required: true, message: '请输入排序号', trigger: 'blur' }
      ],
      status: [
        { required: true, message: '请选择状态', trigger: 'change' }
      ]
    }

    // 加载分类列表
    const fetchData = async () => {
      loading.value = true
      try {
        const res = await getCategoryList(pageNum.value, pageSize.value)
        console.log('分类列表返回:', res)

        const list = Array.isArray(res) ? res : (res?.list || res?.data || [])
        tableData.value = list
        total.value = res?.total || list.length || 0

        console.log('分类数据:', tableData.value)
      } catch (error) {
        console.error('获取分类列表失败:', error)
        ElMessage.error('获取数据失败')
      } finally {
        loading.value = false
      }
    }

    // 打开新增对话框
    const openAddDialog = () => {
      isEdit.value = false
      dialogTitle.value = '➕ 新增分类'
      dialogVisible.value = true
      formData.id = null
      formData.name = ''
      formData.description = ''
      formData.sortOrder = 0
      formData.status = 1
      if (formRef.value) {
        formRef.value.clearValidate()
      }
    }

    // 打开编辑对话框
    const openEditDialog = (row) => {
      isEdit.value = true
      dialogTitle.value = '✏️ 编辑分类'
      dialogVisible.value = true
      formData.id = row.id
      formData.name = row.name
      formData.description = row.description || ''
      formData.sortOrder = row.sortOrder || 0
      formData.status = row.status
      if (formRef.value) {
        formRef.value.clearValidate()
      }
    }

    // 提交表单
    const submitForm = async () => {
      if (!formRef.value) return
      try {
        await formRef.value.validate()
        submitting.value = true

        let res
        if (isEdit.value) {
          res = await updateCategory(formData)
        } else {
          res = await addCategory(formData)
        }

        console.log('提交结果:', res)

        // 拦截器已拆包，res 非空即成功
        if (res) {
          ElMessage.success(isEdit.value ? '更新成功 ✅' : '添加成功 ✅')
          dialogVisible.value = false
          fetchData()
        } else {
          ElMessage.error(isEdit.value ? '更新失败' : '添加失败')
        }
      } catch (error) {
        if (error !== false) {
          console.error('提交失败:', error)
          const msg = error?.msg || '操作失败'
          ElMessage.error(msg)
        }
      } finally {
        submitting.value = false
      }
    }

    // 重置表单
    const resetForm = () => {
      if (formRef.value) {
        formRef.value.resetFields()
      }
    }

    // 删除分类
    const handleDelete = async (id, name) => {
      try {
        await ElMessageBox.confirm(
          `确定要删除分类「${name}」吗？如果该分类下有作品，将无法删除！`,
          '⚠️ 警告',
          {
            confirmButtonText: '确定删除',
            cancelButtonText: '取消',
            type: 'error'
          }
        )
        const res = await deleteCategory(id)
        if (res) {
          ElMessage.success('删除成功 🗑️')
          fetchData()
        } else {
          ElMessage.error('删除失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除失败:', error)
          const msg = error?.msg || '删除失败'
          ElMessage.error(msg)
        }
      }
    }

    // 🆕 导出分类列表
    const handleExport = async () => {
      try {
        await exportCategories()
        ElMessage.success('导出成功 ✅')
      } catch (error) {
        console.error('导出失败:', error)
        ElMessage.error('导出失败，请稍后重试')
      }
    }

    // 格式化时间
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
      loading,
      submitting,
      tableData,
      total,
      pageNum,
      pageSize,
      dialogVisible,
      dialogTitle,
      isEdit,
      formRef,
      formData,
      formRules,
      fetchData,
      openAddDialog,
      openEditDialog,
      submitForm,
      resetForm,
      handleDelete,
      handleExport,   // 🆕 导出方法
      formatDate
    }
  }
}
</script>

<style scoped>
.admin-categories {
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
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

:deep(.el-form-item:last-child) {
  margin-bottom: 0;
}
</style>