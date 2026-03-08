<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  NCard,
  NForm,
  NFormItem,
  NInput,
  NButton,
  useMessage,
} from 'naive-ui'
import { authApi } from '@/api'
import { Sprout } from 'lucide-vue-next'

const router = useRouter()
const message = useMessage()

const formData = ref({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: '',
  phone: '',
})
const loading = ref(false)

const handleRegister = async () => {
  const { username, password, confirmPassword, nickname, phone } = formData.value

  if (!username || !password) {
    message.warning('请输入用户名和密码')
    return
  }
  if (username.length < 3) {
    message.warning('用户名至少3个字符')
    return
  }
  if (password.length < 6) {
    message.warning('密码至少6个字符')
    return
  }
  if (password !== confirmPassword) {
    message.warning('两次输入的密码不一致')
    return
  }

  loading.value = true
  try {
    await authApi.register({
      username,
      password,
      nickname: nickname || undefined,
      phone: phone || undefined,
    })
    message.success('注册成功，请登录')
    router.push('/login')
  } catch (e: any) {
    // Error already handled by interceptor
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="register-page">
    <div class="register-container">
      <div class="register-left">
        <div class="brand-section">
          <div class="brand-icon">
            <Sprout />
          </div>
          <h1 class="brand-title">绿行志愿</h1>
          <p class="brand-subtitle">加入我们<br />成为环保志愿者</p>
        </div>
      </div>
      <div class="register-right">
        <NCard class="register-card" :bordered="false">
          <h2 class="card-title">用户注册</h2>
          <p class="card-desc">创建你的志愿者账号</p>

          <NForm class="register-form">
            <NFormItem label="用户名" required>
              <NInput
                v-model:value="formData.username"
                placeholder="请输入用户名（至少3个字符）"
                size="large"
              />
            </NFormItem>
            <NFormItem label="密码" required>
              <NInput
                v-model:value="formData.password"
                type="password"
                placeholder="请输入密码（至少6个字符）"
                show-password-on="click"
                size="large"
              />
            </NFormItem>
            <NFormItem label="确认密码" required>
              <NInput
                v-model:value="formData.confirmPassword"
                type="password"
                placeholder="请再次输入密码"
                show-password-on="click"
                size="large"
              />
            </NFormItem>
            <NFormItem label="昵称">
              <NInput
                v-model:value="formData.nickname"
                placeholder="请输入昵称（选填）"
                size="large"
              />
            </NFormItem>
            <NFormItem label="手机号">
              <NInput
                v-model:value="formData.phone"
                placeholder="请输入手机号（选填）"
                size="large"
              />
            </NFormItem>
            <NButton
              type="primary"
              block
              size="large"
              round
              :loading="loading"
              @click="handleRegister"
              class="register-btn"
            >
              注 册
            </NButton>
          </NForm>

          <div class="card-footer">
            已有账号？
            <NButton text type="primary" @click="router.push('/login')">
              去登录
            </NButton>
          </div>
        </NCard>
      </div>
    </div>
  </div>
</template>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f0faf4 0%, #e8f5e9 100%);
  padding: 24px;
}

.register-container {
  display: flex;
  width: 100%;
  max-width: 900px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.08);
}

.register-left {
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

.register-right {
  flex: 1;
  display: flex;
  align-items: center;
  background: #fff;
}

.register-card {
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
  margin-bottom: 24px;
}

.register-form {
  margin-bottom: 16px;
}

.register-btn {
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
  .register-container {
    flex-direction: column;
    max-width: 420px;
  }

  .register-left {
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
