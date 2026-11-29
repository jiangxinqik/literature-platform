<template>
  <div class="content-read-page">
    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="10" animated />
    </div>

    <!-- 内容 -->
    <div v-else-if="content" class="content-reader">
      <!-- 顶部导航 -->
      <div class="read-nav">
        <div class="nav-left">
          <el-button type="text" @click="goBack" class="btn-back">
            <el-icon><ArrowLeft /></el-icon> 返回
          </el-button>
          <el-button type="text" @click="goHome" class="btn-back" title="回首页">
            <el-icon><HomeFilled /></el-icon>
          </el-button>
        </div>
        <div class="read-nav-info">
          <span class="nav-title">{{ content.title }}</span>
        </div>
        <div class="read-nav-actions">
          <ReportButton
            :article-id="content.id"
            :is-owner="isOwner"
            :status="content.status" />
        </div>
      </div>

      <!-- 正文 -->
      <div class="read-body">
        <h1 class="read-title">{{ content.title }}</h1>
        <div class="read-meta">
          <span>✍️ {{ content.authorName }}</span>
          <span>📂 {{ content.category || '未分类' }}</span>
          <span>👁 {{ content.viewCount || 0 }}</span>
          <span>❤️ {{ content.likeCount || 0 }}</span>
          <span>💬 {{ content.commentCount || 0 }}</span>
        </div>
        <div class="read-content" v-html="formatContent(content.content)"></div>
      </div>

      <!-- 底部 -->
      <div class="read-footer">
        <el-button type="primary" @click="goBack">返回</el-button>
      </div>
    </div>

    <!-- 内容不存在 -->
    <div v-else class="empty-container">
      <el-empty description="作品不存在或已被删除" />
      <el-button type="primary" @click="goBack">返回首页</el-button>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getArticleDetail } from '@/api/article.js' // 🆕 修复：用查文章接口
import ReportButton from '@/components/ReportButton.vue'

export default {
  name: 'ContentRead',
  components: { ReportButton },
  setup() {
    const route = useRoute()
    const router = useRouter()

    const loading = ref(true)
    const content = ref(null)

    const fetchContent = async () => {
      const id = route.params.id
      if (!id) {
        ElMessage.error('作品ID不存在')
        router.push('/')
        return
      }

      loading.value = true
      try {
        // 🆕 修复：单篇阅读页通过文章ID查详情
        const res = await getArticleDetail(id)
        if (res) {
          content.value = res
        } else {
          ElMessage.error('获取内容失败')
        }
      } catch (error) {
        console.error('获取内容失败:', error)
        ElMessage.error('加载失败，请稍后重试')
      } finally {
        loading.value = false
      }
    }

    const formatContent = (content) => {
      if (!content) return ''
      return content.split('\n').filter(line => line.trim()).join('<br>')
    }

    // 作者本人阅读时不显示举报按钮
    const isOwner = computed(() => {
      if (!content.value) return false
      try {
        const userStr = localStorage.getItem('user')
        const user = userStr ? JSON.parse(userStr) : null
        return !!user && user.id === content.value.authorId
      } catch (e) {
        return false
      }
    })

    // 🆕 使用 router.back() 直接回退
    const goBack = () => {
      if (window.history.length > 1) {
        router.back()
      } else if (content.value) {
        router.push(`/article/${content.value.id}`)
      } else {
        router.push('/')
      }
    }
    const goHome = () => router.push('/')

    onMounted(() => {
      fetchContent()
    })

    return {
      loading,
      content,
      isOwner,
      formatContent,
      goBack,
      goHome
    }
  }
}
</script>

<style scoped>
/* 原有样式保持不变 */
.content-read-page { min-height: 100vh; background: #f5f0e8; padding: 20px; }
.loading-container { max-width: 900px; margin: 0 auto; padding: 40px; background: #fffbf5; border-radius: 6px; }
.content-reader { max-width: 900px; margin: 0 auto; background: #fffbf5; border-radius: 6px; box-shadow: 0 2px 20px rgba(44, 24, 16, 0.08); padding: 32px 48px; }
.empty-container { max-width: 900px; margin: 0 auto; text-align: center; padding: 80px 0; background: #fffbf5; border-radius: 6px; }
.read-nav { display: flex; justify-content: space-between; align-items: center; padding-bottom: 16px; border-bottom: 1px solid #e8ddd0; margin-bottom: 24px; }
.nav-left { display: flex; align-items: center; gap: 2px; flex-shrink: 0; }
.read-nav-info { font-size: 15px; color: #5a4a3a; font-weight: 500; max-width: 50%; overflow: hidden; }
.read-nav-actions { display: flex; align-items: center; gap: 8px; flex-shrink: 0; }
.nav-title { display: block; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.btn-back { font-size: 15px; color: #8b6b4f; }
.btn-back:hover { color: #2c1810; }
.read-body { font-family: Georgia, 'Source Han Serif SC', 'Noto Serif CJK SC', 'Songti SC', 'STSong', SimSun, serif; color: #3d2c1e; line-height: 2; font-size: 17px; padding: 8px 0; }
.read-title { font-size: 28px; font-weight: 700; color: #2c1810; text-align: center; margin: 0 0 12px 0; font-family: Georgia, 'Source Han Serif SC', 'Noto Serif CJK SC', 'Songti SC', 'STSong', SimSun, serif; word-break: break-word; }
.read-meta { display: flex; justify-content: center; gap: 18px; font-size: 13px; color: #a89888; margin-bottom: 24px; padding-bottom: 16px; border-bottom: 1px solid #f0ebe3; flex-wrap: wrap; }
.read-content { white-space: pre-wrap; word-break: break-word; font-size: 18px; line-height: 2.2; }
.read-content :deep(p) { margin-bottom: 16px; }
.read-footer { display: flex; justify-content: center; padding-top: 24px; border-top: 1px solid #e8ddd0; margin-top: 28px; }
@media (max-width: 768px) {
  .content-reader { padding: 16px; }
  .read-nav { flex-wrap: wrap; gap: 10px; }
  .read-title { font-size: 22px; }
  .read-content { font-size: 16px; }
  .read-meta { gap: 10px; font-size: 12px; }
}
</style>