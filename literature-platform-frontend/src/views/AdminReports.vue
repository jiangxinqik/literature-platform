<template>
  <div class="admin-reports-page">
    <div class="page-header">
      <h2>🚩 举报管理</h2>
      <span class="total-count">
        共 {{ total }} 条举报
        <el-tag v-if="pendingCount > 0" type="warning" size="small" class="pending-tag">
          待处理 {{ pendingCount }}
        </el-tag>
      </span>
    </div>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <el-input
        v-model="keyword"
        placeholder="搜索作品标题或举报人..."
        style="width: 260px"
        clearable
        @keyup.enter="handleSearch"
        @clear="handleSearch"
      />
      <el-select
        v-model="filterStatus"
        placeholder="全部状态"
        clearable
        style="width: 160px"
        @change="handleSearch"
      >
        <el-option label="全部" value="" />
        <el-option label="待处理" :value="0" />
        <el-option label="属实已下架" :value="1" />
        <el-option label="不属实已驳回" :value="2" />
      </el-select>
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <el-button @click="resetFilter">重置</el-button>
    </div>

    <!-- 举报列表 -->
    <div class="table-wrapper" v-loading="loading">
      <el-table :data="reportList" style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" align="center" />

        <el-table-column label="被举报作品" min-width="210">
          <template #default="{ row }">
            <el-link type="primary" :underline="false" @click="goArticle(row.articleId)">
              {{ row.articleTitle || '（作品已删除）' }}
            </el-link>
            <el-tag
              size="small"
              :type="row.articleStatus === 1 ? 'success' : 'info'"
              class="status-mini">
              {{ row.articleStatusText || '—' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="reporterName" label="举报人" width="110" />

        <el-table-column label="举报类型" width="110" align="center">
          <template #default="{ row }">
            <el-tag size="small" type="warning">{{ row.reasonText }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="补充说明" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">{{ row.reasonDetail || '—' }}</template>
        </el-table-column>

        <el-table-column prop="createTime" label="举报时间" width="160" align="center" />

        <el-table-column label="状态" width="120" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="statusTagType(row.status)">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="170" align="center">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button size="small" type="danger" @click="openHandle(row, true)">属实下架</el-button>
              <el-button size="small" @click="openHandle(row, false)">驳回</el-button>
            </template>
            <span v-else class="handled-info">
              {{ row.handlerName || '—' }}
              <br />
              <span class="handled-time">{{ row.handleTime }}</span>
            </span>
          </template>
        </el-table-column>

        <el-table-column label="处理备注" min-width="170" show-overflow-tooltip>
          <template #default="{ row }">{{ row.handleRemark || '—' }}</template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && reportList.length === 0" description="暂无举报记录" />

      <div class="pagination-bar" v-if="total > 0">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next"
          :total="total"
          :page-sizes="[10, 20, 50]"
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          @current-change="loadReports"
          @size-change="handleSizeChange"
        />
      </div>
    </div>

    <!-- 处理弹窗 -->
    <el-dialog
      v-model="handleDialogVisible"
      :title="handleForm.approved ? '✅ 核实属实 · 下架作品' : '❌ 核实不属实 · 驳回举报'"
      width="480px">
      <div class="handle-tip" :class="handleForm.approved ? 'tip-danger' : 'tip-info'">
        <template v-if="handleForm.approved">
          下架后作品会变为「待编辑」，作者会收到通知并可修改后重新提交；举报人也会收到结果通知。
        </template>
        <template v-else>
          驳回后作品不受任何影响，举报人会收到「未认定违规」的通知。
        </template>
      </div>
      <el-form label-width="80px">
        <el-form-item :label="handleForm.approved ? '下架原因' : '处理备注'">
          <el-input
            v-model="handleForm.remark"
            type="textarea"
            :rows="3"
            maxlength="200"
            show-word-limit
            :placeholder="handleForm.approved ? '将作为下架原因通知作者（选填）' : '选填'" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleDialogVisible = false">取消</el-button>
        <el-button
          :type="handleForm.approved ? 'danger' : 'primary'"
          :loading="handleSubmitting"
          @click="confirmHandle">
          {{ handleForm.approved ? '确认下架' : '确认驳回' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getAdminReports, handleReport, getPendingReportCount } from '@/api/report.js'

export default {
  name: 'AdminReports',
  setup() {
    const router = useRouter()

    const loading = ref(false)
    const reportList = ref([])
    const total = ref(0)
    const pageNum = ref(1)
    const pageSize = ref(10)
    const keyword = ref('')
    const filterStatus = ref('')
    const pendingCount = ref(0)

    const handleDialogVisible = ref(false)
    const handleSubmitting = ref(false)
    const handleForm = ref({ id: null, approved: true, remark: '' })

    const loadReports = async () => {
      loading.value = true
      try {
        const params = { pageNum: pageNum.value, pageSize: pageSize.value }
        if (keyword.value && keyword.value.trim()) {
          params.keyword = keyword.value.trim()
        }
        // 0 是有效值，不能用 if (filterStatus.value) 判断
        if (filterStatus.value !== '' && filterStatus.value !== null && filterStatus.value !== undefined) {
          params.status = filterStatus.value
        }
        const res = await getAdminReports(params)
        reportList.value = res?.list || []
        total.value = res?.total || 0
      } catch (e) {
        reportList.value = []
        total.value = 0
      } finally {
        loading.value = false
      }
    }

    const loadPending = async () => {
      try {
        const res = await getPendingReportCount()
        pendingCount.value = typeof res === 'number' ? res : 0
      } catch (e) {
        pendingCount.value = 0
      }
    }

    const handleSearch = () => {
      pageNum.value = 1
      loadReports()
    }

    const resetFilter = () => {
      keyword.value = ''
      filterStatus.value = ''
      pageNum.value = 1
      loadReports()
    }

    const handleSizeChange = () => {
      pageNum.value = 1
      loadReports()
    }

    const statusTagType = (status) => {
      if (status === 0) return 'warning'
      if (status === 1) return 'danger'
      return 'info'
    }

    const goArticle = (articleId) => {
      if (articleId) {
        router.push(`/article/${articleId}`)
      }
    }

    const openHandle = (row, approved) => {
      handleForm.value = { id: row.id, approved, remark: '' }
      handleDialogVisible.value = true
    }

    const confirmHandle = async () => {
      if (handleSubmitting.value) return
      handleSubmitting.value = true
      try {
        await handleReport(handleForm.value.id, {
          approved: handleForm.value.approved,
          remark: handleForm.value.remark || null
        })
        ElMessage.success(handleForm.value.approved ? '已核实属实，作品已下架' : '已驳回该举报')
        handleDialogVisible.value = false
        await loadReports()
        loadPending()
      } catch (e) {
        // 拦截器已弹提示
      } finally {
        handleSubmitting.value = false
      }
    }

    onMounted(() => {
      loadReports()
      loadPending()
    })

    return {
      loading,
      reportList,
      total,
      pageNum,
      pageSize,
      keyword,
      filterStatus,
      pendingCount,
      handleDialogVisible,
      handleSubmitting,
      handleForm,
      loadReports,
      handleSearch,
      resetFilter,
      handleSizeChange,
      statusTagType,
      goArticle,
      openHandle,
      confirmHandle
    }
  }
}
</script>

<style scoped>
.admin-reports-page {
  padding: 20px 30px;
  min-height: 100vh;
  background: #f2e9db;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 22px;
  font-weight: 600;
  color: #2c1810;
  margin: 0;
}

.total-count {
  font-size: 14px;
  color: #7a6552;
  display: flex;
  align-items: center;
  gap: 8px;
}

.pending-tag {
  margin-left: 4px;
}

.filter-bar {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 12px;
  background: #fffdf9;
  padding: 16px 20px;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}

.table-wrapper {
  background: #fffdf9;
  border-radius: 8px;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}

.status-mini {
  margin-left: 6px;
}

.handled-info {
  font-size: 12px;
  color: #4a3626;
  line-height: 1.5;
}

.handled-time {
  color: #907c68;
}

.pagination-bar {
  padding: 16px 0;
  display: flex;
  justify-content: center;
}

.handle-tip {
  font-size: 13px;
  line-height: 1.7;
  padding: 10px 12px;
  border-radius: 4px;
  margin-bottom: 16px;
}

.tip-danger {
  color: #a33;
  background: #fef0f0;
  border-left: 3px solid #cf5a4a;
}

.tip-info {
  color: #556;
  background: #f4f4f5;
  border-left: 3px solid #7a6552;
}
</style>
