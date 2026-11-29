<!--
  右上角用户下拉菜单（全站统一）
  ------------------------------------------------------------
  原先 Home.vue / Profile.vue 各写一份，其余页面干脆没有，
  导致「某个页面少几项」这类问题反复出现（2026-10-29 个人中心就漏了
  「我的收藏」「后台管理」）。这里收敛成唯一实现，任何页面一行接入：

      import UserDropdown from '@/components/UserDropdown.vue'
      <UserDropdown />

  菜单项规则：
    - 游客：只有「去登录 / 注册」
    - 登录用户：个人中心 / 我的作品 / 我的收藏 +（管理员·审核员）后台管理 + 退出登录
    - 当前所在页面对应的菜单项置灰，避免点了没反应
-->
<template>
  <el-dropdown @command="handleCommand">
    <span class="ud-trigger" :class="{ 'ud-light': theme === 'light' }">
      <el-avatar :size="28" :src="avatarUrl" class="ud-avatar">
        {{ avatarLetter }}
      </el-avatar>
      <span class="ud-name">{{ displayName }}</span>
      <el-icon class="ud-arrow"><ArrowDown /></el-icon>
    </span>
    <template #dropdown>
      <el-dropdown-menu>
        <el-dropdown-item command="home" :disabled="isCurrent('/')">
          <el-icon style="margin-right: 6px"><HomeFilled /></el-icon>回首页
        </el-dropdown-item>
        <template v-if="isGuest">
          <el-dropdown-item command="login" divided>🚪 去登录 / 注册</el-dropdown-item>
        </template>
        <template v-else>
          <el-dropdown-item command="profile" :disabled="isCurrent('/profile')">👤 个人中心</el-dropdown-item>
          <el-dropdown-item command="myArticles" :disabled="isCurrent('/my-articles')">📝 我的作品</el-dropdown-item>
          <el-dropdown-item command="myCollects" :disabled="isCurrent('/my-collects')">⭐ 我的收藏</el-dropdown-item>
          <el-dropdown-item v-if="canAdmin" command="admin" divided :disabled="isCurrent('/admin')">⚙️ 后台管理</el-dropdown-item>
          <el-dropdown-item divided command="logout">🚪 退出登录</el-dropdown-item>
        </template>
      </el-dropdown-menu>
    </template>
  </el-dropdown>
</template>

<script setup>
import { assetUrl } from '@/utils/asset'
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

// theme: dark（深色头部，默认，米色文字）/ light（浅色头部，深色文字）
defineProps({
  theme: { type: String, default: 'dark' }
})

const readUser = () => {
  try {
    const raw = localStorage.getItem('user')
    if (raw && raw !== 'undefined') return JSON.parse(raw) || {}
  } catch (e) {
    console.error('解析用户信息失败', e)
  }
  return {}
}

const userInfo = readUser()

const isGuest = computed(() => userInfo?.role === 'GUEST')
const canAdmin = computed(() => userInfo?.role === 'ADMIN' || userInfo?.role === 'AUDITOR')

const displayName = computed(() => {
  if (isGuest.value) return '🎭 游客'
  return userInfo?.nickname || userInfo?.username || '用户'
})

const avatarLetter = computed(() => {
  const name = userInfo?.nickname || userInfo?.username || 'U'
  return name.charAt(0).toUpperCase()
})

const avatarUrl = computed(() => {
  const avatar = userInfo?.avatar
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  return assetUrl(avatar)
})

const isCurrent = (path) => route.path === path

const clearLogin = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
}

const handleCommand = (command) => {
  if (command === 'home') {
    router.push('/')
    return
  }
  if (command === 'login') {
    clearLogin()
    ElMessage.info('👋 即将进入登录/注册页面，开启你的文学之旅！')
    router.push('/login')
    return
  }
  if (command === 'logout') {
    clearLogin()
    ElMessage.success('已退出登录')
    router.push('/login')
    return
  }
  if (command === 'profile') router.push('/profile')
  else if (command === 'myArticles') router.push('/my-articles')
  else if (command === 'myCollects') router.push('/my-collects')
  else if (command === 'admin') router.push('/admin')
}
</script>

<style scoped>
.ud-trigger {
  display: flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  color: #f0d5b0;
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 14px;
  transition: background 0.2s;
}
.ud-trigger:hover {
  background: rgba(255, 255, 255, 0.1);
}
.ud-avatar {
  margin-right: 6px;
  background: #f0d5b0;
  color: #2c1810;
  font-weight: 600;
}
.ud-arrow {
  margin-left: 2px;
}

/* 浅色头部（如消息通知页的内嵌标题栏）下的配色 */
.ud-trigger.ud-light {
  color: #2c1810;
}
.ud-trigger.ud-light:hover {
  background: rgba(44, 24, 16, 0.06);
}
.ud-trigger.ud-light .ud-avatar {
  background: #4a2c20;
  color: #f0d5b0;
}
</style>
