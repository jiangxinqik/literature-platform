<template>
  <div class="notifications-container">
    <!-- 标题栏 + 返回按钮 -->
    <div class="notifications-header">
      <div class="header-left">
        <el-button type="text" @click="goBack" class="back-btn">
          <el-icon><ArrowLeft /></el-icon> 返回
        </el-button>
        <el-button type="text" @click="goHome" class="back-btn" title="回首页">
          <el-icon><HomeFilled /></el-icon>
        </el-button>
        <h2>📬 消息通知</h2>
        <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="unread-badge">
          <span class="unread-text">未读消息</span>
        </el-badge>
      </div>
      <div class="header-right">
        <el-button size="small" @click="markAllAsReadHandler" :disabled="unreadCount === 0">
          ✅ 全部已读
        </el-button>
        <el-button size="small" @click="loadNotifications">
          🔄 刷新
        </el-button>
        <UserDropdown theme="light" />
      </div>
    </div>

    <!-- 消息列表 -->
    <div class="notification-list" v-loading="loading">
      <el-empty v-if="notifications.length === 0" description="暂无消息" />

      <transition-group :name="isPageChanging ? '' : 'list'" tag="div" class="notification-list-inner">
        <div
          v-for="item in sortedNotifications"
          :key="item.id"
          class="notification-item"
          :class="{ 'unread': isUnread(item), 'read': !isUnread(item) }"
          @click="handleNotificationClick(item)"
        >
          <div class="notification-icon">
            <span v-if="item.type === 'SYSTEM'">📢</span>
            <span v-else-if="item.type === 'COMMENT'">💬</span>
            <span v-else-if="item.type === 'REPLY'">↩️</span>
            <span v-else-if="item.type === 'LIKE'">❤️</span>
            <span v-else-if="item.type === 'COLLECT'">⭐</span>
            <span v-else>📨</span>
          </div>
          <div class="notification-body">
            <div class="notification-title">
              <span class="title-text">{{ item.title }}</span>
              <span v-if="isUnread(item)" class="unread-dot">● 未读</span>
              <span v-else class="read-tag">已读</span>
              <span class="time">{{ formatTime(item.createTime) }}</span>
            </div>
            <div class="notification-content">{{ item.content }}</div>
            <div v-if="item.sourceUserName" class="notification-source">
              来自：{{ item.sourceUserName }}
            </div>
          </div>
          <div class="notification-actions">
            <el-button
              v-if="isUnread(item)"
              size="small"
              type="primary"
              plain
              @click.stop="handleMarkAsRead(item.id)"
            >
              <template #icon><CircleCheck /></template>标记已读
            </el-button>
            <span v-else class="read-done"><CircleCheck /> 已读</span>
            <el-button
              size="small"
              type="danger"
              plain
              @click.stop="handleDelete(item.id)"
            >
              <template #icon><Delete /></template>删除
            </el-button>
          </div>
        </div>
      </transition-group>

      <div class="pagination-wrapper" v-if="total > pageSize">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="() => loadNotifications(true)"
          @current-change="() => loadNotifications(true)"
        />
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, CircleCheck, Delete } from '@element-plus/icons-vue'
import {
  getNotifications,
  getUnreadCount,
  markAsRead,
  markAllAsRead,
  deleteNotification
} from '@/api/notification'
import { checkCommentExists } from '@/api/comment'
import UserDropdown from '@/components/UserDropdown.vue'

export default {
  name: 'Notifications',
  components: { ArrowLeft, CircleCheck, Delete, UserDropdown },
  setup() {
    const router = useRouter()
    const loading = ref(false)
    const notifications = ref([])
    const total = ref(0)
    const unreadCount = ref(0)
    const pageNum = ref(1)
    const pageSize = ref(20)
    const isPageChanging = ref(false)

    const isUnread = (item) => {
      return item.isRead === 0 || item.isRead === false
    }

    const sortedNotifications = computed(() => {
      const list = [...notifications.value]
      list.sort((a, b) => {
        const aUnread = isUnread(a) ? 0 : 1
        const bUnread = isUnread(b) ? 0 : 1
        return aUnread - bUnread
      })
      return list
    })

    const goBack = () => {
      if (window.history.length > 1) {
        router.back()
      } else {
        router.push('/')
      }
    }
    const goHome = () => router.push('/')

    const getUserId = () => {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        try {
          const user = JSON.parse(userStr)
          return user.id
        } catch {
          return null
        }
      }
      return null
    }

    const loadNotifications = async (isPageChange = false) => {
      const userId = getUserId()
      if (!userId) {
        ElMessage.warning('请先登录')
        return
      }

      if (isPageChange) {
        isPageChanging.value = true
      }

      loading.value = true
      try {
        const res = await getNotifications(userId, pageNum.value, pageSize.value)
        if (res && res.list) {
          notifications.value = res.list || []
          total.value = res.total || 0
        } else if (Array.isArray(res)) {
          notifications.value = res
          total.value = res.length
        } else {
          notifications.value = []
          total.value = 0
        }
        await loadUnreadCount()
      } catch (error) {
        console.error('加载消息失败:', error)
        ElMessage.error('加载消息失败')
      } finally {
        loading.value = false
        if (isPageChange) {
          setTimeout(() => {
            isPageChanging.value = false
          }, 100)
        }
      }
    }

    const loadUnreadCount = async () => {
      const userId = getUserId()
      if (!userId) return

      try {
        const res = await getUnreadCount(userId)
        unreadCount.value = res || 0
      } catch (error) {
        console.error('获取未读数量失败:', error)
      }
    }

    const handleMarkAsRead = async (id) => {
      const userId = getUserId()
      if (!userId) return

      try {
        await markAsRead(id, userId)
        ElMessage.success('已标记为已读')
        const item = notifications.value.find(n => n.id === id)
        if (item) {
          item.isRead = 1
        }
        await loadUnreadCount()
      } catch (error) {
        console.error('标记已读失败:', error)
        ElMessage.error('操作失败')
      }
    }

    const markAllAsReadHandler = async () => {
      const userId = getUserId()
      if (!userId) return

      try {
        await ElMessageBox.confirm('确定要将所有消息标记为已读吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'info'
        })
        await markAllAsRead(userId)
        ElMessage.success('已全部标记为已读')
        notifications.value.forEach(n => n.isRead = 1)
        await loadUnreadCount()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('全部已读失败:', error)
          ElMessage.error('操作失败')
        }
      }
    }

    const handleDelete = async (id) => {
      const userId = getUserId()
      if (!userId) return

      try {
        await ElMessageBox.confirm('确定要删除这条消息吗？', '确认删除', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await deleteNotification(id, userId)
        ElMessage.success('删除成功')
        notifications.value = notifications.value.filter(n => n.id !== id)
        total.value = notifications.value.length
        await loadUnreadCount()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除失败:', error)
          ElMessage.error('删除失败')
        }
      }
    }

    // 🆕 点击消息
    const handleNotificationClick = async (item) => {
      // 1. 先标记已读
      if (isUnread(item)) {
        await handleMarkAsRead(item.id)
        await new Promise(resolve => setTimeout(resolve, 700))
      }

      // 2. 评论/回复：先查评论是否存在
      // ⚠️ 后端 /api/comment/check/{id} 返回的是 { exists: true/false, articleId }，
      //    axios 拦截器拆包后拿到的是这个对象，不是布尔值。
      //    原来写成 `if (res === false)` 永远不成立，导致「评论已删除」的拦截完全失效。
      if (item.type === 'COMMENT' || item.type === 'REPLY') {
        try {
          const res = await checkCommentExists(item.sourceId)
          if (!res || res.exists === false) {
            await ElMessageBox.alert('该评论已被删除，无法查看', '提示', {
              confirmButtonText: '我知道了',
              type: 'warning'
            })
            return
          }
        } catch (error) {
          await ElMessageBox.alert('该评论已被删除，无法查看', '提示', {
            confirmButtonText: '我知道了',
            type: 'warning'
          })
          return
        }
      }

      // 🆕 3. 系统通知（审核打回/违规下架）：跳转到“我的作品”
      if (item.type === 'SYSTEM') {
        router.push('/my-articles')
        return
      }

      // 4. 正常跳转
      if (item.type === 'COMMENT' || item.type === 'LIKE' || item.type === 'COLLECT') {
        if (item.sourceId) {
          router.push(`/article/${item.sourceId}`)
        }
      }
    }

    const formatTime = (time) => {
      if (!time) return ''
      const date = new Date(time)
      const now = new Date()
      const diff = (now - date) / 1000

      if (diff < 60) return '刚刚'
      if (diff < 3600) return Math.floor(diff / 60) + '分钟前'
      if (diff < 86400) return Math.floor(diff / 3600) + '小时前'
      if (diff < 172800) return '昨天'
      if (diff < 259200) return '前天'

      return date.toLocaleDateString() + ' ' + date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
    }

    onMounted(() => {
      loadNotifications()
    })

    return {
      loading,
      notifications,
      sortedNotifications,
      isPageChanging,
      total,
      unreadCount,
      pageNum,
      pageSize,
      isUnread,
      goBack,
      goHome,
      loadNotifications,
      loadUnreadCount,
      handleMarkAsRead,
      markAllAsReadHandler,
      handleDelete,
      handleNotificationClick,
      formatTime
    }
  }
}
</script>

<style scoped>
.notifications-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 24px 20px;
  min-height: calc(100vh - 120px);
}

.notifications-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 2px solid #f0f0f0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-left h2 {
  margin: 0;
  font-size: 24px;
  color: #3d2c1e;
}

.back-btn {
  font-size: 15px;
  padding: 0 8px;
  color: #409EFF;
}
.back-btn:hover { color: #66b1ff; }

.unread-badge { margin-left: 4px; }
.unread-text { font-size: 14px; color: #a89888; }

.header-right { display: flex; gap: 10px; }

.notification-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.notification-list-inner {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.notification-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 16px 20px;
  border-radius: 10px;
  transition: all 0.4s ease;
  cursor: default;
}

.notification-item.unread {
  border-left: 4px solid #409EFF;
  background: #f3ece2;
  border-top: 1px solid #d9ecff;
  border-right: 1px solid #d9ecff;
  border-bottom: 1px solid #d9ecff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.12);
}
.notification-item.unread .title-text {
  font-weight: 700;
  color: #2c1810;
}

.notification-item.read {
  background: #f7f8fa;
  border: 1px solid #e8ddd0;
  opacity: 0.75;
}
.notification-item.read .title-text {
  font-weight: 400;
  color: #a89888;
}
.notification-item.read .notification-content {
  color: #b0b3b8;
}

.notification-item:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.notification-icon {
  font-size: 28px;
  flex-shrink: 0;
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  border-radius: 50%;
}

.notification-body {
  flex: 1;
  min-width: 0;
}

.notification-title {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 4px;
}

.title-text {
  font-size: 15px;
  color: #3d2c1e;
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.unread-dot {
  color: #f56c6c;
  font-size: 12px;
  font-weight: 600;
  background: #fef0f0;
  padding: 1px 6px;
  border-radius: 8px;
}

.read-tag {
  color: #a89888;
  font-size: 11px;
  background: #f0f0f0;
  padding: 1px 6px;
  border-radius: 8px;
}

.time {
  font-size: 12px;
  color: #a89888;
  margin-left: auto;
}

.notification-content {
  font-size: 14px;
  color: #5a4a3a;
  line-height: 1.6;
  margin-top: 2px;
}

.notification-source {
  font-size: 12px;
  color: #a89888;
  margin-top: 4px;
}

.notification-actions {
  display: flex;
  flex-direction: column;
  gap: 6px;
  flex-shrink: 0;
  padding-left: 8px;
}

.notification-actions .el-button {
  padding: 4px 12px;
  font-size: 12px;
}

.read-done {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #67c23a;
  padding: 4px 12px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.list-move {
  transition: transform 0.6s cubic-bezier(0.55, 0, 0.1, 1);
}
.list-enter-active {
  transition: all 0.4s ease;
}
.list-leave-active {
  transition: all 0.4s ease;
  position: absolute;
}
.list-enter-from {
  opacity: 0;
  transform: translateY(-20px);
}
.list-leave-to {
  opacity: 0;
  transform: translateX(30px);
}
</style>