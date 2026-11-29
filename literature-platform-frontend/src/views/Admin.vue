<template>
  <div class="admin-container">
    <!-- 顶部标题栏 -->
    <div class="admin-header">
      <h2>⚙️ 后台管理中心</h2>
      <div class="header-actions">
        <el-tag type="info" v-if="isAuditor">审核员</el-tag>
        <el-button type="primary" plain @click="goHome">
          <el-icon><HomeFilled /></el-icon><span>返回首页</span>
        </el-button>
      </div>
    </div>

    <!-- Tab 切换 -->
    <el-tabs v-model="activeTab" @tab-click="handleTabClick" class="admin-tabs">
      <!-- 🆕 仅管理员可见：数据统计 -->
      <el-tab-pane v-if="!isAuditor" label="📊 数据统计" name="dashboard">
        <AdminDashboard />
      </el-tab-pane>
      
      <!-- 🆕 仅管理员可见：用户管理 -->
      <el-tab-pane v-if="!isAuditor" label="👤 用户管理" name="users">
        <AdminUsers />
      </el-tab-pane>
      
      <!-- 审核员和管理员都可见：作品管理 -->
      <el-tab-pane label="📚 作品管理" name="articles">
        <AdminArticles />
      </el-tab-pane>

      <!-- 审核员和管理员都可见：举报管理（举报属实即下架，属审核员日常处置） -->
      <el-tab-pane label="🚩 举报管理" name="reports">
        <AdminReports />
      </el-tab-pane>
      
      <!-- 分类管理：后端对分类的增删改限定了 hasRole('ADMIN')，
           审核员点进来只能看到列表、点「新增/编辑/删除」一律 403，
           与其显示一个用不了的菜单，不如按权限隐藏 -->
      <el-tab-pane v-if="!isAuditor" label="🏷️ 分类管理" name="categories">
        <AdminCategories />
      </el-tab-pane>

      <!-- 轮播图管理：同上，仅管理员可操作 -->
      <el-tab-pane v-if="!isAuditor" label="🎠 轮播图管理" name="banner">
        <AdminBanner />
      </el-tab-pane>

      <!-- 🆕 仅管理员可见：系统日志 -->
      <el-tab-pane v-if="!isAuditor" label="📋 系统日志" name="logs">
        <AdminLogs />
      </el-tab-pane>

      <!-- 🆕 仅管理员可见：角色权限分配（动态 RBAC） -->
      <el-tab-pane v-if="!isAuditor" label="🔐 权限分配" name="permissions">
        <AdminPermissions />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import AdminDashboard from './AdminDashboard.vue'
import AdminUsers from './AdminUsers.vue'
import AdminArticles from './AdminArticles.vue'
import AdminCategories from './AdminCategories.vue'
import AdminBanner from './AdminBanner.vue'
import AdminLogs from './AdminLogs.vue'
import AdminPermissions from './AdminPermissions.vue'
import AdminReports from './AdminReports.vue'

export default {
  name: 'Admin',
  components: {
    AdminDashboard,
    AdminUsers,
    AdminArticles,
    AdminCategories,
    AdminBanner,
    AdminLogs,
    AdminPermissions,
    AdminReports
  },
  setup() {
    const router = useRouter()
    const route = useRoute()

    const userInfo = ref(null)
    try {
      const userStr = localStorage.getItem('user')
      if (userStr && userStr !== 'undefined') {
        userInfo.value = JSON.parse(userStr)
      }
    } catch (e) {
      console.error('解析用户信息失败', e)
    }

    const isAuditor = computed(() => userInfo.value?.role === 'AUDITOR')

    const initTab = () => {
      const tabFromUrl = route.query.tab
      if (isAuditor.value) {
        const allowedTabs = ['articles', 'reports', 'categories', 'banner']
        if (!tabFromUrl || !allowedTabs.includes(tabFromUrl)) {
          return 'articles'
        }
      }
      return tabFromUrl || 'dashboard'
    }

    const activeTab = ref(initTab())

    const handleTabClick = (tab) => {
      router.replace({
        path: '/admin',
        query: { tab: tab.props.name }
      })
    }

    const goHome = () => {
      router.push('/')
    }

    onMounted(() => {
      if (isAuditor.value && route.query.tab !== activeTab.value) {
        router.replace({
          path: '/admin',
          query: { tab: activeTab.value }
        })
      }
    })

    return {
      activeTab,
      handleTabClick,
      goHome,
      userInfo,
      isAuditor
    }
  }
}
</script>

<style scoped>
.admin-container {
  padding: 20px;
  background: #f2e9db;
  /* 原来 calc(100vh - 60px) 比视口少 60px，页面底部会露出一条 body 的浅米色，
     看上去像"内容区没填满"。改成 100vh 由后台自己铺满。 */
  min-height: 100vh;

  /* 后台专用：同色系（暖棕）的鲜亮版本。
     前台保留 #8b6b4f 的沉稳书本色，后台在同样色相上提亮一档，
     解决"后台一片米色、按钮和焦点看不出在哪"的问题。
     变量定义在本容器上，只向下继承，不影响前台页面。 */
  --brand: #b06a2c;
  --brand-dark: #8f5522;
  --accent: #f7dfc4;
  --muted: #7a6552;
  --muted-2: #907c68;
  --line: #e6d6c0;

  /* 后台按钮恢复 Element Plus 默认亮色：主按钮蓝、成功绿、警告黄、危险红。
     这些语义色一眼可辨，是后台管理场景最合适的"亮眼"方案。 */
  --el-color-primary: #409eff;
  --el-color-primary-light-3: #79bbff;
  --el-color-primary-light-5: #a0cfff;
  --el-color-primary-light-7: #c6e2ff;
  --el-color-primary-light-8: #d9ecff;
  --el-color-primary-light-9: #ecf5ff;
  --el-color-primary-dark-2: #337ecc;

  --el-color-success: #67c23a;
  --el-color-success-light-3: #95d475;
  --el-color-success-light-5: #b3e19d;
  --el-color-success-light-7: #d1edc4;
  --el-color-success-light-8: #e1f3d8;
  --el-color-success-light-9: #f0f9eb;
  --el-color-success-dark-2: #529b2e;

  --el-color-warning: #e6a23c;
  --el-color-warning-light-3: #eebe77;
  --el-color-warning-light-5: #f3d19e;
  --el-color-warning-light-7: #f8e3c5;
  --el-color-warning-light-8: #faecd8;
  --el-color-warning-light-9: #fdf6ec;
  --el-color-warning-dark-2: #b88230;

  --el-color-danger: #f56c6c;
  --el-color-danger-light-3: #f89898;
  --el-color-danger-light-5: #fab6b6;
  --el-color-danger-light-7: #fcd3d3;
  --el-color-danger-light-8: #fde2e2;
  --el-color-danger-light-9: #fef0f0;
  --el-color-danger-dark-2: #c45656;

  --el-color-error: #f56c6c;

  --el-text-color-primary: #2c1810;
  --el-text-color-regular: #4a3626;
  --el-text-color-secondary: #7a6552;
  --el-text-color-placeholder: #a08e7c;

  --el-border-color: #e6d6c0;
  --el-border-color-light: #ecdfcd;
  --el-border-color-lighter: #f0e6d6;

  --el-bg-color: #fffdf9;
  --el-bg-color-page: #f2e9db;
  --el-fill-color-light: #f7efe2;

  /* 提示条 / 灰底说明块：原来用的是冷灰 #f4f0ec，在米纸上像一块脏斑 */
  --el-color-info: #8a7563;
  --el-color-info-light-9: #f7efe2;
  --el-color-info-light-8: #efdfc9;
}

.admin-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fffdf9;
  padding: 16px 24px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.admin-header h2 {
  margin: 0;
  color: #2c1810;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.admin-tabs {
  background: #fffdf9;
  padding: 0 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.admin-tabs :deep(.el-tabs__header) {
  margin-bottom: 0;
}

.admin-tabs :deep(.el-tabs__content) {
  padding: 20px 0;
}
</style>