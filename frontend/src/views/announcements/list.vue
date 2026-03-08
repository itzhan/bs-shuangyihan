<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  NCard,
  NTag,
  NButton,
  NInput,
  NPagination,
  NSpin,
  NEmpty,
  NSpace,
  NEllipsis,
} from 'naive-ui'
import { announcementApi } from '@/api'

const router = useRouter()

const loading = ref(false)
const announcements = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const keyword = ref('')

const formatDate = (date: string) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
  })
}

const typeMap: Record<string, { label: string; type: 'error' | 'warning' | 'info' | 'success' | 'default' }> = {
  IMPORTANT: { label: '重要', type: 'error' },
  NOTICE: { label: '通知', type: 'info' },
  NEWS: { label: '新闻', type: 'success' },
}

const loadAnnouncements = async () => {
  loading.value = true
  try {
    const params: any = { page: page.value, size: size.value }
    if (keyword.value) params.keyword = keyword.value
    const data = await announcementApi.getPublicList(params)
    announcements.value = data?.records || []
    total.value = data?.total || 0
  } catch (e) {
    console.error('加载公告列表失败:', e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  page.value = 1
  loadAnnouncements()
}

const handlePageChange = (p: number) => {
  page.value = p
  loadAnnouncements()
}

onMounted(loadAnnouncements)
</script>

<template>
  <div class="announcements-page">
    <div class="page-header">
      <h1 class="page-title">公告通知</h1>
      <p class="page-desc">了解最新的环保志愿活动信息与通知</p>
    </div>

    <!-- Search -->
    <NCard class="search-card" :bordered="false">
      <NSpace align="center" :size="[16, 12]">
        <NInput
          v-model:value="keyword"
          placeholder="搜索公告..."
          clearable
          style="width: 300px"
          @keydown.enter="handleSearch"
        />
        <NButton type="primary" @click="handleSearch">搜索</NButton>
      </NSpace>
    </NCard>

    <!-- Announcement List -->
    <NSpin :show="loading">
      <div v-if="announcements.length" class="announcement-list">
        <NCard
          v-for="item in announcements"
          :key="item.id"
          hoverable
          class="announcement-card"
          @click="router.push(`/announcements/${item.id}`)"
        >
          <div class="announcement-header">
            <div class="announcement-left">
              <NTag
                :type="typeMap[item.type]?.type || 'default'"
                size="small"
                round
              >
                {{ typeMap[item.type]?.label || '公告' }}
              </NTag>
              <h3 class="announcement-title">{{ item.title }}</h3>
            </div>
            <span class="announcement-date">{{ formatDate(item.publishTime || item.createTime) }}</span>
          </div>
          <p class="announcement-summary">
            <NEllipsis :line-clamp="2">
              {{ item.content?.replace(/<[^>]*>/g, '') || '暂无内容' }}
            </NEllipsis>
          </p>
        </NCard>
      </div>
      <NEmpty v-else-if="!loading" description="暂无公告" style="padding: 80px 0" />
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
.announcements-page {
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

.announcement-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.announcement-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.announcement-card:hover {
  transform: translateX(4px);
  box-shadow: 0 4px 16px rgba(24, 160, 88, 0.1);
}

.announcement-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.announcement-left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  min-width: 0;
}

.announcement-title {
  font-size: 17px;
  font-weight: 600;
  color: #1a1a1a;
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

.announcement-summary {
  font-size: 14px;
  line-height: 1.6;
  color: #666;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding-top: 24px;
}
</style>
