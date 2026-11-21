<template>
  <div class="login-page">
    <div class="book-container">
      <!-- 左侧：书封 -->
      <div class="book-cover">
        <div class="cover-content">
          <div class="brand-logo">📚</div>
          <div class="brand-title">文学平台</div>
          <div class="brand-divider"></div>
          <div class="brand-slogan">记录每一次灵感<br>分享每一段故事</div>
        </div>
      </div>

      <!-- 中间：书脊 -->
      <div class="book-spine"></div>

      <!-- 右侧：书页 -->
      <div class="book-page">
        <div class="page-content">
          <h2 class="form-title">欢迎回来</h2>
          <p class="form-subtitle">请登录您的账号</p>

          <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
            <el-form-item prop="username">
              <el-input
                v-model="form.username"
                placeholder="请输入用户名"
                size="large"
                prefix-icon="User"
              />
            </el-form-item>
            <el-form-item prop="password">
              <el-input
                v-model="form.password"
                type="password"
                placeholder="请输入密码"
                size="large"
                prefix-icon="Lock"
                show-password
                @keyup.enter="handleLogin"
              />
            </el-form-item>
            <el-button type="primary" size="large" class="login-btn" :loading="loading" @click="handleLogin">
              登 录
            </el-button>
          </el-form>

          <div class="form-footer">
            <span>还没有账号？</span>
            <el-button type="text" @click="goToRegister">立即注册</el-button>
          </div>
          <div class="form-footer" style="margin-top: 8px;">
            <el-button type="text" class="guest-btn" @click="handleGuestLogin">
              🎭 游客登录体验
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login, guestLogin } from '@/api/user.js' // 🆕 引入真实的 guestLogin

export default {
  name: 'Login',
  setup() {
    const router = useRouter()
    const formRef = ref(null)
    const loading = ref(false)

    const form = reactive({
      username: '',
      password: ''
    })

    const rules = {
      username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
      password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
    }

    // 🆕 修复：登录接口传参方式
    const handleLogin = async () => {
      if (!formRef.value) return
      await formRef.value.validate(async (valid) => {
        if (!valid) return
        loading.value = true
        try {
          const res = await login(form.username, form.password) // 🆕 改成独立传参
          if (res && res.token) {
            localStorage.setItem('token', res.token)
            localStorage.setItem('user', JSON.stringify(res.user || res))
            ElMessage.success('登录成功！')
            router.push('/')
          } else {
            ElMessage.error(res?.msg || '登录失败')
          }
        } catch (error) {
          console.error('登录失败:', error)
          ElMessage.error(error.response?.data?.msg || '用户名或密码错误')
        } finally {
          loading.value = false
        }
      })
    }

    // 🆕 修复：调后端真实的游客接口
    const handleGuestLogin = async () => {
      loading.value = true
      try {
        const res = await guestLogin() // 🆕 请求真实接口
        if (res && res.token) {
          localStorage.setItem('token', res.token)
          localStorage.setItem('user', JSON.stringify(res.user || res))
          ElMessage.success('欢迎游客体验！')
          router.push('/')
        } else {
          ElMessage.error('游客登录失败')
        }
      } catch (error) {
        console.error('游客登录失败:', error)
        ElMessage.error(error.response?.data?.msg || '游客登录失败')
      } finally {
        loading.value = false
      }
    }

    const goToRegister = () => {
      router.push('/register')
    }

    return {
      formRef,
      form,
      rules,
      loading,
      handleLogin,
      handleGuestLogin,
      goToRegister
    }
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background: #f5f0e8;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

/* 书本容器 */
.book-container {
  display: flex;
  width: 900px;
  height: 500px;
  background: #fffbf5;
  border-radius: 12px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
  position: relative;
}

/* 左侧书封 */
.book-cover {
  flex: 1;
  background: linear-gradient(135deg, #2c1810, #4a2c20);
  border-radius: 12px 0 0 12px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 40px;
  color: #f0d5b0;
  position: relative;
  box-shadow: inset -10px 0 20px rgba(0,0,0,0.3);
}

.cover-content {
  text-align: center;
}

.brand-logo {
  font-size: 48px;
  margin-bottom: 16px;
}

.brand-title {
  font-size: 32px;
  font-weight: 700;
  letter-spacing: 6px;
  margin-bottom: 24px;
}

.brand-divider {
  width: 40px;
  height: 2px;
  background: #8b6b4f;
  margin: 0 auto 24px;
}

.brand-slogan {
  font-size: 15px;
  color: #d5c8b8;
  line-height: 2;
}

/* 中间书脊（深色折痕） */
.book-spine {
  width: 20px;
  background: linear-gradient(to right, #1f110b, #3a2218, #1f110b);
  position: relative;
  z-index: 2;
  box-shadow: 0 0 10px rgba(0,0,0,0.5);
}

/* 右侧书页 */
.book-page {
  flex: 1;
  background: #fffbf5;
  border-radius: 0 12px 12px 0;
  padding: 50px 60px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  position: relative;
  box-shadow: inset 5px 0 10px rgba(0,0,0,0.05);
}

.form-title {
  font-size: 28px;
  font-weight: 600;
  color: #2c1810;
  margin: 0 0 8px 0;
  font-family: 'Georgia', serif;
}

.form-subtitle {
  font-size: 14px;
  color: #8b6b4f;
  margin: 0 0 32px 0;
}

.login-btn {
  width: 100%;
  background: #2c1810;
  border-color: #2c1810;
  color: #f0d5b0;
  border-radius: 8px;
  font-size: 16px;
  margin-top: 12px;
}
.login-btn:hover {
  background: #4a2c20;
  border-color: #4a2c20;
  color: #fff;
}

.form-footer {
  margin-top: 24px;
  text-align: center;
  font-size: 14px;
  color: #8b6b4f;
}

.guest-btn {
  color: #8b6b4f;
  font-weight: 600;
}
.guest-btn:hover {
  color: #2c1810;
}
</style>