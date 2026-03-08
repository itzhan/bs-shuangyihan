<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  NCard,
  NTag,
  NButton,
  NSpin,
  NEmpty,
  NDivider,
} from 'naive-ui'
import { announcementApi } from '@/api'

const route = useRoute()
const router = useRouter()

const loading = ref(true)
const announcement = ref<any>(null)

const typeMap: Record<string, { label: string; type: 'error' | 'warning' | 'info' | 'success' | 'default' }> = {
  IMPORTANT: { label: '重要', type: 'error' },
  NOTICE: { label: '通知', type: 'info' },
  NEWS: { label: '新闻', type: 'success' },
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

const loadAnnouncement = async () => {
  loading.value = true
  try {
    const id = Number(route.params.id)
    announcement.value = await announcementApi.getPublicDetail(id)
  } catch (e) {
    console.error('加载公告详情失败:', e)
  } finally {
    loading.value = false
  }
}

onMounted(loadAnnouncement)
</script>

<template>
  <div class="announcement-detail-page">
    <NButton text class="back-btn" @click="router.back()">← 返回列表</NButton>

    <NSpin :show="loading">
      <NCard v-if="announcement" class="detail-card" :bordered="false">
        <div class="detail-header">
          <NTag
            :type="typeMap[announcement.type]?.type || 'default'"
            size="small"
            round
          >
            {{ typeMap[announcement.type]?.label || '公告' }}
          </NTag>
          <h1 class="detail-title">{{ announcement.title }}</h1>
          <div class="detail-meta">
            <span v-if="announcement.author">发布者：{{ announcement.author }}</span>
            <span>发布时间：{{ formatDateTime(announcement.publishTime || announcement.createTime) }}</span>
          </div>
        </div>

        <NDivider />

        <div class="detail-content" v-html="announcement.content || '暂无内容'" />
      </NCard>
      <NEmpty v-else-if="!loading" description="公告不存在" style="padding: 80px 0" />
    </NSpin>
  </div>
</template>

<style scoped>
.announcement-detail-page {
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

.detail-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.detail-header {
  text-align: center;
  padding: 20px 0;
}

.detail-title {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 16px 0 12px;
  line-height: 1.4;
}

.detail-meta {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 24px;
  font-size: 14px;
  color: #999;
}

.detail-content {
  font-size: 15px;
  line-height: 1.8;
  color: #444;
  padding: 0 20px 20px;
}

.detail-content :deep(img) {
  max-width: 100%;
  border-radius: 8px;
  margin: 12px 0;
}

.detail-content :deep(p) {
  margin-bottom: 12px;
}

.detail-content :deep(h1),
.detail-content :deep(h2),
.detail-content :deep(h3) {
  margin: 20px 0 10px;
  color: #1a1a1a;
}

@media (max-width: 768px) {
  .detail-title {
    font-size: 22px;
  }

  .detail-meta {
    flex-direction: column;
    gap: 4px;
  }

  .detail-content {
    padding: 0;
  }
}
</style>
