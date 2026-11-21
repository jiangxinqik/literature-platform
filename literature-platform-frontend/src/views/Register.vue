<template>
  <div class="register-page">
    <div class="book-container">
      <!-- 左侧：书封 -->
      <div class="book-cover">
        <div class="cover-content">
          <div class="brand-logo">📚</div>
          <div class="brand-title">文学平台</div>
          <div class="brand-divider"></div>
          <div class="brand-slogan">开启你的创作之旅<br>写出属于你的故事</div>
        </div>
      </div>

      <!-- 中间：书脊 -->
      <div class="book-spine"></div>

      <!-- 右侧：书页 -->
      <div class="book-page">
        <div class="page-content">
          <h2 class="form-title">创建账号</h2>
          <p class="form-subtitle">加入我们，开始阅读与创作</p>

          <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
            <el-form-item prop="username">
              <el-input v-model="form.username" placeholder="请输入用户名" size="large" prefix-icon="User" />
            </el-form-item>
            <el-form-item prop="nickname">
              <el-input v-model="form.nickname" placeholder="请输入昵称（选填）" size="large" prefix-icon="Avatar" />
            </el-form-item>
            <el-form-item prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱（选填）" size="large" prefix-icon="Message" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="form.password" type="password" placeholder="请输入密码" size="large" prefix-icon="Lock" show-password />
            </el-form-item>
            <el-form-item prop="confirmPassword">
              <el-input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" size="large" prefix-icon="Lock" show-password @keyup.enter="handleRegister" />
            </el-form-item>
            <el-button type="primary" size="large" class="register-btn" :loading="loading" @click="handleRegister">
              注 册
            </el-button>
          </el-form>

          <div class="form-footer">
            <span>已有账号？</span>
            <el-button type="text" @click="goToLogin">返回登录</el-button>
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
import { register } from '@/api/user.js'

export default {
  name: 'Register',
  setup() {
    const router = useRouter()
    const formRef = ref(null)
    const loading = ref(false)

    const form = reactive({
      username: '',
      nickname: '',
      email: '',
      password: '',
      confirmPassword: ''
    })

    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== form.password) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }

    const rules = {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 3, max: 20, message: '用户名长度 3-20 位', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, max: 20, message: '密码长度 6-20 位', trigger: 'blur' }
      ],
      confirmPassword: [
        { required: true, message: '请再次输入密码', trigger: 'blur' },
        { validator: validateConfirmPassword, trigger: 'blur' }
      ]
    }

    const handleRegister = async () => {
      if (!formRef.value) return
      await formRef.value.validate(async (valid) => {
        if (!valid) return
        loading.value = true
        try {
          const res = await register({
            username: form.username,
            nickname: form.nickname || form.username,
            email: form.email || undefined,
            password: form.password
          })
          if (res) {
            ElMessage.success('注册成功！请登录')
            router.push('/login')
          } else {
            ElMessage.error(res?.msg || '注册失败')
          }
        } catch (error) {
          console.error('注册失败:', error)
          ElMessage.error(error.response?.data?.msg || '注册失败，请稍后重试')
        } finally {
          loading.value = false
        }
      })
    }

    const goToLogin = () => {
      router.push('/login')
    }

    return {
      formRef,
      form,
      rules,
      loading,
      handleRegister,
      goToLogin
    }
  }
}
</script>

<style scoped>
.register-page {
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
  height: 600px;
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
  margin: 0 0 24px 0;
}

.register-btn {
  width: 100%;
  background: #2c1810;
  border-color: #2c1810;
  color: #f0d5b0;
  border-radius: 8px;
  font-size: 16px;
  margin-top: 12px;
}
.register-btn:hover {
  background: #4a2c20;
  border-color: #4a2c20;
  color: #fff;
}

.form-footer {
  margin-top: 20px;
  text-align: center;
  font-size: 14px;
  color: #8b6b4f;
}
</style>