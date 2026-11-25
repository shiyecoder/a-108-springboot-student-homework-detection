<template>
  <div class="login-page">
    <div class="bg-overlay"></div>

    <div class="login-card">
      <div class="card-header">
        <div class="logo-area">
          <span class="logo-icon">
            <svg viewBox="0 0 24 24" width="28" height="28" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z"/>
              <path d="M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z"/>
            </svg>
          </span>
          <span class="logo-text">作业管理与抄袭检测</span>
        </div>
        <h2 class="card-title">欢迎登录</h2>
        <p class="card-desc">请输入您的账号信息</p>
      </div>

      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        @keyup.enter="handleLogin"
      >
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="用户名"
            size="large"
            :prefix-icon="User"
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="密码"
            size="large"
            :prefix-icon="Lock"
            show-password
          />
        </el-form-item>

        <el-button
          type="primary"
          size="large"
          class="submit-btn"
          :loading="loading"
          @click="handleLogin"
        >
          登 录
        </el-button>
      </el-form>

      <div class="card-footer">
        <span>还没有账号？</span>
        <router-link to="/register">立即注册</router-link>
      </div>
    </div>

    <p class="page-footer">&copy; 2026 学生作业管理和抄袭检测系统</p>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { login } from '@/api/auth'
import { getMenusByRole } from '@/api/menu'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const loginFormRef = ref(null)
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  const valid = await loginFormRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const res = await login(loginForm)
    userStore.setToken(res.data.token)
    userStore.setUserInfo(res.data.user)

    const menuRes = await getMenusByRole(res.data.user.roleId)
    userStore.setMenus(menuRes.data)

    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (err) {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: url('@/assets/images/campus-bg.jpg') center/cover no-repeat fixed;
  position: relative;
}

.bg-overlay {
  position: fixed;
  inset: 0;
  background: rgba(15, 30, 50, 0.45);
  z-index: 0;
}

.login-card {
  position: relative;
  z-index: 1;
  width: 400px;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(20px);
  border-radius: 12px;
  padding: 40px 36px 32px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.18);
}

.card-header {
  text-align: center;
  margin-bottom: 32px;
}

.logo-area {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 20px;
  color: #1a5276;
}

.logo-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  background: #1a5276;
  color: #fff;
  border-radius: 10px;
}

.logo-text {
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.card-title {
  font-size: 22px;
  font-weight: 700;
  color: #1a2332;
  margin: 0 0 6px;
}

.card-desc {
  font-size: 13px;
  color: #7a8b9a;
  margin: 0;
}

:deep(.el-input__wrapper) {
  border-radius: 8px;
  box-shadow: 0 0 0 1px #dce1e6 inset;
  padding: 2px 12px;
  transition: box-shadow 0.2s;

  &:hover {
    box-shadow: 0 0 0 1px #a3b5c5 inset;
  }

  &.is-focus {
    box-shadow: 0 0 0 1.5px #1a5276 inset;
  }
}

:deep(.el-form-item) {
  margin-bottom: 20px;
}

.submit-btn {
  width: 100%;
  height: 44px;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 6px;
  background: #1a5276;
  border-color: #1a5276;
  margin-top: 4px;
  transition: all 0.25s;

  &:hover, &:focus {
    background: #1e6a96;
    border-color: #1e6a96;
    transform: translateY(-1px);
    box-shadow: 0 4px 12px rgba(26, 82, 118, 0.35);
  }

  &:active {
    transform: translateY(0);
  }
}

.card-footer {
  text-align: center;
  margin-top: 24px;
  font-size: 13px;
  color: #7a8b9a;

  a {
    color: #1a5276;
    text-decoration: none;
    font-weight: 500;
    margin-left: 4px;

    &:hover {
      text-decoration: underline;
    }
  }
}

.page-footer {
  position: fixed;
  bottom: 16px;
  left: 0;
  right: 0;
  text-align: center;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.55);
  z-index: 1;
  margin: 0;
}

@media (max-width: 480px) {
  .login-card {
    width: calc(100% - 32px);
    padding: 32px 24px 24px;
  }
}
</style>
