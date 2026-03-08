<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  NButton,
  NCard,
  NGrid,
  NGridItem,
  NStatistic,
  NTag,
  NSpin,
  NEmpty,
  NEllipsis,
  NSpace,
} from 'naive-ui'
import { dashboardApi, activityApi, announcementApi } from '@/api'
import {
  CalendarDays,
  CheckCircle2,
  ClipboardList,
  Globe,
  Leaf,
  MapPin,
  Sprout,
  Timer,
  Users,
} from 'lucide-vue-next'

const router = useRouter()

const loading = ref(true)
const stats = ref({
  totalUsers: 0,
  totalActivities: 0,
  totalVolunteerHours: 0,
  completedActivities: 0,
})
const latestActivities = ref<any[]>([])
const latestAnnouncements = ref<any[]>([])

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

const getDisplayStatus = (activity: any) => {
  const status = activity.status
  const now = new Date()
  if (status === 1 || status === 'RECRUITING') {
    if (activity.registrationDeadline && new Date(activity.registrationDeadline) < now) {
      return { label: '报名已截止', type: 'warning' as const }
    }
    if (activity.maxParticipants && (activity.currentParticipants || 0) >= activity.maxParticipants) {
      return { label: '名额已满', type: 'warning' as const }
    }
  }
  return statusMap[status] || { label: String(status), type: 'default' as const }
}

const formatDate = (date: string) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
  })
}

const loadData = async () => {
  loading.value = true
  try {
    const [statsData, activitiesData, announcementsData] = await Promise.all([
      dashboardApi.getPublicStats(),
      activityApi.getPublicList({ page: 1, size: 6 }),
      announcementApi.getPublicList({ page: 1, size: 5 }),
    ])
    stats.value = statsData || stats.value
    latestActivities.value = activitiesData?.records || []
    latestAnnouncements.value = announcementsData?.records || []
  } catch (e) {
    console.error('加载首页数据失败:', e)
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <div class="home-page">
    <!-- Hero Banner -->
    <div class="hero-banner">
      <div class="hero-overlay" />
      <div class="hero-content">
        <h1 class="hero-title">绿行志愿</h1>
        <p class="hero-subtitle">参与环保志愿活动，共建绿色美好家园</p>
        <NButton
          type="primary"
          size="large"
          round
          class="hero-cta"
          @click="router.push('/activities')"
        >
          浏览活动
        </NButton>
      </div>
      <div class="hero-decoration">
        <div class="leaf leaf-1">
          <Leaf />
        </div>
        <div class="leaf leaf-2">
          <Sprout />
        </div>
        <div class="leaf leaf-3">
          <Leaf />
        </div>
      </div>
    </div>

    <NSpin :show="loading">
      <!-- Statistics Section -->
      <div class="section stats-section">
        <NGrid :x-gap="20" :y-gap="20" cols="2 s:2 m:4" responsive="screen">
          <NGridItem>
            <NCard class="stat-card" hoverable>
              <div class="stat-icon">
                <Users />
              </div>
              <NStatistic label="注册志愿者" :value="stats.totalUsers">
                <template #suffix>人</template>
              </NStatistic>
            </NCard>
          </NGridItem>
          <NGridItem>
            <NCard class="stat-card" hoverable>
              <div class="stat-icon">
                <ClipboardList />
              </div>
              <NStatistic label="志愿活动" :value="stats.totalActivities">
                <template #suffix>场</template>
              </NStatistic>
            </NCard>
          </NGridItem>
          <NGridItem>
            <NCard class="stat-card" hoverable>
              <div class="stat-icon">
                <Timer />
              </div>
              <NStatistic label="累计志愿时长" :value="stats.totalVolunteerHours">
                <template #suffix>小时</template>
              </NStatistic>
            </NCard>
          </NGridItem>
          <NGridItem>
            <NCard class="stat-card" hoverable>
              <div class="stat-icon">
                <CheckCircle2 />
              </div>
              <NStatistic label="已完成活动" :value="stats.completedActivities">
                <template #suffix>场</template>
              </NStatistic>
            </NCard>
          </NGridItem>
        </NGrid>
      </div>

      <!-- Latest Activities Section -->
      <div class="section">
        <div class="section-header">
          <h2 class="section-title">最新活动</h2>
          <NButton text type="primary" @click="router.push('/activities')">
            查看全部 →
          </NButton>
        </div>
        <NGrid
          v-if="latestActivities.length"
          :x-gap="20"
          :y-gap="20"
          cols="1 s:2 m:3"
          responsive="screen"
        >
          <NGridItem v-for="activity in latestActivities" :key="activity.id">
            <NCard
              hoverable
              class="activity-card"
              @click="router.push(`/activities/${activity.id}`)"
            >
              <div class="activity-cover">
                <img
                  v-if="activity.coverImage"
                  :src="activity.coverImage"
                  :alt="activity.title"
                />
                <div v-else class="cover-placeholder">
                  <Globe class="cover-icon" />
                </div>
                <NTag
                  :type="getDisplayStatus(activity).type"
                  size="small"
                  round
                  class="status-badge"
                >
                  {{ getDisplayStatus(activity).label }}
                </NTag>
              </div>
              <div class="activity-info">
                <h3 class="activity-title">
                  <NEllipsis :line-clamp="1">{{ activity.title }}</NEllipsis>
                </h3>
                <div class="activity-meta">
                  <div class="meta-item">
                    <MapPin class="meta-icon" />
                    <span>{{ activity.location || '待定' }}</span>
                  </div>
                  <div class="meta-item">
                    <CalendarDays class="meta-icon" />
                    <span>{{ formatDate(activity.startTime) }}</span>
                  </div>
                </div>
                <div class="activity-footer">
                  <span class="participants">
                    {{ activity.currentParticipants || 0 }}/{{ activity.maxParticipants || '不限' }} 人
                  </span>
                  <NButton
                    v-if="(activity.status === 'RECRUITING' || activity.status === 1) && getDisplayStatus(activity).label === '招募中'"
                    type="primary"
                    size="small"
                    round
                    @click.stop="router.push(`/activities/${activity.id}`)"
                  >
                    立即报名
                  </NButton>
                </div>
              </div>
            </NCard>
          </NGridItem>
        </NGrid>
        <NEmpty v-else description="暂无活动" />
      </div>

      <!-- Latest Announcements Section -->
      <div class="section">
        <div class="section-header">
          <h2 class="section-title">最新公告</h2>
          <NButton text type="primary" @click="router.push('/announcements')">
            查看全部 →
          </NButton>
        </div>
        <div v-if="latestAnnouncements.length" class="announcement-list">
          <NCard
            v-for="item in latestAnnouncements"
            :key="item.id"
            hoverable
            class="announcement-item"
            @click="router.push(`/announcements/${item.id}`)"
          >
            <div class="announcement-content">
              <div class="announcement-left">
                <NTag
                  :type="item.type === 'IMPORTANT' ? 'error' : 'info'"
                  size="small"
                  round
                >
                  {{ item.type === 'IMPORTANT' ? '重要' : '通知' }}
                </NTag>
                <h4 class="announcement-title">{{ item.title }}</h4>
              </div>
              <span class="announcement-date">{{ formatDate(item.publishTime || item.createTime) }}</span>
            </div>
          </NCard>
        </div>
        <NEmpty v-else description="暂无公告" />
      </div>
    </NSpin>
  </div>
</template>

<style scoped>
.home-page {
  padding-bottom: 40px;
}

/* Hero Banner */
.hero-banner {
  position: relative;
  background: linear-gradient(135deg, #0d7a3e 0%, #18a058 30%, #36ad6a 60%, #63e2b7 100%);
  border-radius: 16px;
  padding: 80px 40px;
  margin-bottom: 40px;
  overflow: hidden;
  text-align: center;
}

.hero-overlay {
  position: absolute;
  inset: 0;
  background: url("data:image/svg+xml,%3Csvg width='60' height='60' viewBox='0 0 60 60' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='none' fill-rule='evenodd'%3E%3Cg fill='%23ffffff' fill-opacity='0.05'%3E%3Cpath d='M36 34v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zm0-30V0h-2v4h-4v2h4v4h2V6h4V4h-4zM6 34v-4H4v4H0v2h4v4h2v-4h4v-2H6zM6 4V0H4v4H0v2h4v4h2V6h4V4H6z'/%3E%3C/g%3E%3C/g%3E%3C/svg%3E") repeat;
}

.hero-content {
  position: relative;
  z-index: 1;
}

.hero-title {
  font-size: 48px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 16px;
  letter-spacing: 4px;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.hero-subtitle {
  font-size: 20px;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 32px;
  letter-spacing: 2px;
}

.hero-cta {
  font-size: 16px;
  padding: 0 40px;
  height: 48px;
  background: #fff !important;
  color: #18a058 !important;
  border: none !important;
  font-weight: 600;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.hero-cta:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.2);
}

.hero-decoration {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.leaf {
  position: absolute;
  color: rgba(255, 255, 255, 0.32);
  opacity: 0.3;
  animation: float 6s ease-in-out infinite;
}

.leaf :deep(svg) {
  width: 36px;
  height: 36px;
}

.leaf-1 { top: 15%; left: 10%; animation-delay: 0s; }
.leaf-2 { top: 60%; right: 12%; animation-delay: 2s; }
.leaf-3 { bottom: 15%; left: 25%; animation-delay: 4s; }

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-15px) rotate(10deg); }
}

/* Sections */
.section {
  margin-bottom: 40px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.section-title {
  font-size: 24px;
  font-weight: 600;
  color: #1a1a1a;
  position: relative;
  padding-left: 16px;
}

.section-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 4px;
  bottom: 4px;
  width: 4px;
  background: #18a058;
  border-radius: 2px;
}

/* Stats Section */
.stats-section {
  margin-top: -40px;
  position: relative;
  z-index: 2;
}

.stat-card {
  text-align: center;
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  transition: transform 0.3s, box-shadow 0.3s;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(24, 160, 88, 0.12);
}

.stat-icon {
  display: flex;
  justify-content: center;
  margin-bottom: 8px;
  color: #18a058;
}

.stat-icon :deep(svg) {
  width: 30px;
  height: 30px;
}

.cover-icon {
  width: 48px;
  height: 48px;
  color: #18a058;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #666;
}

.meta-icon {
  width: 14px;
  height: 14px;
  flex-shrink: 0;
}

/* Activity Cards */
.activity-card {
  border-radius: 12px;
  overflow: hidden;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
}

.activity-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(24, 160, 88, 0.12);
}

.activity-card :deep(.n-card__content) {
  padding: 0 !important;
}

.activity-cover {
  position: relative;
  height: 180px;
  overflow: hidden;
  background: linear-gradient(135deg, #e8f5e9, #c8e6c9);
}

.activity-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #e8f5e9, #c8e6c9);
}

.status-badge {
  position: absolute;
  top: 12px;
  right: 12px;
}

.activity-info {
  padding: 16px;
}

.activity-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 8px;
}

.activity-meta {
  display: flex;
  flex-direction: column;
  gap: 4px;
  margin-bottom: 12px;
}

.activity-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.participants {
  font-size: 13px;
  color: #999;
}

/* Announcements */
.announcement-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.announcement-item {
  border-radius: 10px;
  border: none;
  box-shadow: 0 1px 6px rgba(0, 0, 0, 0.04);
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.announcement-item:hover {
  transform: translateX(4px);
  box-shadow: 0 4px 12px rgba(24, 160, 88, 0.1);
}

.announcement-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.announcement-left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  min-width: 0;
}

.announcement-title {
  font-size: 15px;
  font-weight: 500;
  color: #333;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.announcement-date {
  font-size: 13px;
  color: #999;
  flex-shrink: 0;
  margin-left: 16px;
}

@media (max-width: 768px) {
  .hero-banner {
    padding: 48px 24px;
  }

  .hero-title {
    font-size: 32px;
  }

  .hero-subtitle {
    font-size: 16px;
  }

  .stats-section {
    margin-top: -20px;
  }
}
</style>
