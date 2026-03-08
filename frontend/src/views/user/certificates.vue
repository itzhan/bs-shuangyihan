<script setup lang="ts">
import { ref, onMounted } from 'vue'
import {
  NCard,
  NGrid,
  NGridItem,
  NTag,
  NPagination,
  NSpin,
  NEmpty,
} from 'naive-ui'
import { certificateApi } from '@/api'
import { Trophy } from 'lucide-vue-next'

const loading = ref(false)
const certificates = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const size = ref(8)

const formatDate = (date: string) => {
  if (!date) return '-'
  return new Date(date).toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
  })
}

const loadCertificates = async () => {
  loading.value = true
  try {
    const data = await certificateApi.getMyList({
      page: page.value,
      size: size.value,
    })
    certificates.value = data?.records || []
    total.value = data?.total || 0
  } catch (e) {
    console.error('加载证书列表失败:', e)
  } finally {
    loading.value = false
  }
}

const handlePageChange = (p: number) => {
  page.value = p
  loadCertificates()
}

onMounted(loadCertificates)
</script>

<template>
  <div class="certificates-page">
    <div class="page-header">
      <h1 class="page-title">我的证书</h1>
      <p class="page-desc">你的每一次志愿付出都值得被记录</p>
    </div>

    <NSpin :show="loading">
      <NGrid
        v-if="certificates.length"
        :x-gap="20"
        :y-gap="20"
        cols="1 s:2 m:3 l:4"
        responsive="screen"
      >
        <NGridItem v-for="cert in certificates" :key="cert.id">
          <NCard class="cert-card" hoverable :bordered="false">
            <div class="cert-header">
              <div class="cert-icon">
                <Trophy />
              </div>
              <NTag type="success" size="small" round>志愿证书</NTag>
            </div>
            <h3 class="cert-title">{{ cert.title || cert.activityTitle || '志愿者证书' }}</h3>
            <div class="cert-info">
              <div class="cert-row" v-if="cert.certificateNo">
                <span class="cert-label">证书编号</span>
                <span class="cert-value">{{ cert.certificateNo }}</span>
              </div>
              <div class="cert-row">
                <span class="cert-label">颁发日期</span>
                <span class="cert-value">{{ formatDate(cert.issueDate || cert.createTime) }}</span>
              </div>
              <div class="cert-row" v-if="cert.volunteerHours">
                <span class="cert-label">志愿时长</span>
                <span class="cert-value cert-hours">{{ cert.volunteerHours }} 小时</span>
              </div>
            </div>
            <p v-if="cert.description" class="cert-desc">{{ cert.description }}</p>
          </NCard>
        </NGridItem>
      </NGrid>
      <NEmpty v-else-if="!loading" description="暂无证书" style="padding: 80px 0">
        <template #extra>
          <p style="color: #999; font-size: 14px">参加活动并完成签到即可获得证书</p>
        </template>
      </NEmpty>
    </NSpin>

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
.certificates-page {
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

.cert-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  transition: transform 0.3s, box-shadow 0.3s;
  background: linear-gradient(160deg, #fff 70%, #f0faf4 100%);
  position: relative;
  overflow: hidden;
}

.cert-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg, #18a058, #63e2b7);
}

.cert-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(24, 160, 88, 0.15);
}

.cert-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.cert-icon {
  display: flex;
  align-items: center;
  color: #d4a017;
}

.cert-icon :deep(svg) {
  width: 34px;
  height: 34px;
}

.cert-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 16px;
  line-height: 1.4;
}

.cert-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 12px;
}

.cert-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 13px;
}

.cert-label {
  color: #999;
}

.cert-value {
  color: #333;
  font-weight: 500;
}

.cert-hours {
  color: #18a058;
  font-weight: 600;
}

.cert-desc {
  font-size: 13px;
  color: #666;
  line-height: 1.6;
  border-top: 1px solid #f0f0f0;
  padding-top: 12px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding-top: 24px;
}
</style>
