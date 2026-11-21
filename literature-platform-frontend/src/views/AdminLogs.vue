<template>
  <div class="admin-logs">
    <!-- 标题 -->
    <div class="page-header">
      <h2>📋 系统日志</h2>
      <div class="header-actions">
        <el-tag type="info">共 {{ total }} 条</el-tag>
        <el-button type="success" size="small" @click="handleExport" :loading="exporting">
          📥 导出Excel
        </el-button>
        <el-button type="danger" size="small" @click="handleClearAll" :disabled="total === 0">
          🗑️ 清空日志
        </el-button>
        <el-button type="primary" size="small" @click="loadLogs" :loading="loading">
          🔄 刷新
        </el-button>
      </div>
    </div>

    <!-- 搜索栏 -->
    <div class="filter-bar">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="用户名">
          <el-input
            v-model="searchForm.username"
            placeholder="输入用户名"
            clearable
            style="width: 150px"
          />
        </el-form-item>
        <el-form-item label="操作类型">
          <el-select v-model="searchForm.operation" placeholder="全部" clearable style="width: 120px">
            <el-option label="登录" value="LOGIN" />
            <el-option label="登出" value="LOGOUT" />
            <el-option label="发布" value="CREATE" />
            <el-option label="修改" value="UPDATE" />
            <el-option label="删除" value="DELETE" />
            <el-option label="点赞" value="LIKE" />
            <el-option label="收藏" value="COLLECT" />
            <el-option label="评论" value="COMMENT" />
            <el-option label="审核通过" value="APPROVE" />
            <el-option label="审核拒绝" value="REJECT" />
            <el-option label="导出" value="EXPORT" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 100px">
            <el-option label="成功" :value="1" />
            <el-option label="失败" :value="0" />
          </el-select>
        </el-form-item>
        
        <!-- 🆕 日期范围选择器，自动禁选 30 天前 -->
        <el-form-item label="操作时间">
          <el-date-picker
            v-model="timeRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            :disabled-date="disabledDate"
            style="width: 260px"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch">🔍 搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 日志列表 -->
    <el-table
      :data="tableData"
      v-loading="loading"
      border
      stripe
      style="width: 100%"
    >
      <el-table-column prop="id" label="ID" width="60" align="center" />
      <el-table-column prop="username" label="用户" width="100" align="center">
        <template #default="{ row }">
          <span v-if="row.username">{{ row.username }}</span>
          <span v-else style="color:#a08e7c;">未登录</span>
        </template>
      </el-table-column>
      <el-table-column prop="operation" label="操作类型" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="getOperationType(row.operation)" size="small">
            {{ getOperationLabel(row.operation) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="method" label="请求方法" min-width="180">
        <template #default="{ row }">
          <span style="font-size:12px;color:#4a3626;">{{ row.method }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="70" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
            {{ row.status === 1 ? '成功' : '失败' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="ip" label="IP" width="140" align="center">
        <template #default="{ row }">
          <span style="font-size:12px;color:#7a6552;">{{ row.ip || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="costTime" label="耗时(ms)" width="80" align="center">
        <template #default="{ row }">
          <span :style="{ color: row.costTime > 1000 ? '#cf5a4a' : '#5f9e4f' }">
            {{ row.costTime || 0 }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="操作时间" width="170" align="center">
        <template #default="{ row }">
          {{ formatDate(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="80" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" plain @click="viewDetail(row)">
            详情
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrapper">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadLogs"
        @current-change="loadLogs"
      />
    </div>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="📄 日志详情" width="600px">
      <div v-if="detailData" class="detail-content">
        <div class="detail-row">
          <span class="detail-label">ID：</span>
          <span class="detail-value">{{ detailData.id }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">用户：</span>
          <span class="detail-value">{{ detailData.username || '未登录' }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">操作类型：</span>
          <span class="detail-value">{{ getOperationLabel(detailData.operation) }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">请求方法：</span>
          <span class="detail-value" style="font-size:12px;">{{ detailData.method }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">请求参数：</span>
          <span class="detail-value" style="font-size:12px;word-break:break-all;">{{ detailData.params || '无' }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">IP地址：</span>
          <span class="detail-value">{{ detailData.ip || '-' }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">浏览器：</span>
          <span class="detail-value" style="font-size:12px;">{{ detailData.userAgent || '-' }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">状态：</span>
          <span class="detail-value">
            <el-tag :type="detailData.status === 1 ? 'success' : 'danger'" size="small">
              {{ detailData.status === 1 ? '成功' : '失败' }}
            </el-tag>
          </span>
        </div>
        <div class="detail-row" v-if="detailData.errorMsg">
          <span class="detail-label">错误信息：</span>
          <span class="detail-value" style="color:#cf5a4a;font-size:12px;">{{ detailData.errorMsg }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">耗时：</span>
          <span class="detail-value">{{ detailData.costTime || 0 }} ms</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">操作时间：</span>
          <span class="detail-value">{{ formatDate(detailData.createTime) }}</span>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getLogs, deleteLog, clearAllLogs } from '@/api/log'
import { exportLogs } from '@/api/export'

export default {
  name: 'AdminLogs',
  setup() {
    const loading = ref(false)
    const exporting = ref(false)
    const tableData = ref([])
    const total = ref(0)
    const pageNum = ref(1)
    const pageSize = ref(20)
    const detailVisible = ref(false)
    const detailData = ref(null)

    // 🆕 日期范围数组 [开始日期, 结束日期]
    const timeRange = ref([])

    const searchForm = reactive({
      username: '',
      operation: '',
      status: '',
      startTime: '', // 拼好的完整时间 yyyy-MM-dd 00:00:00
      endTime: ''    // 拼好的完整时间 yyyy-MM-dd 23:59:59
    })

    // 🆕 禁用超过 30 天的日期
    const disabledDate = (time) => {
      const thirtyDaysAgo = new Date()
      thirtyDaysAgo.setDate(thirtyDaysAgo.getDate() - 30)
      thirtyDaysAgo.setHours(0, 0, 0, 0)
      return time.getTime() < thirtyDaysAgo.getTime()
    }

    // 加载日志
    const loadLogs = async () => {
      loading.value = true
      try {
        // 🆕 处理日期范围：开始拼 00:00:00，结束拼 23:59:59
        if (timeRange.value && timeRange.value.length === 2 && timeRange.value[0] && timeRange.value[1]) {
          searchForm.startTime = timeRange.value[0] + ' 00:00:00'
          searchForm.endTime = timeRange.value[1] + ' 23:59:59'
        } else {
          searchForm.startTime = ''
          searchForm.endTime = ''
        }

        const res = await getLogs(pageNum.value, pageSize.value, searchForm)
        if (res && res.list) {
          tableData.value = res.list
          total.value = res.total || 0
        } else if (Array.isArray(res)) {
          tableData.value = res
          total.value = res.length
        } else {
          tableData.value = []
          total.value = 0
        }
      } catch (error) {
        console.error('加载日志失败:', error)
        ElMessage.error('加载失败')
      } finally {
        loading.value = false
      }
    }

    // 导出日志
    const handleExport = async () => {
      exporting.value = true
      try {
        await exportLogs({
          username: searchForm.username || undefined,
          operation: searchForm.operation || undefined,
          status: searchForm.status !== '' ? searchForm.status : undefined,
          startTime: searchForm.startTime || undefined,
          endTime: searchForm.endTime || undefined
        })
        ElMessage.success('导出成功')
      } catch (error) {
        console.error('导出失败:', error)
        ElMessage.error('导出失败，请稍后重试')
      } finally {
        exporting.value = false
      }
    }

    // 搜索
    const handleSearch = () => {
      pageNum.value = 1
      loadLogs()
    }

    // 重置搜索
    const resetSearch = () => {
      searchForm.username = ''
      searchForm.operation = ''
      searchForm.status = ''
      timeRange.value = [] // 清空日期范围
      searchForm.startTime = ''
      searchForm.endTime = ''
      pageNum.value = 1
      loadLogs()
    }

    // 查看详情
    const viewDetail = (row) => {
      detailData.value = row
      detailVisible.value = true
    }

    // 清空日志
    const handleClearAll = async () => {
      try {
        await ElMessageBox.confirm('确定要清空所有日志吗？此操作不可恢复！', '⚠️ 警告', {
          confirmButtonText: '确定清空',
          cancelButtonText: '取消',
          type: 'error'
        })
        await clearAllLogs()
        ElMessage.success('清空成功')
        loadLogs()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('清空失败:', error)
          ElMessage.error('清空失败')
        }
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
        minute: '2-digit',
        second: '2-digit'
      })
    }

    // 操作类型标签颜色
    const getOperationType = (operation) => {
      const map = {
        'LOGIN': 'primary',
        'LOGOUT': 'info',
        'CREATE': 'success',
        'UPDATE': 'warning',
        'DELETE': 'danger',
        'LIKE': 'primary',
        'COLLECT': 'warning',
        'COMMENT': 'info',
        'APPROVE': 'success',
        'REJECT': 'danger',
        'EXPORT': 'primary'
      }
      return map[operation] || 'info'
    }

    // 操作类型中文名
    const getOperationLabel = (operation) => {
      const map = {
        'LOGIN': '登录',
        'LOGOUT': '登出',
        'CREATE': '发布',
        'UPDATE': '修改',
        'DELETE': '删除',
        'LIKE': '点赞',
        'COLLECT': '收藏',
        'COMMENT': '评论',
        'APPROVE': '审核通过',
        'REJECT': '审核拒绝',
        'EXPORT': '导出'
      }
      return map[operation] || operation || '未知'
    }

    onMounted(() => {
      loadLogs()
    })

    return {
      loading,
      exporting,
      tableData,
      total,
      pageNum,
      pageSize,
      searchForm,
      timeRange,
      disabledDate,
      detailVisible,
      detailData,
      loadLogs,
      handleExport,
      handleSearch,
      resetSearch,
      viewDetail,
      handleClearAll,
      formatDate,
      getOperationType,
      getOperationLabel
    }
  }
}
</script>

<style scoped>
.admin-logs {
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

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.filter-bar {
  margin-bottom: 16px;
  padding: 16px;
  background: #f2e9db;
  border-radius: 8px;
}

.filter-bar .el-form-item {
  margin-bottom: 0;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.detail-content {
  padding: 4px 0;
}

.detail-row {
  display: flex;
  padding: 8px 0;
  border-bottom: 1px solid #f7f1e8;
}

.detail-row:last-child {
  border-bottom: none;
}

.detail-label {
  width: 90px;
  color: #7a6552;
  flex-shrink: 0;
}

.detail-value {
  color: #2c1810;
  word-break: break-all;
}
</style>