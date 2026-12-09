<template>
  <div class="my-articles-page">
    <header class="page-header">
      <div class="header-content">
        <div class="header-left">
          <el-button type="text" @click="goBack" class="back-btn">
            <el-icon><ArrowLeft /></el-icon> 返回
          </el-button>
          <el-button type="text" @click="goHome" class="back-btn" title="回首页">
            <el-icon><HomeFilled /></el-icon>
          </el-button>
          <h2>我的作品</h2>
        </div>
        <div class="header-right">
          <el-button type="primary" @click="goToCreate" class="create-btn">
            <el-icon><Plus /></el-icon> 写新作品
          </el-button>
          <UserDropdown />
        </div>
      </div>
    </header>

    <div class="tab-bar">
      <el-tabs v-model="activeTab" @tab-change="switchTab">
        <el-tab-pane label="我的作品" name="normal" />
        <el-tab-pane label="回收站" name="recycle" />
      </el-tabs>
    </div>

    <div v-if="activeTab === 'normal'" class="filter-bar">
      <el-select v-model="filterStatus" placeholder="全部状态" clearable @change="loadArticles" style="width: 130px;">
        <el-option label="全部" value="" />
        <el-option label="已发布" :value="1" />
        <el-option label="草稿" :value="0" />
        <el-option label="待审核" :value="3" />
        <el-option label="待编辑" :value="4" />
      </el-select>
      <el-select v-model="filterCategory" placeholder="全部分类" clearable @change="loadArticles" style="width: 150px;">
        <el-option v-for="c in categoryList" :key="c.id" :label="c.name" :value="c.name" />
      </el-select>
      <el-select v-model="filterNovelType" placeholder="全部类型" clearable @change="loadArticles" style="width: 130px;">
        <el-option v-for="t in novelTypeList" :key="t" :label="t" :value="t" />
      </el-select>
      <el-input v-model="keyword" placeholder="搜索作品标题..." prefix-icon="Search" style="width: 220px;" clearable @keyup.enter="loadArticles" @clear="loadArticles" />
      <el-button type="primary" @click="loadArticles" class="search-btn">搜索</el-button>
    </div>

    <div v-if="activeTab === 'normal'" class="article-list" v-loading="loading">
      <el-table :data="articleList" style="width: 100%" class="custom-table">
        <el-table-column label="封面" width="80" align="center">
          <template #default="{ row }">
            <img v-if="row.coverImage" :src="assetUrl(row.coverImage)" class="cover-thumb" alt="封面" />
            <div v-else class="cover-thumb cover-thumb--empty">📖</div>
          </template>
        </el-table-column>

        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="title-link" @click="goToDetail(row.id)">{{ row.title }}</span>
          </template>
        </el-table-column>
        
        <el-table-column prop="novelType" label="作品类型" width="90">
          <template #default="{ row }">
            <el-tag v-if="row.novelType" size="small" type="info">{{ row.novelType }}</el-tag>
            <span v-else style="color:#c0c4cc;">-</span>
          </template>
        </el-table-column>
        
        <el-table-column prop="statusText" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <!-- 🆕 操作列：顺序 查看 -> 编辑 -> 发布/下架/重新发布 -> 删除 -> 查看下架原因 -->
        <el-table-column label="操作" width="500" fixed="right">
          <template #default="{ row }">
            <!-- 1. 查看 -->
            <el-button size="small" type="primary" @click="goToDetail(row.id)">查看</el-button>

            <!-- 草稿：编辑 + 发布 + 删除 -->
            <template v-if="row.status === 0">
              <el-button size="small" type="primary" plain @click="goToEdit(row.id)">✏️ 编辑</el-button>
              <el-button size="small" type="success" @click="handlePublishDraft(row.id)">🚀 发布</el-button>
              <el-button size="small" type="danger" plain @click="handleDelete(row)">🗑️ 删除</el-button>
            </template>

            <!-- 已发布：编辑 + 下架 + 删除 -->
            <template v-else-if="row.status === 1">
              <el-button size="small" type="primary" plain @click="goToEdit(row.id)" :disabled="!row.canEdit">✏️ 编辑</el-button>
              <el-button size="small" type="warning" plain @click="handleAuthorWithdraw(row)">⛔ 下架</el-button>
              <el-button size="small" type="danger" plain @click="handleDelete(row)">🗑️ 删除</el-button>
            </template>

            <!-- 待编辑：编辑 + 重新发布 + 删除 + 查看下架原因 -->
            <template v-else-if="row.status === 4">
              <el-button size="small" type="primary" plain @click="goToEdit(row.id)">✏️ 编辑</el-button>
              <el-button size="small" type="danger" @click="handleRepublish(row)">🚀 重新发布</el-button>
              <el-button size="small" type="danger" plain @click="handleDelete(row)">🗑️ 删除</el-button>
              <el-button size="small" type="info" plain @click="showReason(row)">📋 查看下架原因</el-button>
            </template>

            <!-- 待审核：无操作 -->
            <template v-else>
              <span style="color:#c08a4a;font-size:12px;margin-left:8px;">⏳ 审核中</span>
            </template>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && articleList.length === 0" description="还没有作品，快去创作吧！" />
    </div>

    <div v-if="activeTab === 'normal'" class="pagination-wrapper">
      <el-pagination
        v-model:page-size="pageSize"
        v-model:current-page="pageNum"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadArticles"
        @current-change="loadArticles"
      />
    </div>

    <!-- 回收站视图 -->
    <div v-if="activeTab === 'recycle'" class="article-list" v-loading="loading">
      <el-table :data="recycleList" style="width: 100%" class="custom-table">
        <el-table-column label="封面" width="80" align="center">
          <template #default="{ row }">
            <img v-if="row.coverImage" :src="assetUrl(row.coverImage)" class="cover-thumb" alt="封面" />
            <div v-else class="cover-thumb cover-thumb--empty">📖</div>
          </template>
        </el-table-column>

        <el-table-column prop="title" label="标题" min-width="240" show-overflow-tooltip />

        <el-table-column prop="statusText" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="success" @click="handleRestore(row)">↩️ 恢复</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && recycleList.length === 0" description="回收站是空的" />
    </div>

    <el-dialog v-model="reasonDialogVisible" title="📋 下架 / 打回原因" width="500px">
      <div style="white-space: pre-wrap; color: #3d2c1e; line-height: 1.8;">
        {{ reasonText || '未知原因' }}
      </div>
      <template #footer>
        <el-button type="primary" @click="reasonDialogVisible = false">我知道了</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Plus } from '@element-plus/icons-vue'
import { getMyArticles, resubmitArticle, publishDraft, authorWithdraw, deleteArticle, getRecycleBin, restoreArticle } from '@/api/article.js'
import { getEnabledCategories } from '@/api/category.js'
import { assetUrl } from '@/utils/asset'
import UserDropdown from '@/components/UserDropdown.vue'

export default {
  name: 'MyArticles',
  components: { UserDropdown },
  setup() {
    const router = useRouter()
    const loading = ref(false)
    const articleList = ref([])
    const total = ref(0)
    const pageNum = ref(1)
    const pageSize = ref(10)
    const filterStatus = ref('')
    const keyword = ref('')
    const filterCategory = ref('')
    const categoryList = ref([])
    const filterNovelType = ref('')
    const novelTypeList = ['玄幻', '都市', '言情', '科幻', '悬疑', '武侠', '历史', '奇幻', '游戏', '轻小说', '其他']
    const activeTab = ref('normal') // normal | recycle
    const recycleList = ref([])

    const reasonDialogVisible = ref(false)
    const reasonText = ref('')

    const loadArticles = async () => {
      loading.value = true
      try {
        const res = await getMyArticles({
          pageNum: pageNum.value,
          pageSize: pageSize.value,
          status: filterStatus.value !== '' ? filterStatus.value : undefined,
          keyword: keyword.value || undefined,
          category: filterCategory.value !== '' ? filterCategory.value : undefined,
          novelType: filterNovelType.value !== '' ? filterNovelType.value : undefined,
        })
        articleList.value = res?.list || []
        total.value = res?.total || 0
      } catch (error) {
        console.error('加载失败:', error)
        ElMessage.error('加载失败')
      } finally {
        loading.value = false
      }
    }

    const goBack = () => {
      if (window.history.length > 1) router.back()
      else router.push('/')
    }
    const goHome = () => router.push('/')

    const goToDetail = (id) => router.push(`/article/${id}`)
    const goToEdit = (id) => router.push(`/article/edit/${id}`)
    const goToCreate = () => router.push('/article/create')

    const showReason = (row) => {
      reasonText.value = row.rejectReason || ''
      reasonDialogVisible.value = true
    }

    const handlePublishDraft = async (id) => {
      try {
        await ElMessageBox.confirm('确定要发布该草稿吗？发布后将在首页展示。', '提示', {
          confirmButtonText: '确定发布',
          cancelButtonText: '取消',
          type: 'warning'
        })
        const res = await publishDraft(id)
        if (res) {
          ElMessage.success('发布成功！')
          loadArticles()
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(error?.msg || '发布失败，请检查是否已填写正文')
        }
      }
    }

    const handleAuthorWithdraw = async (row) => {
      try {
        await ElMessageBox.confirm('确定要下架该作品吗？下架后读者将无法看到。', '提示', {
          confirmButtonText: '确定下架',
          cancelButtonText: '取消',
          type: 'warning'
        })
        const res = await authorWithdraw(row.id)
        if (res) {
          ElMessage.success('作品已下架')
          loadArticles()
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(error?.msg || '操作失败')
        }
      }
    }

    const handleDelete = async (row) => {
      try {
        await ElMessageBox.confirm(`确定要删除作品《${row.title}》吗？此操作不可恢复！`, '提示', {
          confirmButtonText: '确定删除',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await deleteArticle(row.id)
        ElMessage.success('删除成功')
        loadArticles()
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(error?.msg || '删除失败')
        }
      }
    }

    const handleRepublish = async (row) => {
      try {
        await ElMessageBox.confirm('确定要重新发布该作品吗？', '提示', {
          confirmButtonText: '确定重新发布',
          cancelButtonText: '取消',
          type: 'warning'
        })
        const res = await resubmitArticle(row.id)
        if (res) {
          // 🆕 提示语要跟实际结果一致：
          //   作者主动下架（AUTHOR）→ 后端直接置为「已发布」，不需要审核
          //   审核员违规下架（AUDITOR）→ 后端置为「审核中」，需要再审一遍
          ElMessage.success(row.withdrawType === 'AUTHOR' ? '已重新发布' : '已提交审核')
          loadArticles()
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(error?.msg || '操作失败')
        }
      }
    }

    const getStatusType = (status) => {
      const map = { 0: 'info', 1: 'success', 2: 'info', 3: 'primary', 4: 'danger' }
      return map[status] || 'info'
    }

    const getStatusLabel = (status) => {
      const map = { 0: '草稿', 1: '已发布', 2: '已撤回', 3: '待审核', 4: '待编辑' }
      return map[status] || '未知'
    }

    const loadCategories = async () => {
      try {
        const res = await getEnabledCategories()
        categoryList.value = Array.isArray(res) ? res : (res?.list || res?.data || [])
      } catch (error) {
        console.error('加载分类失败:', error)
      }
    }

    const loadRecycleBin = async () => {
      loading.value = true
      try {
        const res = await getRecycleBin()
        recycleList.value = Array.isArray(res) ? res : (res?.list || res?.data || [])
      } catch (error) {
        console.error('加载回收站失败:', error)
        ElMessage.error('加载回收站失败')
      } finally {
        loading.value = false
      }
    }

    const switchTab = (tab) => {
      activeTab.value = tab
      if (tab === 'recycle') loadRecycleBin()
      else loadArticles()
    }

    const handleRestore = async (row) => {
      try {
        await ElMessageBox.confirm(`确定要恢复作品《${row.title}》吗？恢复后将回到正常作品列表。`, '提示', {
          confirmButtonText: '确定恢复',
          cancelButtonText: '取消',
          type: 'warning'
        })
        const res = await restoreArticle(row.id)
        if (res) {
          ElMessage.success('作品已恢复')
          loadRecycleBin()
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(error?.msg || '恢复失败')
        }
      }
    }

    onMounted(() => {
      loadArticles()
      loadCategories()
    })

    return {
      loading, articleList, total, pageNum, pageSize, filterStatus, keyword,
      filterCategory, categoryList, filterNovelType, novelTypeList, activeTab, recycleList,
      reasonDialogVisible, reasonText, showReason,
      loadArticles, goBack, goHome, goToDetail, goToEdit, goToCreate,
      handlePublishDraft, handleAuthorWithdraw, handleDelete, handleRepublish,
      handleRestore, switchTab,
      getStatusType, getStatusLabel, assetUrl
    }
  },
}
</script>

<style scoped>
.my-articles-page {
  min-height: 100vh;
  background: #f5f0e8;
  padding: 0 40px 40px;

  /* 顶部「写新作品」「搜索」按钮用暖棕色系（与首页一致）。
     表格操作栏按钮用原版 Element 默认亮色（见 .article-list 里的变量覆盖）。 */
  --el-color-primary: #8b6b4f;
  --el-color-primary-light-3: #a8875f;
  --el-color-primary-light-5: #c2a888;
  --el-color-primary-light-7: #dbcaaf;
  --el-color-primary-light-8: #e8ddd0;
  --el-color-primary-light-9: #f3ece2;
  --el-color-primary-dark-2: #6f543d;

  --el-color-success: #6f8f5f;
  --el-color-success-light-3: #98ad83;
  --el-color-success-light-5: #b4c6a4;
  --el-color-success-light-7: #d0dcc4;
  --el-color-success-light-8: #e1e8d9;
  --el-color-success-light-9: #eef3ea;
  --el-color-success-dark-2: #58724b;

  --el-color-warning: #c08a4a;
  --el-color-warning-light-3: #cfa96f;
  --el-color-warning-light-5: #ddc29a;
  --el-color-warning-light-7: #e9d7bc;
  --el-color-warning-light-8: #f0e2ce;
  --el-color-warning-light-9: #faf1e4;
  --el-color-warning-dark-2: #9a6e3b;

  --el-color-danger: #b45a45;
  --el-color-danger-light-3: #c67f6d;
  --el-color-danger-light-5: #d7a296;
  --el-color-danger-light-7: #e6c4bc;
  --el-color-danger-light-8: #eed7d1;
  --el-color-danger-light-9: #f8ebe7;
  --el-color-danger-dark-2: #904836;

  --el-color-error: #b45a45;
  --el-color-info: #9a8b7c;
}
.page-header { background: linear-gradient(135deg, #2c1810, #4a2c20); padding: 0 40px; height: 64px; display: flex; align-items: center; position: sticky; top: 0; z-index: 100; box-shadow: 0 2px 12px rgba(0,0,0,0.3); margin: 0 -40px 20px; }
.header-content { width: 100%; max-width: 1400px; margin: 0 auto; display: flex; justify-content: space-between; align-items: center; }
.header-left { display: flex; align-items: center; gap: 16px; }
.back-btn { font-size: 15px; color: #f0d5b0; }
.back-btn:hover { color: #fff; background: rgba(255,255,255,0.1); }
.header-left h2 { font-size: 20px; font-weight: 600; color: #f0d5b0; margin: 0; letter-spacing: 2px; }
.header-right { display: flex; align-items: center; gap: 10px; }
.create-btn { background: #f0d5b0; color: #2c1810; border: none; font-weight: 600; }
.create-btn:hover { background: #e8c8a0; }
.tab-bar { background: #fffbf5; padding: 4px 20px 0; border-radius: 8px; margin-bottom: 16px; box-shadow: 0 2px 8px rgba(44, 24, 16, 0.06); border: 1px solid #e8ddd0; }
.filter-bar { background: #fffbf5; padding: 16px 20px; border-radius: 8px; margin-bottom: 20px; display: flex; gap: 12px; flex-wrap: wrap; align-items: center; box-shadow: 0 2px 8px rgba(44, 24, 16, 0.06); border: 1px solid #e8ddd0; }
.search-btn { background: #8b6b4f; border-color: #8b6b4f; }
.search-btn:hover { background: #7a5d43; border-color: #7a5d43; }
.article-list {
  background: #fffbf5;
  border-radius: 8px;
  padding: 20px;
  min-height: 400px;
  box-shadow: 0 2px 8px rgba(44, 24, 16, 0.06);
  border: 1px solid #e8ddd0;

  /* 操作栏按钮用原版 Element 默认亮色（蓝/绿/黄/红）。
     外层 .my-articles-page 的暖棕变量只作用于顶部「写新作品」「搜索」，
     这里覆盖回默认亮色，让表格操作按钮一眼可辨。 */
  --el-color-primary: #409eff;
  --el-color-primary-light-3: #79bbff;
  --el-color-primary-light-5: #a0cfff;
  --el-color-primary-light-7: #c6e2ff;
  --el-color-primary-light-8: #d9ecff;
  --el-color-primary-light-9: #ecf5ff;
  --el-color-primary-dark-2: #337ecc;

  --el-color-success: #67c23a;
  --el-color-success-light-3: #95d475;
  --el-color-success-light-5: #b3e19d;
  --el-color-success-light-7: #d1edc4;
  --el-color-success-light-8: #e1f3d8;
  --el-color-success-light-9: #f0f9eb;
  --el-color-success-dark-2: #529b2e;

  --el-color-warning: #e6a23c;
  --el-color-warning-light-3: #eebe77;
  --el-color-warning-light-5: #f3d19e;
  --el-color-warning-light-7: #f8e3c5;
  --el-color-warning-light-8: #faecd8;
  --el-color-warning-light-9: #fdf6ec;
  --el-color-warning-dark-2: #b88230;

  --el-color-danger: #f56c6c;
  --el-color-danger-light-3: #f89898;
  --el-color-danger-light-5: #fab6b6;
  --el-color-danger-light-7: #fcd3d3;
  --el-color-danger-light-8: #fde2e2;
  --el-color-danger-light-9: #fef0f0;
  --el-color-danger-dark-2: #c45656;

  --el-color-error: #f56c6c;
  --el-color-info: #909399;
}
.cover-thumb { width: 48px; height: 64px; object-fit: cover; border-radius: 4px; display: block; box-shadow: 0 1px 4px rgba(44, 24, 16, 0.18); }
.cover-thumb--empty { display: flex; align-items: center; justify-content: center; background: #f0ebe3; color: #b6a893; font-size: 20px; }
.title-link { color: #8b6b4f; font-weight: 600; cursor: pointer; }
.title-link:hover { color: #2c1810; text-decoration: underline; }
:deep(.el-table) { background-color: transparent; }
:deep(.el-table tr) { background-color: transparent; }
:deep(.el-table th.el-table__cell) { background-color: #f5f0e8; color: #5a4a3a; }
:deep(.el-table td.el-table__cell) { border-bottom: 1px solid #f0ebe3; }
:deep(.el-table .cell) { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.pagination-wrapper { margin-top: 20px; display: flex; justify-content: flex-end; background: #fffbf5; padding: 16px 20px; border-radius: 8px; box-shadow: 0 2px 8px rgba(44, 24, 16, 0.06); border: 1px solid #e8ddd0; }
.article-list .el-empty { padding: 60px 0; }
</style>