<template>
  <div class="chapter-read-page">
    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="10" animated />
    </div>

    <!-- 章节内容 -->
    <div v-else-if="chapter" class="chapter-reader">
      <!-- 顶部导航（🆕 去掉右侧的上下章按钮） -->
      <div class="read-nav">
        <div class="nav-left">
          <el-button type="text" @click="goBack" class="btn-back">
            <el-icon><ArrowLeft /></el-icon> 返回作品
          </el-button>
          <el-button type="text" @click="goHome" class="btn-back" title="回首页">
            <el-icon><HomeFilled /></el-icon>
          </el-button>
        </div>
        <div class="read-nav-info">
          <span class="title-text">{{ articleTitle }}</span>
          <span class="divider">|</span>
          <span class="chapter-text">{{ chapter.chapterNumber }} {{ chapter.chapterTitle || '' }}</span>
        </div>
        <div class="read-nav-placeholder">
          <ReportButton
            :article-id="article?.id"
            :is-owner="isOwner"
            :status="article?.status" />
        </div>
      </div>

      <!-- 章节正文 -->
      <div class="read-body">
        <h1 class="read-title">
          {{ chapter.chapterNumber }} {{ chapter.chapterTitle || '' }}
        </h1>
        <div class="read-meta">
          <span>📝 字数：{{ chapter.wordCount || 0 }}</span>
          <span>👁 {{ chapter.viewCount || 0 }}</span>
          <span>🕐 {{ formatDate(chapter.updateTime || chapter.createTime) }}</span>
        </div>
        <div class="read-content" v-html="formatContent(chapter.content)"></div>
      </div>

      <!-- 底部导航 -->
      <div class="read-footer">
        <el-button
          type="primary"
          plain
          :disabled="!hasPrev || navLoading"
          @click="goPrev"
        >
          <el-icon><ArrowLeft /></el-icon> 上一章
        </el-button>
        <el-button type="primary" plain @click="goBack">返回目录</el-button>
        <el-button
          type="primary"
          plain
          :disabled="!hasNext || navLoading"
          @click="goNext"
        >
          下一章 <el-icon><ArrowRight /></el-icon>
        </el-button>
      </div>
    </div>

    <!-- 章节不存在 -->
    <div v-else class="empty-container">
      <el-empty description="章节不存在或已被删除" />
      <el-button type="primary" @click="goBack">返回</el-button>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, ArrowRight } from '@element-plus/icons-vue'
import { getChapterById, getChapters } from '@/api/chapter.js'
import { getArticleDetail } from '@/api/article.js'
import ReportButton from '@/components/ReportButton.vue'

export default {
  name: 'ChapterRead',
  components: { ReportButton },
  setup() {
    const route = useRoute()
    const router = useRouter()

    const chapter = ref(null)
    const article = ref(null)
    const allChapters = ref([])
    const loading = ref(true)
    const navLoading = ref(false)

    const chapterId = computed(() => route.params.id)
    const articleTitle = computed(() => article.value?.title || '作品')

    // 作者本人阅读自己的连载时不显示举报按钮
    const isOwner = computed(() => {
      if (!article.value) return false
      try {
        const userStr = localStorage.getItem('user')
        const user = userStr ? JSON.parse(userStr) : null
        return !!user && user.id === article.value.authorId
      } catch (e) {
        return false
      }
    })

    const currentIndex = computed(() => {
      return allChapters.value.findIndex(ch => ch.id === chapter.value?.id)
    })

    const hasPrev = computed(() => currentIndex.value > 0)
    const hasNext = computed(() => currentIndex.value < allChapters.value.length - 1)

    const fetchData = async () => {
      if (!chapterId.value) {
        ElMessage.error('章节ID不存在')
        router.push('/')
        return
      }

      loading.value = true
      try {
        const chapterRes = await getChapterById(chapterId.value)
        if (!chapterRes) {
          ElMessage.error('章节不存在')
          return
        }
        chapter.value = chapterRes

        if (chapterRes.articleId) {
          const articleRes = await getArticleDetail(chapterRes.articleId)
          if (articleRes) {
            article.value = articleRes
          }
        }

        if (chapterRes.articleId) {
          const chaptersRes = await getChapters(chapterRes.articleId)
          allChapters.value = chaptersRes || []
        }
      } catch (error) {
        console.error('获取章节失败:', error)
        ElMessage.error('加载失败，请稍后重试')
      } finally {
        loading.value = false
      }
    }

    const formatContent = (content) => {
      if (!content) return ''
      return content.split('\n').filter(line => line.trim()).join('<br>')
    }

    const formatDate = (dateStr) => {
      if (!dateStr) return '未知时间'
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    }

    const goBack = () => {
      if (article.value) {
        router.push(`/article/${article.value.id}`)
      } else {
        router.push('/')
      }
    }
    const goHome = () => router.push('/')

    const goPrev = async () => {
      if (!hasPrev.value || navLoading.value) return
      navLoading.value = true
      try {
        const prevChapter = allChapters.value[currentIndex.value - 1]
        await router.push(`/chapter/${prevChapter.id}`)
        await fetchData()
      } catch (error) {
        console.error('跳转失败:', error)
      } finally {
        navLoading.value = false
      }
    }

    const goNext = async () => {
      if (!hasNext.value || navLoading.value) return
      navLoading.value = true
      try {
        const nextChapter = allChapters.value[currentIndex.value + 1]
        await router.push(`/chapter/${nextChapter.id}`)
        await fetchData()
      } catch (error) {
        console.error('跳转失败:', error)
      } finally {
        navLoading.value = false
      }
    }

    onMounted(() => {
      fetchData()
    })

    return {
      loading,
      chapter,
      article,
      articleTitle,
      isOwner,
      hasPrev,
      hasNext,
      navLoading,
      formatContent,
      formatDate,
      goBack,
      goHome,
      goPrev,
      goNext
    }
  }
}
</script>

<style scoped>
.chapter-read-page {
  min-height: 100vh;
  background: #f5f0e8;
  padding: 20px;
}

.loading-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 40px;
  background: #fffbf5;
  border-radius: 6px;
}

.chapter-reader {
  max-width: 900px;
  margin: 0 auto;
  background: #fffbf5;
  border-radius: 6px;
  box-shadow: 0 2px 20px rgba(44, 24, 16, 0.08);
  padding: 32px 48px;
}

.empty-container {
  max-width: 900px;
  margin: 0 auto;
  text-align: center;
  padding: 80px 0;
  background: #fffbf5;
  border-radius: 6px;
}

.read-nav {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 16px;
  border-bottom: 1px solid #e8ddd0;
  margin-bottom: 24px;
  flex-wrap: wrap;
  gap: 10px;
}

.nav-left {
  display: flex;
  align-items: center;
  gap: 2px;
  flex-shrink: 0;
}

.read-nav-info {
  font-size: 15px;
  color: #5a4a3a;
  /* 🆕 防溢出 */
  max-width: 60%;
  display: flex;
  align-items: center;
  gap: 8px;
  overflow: hidden;
}

.read-nav-placeholder {
  display: flex;
  align-items: center;
  gap: 8px;
}

.title-text, .chapter-text {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 250px;
}

.read-nav-info .divider {
  color: #d5c8b8;
}

.btn-back {
  font-size: 15px;
  color: #8b6b4f;
}
.btn-back:hover {
  color: #2c1810;
}

.read-body {
  font-family: Georgia, 'Source Han Serif SC', 'Noto Serif CJK SC', 'Songti SC', 'STSong', SimSun, serif;
  color: #3d2c1e;
  line-height: 2;
  font-size: 17px;
  padding: 8px 0;
}

.read-title {
  font-size: 24px;
  font-weight: 700;
  color: #2c1810;
  text-align: center;
  margin: 0 0 8px 0;
  font-family: Georgia, 'Source Han Serif SC', 'Noto Serif CJK SC', 'Songti SC', 'STSong', SimSun, serif;
  /* 🆕 防溢出 */
  word-break: break-word;
}

.read-meta {
  display: flex;
  justify-content: center;
  gap: 18px;
  font-size: 13px;
  color: #a89888;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0ebe3;
  flex-wrap: wrap;
}

.read-content {
  white-space: pre-wrap;
  word-break: break-word;
  font-size: 18px;
  line-height: 2.2;
}

.read-content :deep(p) {
  margin-bottom: 16px;
}

.read-footer {
  display: flex;
  justify-content: center;
  gap: 16px;
  padding-top: 24px;
  border-top: 1px solid #e8ddd0;
  margin-top: 28px;
  flex-wrap: wrap;
}

@media (max-width: 768px) {
  .chapter-reader {
    padding: 16px;
  }
  .read-nav {
    flex-direction: column;
    align-items: flex-start;
  }
  .read-nav-info {
    max-width: 100%;
  }
  .read-title {
    font-size: 20px;
  }
  .read-content {
    font-size: 16px;
  }
  .read-footer {
    flex-direction: column;
    align-items: center;
  }
  .read-footer .el-button {
    width: 100%;
  }
}
</style>