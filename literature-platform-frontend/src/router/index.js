// src/router/index.js
import { createRouter, createWebHistory } from 'vue-router'
import Login from '@/views/Login.vue'
import Register from '@/views/Register.vue'
import Home from '@/views/Home.vue'
import Profile from '@/views/Profile.vue'
import ArticleDetail from '@/views/ArticleDetail.vue'
import MyArticles from '@/views/MyArticles.vue'
import ArticleEdit from '@/views/ArticleEdit.vue'
import ArticleCreate from '@/views/ArticleCreate.vue'
import MyCollects from '@/views/MyCollects.vue'
import Admin from '@/views/Admin.vue'
import { ElMessage } from 'element-plus'
import Notifications from '@/views/Notifications.vue'

const routes = [
  { path: '/login', name: 'Login', component: Login, meta: { requiresAuth: false } },
  { path: '/register', name: 'Register', component: Register, meta: { requiresAuth: false } },
  { path: '/', name: 'Home', component: Home, meta: { requiresAuth: false } },
  { path: '/profile', name: 'Profile', component: Profile, meta: { requiresAuth: true } },
  { path: '/article/:id', name: 'ArticleDetail', component: ArticleDetail, meta: { requiresAuth: false } },
  { path: '/my-articles', name: 'MyArticles', component: MyArticles, meta: { requiresAuth: true } },
  { path: '/article/edit/:id', name: 'ArticleEdit', component: ArticleEdit, meta: { requiresAuth: true } },
  { path: '/article/create', name: 'ArticleCreate', component: ArticleCreate, meta: { requiresAuth: true, requiresRole: ['AUTHOR', 'ADMIN'] } },
  { path: '/my-collects', name: 'MyCollects', component: MyCollects, meta: { requiresAuth: true } },
  // 🆕 后台管理：允许管理员和审核员访问
  { path: '/admin', name: 'Admin', component: Admin, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/notifications', name: 'Notifications', component: Notifications, meta: { requiresAuth: true } },
  { path: '/article/content/:id', name: 'ContentRead', component: () => import('@/views/ContentRead.vue'), meta: { requiresAuth: false } },
  { path: '/chapter/:id', name: 'ChapterRead', component: () => import('@/views/ChapterRead.vue'), meta: { requiresAuth: false } },
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const requiresAuth = to.meta.requiresAuth

  // 需要登录但没 token
  if (requiresAuth && !token) {
    next('/login')
    return
  }

  // 角色校验
  if (to.meta.requiresRole && to.meta.requiresRole.length > 0) {
    const userStr = localStorage.getItem('user')
    if (!userStr || userStr === 'undefined' || userStr === 'null') {
      next('/login')
      return
    }
    try {
      const user = JSON.parse(userStr)
      if (!to.meta.requiresRole.includes(user.role)) {
        ElMessage.error('无权限访问，该功能仅限作者使用')
        next('/')
        return
      }
    } catch {
      next('/login')
      return
    }
  }

  // 🆕 检查是否需要后台权限（ADMIN 和 AUDITOR 都可以进）
  if (to.meta.requiresAdmin) {
    const userStr = localStorage.getItem('user')
    if (userStr) {
      try {
        const user = JSON.parse(userStr)
        if (user.role !== 'ADMIN' && user.role !== 'AUDITOR') {
          ElMessage.error('需要管理员或审核员权限')
          next('/')
          return
        }
      } catch {
        next('/login')
        return
      }
    } else {
      next('/login')
      return
    }
  }

  // 已登录访问登录页 → 跳首页
  if ((to.path === '/login' || to.path === '/register') && token) {
    next('/')
  } else {
    next()
  }
})

export default router