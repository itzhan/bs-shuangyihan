<script setup lang="ts">
import { computed } from 'vue'
import { useRouter, useRoute, RouterView } from 'vue-router'
import {
  NLayout,
  NLayoutHeader,
  NLayoutContent,
  NLayoutFooter,
  NMenu,
  NAvatar,
  NDropdown,
  NButton,
  useMessage,
} from 'naive-ui'
import { useAuthStore } from '../store/auth'
import { PersonCircleOutline, LogOutOutline } from '@vicons/ionicons5'
import { Sprout } from 'lucide-vue-next'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const message = useMessage()

const activeKey = computed(() => route.name as string)

const menuOptions = [
  {
    label: '首页',
    key: 'Home',
    path: '/',
  },
  {
    label: '活动',
    key: 'Activities',
    path: '/activities',
  },
  {
    label: '公告',
    key: 'Announcements',
    path: '/announcements',
  },
]

const handleMenuSelect = (key: string) => {
  const option = menuOptions.find((opt) => opt.key === key)
  if (option) {
    router.push(option.path)
  }
}

const userMenuOptions = computed(() => {
  if (!authStore.isLoggedIn) return []
  return [
    {
      label: '个人中心',
      key: 'profile',
      icon: PersonCircleOutline,
    },
    {
      label: '我的报名',
      key: 'registrations',
    },
    {
      label: '我的签到',
      key: 'checkins',
    },
    {
      label: '我的证书',
      key: 'certificates',
    },
    {
      type: 'divider' as const,
    },
    {
      label: '退出登录',
      key: 'logout',
      icon: LogOutOutline,
    },
  ]
})

const handleUserMenuSelect = (key: string) => {
  switch (key) {
    case 'profile':
      router.push('/user/profile')
      break
    case 'registrations':
      router.push('/user/registrations')
      break
    case 'checkins':
      router.push('/user/checkins')
      break
    case 'certificates':
      router.push('/user/certificates')
      break
    case 'logout':
      authStore.logout()
      message.success('已退出登录')
      router.push('/')
      break
  }
}

const handleLogin = () => {
  router.push('/login')
}

const handleRegister = () => {
  router.push('/register')
}
</script>

<template>
  <NLayout class="main-layout">
    <NLayoutHeader bordered class="header">
      <div class="header-content">
        <div class="logo" @click="router.push('/')">
          <span class="logo-text">
            <Sprout class="logo-icon" />
            <span>绿行志愿</span>
          </span>
        </div>
        <NMenu
          mode="horizontal"
          :options="menuOptions"
          :value="activeKey"
          @update:value="handleMenuSelect"
          class="nav-menu"
        />
        <div class="user-area">
          <template v-if="authStore.isLoggedIn">
            <NDropdown
              :options="userMenuOptions"
              @select="handleUserMenuSelect"
              trigger="click"
            >
              <div class="user-info">
                <NAvatar
                  :src="authStore.userInfo?.avatar"
                  round
                  size="small"
                  class="user-avatar"
                >
                  {{ authStore.userInfo?.nickname?.[0] || 'U' }}
                </NAvatar>
                <span class="user-name">
                  {{ authStore.userInfo?.nickname || authStore.userInfo?.username }}
                </span>
              </div>
            </NDropdown>
          </template>
          <template v-else>
            <NButton quaternary @click="handleLogin" class="auth-btn">
              登录
            </NButton>
            <NButton type="primary" @click="handleRegister" class="auth-btn">
              注册
            </NButton>
          </template>
        </div>
      </div>
    </NLayoutHeader>
    <NLayoutContent class="content">
      <div class="content-wrapper">
        <RouterView />
      </div>
    </NLayoutContent>
    <NLayoutFooter class="footer">
      <div class="footer-content">
        <p>© 2026 绿行志愿 - 环保志愿活动管理系统</p>
        <p class="footer-subtitle">让每一次志愿行动，都成为绿色未来的种子</p>
      </div>
    </NLayoutFooter>
  </NLayout>
</template>

<style scoped>
.main-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  height: 64px;
  padding: 0;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  position: sticky;
  top: 0;
  z-index: 1000;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
}

.logo {
  cursor: pointer;
  user-select: none;
}

.logo-text {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  font-weight: 600;
  color: #18a058;
  letter-spacing: 1px;
}

.logo-icon {
  width: 22px;
  height: 22px;
}

.nav-menu {
  flex: 1;
  justify-content: center;
}

.user-area {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
  transition: background-color 0.2s;
}

.user-info:hover {
  background-color: #f5f7f9;
}

.user-avatar {
  flex-shrink: 0;
}

.user-name {
  font-size: 14px;
  color: #333;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.auth-btn {
  margin-left: 8px;
}

.content {
  flex: 1;
  background: #f5f7f9;
  padding: 24px 0;
}

.content-wrapper {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  min-height: calc(100vh - 200px);
}

.footer {
  background: #fff;
  border-top: 1px solid #e5e7eb;
  padding: 32px 0;
  margin-top: auto;
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
  text-align: center;
  color: #666;
}

.footer-content p {
  margin: 4px 0;
}

.footer-subtitle {
  font-size: 12px;
  color: #999;
}

@media (max-width: 768px) {
  .header-content {
    padding: 0 16px;
  }

  .logo-text {
    font-size: 16px;
  }

  .nav-menu {
    display: none;
  }

  .user-name {
    display: none;
  }

  .content-wrapper {
    padding: 0 16px;
  }
}
</style>
