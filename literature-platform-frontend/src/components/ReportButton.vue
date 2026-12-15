<template>
  <span class="report-btn-wrap">
    <el-button
      v-if="!isOwner && status === 1"
      type="danger"
      plain
      :disabled="hasReported"
      :class="btnClass"
      @click="openDialog">
      {{ hasReported ? '🚩 已举报' : '🚩 举报' }}
    </el-button>

    <el-dialog v-model="visible" title="🚩 举报作品" width="480px" append-to-body>
      <div class="report-tip">
        请如实填写。举报经核实属实后，作品将被下架处理；恶意举报不会对作品产生影响。
      </div>
      <el-form label-width="80px">
        <el-form-item label="举报类型">
          <el-radio-group v-model="form.reasonType" class="report-radios">
            <el-radio v-for="opt in options" :key="opt.value" :value="opt.value">
              {{ opt.label }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="补充说明">
          <el-input
            v-model="form.reasonDetail"
            type="textarea"
            :rows="4"
            maxlength="500"
            show-word-limit
            placeholder="请简要说明违规内容（选填）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="danger" :loading="submitting" @click="submit">提交举报</el-button>
      </template>
    </el-dialog>
  </span>
</template>

<script>
import { ref, watch, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { submitReport, getReportStatus } from '@/api/report.js'
import { BIZ_CODE } from '@/api/axios.js'

/**
 * 举报按钮 + 举报弹窗（详情页、阅读页共用）
 *
 * props:
 *   articleId 作品 ID
 *   isOwner   当前用户是否为作者（作者看不到举报按钮）
 *   status    作品状态，只有 1（已发布）才显示
 *   btnClass  按钮额外 class（详情页传 book-btn 以对齐书架风格）
 */
export default {
  name: 'ReportButton',
  props: {
    articleId: { type: [Number, String], default: null },
    isOwner: { type: Boolean, default: false },
    status: { type: Number, default: null },
    btnClass: { type: String, default: '' }
  },
  setup(props) {
    const visible = ref(false)
    const submitting = ref(false)
    const hasReported = ref(false)
    const form = ref({ reasonType: 'AD', reasonDetail: '' })
    const options = [
      { value: 'AD', label: '垃圾广告' },
      { value: 'PORN', label: '色情低俗' },
      { value: 'COPYRIGHT', label: '侵权抄袭' },
      { value: 'ILLEGAL', label: '违法违规' },
      { value: 'OTHER', label: '其他' }
    ]

    const currentUser = () => {
      try {
        const userStr = localStorage.getItem('user')
        return userStr ? JSON.parse(userStr) : null
      } catch (e) {
        return null
      }
    }

    const fetchStatus = async () => {
      const user = currentUser()
      if (!user || !props.articleId || props.isOwner) {
        hasReported.value = false
        return
      }
      try {
        const res = await getReportStatus(props.articleId)
        hasReported.value = res === true
      } catch (e) {
        hasReported.value = false
      }
    }

    const openDialog = () => {
      const user = currentUser()
      if (!user) {
        ElMessage.warning('请先登录后再举报')
        return
      }
      if (user.role === 'GUEST') {
        ElMessage.warning('游客不能举报，请先注册登录')
        return
      }
      if (hasReported.value) {
        ElMessage.info('你已经举报过这篇作品，请等待处理结果')
        return
      }
      form.value = { reasonType: 'AD', reasonDetail: '' }
      visible.value = true
    }

    const submit = async () => {
      if (submitting.value) return
      submitting.value = true
      try {
        await submitReport({
          articleId: Number(props.articleId),
          reasonType: form.value.reasonType,
          reasonDetail: form.value.reasonDetail || null
        })
        ElMessage.success('举报已提交，我们会尽快核实处理')
        hasReported.value = true
        visible.value = false
      } catch (e) {
        // 重复举报：按业务码 4091 判断（G2，不再比对 msg 里有没有"已经举报"这几个字）
        if (e?.statusCode === BIZ_CODE.REPORT_DUPLICATE) {
          hasReported.value = true
          visible.value = false
        }
      } finally {
        submitting.value = false
      }
    }

    onMounted(fetchStatus)
    watch(() => [props.articleId, props.isOwner], fetchStatus)

    return { visible, submitting, hasReported, form, options, openDialog, submit }
  }
}
</script>

<style scoped>
.report-btn-wrap {
  display: inline-block;
}
.report-tip {
  font-size: 13px;
  color: #8a7460;
  background: #fdf8f0;
  border-left: 3px solid #d9a05b;
  padding: 8px 12px;
  border-radius: 4px;
  margin-bottom: 18px;
  line-height: 1.7;
}
.report-radios {
  display: flex;
  flex-wrap: wrap;
  gap: 2px 0;
}
</style>
