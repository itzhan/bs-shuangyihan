<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import {
  NCard,
  NGrid,
  NGridItem,
  NInput,
  NSelect,
  NButton,
  NTag,
  NPagination,
  NSpin,
  NEmpty,
  NEllipsis,
  NSpace,
} from 'naive-ui'
import { activityApi, categoryApi } from '@/api'
import { CalendarDays, Globe, MapPin, Users } from 'lucide-vue-next'

const router = useRouter()

const loading = ref(false)
const activities = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const size = ref(9)
const keyword = ref('')
const categoryId = ref<number | null>(null)
const categoryOptions = ref<{ label: string; value: number }[]>([])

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

const loadCategories = async () => {
  try {
    const data = await categoryApi.getPublicAll()
    categoryOptions.value = (data || []).map((item: any) => ({
      label: item.name,
      value: item.id,
    }))
  } catch (e) {
    console.error('加载分类失败:', e)
  }
}

const loadActivities = async () => {
  loading.value = true
  try {
    const params: any = { page: page.value, size: size.value }
    if (keyword.value) params.keyword = keyword.value
    if (categoryId.value) params.categoryId = categoryId.value
    const data = await activityApi.getPublicList(params)
    activities.value = data?.records || []
    total.value = data?.total || 0
  } catch (e) {
    console.error('加载活动列表失败:', e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  page.value = 1
  loadActivities()
}

const handlePageChange = (p: number) => {
  page.value = p
  loadActivities()
}

const handleReset = () => {
  keyword.value = ''
  categoryId.value = null
  page.value = 1
  loadActivities()
}

onMounted(() => {
  loadCategories()
  loadActivities()
})
</script>

<template>
  <div class="activities-page">
    <div class="page-header">
      <h1 class="page-title">志愿活动</h1>
      <p class="page-desc">发现适合你的环保志愿活动，用行动守护绿色家园</p>
    </div>

    <!-- Search Bar -->
    <NCard class="search-card" :bordered="false">
      <NSpace align="center" :wrap="true" :size="[16, 12]">
        <NInput
          v-model:value="keyword"
          placeholder="搜索活动名称..."
          clearable
          style="width: 280px"
          @keydown.enter="handleSearch"
        />
        <NSelect
          v-model:value="categoryId"
          :options="categoryOptions"
          placeholder="选择分类"
          clearable
          style="width: 180px"
        />
        <NButton type="primary" @click="handleSearch">搜索</NButton>
        <NButton @click="handleReset">重置</NButton>
      </NSpace>
    </NCard>

    <!-- Activity Grid -->
    <NSpin :show="loading">
      <NGrid
        v-if="activities.length"
        :x-gap="20"
        :y-gap="20"
        cols="1 s:2 m:3"
        responsive="screen"
        class="activities-grid"
      >
        <NGridItem v-for="activity in activities" :key="activity.id">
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
                  <span class="meta-label">分类</span>
                  <NTag size="tiny" round>{{ activity.categoryName || '未分类' }}</NTag>
                </div>
                <div class="meta-item">
                  <MapPin class="meta-icon" />
                  <span>{{ activity.location || '待定' }}</span>
                </div>
                <div class="meta-item">
                  <CalendarDays class="meta-icon" />
                  <span>{{ formatDate(activity.startTime) }} ~ {{ formatDate(activity.endTime) }}</span>
                </div>
                <div class="meta-item">
                  <Users class="meta-icon" />
                  <span>{{ activity.currentParticipants || 0 }}/{{ activity.maxParticipants || '不限' }} 人</span>
                </div>
              </div>
              <div class="activity-footer">
                <NButton
                  v-if="(activity.status === 'RECRUITING' || activity.status === 1) && getDisplayStatus(activity).label === '招募中'"
                  type="primary"
                  size="small"
                  round
                  @click.stop="router.push(`/activities/${activity.id}`)"
                >
                  立即报名
                </NButton>
                <NButton
                  v-else
                  size="small"
                  round
                  @click.stop="router.push(`/activities/${activity.id}`)"
                >
                  查看详情
                </NButton>
              </div>
            </div>
          </NCard>
        </NGridItem>
      </NGrid>
      <NEmpty v-else-if="!loading" description="暂无活动" style="padding: 80px 0" />
    </NSpin>

    <!-- Pagination -->
    <div v-if="total > size" class="pagination-wrapper">
      <NPagination
        :page="page"
        :page-size="size"
        :item-count="total"
        @update:page="handlePageChange"
        show-quick-jumper
      />
    </div>
  </div>
</template>

<style scoped>
.activities-page {
  padding-bottom: 40px;
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 8px;
}

.page-desc {
  font-size: 15px;
  color: #666;
}

.search-card {
  margin-bottom: 24px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.activities-grid {
  margin-bottom: 32px;
}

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
}

.cover-icon {
  width: 48px;
  height: 48px;
  color: #18a058;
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
  margin-bottom: 12px;
}

.activity-meta {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-bottom: 16px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #666;
}

.meta-label {
  font-size: 12px;
  color: #999;
}

.meta-icon {
  flex-shrink: 0;
  width: 14px;
  height: 14px;
}

.activity-footer {
  display: flex;
  justify-content: flex-end;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding-top: 16px;
}

@media (max-width: 768px) {
  .page-title {
    font-size: 22px;
  }
}
</style>
