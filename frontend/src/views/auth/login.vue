<script setup lang="ts">
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  NCard,
  NForm,
  NFormItem,
  NInput,
  NButton,
  useMessage,
} from 'naive-ui'
import { useAuthStore } from '@/store/auth'
import { Sprout } from 'lucide-vue-next'

const router = useRouter()
const route = useRoute()
const message = useMessage()
const authStore = useAuthStore()

const formData = ref({
  username: '',
  password: '',
})
const loading = ref(false)

const handleLogin = async () => {
  if (!formData.value.username || !formData.value.password) {
    message.warning('请输入用户名和密码')
    return
  }

  loading.value = true
  try {
    await authStore.login(formData.value.username, formData.value.password)
    message.success('登录成功')
    const redirect = (route.query.redirect as string) || '/'
    router.push(redirect)
  } catch (e: any) {
    // Error already handled by interceptor
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <div class="login-container">
      <div class="login-left">
        <div class="brand-section">
          <div class="brand-icon">
            <Sprout />
          </div>
          <h1 class="brand-title">绿行志愿</h1>
          <p class="brand-subtitle">参与环保志愿活动<br />共建绿色美好家园</p>
        </div>
      </div>
      <div class="login-right">
        <NCard class="login-card" :bordered="false">
          <h2 class="card-title">用户登录</h2>
          <p class="card-desc">欢迎回来，请登录你的账号</p>

          <NForm class="login-form">
            <NFormItem label="用户名">
              <NInput
                v-model:value="formData.username"
                placeholder="请输入用户名"
                size="large"
                @keydown.enter="handleLogin"
              />
            </NFormItem>
            <NFormItem label="密码">
              <NInput
                v-model:value="formData.password"
                type="password"
                placeholder="请输入密码"
                show-password-on="click"
                size="large"
                @keydown.enter="handleLogin"
              />
            </NFormItem>
            <NButton
              type="primary"
              block
              size="large"
              round
              :loading="loading"
              @click="handleLogin"
              class="login-btn"
            >
              登 录
            </NButton>
          </NForm>

          <div class="card-footer">
            还没有账号？
            <NButton text type="primary" @click="router.push('/register')">
              立即注册
            </NButton>
          </div>
        </NCard>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f0faf4 0%, #e8f5e9 100%);
  padding: 24px;
}

.login-container {
  display: flex;
  width: 100%;
  max-width: 900px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.08);
}

.login-left {
  flex: 1;
  background: linear-gradient(135deg, #0d7a3e 0%, #18a058 50%, #36ad6a 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px;
}

.brand-section {
  text-align: center;
  color: #fff;
}

.brand-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 24px;
  color: #fff;
}

.brand-icon :deep(svg) {
  width: 64px;
  height: 64px;
}

.brand-title {
  font-size: 36px;
  font-weight: 700;
  margin-bottom: 16px;
  letter-spacing: 4px;
}

.brand-subtitle {
  font-size: 16px;
  opacity: 0.9;
  line-height: 1.8;
}

.login-right {
  flex: 1;
  display: flex;
  align-items: center;
  background: #fff;
}

.login-card {
  width: 100%;
  padding: 24px;
  box-shadow: none;
}

.card-title {
  font-size: 24px;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 8px;
}

.card-desc {
  font-size: 14px;
  color: #999;
  margin-bottom: 32px;
}

.login-form {
  margin-bottom: 16px;
}

.login-btn {
  margin-top: 8px;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
}

.card-footer {
  text-align: center;
  font-size: 14px;
  color: #666;
}

@media (max-width: 768px) {
  .login-container {
    flex-direction: column;
    max-width: 420px;
  }

  .login-left {
    padding: 32px 24px;
  }

  .brand-icon {
    margin-bottom: 12px;
  }

  .brand-icon :deep(svg) {
    width: 40px;
    height: 40px;
  }

  .brand-title {
    font-size: 24px;
  }

  .brand-subtitle {
    font-size: 14px;
  }
}
</style>
