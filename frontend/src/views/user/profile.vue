<script setup lang="ts">
import { ref, onMounted } from 'vue'
import {
  NCard,
  NForm,
  NFormItem,
  NInput,
  NButton,
  NSelect,
  NDivider,
  NAvatar,
  NSpin,
  NGrid,
  NGridItem,
  useMessage,
} from 'naive-ui'
import { userApi } from '@/api'
import { useAuthStore } from '@/store/auth'
import { CheckCircle2, ClipboardList, Globe, Trophy } from 'lucide-vue-next'

const message = useMessage()
const authStore = useAuthStore()

const loading = ref(true)
const saving = ref(false)
const changingPassword = ref(false)

const profileForm = ref({
  nickname: '',
  phone: '',
  email: '',
  gender: null as string | null,
  introduction: '',
})

const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})

const genderOptions = [
  { label: '男', value: 'MALE' },
  { label: '女', value: 'FEMALE' },
  { label: '保密', value: 'SECRET' },
]

const loadProfile = async () => {
  loading.value = true
  try {
    const data = await userApi.getProfile()
    profileForm.value = {
      nickname: data.nickname || '',
      phone: data.phone || '',
      email: data.email || '',
      gender: data.gender || null,
      introduction: data.introduction || '',
    }
  } catch (e) {
    console.error('加载个人信息失败:', e)
  } finally {
    loading.value = false
  }
}

const handleSaveProfile = async () => {
  saving.value = true
  try {
    await userApi.updateProfile({
      nickname: profileForm.value.nickname || undefined,
      phone: profileForm.value.phone || undefined,
      email: profileForm.value.email || undefined,
    })
    message.success('个人信息更新成功')
    await authStore.fetchProfile()
  } catch (e: any) {
    // Error already handled by interceptor
  } finally {
    saving.value = false
  }
}

const handleChangePassword = async () => {
  const { oldPassword, newPassword, confirmPassword } = passwordForm.value

  if (!oldPassword || !newPassword) {
    message.warning('请输入原密码和新密码')
    return
  }
  if (newPassword.length < 6) {
    message.warning('新密码至少6个字符')
    return
  }
  if (newPassword !== confirmPassword) {
    message.warning('两次输入的新密码不一致')
    return
  }

  changingPassword.value = true
  try {
    await userApi.updatePassword({ oldPassword, newPassword })
    message.success('密码修改成功')
    passwordForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
  } catch (e: any) {
    // Error already handled by interceptor
  } finally {
    changingPassword.value = false
  }
}

onMounted(loadProfile)
</script>

<template>
  <div class="profile-page">
    <h1 class="page-title">个人中心</h1>

    <NSpin :show="loading">
      <NGrid :x-gap="24" :y-gap="24" cols="1 m:2" responsive="screen">
        <!-- Profile Section -->
        <NGridItem :span="1">
          <NCard class="profile-card" :bordered="false">
            <div class="card-header">
              <NAvatar
                round
                :size="64"
                :style="{ backgroundColor: '#18a058', fontSize: '24px' }"
              >
                {{ authStore.userInfo?.nickname?.[0] || authStore.userInfo?.username?.[0] || 'U' }}
              </NAvatar>
              <div class="header-info">
                <h3>{{ authStore.userInfo?.nickname || authStore.userInfo?.username }}</h3>
                <p>@{{ authStore.userInfo?.username }}</p>
              </div>
            </div>

            <NDivider />

            <NForm label-placement="left" label-width="80px">
              <NFormItem label="昵称">
                <NInput v-model:value="profileForm.nickname" placeholder="请输入昵称" />
              </NFormItem>
              <NFormItem label="手机号">
                <NInput v-model:value="profileForm.phone" placeholder="请输入手机号" />
              </NFormItem>
              <NFormItem label="邮箱">
                <NInput v-model:value="profileForm.email" placeholder="请输入邮箱" />
              </NFormItem>
              <NFormItem label="性别">
                <NSelect
                  v-model:value="profileForm.gender"
                  :options="genderOptions"
                  placeholder="请选择性别"
                  clearable
                />
              </NFormItem>
              <NFormItem label="个人简介">
                <NInput
                  v-model:value="profileForm.introduction"
                  type="textarea"
                  placeholder="介绍一下自己..."
                  :rows="3"
                  maxlength="200"
                  show-count
                />
              </NFormItem>
              <div class="form-actions">
                <NButton type="primary" :loading="saving" @click="handleSaveProfile">
                  保存修改
                </NButton>
              </div>
            </NForm>
          </NCard>
        </NGridItem>

        <!-- Change Password Section -->
        <NGridItem :span="1">
          <NCard class="password-card" :bordered="false">
            <h3 class="card-section-title">修改密码</h3>

            <NForm label-placement="left" label-width="96px">
              <NFormItem label="原密码">
                <NInput
                  v-model:value="passwordForm.oldPassword"
                  type="password"
                  placeholder="请输入原密码"
                  show-password-on="click"
                />
              </NFormItem>
              <NFormItem label="新密码">
                <NInput
                  v-model:value="passwordForm.newPassword"
                  type="password"
                  placeholder="请输入新密码（至少6个字符）"
                  show-password-on="click"
                />
              </NFormItem>
              <NFormItem label="确认新密码">
                <NInput
                  v-model:value="passwordForm.confirmPassword"
                  type="password"
                  placeholder="请再次输入新密码"
                  show-password-on="click"
                />
              </NFormItem>
              <div class="form-actions">
                <NButton
                  type="warning"
                  :loading="changingPassword"
                  @click="handleChangePassword"
                >
                  修改密码
                </NButton>
              </div>
            </NForm>
          </NCard>

          <!-- Quick Links -->
          <NCard class="quick-links-card" :bordered="false" style="margin-top: 24px">
            <h3 class="card-section-title">快捷入口</h3>
            <div class="quick-links">
              <div class="quick-link" @click="$router.push('/user/registrations')">
                <ClipboardList class="link-icon" />
                <span>我的报名</span>
              </div>
              <div class="quick-link" @click="$router.push('/user/checkins')">
                <CheckCircle2 class="link-icon" />
                <span>我的签到</span>
              </div>
              <div class="quick-link" @click="$router.push('/user/certificates')">
                <Trophy class="link-icon" />
                <span>我的证书</span>
              </div>
              <div class="quick-link" @click="$router.push('/activities')">
                <Globe class="link-icon" />
                <span>浏览活动</span>
              </div>
            </div>
          </NCard>
        </NGridItem>
      </NGrid>
    </NSpin>
  </div>
</template>

<style scoped>
.profile-page {
  padding-bottom: 40px;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 24px;
}

.profile-card,
.password-card,
.quick-links-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-info h3 {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 4px;
}

.header-info p {
  font-size: 14px;
  color: #999;
}

.card-section-title {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 20px;
  padding-left: 12px;
  border-left: 3px solid #18a058;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  padding-top: 8px;
}

.quick-links {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.quick-link {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 16px;
  border-radius: 10px;
  background: #f8faf9;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 14px;
  color: #333;
}

.quick-link:hover {
  background: #e8f5e9;
  transform: translateX(4px);
}

.link-icon {
  width: 20px;
  height: 20px;
}

@media (max-width: 768px) {
  .page-title {
    font-size: 22px;
  }
}
</style>
