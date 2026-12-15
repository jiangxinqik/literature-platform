<template>
  <div class="article-edit-page">
    <div class="edit-container">
      <div class="edit-header">
        <div class="nav-left">
          <el-button type="text" @click="goBack">
            <el-icon><ArrowLeft /></el-icon> 返回
          </el-button>
          <el-button type="text" @click="goHome" class="back-btn" title="回首页">
            <el-icon><HomeFilled /></el-icon>
          </el-button>
        </div>
        <h2>{{ isEdit ? '编辑作品' : '发布新作品' }}</h2>
        <div></div>
      </div>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        label-position="right"
        class="edit-form"
      >
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入作品标题（必填）" maxlength="200" show-word-limit />
        </el-form-item>

        <el-form-item label="副标题" prop="subtitle">
          <el-input v-model="form.subtitle" placeholder="请输入副标题（选填）" maxlength="200" show-word-limit />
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
          <el-input v-model="form.tags" placeholder="多个标签用逗号分隔，如：青春,爱情,成长" />
        </el-form-item>

        <el-form-item label="简介" prop="summary">
          <el-input v-model="form.summary" type="textarea" :rows="3" placeholder="请输入作品简介（选填）" maxlength="500" show-word-limit />
        </el-form-item>

        <!-- 🆕 正文：发布时必填，保存草稿可不填。未填就点「发布」时，输入框会变红并在下方显示红字 -->
        <el-form-item v-if="!isSerialArticle" label="正文" prop="content" :error="contentError" ref="contentItemRef">
          <el-input v-model="form.content" type="textarea" :rows="15" placeholder="请输入作品正文（选填，保存草稿可不填）" show-word-limit />
          <div class="content-hint">💡 保存草稿可以不写正文；但点「发布作品」前必须填写，否则读者打开是空白页</div>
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
          <!-- 🆕 草稿：保存草稿 + 发布作品 -->
          <template v-if="articleStatus === 0">
            <el-button size="large" @click="handleSaveDraft" :loading="draftSubmitting">
              💾 保存草稿
            </el-button>
            <el-button type="primary" size="large" @click="handleSubmit" :loading="submitting">
              🚀 发布作品
            </el-button>
          </template>
          <!-- 其他状态：保存修改 -->
          <template v-else>
            <el-button type="primary" size="large" @click="handleSubmit" :loading="submitting">
              保存修改
            </el-button>
          </template>
          <el-button size="large" @click="goBack">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed, watch, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getArticleDetail, updateArticle, publishDraft } from '@/api/article.js'
import { getEnabledCategories } from '@/api/category.js'
import ImageUpload from '@/components/ImageUpload.vue'

export default {
  name: 'ArticleEdit',
  components: { ImageUpload },
  setup() {
    const route = useRoute()
    const router = useRouter()
    const formRef = ref(null)
    const submitting = ref(false)
    const draftSubmitting = ref(false)
    const loading = ref(false)
    // 🆕 正文的表单项引用 + 红字提示文案（空字符串表示不显示）
    const contentItemRef = ref(null)
    const contentError = ref('')

    const isEdit = computed(() => !!route.params.id)
    const isSerialArticle = ref(false)
    const articleStatus = ref(null)

    const categoryList = ref([])

    const form = reactive({
      id: null,
      title: '',
      subtitle: '',
      category: '',
      tags: '',
      summary: '',
      content: '',
      coverImage: '',
      visibility: 'PUBLIC',
      isOriginal: 1,
      sourceUrl: '',
      novelType: '',
    })

    const rules = {
      title: [{ required: true, message: '请输入作品标题', trigger: 'blur' }],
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
    // 🆕 用户一开始输入正文，就把红字清掉，不用等他再点一次发布
    watch(() => form.content, (newVal) => {
      if (contentError.value && newVal && newVal.trim()) {
        contentError.value = ''
      }
    })

    const loadArticle = async () => {
      const id = route.params.id
      if (!id) return

      loading.value = true
      try {
        const res = await getArticleDetail(id)
        if (res) {
          form.id = res.id
          form.title = res.title || ''
          form.subtitle = res.subtitle || ''
          form.category = res.category || ''
          form.tags = res.tags || ''
          form.summary = res.summary || ''
          form.content = res.content || ''
          form.coverImage = res.coverImage || ''
          form.visibility = res.visibility || 'PUBLIC'
          form.isOriginal = res.isOriginal !== undefined ? res.isOriginal : 1
          form.sourceUrl = res.sourceUrl || ''
          form.novelType = res.novelType || ''
          isSerialArticle.value = res.isSerial === 1
          articleStatus.value = res.status

          // 🆕 前端补一道权限校验。
          // 后端在「保存」时会返回 403，但编辑页本身没有任何角色判断：
          // READER / GUEST 或者别的作者直接在地址栏敲 /article/edit/{别人的id}，
          // 能完整看到标题、正文、是否原创等全部内容——属于越权界面（信息泄露）。
          // 规则与后端 updateArticle 保持一致：作者本人 / ADMIN / AUDITOR 才放行。
          const me = JSON.parse(localStorage.getItem('user') || '{}')
          const role = (me.role || '').toUpperCase()
          const isOwner = me.id != null && res.authorId != null && Number(me.id) === Number(res.authorId)
          const canEdit = isOwner || role === 'ADMIN' || role === 'AUDITOR'
          if (!canEdit) {
            ElMessage.error('你没有权限编辑这篇作品')
            router.replace('/article/' + res.id)
            return
          }
        } else {
          ElMessage.error('加载文章失败')
          router.back()
        }
      } catch (error) {
        console.error('加载文章失败:', error)
        ElMessage.error('加载文章失败，请稍后重试')
        router.back()
      } finally {
        loading.value = false
      }
    }

    // 🆕 发布（用于草稿转为已发布）
    const handleSubmit = async () => {
      if (!formRef.value) return
      await formRef.value.validate(async (valid) => {
        if (!valid) return

        // 🆕 发布前必须写正文：输入框变红 + 下方红字，并滚动到正文位置
        if (!isSerialArticle.value && !form.content.trim()) {
          contentError.value = '发布前请填写作品正文；如果暂时不想写，请点「保存草稿」'
          ElMessage.warning('正文不能为空，无法发布')
          nextTick(() => {
            if (contentItemRef.value && contentItemRef.value.$el) {
              contentItemRef.value.$el.scrollIntoView({ behavior: 'smooth', block: 'center' })
            }
          })
          return
        }
        contentError.value = ''

        submitting.value = true
        try {
          const data = {
            id: form.id,
            title: form.title,
            subtitle: form.subtitle || undefined,
            category: form.category || undefined,
            tags: form.tags || undefined,
            summary: form.summary || '',
            content: isSerialArticle.value ? undefined : form.content,
            coverImage: form.coverImage || undefined,
            visibility: form.visibility,
            isOriginal: form.isOriginal,
            sourceUrl: form.isOriginal === 0 ? form.sourceUrl : undefined,
            novelType: form.novelType || undefined,
          }
          const res = await updateArticle(data)
          if (res) {
            // 🆕 如果是草稿，发布后调 publish 接口改状态
            if (articleStatus.value === 0) {
              // publishDraft 成功提示已统一为双参（data=null），能 await 到这里就是成功
              await publishDraft(form.id)
              ElMessage.success('发布成功！即将跳转到详情页...')
              setTimeout(() => {
                router.push(`/article/${form.id}`)
              }, 500)
            } else {
              ElMessage.success('修改成功！')
              router.push(`/article/${res.id}`)
            }
          } else {
            ElMessage.error('操作失败，请稍后重试')
          }
        } catch (error) {
          console.error('提交失败:', error)
          ElMessage.error(error?.msg || '操作失败，请稍后重试')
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
          id: form.id,
          title: form.title,
          subtitle: form.subtitle || undefined,
          category: form.category || undefined,
          tags: form.tags || undefined,
          summary: form.summary || '',
          content: isSerialArticle.value ? undefined : form.content,
          coverImage: form.coverImage || undefined,
          visibility: form.visibility,
          isOriginal: form.isOriginal,
          sourceUrl: form.isOriginal === 0 ? form.sourceUrl : undefined,
          novelType: form.novelType || undefined,
        }
        const res = await updateArticle(data)
        if (res) {
          ElMessage.success('已保存为草稿')
          router.push('/my-articles')
        }
      } catch (error) {
        console.error('保存草稿失败:', error)
        ElMessage.error(error?.msg || '保存草稿失败')
      } finally {
        draftSubmitting.value = false
      }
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

      loadArticle()
    })

    return {
      formRef,
      form,
      rules,
      isEdit,
      isSerialArticle,
      loading,
      submitting,
      draftSubmitting,
      articleStatus,
      categoryList,
      contentItemRef,
      contentError,
      handleSubmit,
      handleSaveDraft,
      goBack,
      goHome,
    }
  },
}
</script>

<style scoped>
.article-edit-page {
  min-height: 100vh;
  background: #f5f0e8;
  padding: 30px 20px;
}
.edit-container {
  max-width: 900px;
  margin: 0 auto;
  background: #fffbf5;
  border-radius: 12px;
  padding: 30px 40px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}
.edit-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 30px;
}
.nav-left { display: flex; align-items: center; gap: 2px; flex-shrink: 0; }
.edit-header h2 {
  font-size: 22px;
  font-weight: 600;
  color: #2c1810;
  margin: 0;
}
.edit-form {
  max-width: 800px;
}
/* 🆕 正文下方的灰色说明：写清楚"草稿可不写、发布必须写" */
.content-hint {
  margin-top: 6px;
  font-size: 12px;
  line-height: 1.6;
  color: #a89888;
}
</style>