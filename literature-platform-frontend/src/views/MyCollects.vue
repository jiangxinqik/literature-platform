<template>
  <div class="my-collects-page">
    <!-- 顶部导航 -->
    <header class="page-header">
      <div class="header-content">
        <div class="header-left">
          <el-button type="text" @click="goBack" class="back-btn">
            <el-icon><ArrowLeft /></el-icon> 返回
          </el-button>
          <el-button type="text" @click="goToHome" class="back-btn" title="回首页">
            <el-icon><HomeFilled /></el-icon>
          </el-button>
          <h2>⭐ 我的收藏</h2>
          <span class="count-badge">共 {{ total }} 篇</span>
        </div>
        <div class="header-right">
          <UserDropdown />
        </div>
      </div>
    </header>

    <!-- 作品列表 -->
    <div class="collect-list" v-loading="loading">
      <div class="shelf-grid">
        <div
          v-for="article in articleList"
          :key="article.id"
          class="book-item"
          @click="goToDetail(article.id)"
        >
          <div class="book-cover">
            <img
              v-if="article.coverImage"
              :src="assetUrl(article.coverImage)"
              alt="封面"
            />
            <div v-else class="book-cover-placeholder">📖</div>
            <div
              v-if="article.isSerial === 1"
              class="book-status"
              :class="article.serialStatus === 'FINISHED' ? 'finished' : 'ongoing'"
            >
              {{ article.serialStatus === 'FINISHED' ? '已完结' : '连载中' }}
            </div>
          </div>
          <div class="book-detail">
            <div class="book-title">{{ article.title }}</div>
            <div class="book-author">作者：{{ article.authorName }}</div>
            
            <div class="book-meta">
              <template v-if="article.isSerial === 1">
                <span class="meta-serial" :class="article.serialStatus === 'FINISHED' ? 'finished' : 'ongoing'">
                  {{ article.serialStatus === 'FINISHED' ? '已完结' : '连载中' }}
                </span>
                <span class="meta-chapters">· {{ article.chapterCount || 0 }}章</span>
                <span class="meta-words">· 共{{ getWordCount(article.wordCount) }}</span>
              </template>
              <template v-else>
                <span class="meta-words">{{ getWordCount(article.wordCount) }}</span>
              </template>
              <span v-if="article.novelType" class="meta-type">· {{ article.novelType }}</span>
            </div>

            <!-- 🆕 标签变成普通文字 -->
            <div v-if="article.tags" class="book-tags-text">
              🏷️ {{ article.tags }}
            </div>

            <div class="book-summary">{{ article.summary || '暂无简介' }}</div>
            <div class="book-footer">
              <span>🕐 {{ formatDate(article.publishTime || article.createTime) }}</span>
              <span>❤️ {{ article.likeCount || 0 }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <el-empty
        v-if="!loading && articleList.length === 0"
        description="还没有收藏的作品，快去发现好文吧！"
      >
        <el-button type="primary" @click="goToHome">去首页逛逛</el-button>
      </el-empty>

      <!-- 分页 -->
      <div class="pagination-wrapper" v-if="total > pageSize">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadCollects"
          @current-change="loadCollects"
        />
      </div>
    </div>
  </div>
</template>

<script>
import { assetUrl } from '@/utils/asset'
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getMyCollects } from '@/api/collect.js'
import UserDropdown from '@/components/UserDropdown.vue'

export default {
  name: 'MyCollects',
  components: { UserDropdown },
  setup() {
    const router = useRouter()

    const loading = ref(false)
    const articleList = ref([])
    const total = ref(0)
    const pageNum = ref(1)
    const pageSize = ref(10)

    const loadCollects = async () => {
      loading.value = true
      try {
        const res = await getMyCollects(pageNum.value, pageSize.value)
        console.log('我的收藏返回数据:', res)
        // 🆕 修复：兼容多种返回格式
        let list = []
        if (res && res.list) {
          list = res.list
        } else if (Array.isArray(res)) {
          list = res
        } else if (res && res.data && res.data.list) {
          list = res.data.list
        }
        
        articleList.value = list
        total.value = res?.total || list.length || 0
      } catch (error) {
        console.error('加载收藏列表失败:', error)
        ElMessage.error('加载失败，请稍后重试')
      } finally {
        loading.value = false
      }
    }

    const goBack = () => {
      if (window.history.length > 1) {
        router.back()
      } else {
        router.push('/')
      }
    }

    const goToHome = () => {
      router.push('/')
    }

    const goToDetail = (id) => {
      router.push(`/article/${id}`)
    }

    const formatDate = (dateStr) => {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      const now = new Date()
      const diff = now - date
      if (diff < 60000) return '刚刚'
      if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
      if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
      if (diff < 604800000) return Math.floor(diff / 86400000) + '天前'
      return date.toLocaleDateString('zh-CN')
    }

    const getWordCount = (words) => {
      if (!words || words === 0) return '0字'
      if (words > 10000) return (words / 10000).toFixed(1) + '万字'
      return words + '字'
    }

    onMounted(() => {
      loadCollects()
    })

    return {
      assetUrl,
      loading,
      articleList,
      total,
      pageNum,
      pageSize,
      loadCollects,
      goBack,
      goToHome,
      goToDetail,
      formatDate,
      getWordCount,
    }
  },
}
</script>

<style scoped>
.my-collects-page {
  min-height: 100vh;
  background: #f5f0e8;
  padding-bottom: 40px;
}

.page-header {
  background: linear-gradient(135deg, #2c1810, #4a2c20);
  padding: 0 40px;
  height: 64px;
  display: flex;
  align-items: center;
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: 0 2px 12px rgba(0,0,0,0.3);
  margin-bottom: 20px;
}

.header-content {
  width: 100%;
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.header-left :deep(.el-button) {
  color: #f0d5b0;
}
.header-left :deep(.el-button:hover) {
  color: #fff;
  background: rgba(255,255,255,0.1);
}

.header-left h2 {
  font-size: 20px;
  font-weight: 600;
  color: #f0d5b0;
  margin: 0;
}

.count-badge {
  font-size: 13px;
  color: #f0d5b0;
  background: rgba(255,255,255,0.15);
  padding: 2px 12px;
  border-radius: 12px;
}

.collect-list {
  max-width: 1400px;
  margin: 0 auto;
  padding: 16px 40px;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.shelf-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 20px;
}

.book-item {
  display: flex;
  gap: 14px;
  padding: 14px 16px;
  background: #fffbf5;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(44, 24, 16, 0.06);
  cursor: pointer;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  min-width: 0;
  overflow: hidden;
}
.book-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 28px rgba(44, 24, 16, 0.14);
}

.book-cover {
  flex: 0 0 100px;
  width: 100px;
  aspect-ratio: 4/5;
  background: #e8ddd0;
  border-radius: 4px;
  overflow: hidden;
  position: relative;
}
.book-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.book-cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40px;
  color: #b5a89a;
  background: linear-gradient(135deg, #f0ebe3, #e8ddd0);
}
.book-status {
  position: absolute;
  bottom: 4px;
  right: 4px;
  padding: 1px 8px;
  border-radius: 8px;
  font-size: 10px;
  font-weight: 600;
  color: #fff;
}
.book-status.finished { background: #6f8f5f; }
.book-status.ongoing { background: #c08a4a; }

.book-detail {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  min-width: 0;
  padding: 2px 0;
  overflow: hidden;
}
.book-title {
  font-size: 15px;
  font-weight: 700;
  color: #2c1810;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
  word-break: break-all;
  max-width: 100%;
}
.book-author {
  font-size: 12px;
  color: #8b6b4f;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.book-meta {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  color: #a89888;
  overflow: hidden;
}
.book-summary {
  font-size: 12px;
  color: #7a6a5a;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.5;
  margin-top: 2px;
  word-break: break-all;
}
.book-footer {
  display: flex;
  justify-content: space-between;
  font-size: 11px;
  color: #a89888;
  margin-top: 4px;
  padding-top: 4px;
  border-top: 1px solid #f0ebe3;
}
.book-footer span:last-child { color: #d4885a; }

.meta-serial { font-weight: 600; }
.meta-serial.ongoing { color: #c08a4a; }
.meta-serial.finished { color: #6f8f5f; }
.meta-chapters { color: #a89888; }
.meta-type { color: #a89888; }
.meta-words { color: #a89888; }

/* 🆕 标签文字 */
.book-tags-text {
  font-size: 12px;
  color: #b07d4b;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-top: 2px;
}

@media (max-width: 1200px) {
  .shelf-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 16px; }
}
@media (max-width: 768px) {
  .shelf-grid { grid-template-columns: repeat(1, minmax(0, 1fr)); gap: 12px; }
  .page-header { padding: 0 16px; }
  .collect-list { padding: 12px 16px; }
  .book-cover { flex: 0 0 80px; width: 80px; }
  .book-item { padding: 10px 12px; }
  .book-title { font-size: 14px; }
}
@media (max-width: 480px) {
  .book-cover { flex: 0 0 70px; width: 70px; }
  .book-summary { display: none; }
  .book-item { gap: 10px; }
}
</style>