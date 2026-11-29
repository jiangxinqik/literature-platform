<template>
  <div class="book-reader">
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="10" animated />
    </div>

    <div v-else-if="article" class="reader-container">
      <!-- 返回 -->
      <div class="reader-toolbar">
        <div class="nav-left">
          <el-button type="text" @click="goBack" class="btn-back">
            <el-icon><ArrowLeft /></el-icon> 返回
          </el-button>
          <el-button type="text" @click="goHome" class="btn-back" title="回首页">
            <el-icon><HomeFilled /></el-icon>
          </el-button>
        </div>
        <div class="reader-actions"></div>
      </div>

      <div class="book-content">
        <!-- 书封区 -->
        <div class="book-header">
          <div class="book-cover-large" v-if="article.coverImage" @click="openCover">
            <img :src="assetUrl(article.coverImage)" :alt="article.title" />
            <span class="cover-zoom-hint">🔍 点击放大</span>
          </div>

          <!-- 封面放大查看 -->
          <teleport to="body">
            <div v-if="coverVisible" class="cover-lightbox" @click="coverVisible = false">
              <img
                :src="assetUrl(article.coverImage)"
                :alt="article.title"
                class="cover-lightbox-img"
                @click.stop
              />
              <button class="cover-lightbox-close" title="关闭（Esc）" @click.stop="coverVisible = false">✕</button>
            </div>
          </teleport>
          <div class="book-header-info">
            <h1 class="book-title">{{ article.title }}</h1>
            <p class="book-subtitle" v-if="article.subtitle">{{ article.subtitle }}</p>
            
            <!-- 🆕 作者 + 字数 -->
            <div class="book-author-line">
              ✍️ {{ article.authorName }}
              <span v-if="article.wordCount" style="margin-left: 16px; color: #8b6b4f;">
                📝 {{ getWordCount(article.wordCount) }}
              </span>
            </div>

            <div class="book-tags">
              <el-tag size="small" v-if="article.category">{{ article.category }}</el-tag>
              <el-tag 
                v-for="(tag, idx) in getTagList(article.tags)" 
                :key="'tag-' + idx" 
                size="small" 
                type="info"
              >
                {{ tag }}
              </el-tag>
              <el-tag size="small" type="warning" v-if="article.visibility === 'PRIVATE'">私密</el-tag>
              <el-tag size="small" type="success" v-if="article.isOriginal === 1">原创</el-tag>
              <el-tag size="small" type="info" v-else>转载</el-tag>
              <el-tag size="small" type="warning" v-if="article.status !== 1">
                {{ article.status === 0 ? '草稿' : article.status === 2 ? '已撤回' : article.status === 3 ? '审核中' : '待编辑' }}
              </el-tag>
              <el-tag v-if="article.isSerial === 1" size="small" :type="article.serialStatus === 'FINISHED' ? 'success' : 'warning'">
                {{ article.serialStatus === 'FINISHED' ? '已完结' : '连载中' }}
              </el-tag>
              <el-tag v-if="article.novelType" size="small" type="info">{{ article.novelType }}</el-tag>
              <el-tag v-if="article.isSerial === 1" size="small" type="info">共 {{ article.chapterCount || 0 }} 章</el-tag>
            </div>
            <div class="book-stats">
              <span>👁 {{ article.viewCount || 0 }}</span>
              <span>❤️ {{ likeCount }}</span>
              <span>⭐ {{ collectCount }}</span>
              <span>💬 {{ article.commentCount || 0 }}</span>
            </div>
            <div class="book-actions">
              <el-button class="book-btn like-btn" :type="isLiked ? 'primary' : 'default'" :loading="likeLoading" @click="handleLike">
                {{ isLiked ? '❤️ 已赞' : '🤍 点赞' }}
              </el-button>
              <el-button class="book-btn collect-btn" :type="isCollected ? 'warning' : 'default'" :loading="collectLoading" @click="handleCollect">
                {{ isCollected ? '⭐ 已收藏' : '☆ 收藏' }}
              </el-button>
              <el-button class="book-btn" type="primary" @click="scrollToComment">💬 评论</el-button>
              <ReportButton
                :article-id="article.id"
                :is-owner="isOwner"
                :status="article.status"
                btn-class="book-btn" />

              <template v-if="isOwner">
                <template v-if="article.status === 0">
                  <el-button class="book-btn" type="success" @click="handlePublishDraft">🚀 发布</el-button>
                  <el-button class="book-btn" type="danger" plain @click="handleDelete">🗑️ 删除</el-button>
                </template>
                <template v-else-if="article.status === 1">
                  <el-button class="book-btn" type="warning" plain @click="handleAuthorWithdraw">⛔ 下架</el-button>
                  <el-button class="book-btn" type="danger" plain @click="handleDelete">🗑️ 删除</el-button>
                  <el-button class="book-btn" type="success" @click="handleEdit">✏️ 编辑</el-button>
                </template>
                <template v-else-if="article.status === 3">
                  <span class="status-tip">⏳ 审核中，暂时无法操作</span>
                </template>
                <template v-else-if="article.status === 4">
                  <el-button class="book-btn" type="success" @click="handleRepublish">🚀 重新发布</el-button>
                  <el-button class="book-btn" type="danger" plain @click="handleDelete">🗑️ 删除</el-button>
                  <el-button class="book-btn" type="success" @click="handleEdit">✏️ 编辑</el-button>
                </template>
              </template>
            </div>
          </div>
        </div>

        <!-- 正文区域 -->
        <div class="book-body">
          <template v-if="article.isSerial !== 1">
            <div class="book-summary-wrapper">
              <div class="summary-title">📖 作品简介</div>
              <div class="book-summary">{{ article.summary || '暂无简介' }}</div>
            </div>
            <div class="book-text-preview">
              <div class="preview-action" @click="goToFullContent">
                <el-button type="text" class="read-full-btn">
                  ... 点击阅读全文 <el-icon><ArrowRight /></el-icon>
                </el-button>
              </div>
            </div>
          </template>
          <template v-else>
            <div class="book-summary-wrapper">
              <div class="summary-title">📖 作品简介</div>
              <div class="book-summary">{{ article.summary || '暂无简介' }}</div>
            </div>
            <div class="chapter-list">
              <div class="chapter-list-header">
                <span class="chapter-list-title">
                  📑 章节目录
                  <span v-if="chapters.length > 0" style="font-size:14px;color:#a89888;font-weight:normal;margin-left:12px;">
                    总字数：{{ formatWordCount(getTotalWordCount()) }} 字
                  </span>
                </span>
                <el-button v-if="isOwner" type="primary" size="small" @click="openChapterDialog">
                  ＋ 添加章节
                </el-button>
              </div>
              <div v-if="chapters.length === 0" class="chapter-empty">
                <el-empty description="暂无章节">
                  <el-button v-if="isOwner" type="warning" @click="openChapterDialog">发布第一章</el-button>
                </el-empty>
              </div>
              <div v-else class="chapter-items">
                <div
                  v-for="ch in chapters"
                  :key="ch.id"
                  class="chapter-item"
                  @click="readChapter(ch.id)"
                >
                  <span class="chapter-name">
                    {{ ch.chapterNumber }} {{ ch.chapterTitle || '' }}
                    <span style="font-size:12px;color:#b0a090;margin-left:8px;">
                      （{{ formatWordCount(ch.wordCount) }} 字）
                    </span>
                  </span>
                  <div class="chapter-actions">
                    <el-button
                      v-if="isOwner"
                      size="small"
                      type="text"
                      @click.stop="openEditChapterDialog(ch)"
                    >
                      ✏️
                    </el-button>
                  </div>
                </div>
              </div>
            </div>
          </template>
        </div>

        <!-- 评论区 -->
        <div class="book-comments" ref="commentSectionRef">
          <CommentSection
            :article-id="article.id"
            :article-author-id="article.authorId"
            @comment-count-updated="handleCommentCountUpdated"
          />
        </div>
      </div>
    </div>

    <div v-else class="empty-container">
      <el-empty description="作品不存在或已被删除" />
      <el-button type="primary" @click="goBack">返回首页</el-button>
    </div>

    <!-- 编辑正文弹窗 -->
    <el-dialog v-model="contentDialogVisible" title="✏️ 编辑正文" width="700px">
      <el-input v-model="editContent" type="textarea" :rows="15" placeholder="请输入正文内容" />
      <template #footer>
        <el-button @click="contentDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveContent" :loading="contentSubmitting">保存正文</el-button>
      </template>
    </el-dialog>

    <!-- 添加章节弹窗 -->
    <el-dialog v-model="chapterDialogVisible" title="📝 添加新章节" width="600px" @close="resetChapterForm">
      <el-form ref="chapterFormRef" :model="chapterForm" :rules="chapterRules" label-width="80px">
        <el-form-item label="章节号" prop="chapterNumber">
          <el-input v-model="chapterForm.chapterNumber" placeholder="如：第1章、序章、番外篇" />
        </el-form-item>
        <el-form-item label="章节名" prop="chapterTitle">
          <el-input v-model="chapterForm.chapterTitle" placeholder="请输入章节名（选填）" />
        </el-form-item>
        <el-form-item label="正文" prop="content">
          <el-input v-model="chapterForm.content" type="textarea" :rows="10" placeholder="请输入章节正文" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="chapterDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitChapter" :loading="chapterSubmitting">发布章节</el-button>
      </template>
    </el-dialog>

    <!-- 编辑章节弹窗 -->
    <el-dialog v-model="editChapterDialogVisible" title="✏️ 编辑章节" width="600px">
      <el-form ref="editChapterFormRef" :model="editChapterForm" label-width="80px">
        <el-form-item label="章节号" prop="chapterNumber">
          <el-input v-model="editChapterForm.chapterNumber" placeholder="章节号" />
        </el-form-item>
        <el-form-item label="章节名" prop="chapterTitle">
          <el-input v-model="editChapterForm.chapterTitle" placeholder="章节名（选填）" />
        </el-form-item>
        <el-form-item label="正文" prop="content">
          <el-input v-model="editChapterForm.content" type="textarea" :rows="10" placeholder="请输入章节正文" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editChapterDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveEditChapter" :loading="editChapterSubmitting">保存修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { assetUrl } from '@/utils/asset'
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, ArrowRight } from '@element-plus/icons-vue'
import { getArticleDetail, deleteArticle, updateArticle, updateSerialStatus, authorWithdraw, publishDraft, resubmitArticle } from '@/api/article.js'
import { like, unlike, getLikeStatus } from '@/api/like.js'
import { collect, uncollect, getCollectStatus } from '@/api/collect.js'
import { getChapters, getChapterById, addChapter, updateChapter } from '@/api/chapter.js'
import CommentSection from '@/components/CommentSection.vue'
import ReportButton from '@/components/ReportButton.vue'

export default {
  name: 'ArticleDetail',
  components: { CommentSection, ReportButton },
  setup() {
    const route = useRoute()
    const router = useRouter()

    const article = ref(null)
    const loading = ref(true)
    const isLiked = ref(false)
    const likeCount = ref(0)
    const likeLoading = ref(false)
    const isCollected = ref(false)
    const collectCount = ref(0)
    const collectLoading = ref(false)
    const commentSectionRef = ref(null)

    const chapters = ref([])
    const currentChapterId = ref(null)
    const currentChapter = ref(null)

    const chapterDialogVisible = ref(false)
    const chapterSubmitting = ref(false)
    const chapterFormRef = ref(null)
    const chapterForm = ref({ chapterNumber: '', chapterTitle: '', content: '' })
    const chapterRules = {
      chapterNumber: [{ required: true, message: '请输入章节号', trigger: 'blur' }],
      content: [{ required: true, message: '请输入章节正文', trigger: 'blur' }]
    }

    const editChapterDialogVisible = ref(false)
    const editChapterSubmitting = ref(false)
    const editChapterFormRef = ref(null)
    const editChapterForm = ref({ id: null, chapterNumber: '', chapterTitle: '', content: '' })

    const contentDialogVisible = ref(false)
    const editContent = ref('')
    const contentSubmitting = ref(false)

    const currentUser = computed(() => {
      const userStr = localStorage.getItem('user')
      return userStr ? JSON.parse(userStr) : null
    })

    const isOwner = computed(() => {
      if (!article.value || !currentUser.value) return false
      return article.value.authorId === currentUser.value.id
    })

    const getTotalWordCount = () => {
      if (!chapters.value || chapters.value.length === 0) return 0
      return chapters.value.reduce((sum, ch) => sum + (ch.wordCount || 0), 0)
    }

    const formatWordCount = (count) => {
      if (!count || count === 0) return '0'
      return count.toLocaleString()
    }

    const getWordCount = (words) => {
      if (!words || words === 0) return '0字'
      if (words > 10000) return (words / 10000).toFixed(1) + '万字'
      return words + '字'
    }

    const getTagList = (tags) => {
      if (!tags) return []
      return tags.split(/[,，]/).map(t => t.trim()).filter(t => t)
    }

    const goToFullContent = () => {
      if (article.value) {
        router.push(`/article/content/${article.value.id}`)
      }
    }

    const fetchArticle = async () => {
      const id = route.params.id
      if (!id) {
        ElMessage.error('文章ID不存在')
        router.push('/')
        return
      }
      loading.value = true
      try {
        const res = await getArticleDetail(id)
        if (res) {
          if (res.isSerial === null || res.isSerial === undefined) {
            res.isSerial = 0
          }
          article.value = res
          likeCount.value = res.likeCount || 0
          collectCount.value = res.collectCount || 0
          if (res.isSerial === 1) {
            await loadChapters()
          }
        }
      } catch (error) {
        console.error('获取文章详情失败:', error)
        ElMessage.error('获取文章失败，请稍后重试')
      } finally {
        loading.value = false
      }
    }

    const loadChapters = async () => {
      if (!article.value || article.value.isSerial !== 1) return
      try {
        const res = await getChapters(article.value.id)
        chapters.value = res || []
        if (chapters.value.length > 0) {
          currentChapterId.value = chapters.value[0].id
          await loadChapter()
        }
      } catch (error) {
        console.error('加载章节列表失败:', error)
        chapters.value = []
      }
    }

    const loadChapter = async () => {
      if (!currentChapterId.value) return
      try {
        const data = await getChapterById(currentChapterId.value)
        currentChapter.value = data
      } catch (error) {
        console.error('加载章节失败:', error)
        ElMessage.error('加载章节失败')
      }
    }

    const openEditContent = () => {
      editContent.value = article.value?.content || ''
      contentDialogVisible.value = true
    }

    const saveContent = async () => {
      if (!editContent.value.trim()) {
        ElMessage.warning('请输入正文内容')
        return
      }
      contentSubmitting.value = true
      try {
        const res = await updateArticle({ id: article.value.id, content: editContent.value })
        if (res) {
          ElMessage.success('正文保存成功！')
          article.value.content = editContent.value
          contentDialogVisible.value = false
        }
      } catch (error) {
        ElMessage.error(error?.msg || '保存失败')
      } finally {
        contentSubmitting.value = false
      }
    }

    const openChapterDialog = () => {
      chapterDialogVisible.value = true
      nextTick(() => {
        chapterForm.value = {
          chapterNumber: `第${chapters.value.length + 1}章`,
          chapterTitle: '',
          content: ''
        }
        if (chapterFormRef.value) chapterFormRef.value.clearValidate()
      })
    }

    const resetChapterForm = () => {
      chapterForm.value = { chapterNumber: '', chapterTitle: '', content: '' }
      if (chapterFormRef.value) chapterFormRef.value.resetFields()
    }

    const submitChapter = async () => {
      if (!chapterFormRef.value) return
      try {
        await chapterFormRef.value.validate()
        chapterSubmitting.value = true
        const data = {
          articleId: article.value.id,
          chapterNumber: chapterForm.value.chapterNumber,
          chapterTitle: chapterForm.value.chapterTitle || undefined,
          content: chapterForm.value.content,
          sortOrder: chapters.value.length + 1
        }
        const res = await addChapter(data)
        if (res) {
          ElMessage.success('章节发布成功！')
          chapterDialogVisible.value = false
          await loadChapters()
          if (chapters.value.length > 0) {
            currentChapterId.value = chapters.value[chapters.value.length - 1].id
            await loadChapter()
          }
        }
      } catch (error) {
        ElMessage.error(error?.msg || '章节发布失败')
      } finally {
        chapterSubmitting.value = false
      }
    }

    const openEditChapterDialog = (ch) => {
      editChapterForm.value = {
        id: ch.id,
        chapterNumber: ch.chapterNumber,
        chapterTitle: ch.chapterTitle || '',
        content: ch.content || ''
      }
      editChapterDialogVisible.value = true
      nextTick(() => {
        if (editChapterFormRef.value) editChapterFormRef.value.clearValidate()
      })
    }

    const saveEditChapter = async () => {
      editChapterSubmitting.value = true
      try {
        const data = {
          id: editChapterForm.value.id,
          chapterNumber: editChapterForm.value.chapterNumber,
          chapterTitle: editChapterForm.value.chapterTitle || undefined,
          content: editChapterForm.value.content
        }
        const res = await updateChapter(data)
        if (res) {
          ElMessage.success('章节修改成功！')
          editChapterDialogVisible.value = false
          await loadChapters()
          await loadChapter()
        }
      } catch (error) {
        ElMessage.error(error?.msg || '修改失败')
      } finally {
        editChapterSubmitting.value = false
      }
    }

    const readChapter = (chapterId) => {
      router.push(`/chapter/${chapterId}`)
    }

    const fetchLikeStatus = async () => {
      if (!currentUser.value) return
      const id = route.params.id
      if (!id) return
      try {
        const res = await getLikeStatus(id)
        if (res) {
          isLiked.value = res.isLiked || false
          likeCount.value = res.likeCount || 0
        }
      } catch (error) {
        console.error('获取点赞状态失败:', error)
      }
    }

    const fetchCollectStatus = async () => {
      if (!currentUser.value) return
      const id = route.params.id
      if (!id) return
      try {
        const res = await getCollectStatus(id)
        if (res) {
          isCollected.value = res.isCollected || false
          collectCount.value = res.collectCount || 0
        }
      } catch (error) {
        console.error('获取收藏状态失败:', error)
      }
    }

    const handleLike = async () => {
      if (!currentUser.value) {
        ElMessage.warning('请先登录')
        return
      }
      if (currentUser.value.role === 'GUEST') {
        ElMessage.warning('游客不能点赞，请先注册登录')
        return
      }
      if (likeLoading.value) return
      likeLoading.value = true
      const id = route.params.id
      try {
        if (isLiked.value) {
          const res = await unlike(id)
          if (res) {
            isLiked.value = false
            likeCount.value = res.likeCount || 0
            ElMessage.success('已取消点赞')
          }
        } else {
          const res = await like(id)
          if (res) {
            isLiked.value = true
            likeCount.value = res.likeCount || 0
            ElMessage.success('点赞成功 ❤️')
          }
        }
      } catch (error) {
        console.error('点赞操作失败:', error)
        // 🆕 409 = 服务端已有点赞记录，说明本地状态与服务端不同步
        // （常见于换了标签页/换了设备点赞、或上次操作后没刷新）
        // 此时必须重新拉取真实状态，否则按钮会一直停在"未点赞"，用户点了也没反应
        if (error && error.statusCode === 409) {
          await fetchLikeStatus()
        }
        // 🆕 404 = 作品已被删除，返回列表，避免用户停留在空页面
        if (error && error.statusCode === 404) {
          setTimeout(() => router.push('/'), 800)
        }
      } finally {
        likeLoading.value = false
      }
    }

    const handleCollect = async () => {
      if (!currentUser.value) {
        ElMessage.warning('请先登录')
        return
      }
      if (currentUser.value.role === 'GUEST') {
        ElMessage.warning('游客不能收藏，请先注册登录')
        return
      }
      if (collectLoading.value) return
      collectLoading.value = true
      const id = route.params.id
      try {
        if (isCollected.value) {
          const res = await uncollect(id)
          if (res) {
            isCollected.value = false
            collectCount.value = res.collectCount || 0
            ElMessage.success('已取消收藏')
          }
        } else {
          const res = await collect(id)
          if (res) {
            isCollected.value = true
            collectCount.value = res.collectCount || 0
            ElMessage.success('收藏成功 ⭐')
          }
        }
      } catch (error) {
        console.error('收藏操作失败:', error)
        // 🆕 409 = 服务端已有收藏记录，重新同步真实状态，避免按钮卡在"未收藏"
        if (error && error.statusCode === 409) {
          await fetchCollectStatus()
        }
        if (error && error.statusCode === 404) {
          setTimeout(() => router.push('/'), 800)
        }
      } finally {
        collectLoading.value = false
      }
    }

    const handleCommentCountUpdated = (newCount) => {
      if (article.value) article.value.commentCount = newCount
    }

    const scrollToComment = () => {
      nextTick(() => {
        if (commentSectionRef.value) {
          commentSectionRef.value.scrollIntoView({ behavior: 'smooth', block: 'start' })
        }
      })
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

    // 🆕 智能返回：带有记忆功能
    const goBack = () => {
      const backPath = window.history.state?.back
      // 如果上一步是从阅读页（内容页或章节页）过来的
      if (backPath && (backPath.includes('/article/content/') || backPath.includes('/chapter/'))) {
        // 取出之前记录的真实来源页
        const trueOrigin = sessionStorage.getItem('article_from_page')
        if (trueOrigin) {
          router.push(trueOrigin)
          // 跳转后清理记录
          sessionStorage.removeItem('article_from_page')
        } else {
          // 如果没有记录（比如直接刷新页面），兜底回首页
          router.push('/')
        }
      } else {
        // 正常情况（从首页、收藏页等进来），直接用浏览器历史返回
        if (window.history.length > 1) {
          router.back()
        } else {
          router.push('/')
        }
      }
    }

    const goHome = () => router.push('/')

    const handleEdit = () => router.push(`/article/edit/${article.value.id}`)

    const handleAuthorWithdraw = async () => {
      if (!article.value) return
      try {
        await ElMessageBox.confirm('确定要下架该作品吗？下架后读者将无法看到。', '提示', {
          confirmButtonText: '确定下架',
          cancelButtonText: '取消',
          type: 'warning',
        })
        const res = await authorWithdraw(article.value.id)
        if (res) {
          ElMessage.success('作品已下架')
          router.push('/my-articles')
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(error?.msg || '操作失败')
        }
      }
    }

    const handleDelete = async () => {
      if (!article.value) return
      try {
        await ElMessageBox.confirm(`确定要删除作品《${article.value.title}》吗？此操作不可恢复！`, '提示', {
          confirmButtonText: '确定删除',
          cancelButtonText: '取消',
          type: 'warning',
        })
        await deleteArticle(article.value.id)
        ElMessage.success('删除成功')
        router.push('/my-articles')
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(error?.msg || '删除失败')
        }
      }
    }

    const handlePublishDraft = async () => {
      if (!article.value) return
      try {
        await ElMessageBox.confirm('确定要发布该草稿吗？发布后将在首页展示。', '提示', {
          confirmButtonText: '确定发布',
          cancelButtonText: '取消',
          type: 'warning'
        })
        const res = await publishDraft(article.value.id)
        if (res) {
          ElMessage.success('发布成功！')
          router.push(`/article/${article.value.id}`)
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(error?.msg || '发布失败，请检查是否已填写正文')
        }
      }
    }

    const handleRepublish = async () => {
      if (!article.value) return
      try {
        await ElMessageBox.confirm('确定要重新发布该作品吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        const res = await resubmitArticle(article.value.id)
        if (res) {
          ElMessage.success('已提交审核')
          router.push('/my-articles')
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(error?.msg || '操作失败')
        }
      }
    }

    const toggleSerialStatus = async () => {
      if (!article.value) return
      const isFinishing = article.value.serialStatus !== 'FINISHED'
      const confirmText = isFinishing
        ? '确定要改为已完结状态吗？'
        : '确定要改为连载中状态吗？'
      const newStatus = isFinishing ? 'FINISHED' : 'ONGOING'

      try {
        await ElMessageBox.confirm(confirmText, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
        })
        const res = await updateSerialStatus({
          id: article.value.id,
          serialStatus: newStatus
        })
        if (res) {
          article.value.serialStatus = newStatus
          ElMessage.success(newStatus === 'FINISHED' ? '已改为已完结状态' : '已改为连载中状态')
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(error?.msg || '操作失败')
        }
      }
    }

    // ===== 封面放大 =====
    const coverVisible = ref(false)
    const openCover = () => {
      if (!article.value?.coverImage) return
      coverVisible.value = true
    }
    const onKeydown = (e) => {
      if (e.key === 'Escape') coverVisible.value = false
    }

    onMounted(() => {
      fetchArticle()
      fetchLikeStatus()
      fetchCollectStatus()
      window.addEventListener('keydown', onKeydown)

      // 🆕 记录真实来源
      const backPath = window.history.state?.back
      if (backPath && !backPath.includes('/article/content/') && !backPath.includes('/chapter/')) {
        // 如果是从首页、我的收藏等进来的，记录到 sessionStorage
        sessionStorage.setItem('article_from_page', backPath)
      }
    })

    onUnmounted(() => {
      window.removeEventListener('keydown', onKeydown)
    })

    return {
      assetUrl,
      article,
      loading,
      coverVisible,
      openCover,
      isLiked,
      likeCount,
      likeLoading,
      isCollected,
      collectCount,
      collectLoading,
      isOwner,
      commentSectionRef,
      chapters,
      currentChapterId,
      currentChapter,
      loadChapter,
      getTotalWordCount,
      formatWordCount,
      getWordCount,
      getTagList,
      contentDialogVisible,
      editContent,
      contentSubmitting,
      openEditContent,
      saveContent,
      goToFullContent,
      chapterDialogVisible,
      chapterSubmitting,
      chapterFormRef,
      chapterForm,
      chapterRules,
      openChapterDialog,
      resetChapterForm,
      submitChapter,
      editChapterDialogVisible,
      editChapterSubmitting,
      editChapterFormRef,
      editChapterForm,
      openEditChapterDialog,
      saveEditChapter,
      readChapter,
      formatDate,
      goBack,
      goHome,
      handleLike,
      handleCollect,
      handleCommentCountUpdated,
      scrollToComment,
      handleEdit,
      handleAuthorWithdraw,
      handleDelete,
      handlePublishDraft,
      handleRepublish,
      toggleSerialStatus
    }
  }
}
</script>

<style scoped>
/* 保持你原来的样式，不用动 */
.book-reader { min-height: 100vh; background: #f5f0e8; padding: 20px; }
.loading-container { max-width: 900px; margin: 0 auto; padding: 40px; background: #fffbf5; border-radius: 6px; }
.reader-container { max-width: 900px; margin: 0 auto; background: #fffbf5; border-radius: 6px; box-shadow: 0 2px 20px rgba(44, 24, 16, 0.08); padding: 32px 48px; }
.empty-container { max-width: 900px; margin: 0 auto; text-align: center; padding: 80px 0; background: #fffbf5; border-radius: 6px; }
.empty-container .el-button { margin-top: 20px; }
.reader-toolbar { display: flex; justify-content: space-between; align-items: center; padding-bottom: 20px; border-bottom: 1px solid #e8ddd0; margin-bottom: 28px; }
.nav-left { display: flex; align-items: center; gap: 2px; flex-shrink: 0; }
.btn-back { font-size: 15px; color: #8b6b4f; }
.btn-back:hover { color: #2c1810; }
.book-header { display: flex; gap: 32px; margin-bottom: 32px; padding-bottom: 28px; border-bottom: 1px solid #e8ddd0; }
.book-cover-large { position: relative; flex-shrink: 0; width: 180px; border-radius: 4px; overflow: hidden; box-shadow: 0 4px 16px rgba(44, 24, 16, 0.12); cursor: zoom-in; }
.book-cover-large img { width: 100%; aspect-ratio: 2 / 3; object-fit: cover; display: block; transition: transform 0.4s ease; }
.book-cover-large:hover img { transform: scale(1.04); }
.cover-zoom-hint {
  position: absolute; left: 0; right: 0; bottom: 0;
  padding: 6px 0; text-align: center; font-size: 12px; letter-spacing: 1px;
  color: #f0d5b0; background: rgba(44, 24, 16, 0.62);
  opacity: 0; transition: opacity 0.25s ease;
}
.book-cover-large:hover .cover-zoom-hint { opacity: 1; }

/* 封面放大层 */
.cover-lightbox {
  position: fixed; inset: 0; z-index: 3000;
  background: rgba(28, 16, 10, 0.82);
  display: flex; align-items: center; justify-content: center;
  padding: 40px; cursor: zoom-out;
  animation: coverFade 0.2s ease;
}
@keyframes coverFade { from { opacity: 0; } to { opacity: 1; } }
.cover-lightbox-img {
  max-width: min(92vw, 720px); max-height: 86vh;
  border-radius: 6px; background: #fffbf5; cursor: default;
  box-shadow: 0 16px 56px rgba(0, 0, 0, 0.55);
}
.cover-lightbox-close {
  position: absolute; top: 24px; right: 28px;
  width: 36px; height: 36px; border-radius: 50%; border: none;
  background: rgba(255, 250, 243, 0.16); color: #f5f0e8;
  font-size: 16px; cursor: pointer; transition: background 0.2s ease;
}
.cover-lightbox-close:hover { background: rgba(255, 250, 243, 0.32); }
.book-header-info { flex: 1; display: flex; flex-direction: column; justify-content: center; }
.book-title { font-size: 28px; font-weight: 700; color: #2c1810; margin: 0 0 4px 0; font-family: Georgia, 'Source Han Serif SC', 'Noto Serif CJK SC', 'Songti SC', 'STSong', SimSun, serif; word-break: break-word; line-height: 1.3; }
.book-subtitle { font-size: 16px; color: #8b6b4f; margin: 0 0 8px 0; word-break: break-word; }
.book-author-line { font-size: 14px; color: #a89888; margin-bottom: 10px; }
.book-tags { display: flex; flex-wrap: wrap; gap: 6px; margin-bottom: 12px; }
.book-stats { display: flex; gap: 18px; font-size: 13px; color: #a89888; margin-bottom: 14px; }
.book-actions { display: flex; flex-wrap: wrap; gap: 10px; }
.book-btn { border-radius: 20px; padding: 8px 18px; border: 1px solid #d5c8b8; background: transparent; color: #5a4a3a; font-size: 14px; transition: all 0.3s ease; }
.book-btn:hover { background: #f0ebe3; border-color: #b5a89a; }
.book-btn.like-btn.el-button--primary { background: #8b6b4f; border-color: #8b6b4f; color: #fffaf3; }
.book-btn.like-btn.el-button--primary:hover { background: #6f543d; border-color: #6f543d; }
.book-btn.collect-btn.el-button--warning { background: #f0d5b0; border-color: #e0c49c; color: #6f543d; }
.book-btn.collect-btn.el-button--warning:hover { background: #e8c8a0; border-color: #d8b88c; }
.book-btn.el-button--success { background: #5a8a5a; border-color: #5a8a5a; color: #fff; }
.book-btn.el-button--danger { background: #b54a4a; border-color: #b54a4a; color: #fff; }
.book-btn.el-button--primary { background: #8b6b4f; border-color: #8b6b4f; color: #fff; }
.book-btn.el-button--warning { background: #c08a4a; border-color: #c08a4a; color: #fff; }
.book-btn.el-button--info { background: #a89888; border-color: #a89888; color: #fff; }
.status-tip { font-size: 14px; color: #c08a4a; display: flex; align-items: center; gap: 6px; }
.book-body { background: #fffaf2; padding: 28px 32px; border-radius: 4px; border-left: 3px solid #e8ddd0; border-right: 3px solid #e8ddd0; font-family: Georgia, 'Source Han Serif SC', 'Noto Serif CJK SC', 'Songti SC', 'STSong', SimSun, serif; color: #3d2c1e; line-height: 2; font-size: 17px; }
.book-summary-wrapper { margin-bottom: 24px; }
.summary-title { font-size: 16px; font-weight: 600; color: #2c1810; margin-bottom: 8px; }
.book-summary { padding: 0; background: transparent; border-radius: 0; margin-bottom: 0; color: #6b5a4a; font-size: 16px; line-height: 2; word-break: break-all; white-space: pre-wrap; }
.book-comments { margin-top: 32px; padding-top: 24px; border-top: 1px solid #e8ddd0; }
.chapter-list { min-height: 200px; }
.chapter-list-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; padding-bottom: 12px; border-bottom: 2px solid #e8ddd0; }
.chapter-list-title { font-size: 18px; font-weight: 600; color: #2c1810; }
.chapter-items { display: flex; flex-direction: column; gap: 4px; }
.chapter-item { display: flex; justify-content: space-between; align-items: center; padding: 10px 16px; border-radius: 4px; cursor: pointer; transition: background 0.2s ease; }
.chapter-item:hover { background: #f5f0e8; }
.chapter-name { font-size: 15px; color: #3d2c1e; }
.chapter-actions { display: flex; gap: 4px; }
.chapter-empty { padding: 40px 0; }
.chapter-empty .el-empty { padding: 20px 0; }
.book-text-preview { padding: 8px 0; }
.preview-action { text-align: center; margin-top: 12px; }
.read-full-btn { font-size: 15px; color: #8b6b4f; }
.read-full-btn:hover { color: #2c1810; }

@media (max-width: 768px) {
  .reader-container { padding: 16px; }
  .book-header { flex-direction: column; align-items: center; text-align: center; }
  .book-cover-large { width: 140px; }
  .book-stats { justify-content: center; }
  .book-actions { justify-content: center; }
  .book-body { padding: 16px; font-size: 15px; }
  .book-title { font-size: 22px; }
}
</style>