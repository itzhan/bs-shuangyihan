<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  NCard,
  NButton,
  NTag,
  NSpace,
  NGrid,
  NGridItem,
  NDivider,
  NRate,
  NInput,
  NSpin,
  NEmpty,
  NAvatar,
  useMessage,
  useDialog,
} from 'naive-ui'
import { activityApi, registrationApi, feedbackApi } from '@/api'
import { useAuthStore } from '@/store/auth'
import { CalendarDays, Clock3, FolderOpen, Globe, MapPin, Users } from 'lucide-vue-next'

const route = useRoute()
const router = useRouter()
const message = useMessage()
const dialog = useDialog()
const authStore = useAuthStore()

const loading = ref(true)
const activity = ref<any>(null)
const feedbacks = ref<any[]>([])
const feedbackTotal = ref(0)
const feedbackPage = ref(1)
const feedbackLoading = ref(false)
const registering = ref(false)

// Feedback form
const feedbackContent = ref('')
const feedbackRating = ref(5)
const submittingFeedback = ref(false)

const statusMap: Record<string | number, { label: string; type: 'success' | 'warning' | 'info' | 'error' | 'default' }> = {
  RECRUITING: { label: '招募中', type: 'success' },
  IN_PROGRESS: { label: '进行中', type: 'warning' },
  COMPLETED: { label: '已完成', type: 'info' },
  CANCELLED: { label: '已取消', type: 'error' },
  0: { label: '草稿', type: 'default' },
  1: { label: '招募中', type: 'success' },
  2: { label: '进行中', type: 'warning' },
  3: { label: '已完成', type: 'info' },
  4: { label: '已取消', type: 'error' },
}

const getDisplayStatus = (act: any) => {
  if (!act) return { label: '未知', type: 'default' as const }
  const status = act.status
  const now = new Date()
  if (status === 1 || status === 'RECRUITING') {
    if (act.registrationDeadline && new Date(act.registrationDeadline) < now) {
      return { label: '报名已截止', type: 'warning' as const }
    }
    if (act.maxParticipants && (act.currentParticipants || 0) >= act.maxParticipants) {
      return { label: '名额已满', type: 'warning' as const }
    }
  }
  return statusMap[status] || { label: String(status), type: 'default' as const }
}

const formatDateTime = (date: string) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  })
}

const canRegister = computed(() => {
  if (!authStore.isLoggedIn || !activity.value) return false
  const displayStatus = getDisplayStatus(activity.value)
  return displayStatus.label === '招募中'
})

const canFeedback = computed(() => {
  return authStore.isLoggedIn && (activity.value?.status === 'COMPLETED' || activity.value?.status === 3)
})

const loadActivity = async () => {
  loading.value = true
  try {
    const id = Number(route.params.id)
    activity.value = await activityApi.getPublicDetail(id)
  } catch (e) {
    console.error('加载活动详情失败:', e)
  } finally {
    loading.value = false
  }
}

const loadFeedbacks = async () => {
  feedbackLoading.value = true
  try {
    const id = Number(route.params.id)
    const data = await feedbackApi.getByActivity(id, {
      page: feedbackPage.value,
      size: 10,
    })
    feedbacks.value = data?.records || []
    feedbackTotal.value = data?.total || 0
  } catch (e) {
    console.error('加载评价失败:', e)
  } finally {
    feedbackLoading.value = false
  }
}

const handleRegister = () => {
  if (!authStore.isLoggedIn) {
    message.warning('请先登录')
    router.push({ name: 'Login', query: { redirect: route.fullPath } })
    return
  }

  dialog.info({
    title: '确认报名',
    content: `确定要报名参加「${activity.value?.title}」吗？`,
    positiveText: '确认报名',
    negativeText: '取消',
    onPositiveClick: async () => {
      registering.value = true
      try {
        await registrationApi.register({ activityId: Number(route.params.id) })
        message.success('报名成功！请等待审核')
        await loadActivity()
      } catch (e: any) {
        // Error already handled by interceptor
      } finally {
        registering.value = false
      }
    },
  })
}

const handleSubmitFeedback = async () => {
  if (!feedbackContent.value.trim()) {
    message.warning('请输入评价内容')
    return
  }
  submittingFeedback.value = true
  try {
    await feedbackApi.create({
      activityId: Number(route.params.id),
      content: feedbackContent.value,
      rating: feedbackRating.value,
    })
    message.success('评价提交成功')
    feedbackContent.value = ''
    feedbackRating.value = 5
    await loadFeedbacks()
  } catch (e: any) {
    // Error already handled by interceptor
  } finally {
    submittingFeedback.value = false
  }
}

onMounted(() => {
  loadActivity()
  loadFeedbacks()
})
</script>

<template>
  <div class="detail-page">
    <NButton text class="back-btn" @click="router.back()">← 返回列表</NButton>

    <NSpin :show="loading">
      <template v-if="activity">
        <div class="detail-layout">
          <!-- Main Content -->
          <div class="detail-main">
            <!-- Cover -->
            <div class="detail-cover">
              <img
                v-if="activity.coverImage"
                :src="activity.coverImage"
                :alt="activity.title"
              />
              <div v-else class="cover-placeholder">
                <Globe class="cover-icon" />
                <p>环保志愿活动</p>
              </div>
            </div>

            <!-- Activity Info -->
            <NCard class="info-card" :bordered="false">
              <div class="detail-header">
                <h1 class="detail-title">{{ activity.title }}</h1>
                <NTag
                  :type="getDisplayStatus(activity).type"
                  size="medium"
                  round
                >
                  {{ getDisplayStatus(activity).label }}
                </NTag>
              </div>

              <div class="info-grid">
                <div class="info-item">
                  <span class="info-label">
                    <MapPin class="info-icon" />
                    活动地点
                  </span>
                  <span class="info-value">{{ activity.location || '待定' }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">
                    <CalendarDays class="info-icon" />
                    开始时间
                  </span>
                  <span class="info-value">{{ formatDateTime(activity.startTime) }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">
                    <CalendarDays class="info-icon" />
                    结束时间
                  </span>
                  <span class="info-value">{{ formatDateTime(activity.endTime) }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">
                    <Clock3 class="info-icon" />
                    报名截止
                  </span>
                  <span class="info-value">{{ formatDateTime(activity.registrationDeadline) || '无限制' }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">
                    <Users class="info-icon" />
                    参与人数
                  </span>
                  <span class="info-value">
                    {{ activity.currentParticipants || 0 }} / {{ activity.maxParticipants || '不限' }} 人
                  </span>
                </div>
                <div class="info-item" v-if="activity.categoryName">
                  <span class="info-label">
                    <FolderOpen class="info-icon" />
                    活动分类
                  </span>
                  <NTag size="small" round>{{ activity.categoryName }}</NTag>
                </div>
              </div>

              <NDivider />

              <div class="description-section">
                <h3>活动详情</h3>
                <div class="description-content" v-html="activity.description || '暂无描述'" />
              </div>

              <div v-if="activity.requirements" class="requirements-section">
                <NDivider />
                <h3>参与要求</h3>
                <p class="requirements-text">{{ activity.requirements }}</p>
              </div>
            </NCard>
          </div>

          <!-- Sidebar -->
          <div class="detail-sidebar">
            <NCard class="register-card" :bordered="false">
              <h3 class="sidebar-title">活动报名</h3>
              <div class="register-info">
                <div class="register-row">
                  <span>活动状态</span>
                  <NTag
                    :type="getDisplayStatus(activity).type"
                    size="small"
                    round
                  >
                    {{ getDisplayStatus(activity).label }}
                  </NTag>
                </div>
                <div class="register-row">
                  <span>已报名</span>
                  <span class="register-count">
                    <strong>{{ activity.currentParticipants || 0 }}</strong> 人
                  </span>
                </div>
                <div class="register-row" v-if="activity.maxParticipants">
                  <span>名额上限</span>
                  <span>{{ activity.maxParticipants }} 人</span>
                </div>
                <div class="register-row" v-if="activity.registrationDeadline">
                  <span>报名截止</span>
                  <span>{{ formatDateTime(activity.registrationDeadline) }}</span>
                </div>
              </div>
              <NButton
                v-if="canRegister"
                type="primary"
                block
                size="large"
                round
                :loading="registering"
                @click="handleRegister"
              >
                立即报名
              </NButton>
              <NButton
                v-else-if="!authStore.isLoggedIn"
                type="primary"
                block
                size="large"
                round
                ghost
                @click="router.push({ name: 'Login', query: { redirect: route.fullPath } })"
              >
                登录后报名
              </NButton>
              <NButton v-else block size="large" round disabled>
                {{ getDisplayStatus(activity).label === '已完成' ? '活动已结束' : getDisplayStatus(activity).label === '已取消' ? '活动已取消' : getDisplayStatus(activity).label }}
              </NButton>
            </NCard>
          </div>
        </div>

        <!-- Feedback Section -->
        <NCard class="feedback-section" :bordered="false">
          <h3 class="feedback-title">活动评价 ({{ feedbackTotal }})</h3>

          <!-- Add Feedback Form -->
          <div v-if="canFeedback" class="feedback-form">
            <div class="form-rating">
              <span>评分：</span>
              <NRate v-model:value="feedbackRating" allow-half />
            </div>
            <NInput
              v-model:value="feedbackContent"
              type="textarea"
              placeholder="分享你的活动体验..."
              :rows="3"
              maxlength="500"
              show-count
            />
            <div class="form-actions">
              <NButton
                type="primary"
                :loading="submittingFeedback"
                @click="handleSubmitFeedback"
              >
                提交评价
              </NButton>
            </div>
          </div>

          <NDivider v-if="canFeedback && feedbacks.length" />

          <!-- Feedback List -->
          <div v-if="feedbacks.length" class="feedback-list">
            <div v-for="fb in feedbacks" :key="fb.id" class="feedback-item">
              <div class="feedback-header">
                <div class="feedback-user">
                  <NAvatar round size="small" :style="{ backgroundColor: '#18a058' }">
                    {{ fb.nickname?.[0] || fb.username?.[0] || 'U' }}
                  </NAvatar>
                  <span class="feedback-username">{{ fb.nickname || fb.username || '匿名用户' }}</span>
                </div>
                <div class="feedback-meta">
                  <NRate :value="fb.rating" readonly size="small" />
                  <span class="feedback-time">{{ formatDateTime(fb.createTime) }}</span>
                </div>
              </div>
              <p class="feedback-content">{{ fb.content }}</p>
            </div>
          </div>
          <NEmpty v-else description="暂无评价" style="padding: 40px 0" />
        </NCard>
      </template>
      <NEmpty v-else-if="!loading" description="活动不存在" style="padding: 80px 0" />
    </NSpin>
  </div>
</template>

<style scoped>
.detail-page {
  padding-bottom: 40px;
}

.back-btn {
  margin-bottom: 16px;
  font-size: 15px;
  color: #666;
}

.back-btn:hover {
  color: #18a058;
}

.detail-layout {
  display: grid;
  grid-template-columns: 1fr 320px;
  gap: 24px;
  margin-bottom: 24px;
}

.detail-cover {
  height: 320px;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 24px;
  background: linear-gradient(135deg, #e8f5e9, #c8e6c9);
}

.detail-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.cover-icon {
  width: 64px;
  height: 64px;
  color: #18a058;
}

.cover-placeholder p {
  font-size: 18px;
  color: #666;
}

.info-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.detail-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 24px;
}

.detail-title {
  font-size: 26px;
  font-weight: 700;
  color: #1a1a1a;
  line-height: 1.4;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #999;
}

.info-icon {
  width: 14px;
  height: 14px;
}

.info-value {
  font-size: 15px;
  color: #333;
  font-weight: 500;
}

.description-section h3,
.requirements-section h3 {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 12px;
}

.description-content {
  font-size: 15px;
  line-height: 1.8;
  color: #444;
}

.requirements-text {
  font-size: 15px;
  line-height: 1.8;
  color: #444;
}

/* Sidebar */
.register-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  position: sticky;
  top: 88px;
}

.sidebar-title {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 20px;
}

.register-info {
  display: flex;
  flex-direction: column;
  gap: 14px;
  margin-bottom: 24px;
}

.register-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 14px;
  color: #666;
}

.register-count strong {
  font-size: 18px;
  color: #18a058;
}

/* Feedback Section */
.feedback-section {
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.feedback-title {
  font-size: 20px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 20px;
}

.feedback-form {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.form-rating {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #666;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
}

.feedback-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.feedback-item {
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.feedback-item:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.feedback-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.feedback-user {
  display: flex;
  align-items: center;
  gap: 8px;
}

.feedback-username {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.feedback-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.feedback-time {
  font-size: 12px;
  color: #999;
}

.feedback-content {
  font-size: 14px;
  line-height: 1.6;
  color: #555;
  padding-left: 40px;
}

@media (max-width: 900px) {
  .detail-layout {
    grid-template-columns: 1fr;
  }

  .register-card {
    position: static;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }

  .detail-cover {
    height: 200px;
  }

  .feedback-content {
    padding-left: 0;
  }
}
</style>
