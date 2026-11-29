<template>
  <div class="article-create-page">
    <div class="create-container">
      <div class="create-header">
        <div class="nav-left">
          <el-button type="text" @click="goBack">
            <el-icon><ArrowLeft /></el-icon> 返回
          </el-button>
          <el-button type="text" @click="goHome" class="back-btn" title="回首页">
            <el-icon><HomeFilled /></el-icon>
          </el-button>
        </div>
        <h2>📝 创建作品</h2>
        <div></div>
      </div>

      <div v-if="isGuest" class="forbidden-container">
        <el-empty description="游客不能发布作品">
          <el-button type="primary" @click="goHome">返回首页</el-button>
        </el-empty>
      </div>

      <div v-else>
        <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" class="create-form">
          <!-- 作品类型 -->
          <el-form-item label="作品类型" prop="isSerial">
            <el-radio-group v-model="form.isSerial">
              <el-radio :label="0">📄 单篇作品</el-radio>
              <el-radio :label="1">📚 连载作品</el-radio>
            </el-radio-group>
            <div style="font-size:12px;color:#a89888;margin-top:4px;">
              <span v-if="form.isSerial === 0">一次性发布完的作品</span>
              <span v-else>分章节发布的作品，如小说</span>
            </div>
          </el-form-item>

          <el-form-item label="作品名称" prop="title">
            <el-input
              v-model="form.title"
              placeholder="请输入作品名称"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="副标题" prop="subtitle">
            <el-input
              v-model="form.subtitle"
              placeholder="请输入副标题（选填）"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="作品类型" prop="novelType">
            <el-select v-model="form.novelType" placeholder="请选择作品类型" style="width: 200px">
              <el-option label="玄幻" value="玄幻" />
              <el-option label="都市" value="都市" />
              <el-option label="言情" value="言情" />
              <el-option label="科幻" value="科幻" />
              <el-option label="悬疑" value="悬疑" />
              <el-option label="武侠" value="武侠" />
              <el-option label="历史" value="历史" />
              <el-option label="奇幻" value="奇幻" />
              <el-option label="游戏" value="游戏" />
              <el-option label="轻小说" value="轻小说" />
              <el-option label="其他" value="其他" />
            </el-select>
          </el-form-item>

          <el-form-item v-if="form.isSerial === 1" label="连载状态" prop="serialStatus">
            <el-radio-group v-model="form.serialStatus">
              <el-radio label="ONGOING">连载中</el-radio>
              <el-radio label="FINISHED">已完结</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="分类" prop="category">
            <el-select v-model="form.category" placeholder="请选择分类" style="width: 200px">
              <el-option
                v-for="item in categoryList"
                :key="item.id"
                :label="item.name"
                :value="item.name"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="标签" prop="tags">
            <el-input v-model="form.tags" placeholder="多个标签用逗号分隔" />
          </el-form-item>

          <el-form-item label="简介" prop="summary">
            <el-input
              v-model="form.summary"
              type="textarea"
              :rows="3"
              placeholder="请输入作品简介（选填）"
              maxlength="500"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="封面图" prop="coverImage">
            <ImageUpload v-model="form.coverImage" />
          </el-form-item>

          <el-form-item label="可见范围" prop="visibility">
            <el-radio-group v-model="form.visibility">
              <el-radio label="PUBLIC">公开</el-radio>
              <el-radio label="PRIVATE">私密</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="是否原创" prop="isOriginal">
            <el-radio-group v-model="form.isOriginal">
              <el-radio :label="1">原创</el-radio>
              <el-radio :label="0">转载</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="来源链接" prop="sourceUrl" v-if="form.isOriginal === 0">
            <el-input v-model="form.sourceUrl" placeholder="请输入转载来源链接" />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" size="large" @click="handlePublish" :loading="submitting">
              🚀 创建作品
            </el-button>
            <!-- 🆕 保存草稿 -->
            <el-button size="large" @click="handleSaveDraft" :loading="draftSubmitting">
              💾 保存草稿
            </el-button>
            <el-button size="large" @click="goBack">取消</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>

    <!-- 编辑正文弹窗（单篇） -->
    <el-dialog v-model="contentDialogVisible" title="✏️ 编辑正文" width="700px" @close="handleCancelDialog">
      <el-input v-model="editContent" type="textarea" :rows="15" placeholder="请输入正文内容" />
      <template #footer>
        <el-button @click="handleCancelDialog">取消</el-button>
        <el-button type="primary" @click="saveContent" :loading="contentSubmitting">保存正文</el-button>
      </template>
    </el-dialog>

    <!-- 发布新章节弹窗（连载） -->
    <el-dialog v-model="chapterDialogVisible" title="📝 发布新章节" width="600px" @close="handleCancelDialog">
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
        <el-button @click="handleCancelDialog">取消</el-button>
        <el-button type="primary" @click="submitChapter" :loading="chapterSubmitting">发布章节</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, nextTick, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { createArticle, updateArticle, saveDraft } from '@/api/article.js'
import { addChapter } from '@/api/chapter.js'
import { getEnabledCategories } from '@/api/category.js'
import ImageUpload from '@/components/ImageUpload.vue'

export default {
  name: 'ArticleCreate',
  components: { ImageUpload },
  setup() {
    const router = useRouter()
    const formRef = ref(null)
    const submitting = ref(false)
    const draftSubmitting = ref(false)  // 🆕 草稿提交中
    const isGuest = ref(false)
    const createdArticleId = ref(null)

    const contentDialogVisible = ref(false)
    const editContent = ref('')
    const contentSubmitting = ref(false)

    const chapterDialogVisible = ref(false)
    const chapterSubmitting = ref(false)
    const chapterFormRef = ref(null)
    const chapterForm = ref({ chapterNumber: '', chapterTitle: '', content: '' })
    const chapterRules = {
      chapterNumber: [{ required: true, message: '请输入章节号', trigger: 'blur' }],
      content: [{ required: true, message: '请输入章节正文', trigger: 'blur' }]
    }

    const categoryList = ref([])

    const form = reactive({
      title: '',
      subtitle: '',
      category: '',
      tags: '',
      summary: '',
      coverImage: '',
      visibility: 'PUBLIC',
      price: 0,
      isOriginal: 1,
      sourceUrl: '',
      isSerial: 0,
      serialStatus: 'ONGOING',
      novelType: '',
    })

    const rules = {
      title: [{ required: true, message: '请输入作品名称', trigger: 'blur' }],
      novelType: [{ required: true, message: '请选择作品类型', trigger: 'change' }],
    }

    watch(() => form.title, (newVal, oldVal) => {
      if (newVal && newVal.length === 200 && (!oldVal || oldVal.length < 200)) {
        ElMessage.warning('标题最多输入 200 字')
      }
    })
    watch(() => form.subtitle, (newVal, oldVal) => {
      if (newVal && newVal.length === 200 && (!oldVal || oldVal.length < 200)) {
        ElMessage.warning('副标题最多输入 200 字')
      }
    })
    watch(() => form.summary, (newVal, oldVal) => {
      if (newVal && newVal.length === 500 && (!oldVal || oldVal.length < 500)) {
        ElMessage.warning('简介最多输入 500 字')
      }
    })

    const handlePublish = async () => {
      if (!formRef.value) return
      await formRef.value.validate(async (valid) => {
        if (!valid) return
        submitting.value = true
        try {
          const data = {
            title: form.title,
            subtitle: form.subtitle || undefined,
            summary: form.summary || undefined,
            coverImage: form.coverImage || undefined,
            category: form.category || undefined,
            tags: form.tags || undefined,
            visibility: form.visibility,
            price: form.visibility === 'PAID' ? form.price : undefined,
            isOriginal: form.isOriginal,
            sourceUrl: form.isOriginal === 0 ? form.sourceUrl : undefined,
            isSerial: form.isSerial,
            serialStatus: form.isSerial === 1 ? form.serialStatus : undefined,
            novelType: form.novelType || undefined,
          }
          console.log('📝 提交的数据:', data)
          const res = await createArticle(data)
          if (res && res.id) {
            ElMessage.success('作品创建成功！')
            createdArticleId.value = res.id
            if (form.isSerial === 0) {
              editContent.value = ''
              contentDialogVisible.value = true
            } else {
              chapterForm.value = { chapterNumber: '第1章', chapterTitle: '', content: '' }
              chapterDialogVisible.value = true
              nextTick(() => {
                if (chapterFormRef.value) chapterFormRef.value.clearValidate()
              })
            }
          } else {
            ElMessage.error('创建失败：' + (res?.msg || '未知错误'))
          }
        } catch (error) {
          console.error('创建失败:', error)
          ElMessage.error(error?.msg || '创建失败')
        } finally {
          submitting.value = false
        }
      })
    }

    // 🆕 保存草稿
    const handleSaveDraft = async () => {
      if (!form.title || !form.title.trim()) {
        ElMessage.warning('请输入作品名称后再保存草稿')
        return
      }
      draftSubmitting.value = true
      try {
        const data = {
          title: form.title,
          subtitle: form.subtitle || undefined,
          summary: form.summary || undefined,
          coverImage: form.coverImage || undefined,
          category: form.category || undefined,
          tags: form.tags || undefined,
          visibility: form.visibility,
          isOriginal: form.isOriginal,
          sourceUrl: form.isOriginal === 0 ? form.sourceUrl : undefined,
          isSerial: form.isSerial,
          serialStatus: form.isSerial === 1 ? form.serialStatus : undefined,
          novelType: form.novelType || undefined,
        }
        const res = await saveDraft(data)
        if (res && res.id) {
          ElMessage.success('已保存为草稿，可在“我的作品”中继续编辑')
          router.push('/my-articles')
        } else {
          ElMessage.error('保存草稿失败')
        }
      } catch (error) {
        console.error('保存草稿失败:', error)
        ElMessage.error(error?.msg || '保存草稿失败')
      } finally {
        draftSubmitting.value = false
      }
    }

    const saveContent = async () => {
      if (!editContent.value.trim()) {
        ElMessage.warning('请输入正文内容')
        return
      }
      contentSubmitting.value = true
      try {
        const res = await updateArticle({ id: createdArticleId.value, content: editContent.value })
        if (res) {
          ElMessage.success('正文保存成功！')
          contentDialogVisible.value = false
          router.push(`/article/${createdArticleId.value}`)
        } else {
          ElMessage.error('保存失败')
        }
      } catch (error) {
        console.error('保存正文失败:', error)
        ElMessage.error(error?.msg || '保存失败')
      } finally {
        contentSubmitting.value = false
      }
    }

    const submitChapter = async () => {
      if (!chapterFormRef.value) return
      try {
        await chapterFormRef.value.validate()
        chapterSubmitting.value = true
        const data = {
          articleId: createdArticleId.value,
          chapterNumber: chapterForm.value.chapterNumber,
          chapterTitle: chapterForm.value.chapterTitle || undefined,
          content: chapterForm.value.content,
          sortOrder: 1
        }
        const res = await addChapter(data)
        if (res && res.id) {
          ElMessage.success('章节发布成功！')
          chapterDialogVisible.value = false
          router.push(`/article/${createdArticleId.value}?chapter=${res.id}`)
        } else {
          ElMessage.error('章节发布失败')
        }
      } catch (error) {
        console.error('发布章节失败:', error)
        ElMessage.error(error?.msg || '章节发布失败')
      } finally {
        chapterSubmitting.value = false
      }
    }

    const handleCancelDialog = async () => {
      if (createdArticleId.value) {
        // @close 在我们主动关掉弹窗后还会再触发一次，此时两个弹窗都已隐藏，
        // 直接返回，避免重复弹"创建成功"并重复跳转
        if (!contentDialogVisible.value && !chapterDialogVisible.value) {
          return
        }
        // 🆕 单篇作品创建时状态就是「已发布」，正文却要在这个弹窗里才写。
        // 若用户在没写正文的情况下取消，首页会出现一个点进去空白的作品，所以先拦一道。
        if (contentDialogVisible.value && form.isSerial === 0 && !editContent.value.trim()) {
          try {
            await ElMessageBox.confirm(
              '正文还没填写。作品已经创建成「已发布」状态，直接离开的话，读者点进去会是空白页。',
              '正文还没写',
              {
                confirmButtonText: '仍然离开',
                cancelButtonText: '回去写正文',
                type: 'warning',
                distinguishCancelAndClose: true
              }
            )
          } catch (e) {
            // 点「回去写正文」或关闭弹窗：留在当前弹窗继续写，不跳转
            return
          }
        }
        ElMessage.success('作品已创建成功，即将跳转到详情页...')
        contentDialogVisible.value = false
        chapterDialogVisible.value = false
        router.push(`/article/${createdArticleId.value}`)
      }
    }

    const resetContentForm = () => { editContent.value = '' }
    const resetChapterForm = () => {
      chapterForm.value = { chapterNumber: '', chapterTitle: '', content: '' }
      if (chapterFormRef.value) chapterFormRef.value.resetFields()
    }

    const goBack = () => {
      if (window.history.length > 1) {
        router.back()
      } else {
        router.push('/')
      }
    }
    const goHome = () => router.push('/')

    onMounted(async () => {
      try {
        const res = await getEnabledCategories()
        if (Array.isArray(res)) {
          categoryList.value = res
        } else if (res && res.list) {
          categoryList.value = res.list
        }
      } catch (error) {
        console.error('加载分类失败:', error)
      }

      const userStr = localStorage.getItem('user')
      if (userStr) {
        try {
          const user = JSON.parse(userStr)
          if (user.role === 'GUEST') {
            isGuest.value = true
            ElMessage.warning('游客不能发布作品')
          }
        } catch (e) { console.error(e) }
      }
    })

    return {
      formRef, form, rules, submitting, draftSubmitting, isGuest, categoryList,
      handlePublish, handleSaveDraft, goBack, goHome,
      contentDialogVisible, editContent, contentSubmitting, saveContent, handleCancelDialog, resetContentForm,
      chapterDialogVisible, chapterSubmitting, chapterFormRef, chapterForm, chapterRules,
      submitChapter, handleCancelDialog, resetChapterForm
    }
  }
}
</script>

<style scoped>
.article-create-page {
  min-height: 100vh;
  background: #f5f0e8;
  padding: 30px 20px;
}
.create-container {
  max-width: 900px;
  margin: 0 auto;
  background: #fffbf5;
  border-radius: 12px;
  padding: 30px 40px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}
.create-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 30px;
}
.nav-left { display: flex; align-items: center; gap: 2px; flex-shrink: 0; }
.create-header h2 {
  font-size: 22px;
  font-weight: 600;
  color: #2c1810;
  margin: 0;
}
.create-form { max-width: 800px; }
.forbidden-container { padding: 60px 20px; text-align: center; }
</style>