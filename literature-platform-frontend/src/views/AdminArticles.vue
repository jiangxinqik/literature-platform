<template>
  <div class="admin-articles">
    <div class="page-header">
      <h2>📚 作品管理</h2>
      <el-tag type="info">共 {{ total }} 条</el-tag>
    </div>

    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="关键词">
        <el-input v-model="searchForm.keyword" placeholder="搜索标题/作者" clearable @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="分类">
        <el-select v-model="searchForm.category" placeholder="全部分类" clearable @change="handleSearch">
          <el-option
            v-for="c in categoryList"
            :key="c.id"
            :label="c.name"
            :value="c.name"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="作品类型">
        <el-select v-model="searchForm.novelType" placeholder="全部类型" clearable @change="handleSearch">
          <el-option
            v-for="t in novelTypeList"
            :key="t"
            :label="t"
            :value="t"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="searchForm.status" placeholder="全部状态" clearable @change="handleSearch">
          <el-option label="已发布" :value="1" />
          <el-option label="审核中" :value="3" />
          <el-option label="待编辑" :value="4" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">🔍 搜索</el-button>
        <el-button @click="resetSearch">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="tableData" v-loading="loading" border stripe style="width: 100%">
      <el-table-column prop="id" label="ID" width="70" align="center" sortable />
      <el-table-column label="标题" min-width="180">
        <template #default="{ row }">
          <el-link type="primary" @click="goToDetail(row.id)" :underline="false">{{ row.title }}</el-link>
        </template>
      </el-table-column>
      <el-table-column prop="authorName" label="作者" width="100" align="center" sortable />
      <el-table-column prop="novelType" label="作品类型" width="90" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.novelType" size="small" type="info">{{ row.novelType }}</el-tag>
          <span v-else style="color:#c0c4cc;">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100" align="center" sortable>
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      
      <el-table-column label="操作" width="360" align="center" fixed="right">
        <template #default="{ row }">
          <!-- 审核中 -->
          <div v-if="row.status === 3">
            <el-button type="success" size="small" @click="handleApprove(row.id)">✅ 通过</el-button>
            <el-button type="danger" size="small" @click="openReasonDialog(row.id, 'reject')">❌ 不通过</el-button>
          </div>
          
          <!-- 已发布 -->
          <div v-else-if="row.status === 1">
            <el-button type="warning" size="small" plain @click="openReasonDialog(row.id, 'withdraw')">⛔ 违规下架</el-button>
          </div>

          <!-- 待编辑：查看原因 -->
          <div v-else-if="row.status === 4">
            <el-button type="primary" size="small" plain @click="showReason(row)">📋 查看原因</el-button>
          </div>

          <!-- 其他 -->
          <div v-else>
            <span style="color:#7a6552;font-size:12px;">-</span>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-model:current-page="pageNum"
      v-model:page-size="pageSize"
      :total="total"
      :page-sizes="[10, 20, 50, 100]"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="fetchData"
      @current-change="fetchData"
      style="margin-top: 20px; justify-content: flex-end"
    />

    <!-- 🆕 填写原因弹窗 -->
    <el-dialog v-model="reasonDialogVisible" :title="reasonDialogTitle" width="500px">
      <el-form label-width="80px">
        <el-form-item label="原因">
          <el-input
            v-model="reasonForm.reason"
            type="textarea"
            :rows="4"
            placeholder="请输入原因（选填），作者会收到通知并看到此原因"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reasonDialogVisible = false">取消</el-button>
        <el-button :type="reasonForm.action === 'reject' ? 'danger' : 'warning'" @click="submitReason" :loading="reasonSubmitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 🆕 展示原因弹窗（审核员查看） -->
    <el-dialog v-model="viewReasonDialogVisible" title="📋 下架 / 打回原因" width="500px">
      <div style="white-space: pre-wrap; color: #2c1810; line-height: 1.8;">
        {{ viewReasonText }}
      </div>
      <template #footer>
        <el-button type="primary" @click="viewReasonDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminArticles, approveArticle, rejectArticle, withdrawArticle } from '@/api/admin'
import { getCategoryList } from '@/api/category'

export default {
  name: 'AdminArticles',
  setup() {
    const router = useRouter()
    const loading = ref(false)
    const tableData = ref([])
    const total = ref(0)
    const pageNum = ref(1)
    const pageSize = ref(10)

    const searchForm = reactive({ keyword: '', category: '', novelType: '', status: '' })
    const categoryList = ref([])
    const novelTypeList = ['玄幻', '都市', '言情', '科幻', '悬疑', '武侠', '历史', '奇幻', '游戏', '轻小说', '其他']

    // 填写原因弹窗
    const reasonDialogVisible = ref(false)
    const reasonSubmitting = ref(false)
    const reasonDialogTitle = ref('')
    const reasonForm = reactive({ id: null, action: '', reason: '' })

    // 展示原因弹窗
    const viewReasonDialogVisible = ref(false)
    const viewReasonText = ref('')

    const fetchData = async () => {
      loading.value = true
      try {
        const params = {
          page: pageNum.value,
          size: pageSize.value,
          keyword: searchForm.keyword || undefined,
          category: searchForm.category || undefined,
          novelType: searchForm.novelType || undefined,
          status: searchForm.status !== '' ? searchForm.status : undefined
        }
        const res = await getAdminArticles(params)
        let list = []
        let totalCount = 0
        if (res && res.list) {
          list = res.list
          totalCount = res.total || 0
        } else if (res && res.data && res.data.list) {
          list = res.data.list
          totalCount = res.data.total || 0
        }
        tableData.value = list
        total.value = totalCount
      } catch (error) {
        console.error('获取失败', error)
        ElMessage.error('获取数据失败')
      } finally {
        loading.value = false
      }
    }

    const handleSearch = () => {
      pageNum.value = 1
      fetchData()
    }

    const resetSearch = () => {
      searchForm.keyword = ''
      searchForm.category = ''
      searchForm.novelType = ''
      searchForm.status = ''
      pageNum.value = 1
      fetchData()
    }

    const loadCategories = async () => {
      try {
        const res = await getCategoryList(1, 100)
        const list = Array.isArray(res) ? res : (res?.list || res?.data || [])
        categoryList.value = list
      } catch (e) {
        console.error('加载分类失败', e)
      }
    }

    const handleApprove = async (id) => {
      try {
        await ElMessageBox.confirm('确定要审核通过该作品吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'success'
        })
        // 成功提示已统一为双参返回，data 是 null；能 await 到这里就是成功（失败会 reject 进 catch）
        await approveArticle(id)
        ElMessage.success('操作成功 ✅')
        fetchData()
      } catch (error) {
        if (error !== 'cancel') ElMessage.error('操作失败')
      }
    }

    const openReasonDialog = (id, action) => {
      reasonForm.id = id
      reasonForm.action = action
      reasonForm.reason = ''
      reasonDialogTitle.value = action === 'reject' ? '❌ 审核不通过' : '⛔ 违规下架'
      reasonDialogVisible.value = true
    }

    const submitReason = async () => {
      reasonSubmitting.value = true
      try {
        // 成功提示已统一为双参返回，data 是 null；能 await 到这里就是成功
        if (reasonForm.action === 'reject') {
          await rejectArticle(reasonForm.id, reasonForm.reason)
        } else {
          await withdrawArticle(reasonForm.id, reasonForm.reason)
        }
        ElMessage.success('操作成功')
        reasonDialogVisible.value = false
        fetchData()
      } catch (error) {
        ElMessage.error('操作失败')
      } finally {
        reasonSubmitting.value = false
      }
    }

    // 🆕 审核员查看原因（同步作者端的逻辑）
    const showReason = (row) => {
      if (row.withdrawType === 'AUTHOR') {
        viewReasonText.value = '作者本人主动下架'
      } else {
        viewReasonText.value = row.rejectReason && row.rejectReason.trim() !== ''
          ? row.rejectReason
          : '审核员未填写具体原因'
      }
      viewReasonDialogVisible.value = true
    }

    const goToDetail = (id) => router.push(`/article/${id}`)

    const getStatusType = (status) => {
      const map = { 0: 'info', 1: 'success', 2: 'danger', 3: 'warning', 4: 'danger' }
      return map[status] || 'info'
    }

    const getStatusLabel = (status) => {
      const map = { 0: '草稿', 1: '已发布', 2: '已撤回', 3: '审核中', 4: '待编辑' }
      return map[status] || '未知'
    }

    onMounted(() => {
      fetchData()
      loadCategories()
    })

    return {
      loading, tableData, total, pageNum, pageSize, searchForm, categoryList, novelTypeList,
      fetchData, handleSearch, resetSearch, handleApprove,
      reasonDialogVisible, reasonSubmitting, reasonForm, reasonDialogTitle, openReasonDialog, submitReason,
      viewReasonDialogVisible, viewReasonText, showReason,
      goToDetail, getStatusType, getStatusLabel
    }
  }
}
</script>

<style scoped>
.admin-articles {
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
.page-header h2 { margin: 0; color: #2c1810; }
.search-form {
  margin-bottom: 16px;
  padding: 16px;
  background: #f2e9db;
  border-radius: 8px;
}
.search-form .el-form-item { margin-bottom: 0; }
</style>