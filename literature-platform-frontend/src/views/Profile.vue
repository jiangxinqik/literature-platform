<template>
  <div class="profile-container">
    <!-- 顶部导航 -->
    <header class="profile-header">
      <div class="header-content">
        <div class="header-left">
          <div class="logo" @click="goHome">
            <span class="logo-icon">📚</span>
            <span class="logo-text">文学平台</span>
          </div>
          <el-button type="text" @click="goHome" class="back-btn">
            <el-icon><HomeFilled /></el-icon><span>返回首页</span>
          </el-button>
        </div>

        <div class="header-actions">
          <UserDropdown />
        </div>
      </div>
    </header>

    <!-- 主体 -->
    <div class="profile-body">
      <el-row :gutter="24">
        <!-- 左侧菜单 -->
        <el-col :xs="24" :sm="6">
          <el-card class="menu-card" shadow="never">
            <div class="user-avatar">
              <el-upload
                class="avatar-uploader"
                :show-file-list="false"
                :before-upload="beforeAvatarUpload"
                :http-request="handleAvatarUpload"
                accept="image/*"
              >
                <el-avatar :size="80" :src="getAvatarUrl(userInfo?.avatar)">
                  {{ userInfo?.nickname?.charAt(0) || 'U' }}
                </el-avatar>
                <div class="avatar-tip">点击更换头像</div>
              </el-upload>
              <h3>{{ userInfo?.nickname || userInfo?.username }}</h3>
              <el-tag size="small" type="warning" effect="plain">{{ getRoleLabel(userInfo?.role) }}</el-tag>
            </div>
            <el-menu default-active="1" @select="handleMenuSelect" class="custom-menu">
              <el-menu-item index="1">
                <el-icon><User /></el-icon>
                <span>个人资料</span>
              </el-menu-item>
              <el-menu-item index="2">
                <el-icon><Lock /></el-icon>
                <span>修改密码</span>
              </el-menu-item>
            </el-menu>
          </el-card>
        </el-col>

        <!-- 右侧内容 -->
        <el-col :xs="24" :sm="18">
          <el-card class="content-card" shadow="never">
            <!-- 个人资料 -->
            <div v-if="activeTab === 1">
              <h2 class="card-title">个人资料</h2>
              <el-form
                ref="profileFormRef"
                :model="profileForm"
                :rules="profileRules"
                label-width="100px"
                style="max-width: 500px; margin-top: 20px"
              >
                <el-form-item label="用户名">
                  <el-input v-model="profileForm.username" disabled />
                </el-form-item>
                <el-form-item label="昵称" prop="nickname">
                  <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
                </el-form-item>
                <el-form-item label="角色">
                  <el-tag>{{ getRoleLabel(profileForm.role) }}</el-tag>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="saving" @click="updateProfile" class="custom-btn">
                    保存修改
                  </el-button>
                </el-form-item>
              </el-form>
            </div>

            <!-- 修改密码 -->
            <div v-if="activeTab === 2">
              <h2 class="card-title">修改密码</h2>
              <el-form
                ref="passwordFormRef"
                :model="passwordForm"
                :rules="passwordRules"
                label-width="100px"
                style="max-width: 500px; margin-top: 20px"
              >
                <el-form-item label="当前密码" prop="oldPassword">
                  <el-input
                    v-model="passwordForm.oldPassword"
                    type="password"
                    placeholder="请输入当前密码"
                    show-password
                  />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input
                    v-model="passwordForm.newPassword"
                    type="password"
                    placeholder="请输入新密码（6-20位）"
                    show-password
                  />
                </el-form-item>
                <el-form-item label="确认密码" prop="confirmPassword">
                  <el-input
                    v-model="passwordForm.confirmPassword"
                    type="password"
                    placeholder="请再次输入新密码"
                    show-password
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="savingPassword" @click="handleUpdatePassword" class="custom-btn">
                    修改密码
                  </el-button>
                </el-form-item>
              </el-form>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { assetUrl } from '@/utils/asset'
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { updateUserInfo, updatePassword, updateAvatar } from '@/api/user.js'
import { uploadFile } from '@/api/file.js'
import UserDropdown from '@/components/UserDropdown.vue'

const router = useRouter()
const activeTab = ref(1)
const saving = ref(false)
const savingPassword = ref(false)

// 用户信息
const userInfo = ref(null)
try {
  const userStr = localStorage.getItem('user')
  if (userStr && userStr !== 'undefined') {
    userInfo.value = JSON.parse(userStr)
  }
} catch (e) {
  console.error('解析用户信息失败', e)
}

// 🆕 头像 URL 拼接
const getAvatarUrl = (avatar) => {
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  return assetUrl(avatar)
}

// 🆕 角色中文映射（底层 AUDITOR，前端显示审核员）
const getRoleLabel = (role) => {
  const map = {
    ADMIN: '管理员',
    AUDITOR: '审核员',
    AUTHOR: '作者',
    READER: '读者',
    GUEST: '游客'
  }
  return map[role] || role || '用户'
}

// 个人资料表单
const profileFormRef = ref(null)
const profileForm = reactive({
  username: userInfo.value?.username || '',
  nickname: userInfo.value?.nickname || '',
  email: userInfo.value?.email || '',
  role: userInfo.value?.role || '',
})

const profileRules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 2, max: 20, message: '昵称长度为2-20位', trigger: 'blur' },
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' },
  ],
}

// 密码表单
const passwordFormRef = ref(null)
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' },
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20位', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' },
  ],
}

// 🆕 ========== 头像上传 ==========
const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB')
    return false
  }
  return true
}

const handleAvatarUpload = async ({ file }) => {
  try {
    const url = await uploadFile(file)
    const data = await updateAvatar(url)
    localStorage.setItem('user', JSON.stringify(data))
    userInfo.value = data
    ElMessage.success('头像更换成功 ✅')
  } catch (error) {
    console.error('上传头像失败:', error)
    ElMessage.error(error?.msg || '上传失败，请重试')
  }
}

// ========== 更新个人资料 ==========
const updateProfile = async () => {
  const valid = await profileFormRef.value.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    const data = await updateUserInfo({
      nickname: profileForm.nickname,
      email: profileForm.email,
    })
    localStorage.setItem('user', JSON.stringify(data))
    userInfo.value = data
    profileForm.username = data.username || ''
    profileForm.nickname = data.nickname || ''
    profileForm.email = data.email || ''
    profileForm.role = data.role || ''
    ElMessage.success('资料修改成功！')
  } catch (error) {
    console.error('修改失败:', error)
    ElMessage.error('修改失败，请重试')
  } finally {
    saving.value = false
  }
}

// ========== 修改密码 ==========
const handleUpdatePassword = async () => {
  const valid = await passwordFormRef.value.validate().catch(() => false)
  if (!valid) return

  savingPassword.value = true
  try {
    await updatePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword,
    })
    ElMessage.success('密码修改成功！请重新登录')
    setTimeout(() => {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      router.push('/login')
    }, 1500)
  } catch (error) {
    console.error('修改密码失败:', error)
    ElMessage.error('修改失败，请检查原密码是否正确')
  } finally {
    savingPassword.value = false
  }
}

const handleMenuSelect = (index) => {
  activeTab.value = parseInt(index)
}

const goHome = () => {
  router.push('/')
}

</script>

<style scoped>
/* 保持原有样式，无需改动 */
.profile-container { min-height: 100vh; background: #f5f0e8; padding-bottom: 40px; }
.profile-header { background: linear-gradient(135deg, #2c1810, #4a2c20); padding: 0 40px; height: 64px; display: flex; align-items: center; position: sticky; top: 0; z-index: 100; box-shadow: 0 2px 12px rgba(0,0,0,0.3); }
.header-content { width: 100%; max-width: 1200px; margin: 0 auto; display: flex; justify-content: space-between; align-items: center; }
.header-left { display: flex; align-items: center; gap: 20px; }
.logo { display: flex; align-items: center; gap: 8px; cursor: pointer; }
.logo-icon { font-size: 24px; }
.logo-text { font-size: 22px; font-weight: 700; color: #f0d5b0; letter-spacing: 2px; }
.back-btn { font-size: 15px; color: #f0d5b0; opacity: 0.8; padding: 0; }
.back-btn:hover { color: #fff; opacity: 1; }
.header-actions { display: flex; align-items: center; gap: 16px; }
.user-avatar { background: #f0d5b0; color: #2c1810; font-weight: 600; font-size: 12px; margin-right: 6px; }
.user-info { display: flex; align-items: center; gap: 4px; cursor: pointer; font-size: 14px; color: #f0d5b0; padding: 6px 12px; border-radius: 20px; transition: background 0.2s; }
.user-info:hover { background: rgba(255,255,255,0.1); }
.profile-body { max-width: 1200px; margin: 32px auto; padding: 0 40px; }
.menu-card, .content-card { background: #fffbf5; border: 1px solid #e8ddd0; border-radius: 8px; box-shadow: 0 4px 16px rgba(44, 24, 16, 0.04); }
.menu-card { text-align: center; padding: 24px 0; height: 100%; }
.menu-card .user-avatar { padding: 10px 0 20px; background: transparent; color: inherit; margin-right: 0; }
.menu-card .user-avatar h3 { margin: 12px 0 6px; font-size: 18px; color: #2c1810; }
.avatar-uploader { display: inline-block; cursor: pointer; }
.avatar-uploader:hover .avatar-tip { opacity: 1; }
.avatar-tip { font-size: 12px; color: #8b6b4f; margin-top: 6px; opacity: 0.6; transition: opacity 0.2s; }
.custom-menu { background: transparent; border-right: none; margin-top: 16px; }
.custom-menu .el-menu-item { color: #5a4a3a; height: 50px; margin: 4px 16px; border-radius: 6px; }
.custom-menu .el-menu-item:hover { background: #f5f0e8; color: #2c1810; }
.custom-menu .el-menu-item.is-active { background: #2c1810; color: #f0d5b0; font-weight: 600; }
.custom-menu .el-menu-item.is-active .el-icon { color: #f0d5b0; }
.content-card { min-height: 500px; padding: 24px 32px; }
.card-title { font-size: 20px; color: #2c1810; border-bottom: 2px solid #e8ddd0; padding-bottom: 12px; margin-bottom: 24px; }
:deep(.el-form-item__label) { color: #5a4a3a; }
.custom-btn { background: #2c1810; border-color: #2c1810; color: #f0d5b0; border-radius: 20px; padding: 10px 24px; }
.custom-btn:hover { background: #4a2c20; border-color: #4a2c20; color: #fff; }
@media (max-width: 768px) {
  .profile-header { padding: 0 16px; }
  .profile-body { padding: 0 16px; }
  .logo-text { font-size: 18px; }
  .content-card { padding: 16px; }
}
</style>