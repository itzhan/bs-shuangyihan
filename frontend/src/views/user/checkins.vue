<script setup lang="ts">
import { ref, h, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  NCard,
  NDataTable,
  NTag,
  NButton,
  NPagination,
} from 'naive-ui'
import type { DataTableColumns } from 'naive-ui'
import { checkinApi } from '@/api'

const router = useRouter()

const loading = ref(false)
const checkins = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const size = ref(10)

const formatDateTime = (date: string) => {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  })
}

const formatDuration = (minutes: number | null | undefined) => {
  if (!minutes && minutes !== 0) return '-'
  if (minutes < 60) return `${minutes} 分钟`
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  return mins > 0 ? `${hours} 小时 ${mins} 分钟` : `${hours} 小时`
}

const statusMap: Record<string, { label: string; type: 'success' | 'warning' | 'info' | 'default' }> = {
  CHECKED_IN: { label: '已签到', type: 'warning' },
  CHECKED_OUT: { label: '已签退', type: 'success' },
}

const columns: DataTableColumns<any> = [
  {
    title: '活动名称',
    key: 'activityTitle',
    ellipsis: { tooltip: true },
    render(row) {
      return h(
        NButton,
        {
          text: true,
          type: 'primary',
          onClick: () => router.push(`/activities/${row.activityId}`),
        },
        { default: () => row.activityTitle || '未知活动' }
      )
    },
  },
  {
    title: '签到时间',
    key: 'checkinTime',
    width: 180,
    render(row) {
      return formatDateTime(row.checkinTime)
    },
  },
  {
    title: '签退时间',
    key: 'checkoutTime',
    width: 180,
    render(row) {
      return formatDateTime(row.checkoutTime)
    },
  },
  {
    title: '时长',
    key: 'duration',
    width: 140,
    render(row) {
      return formatDuration(row.duration)
    },
  },
  {
    title: '状态',
    key: 'status',
    width: 100,
    render(row) {
      const s = statusMap[row.status]
      return h(
        NTag,
        { type: s?.type || 'default', size: 'small', round: true },
        { default: () => s?.label || row.status }
      )
    },
  },
]

const loadCheckins = async () => {
  loading.value = true
  try {
    const data = await checkinApi.getMyList({
      page: page.value,
      size: size.value,
    })
    checkins.value = data?.records || []
    total.value = data?.total || 0
  } catch (e) {
    console.error('加载签到记录失败:', e)
  } finally {
    loading.value = false
  }
}

const handlePageChange = (p: number) => {
  page.value = p
  loadCheckins()
}

onMounted(loadCheckins)
</script>

<template>
  <div class="checkins-page">
    <div class="page-header">
      <h1 class="page-title">我的签到</h1>
    </div>

    <NCard class="table-card" :bordered="false">
      <NDataTable
        :columns="columns"
        :data="checkins"
        :loading="loading"
        :bordered="false"
        :single-line="false"
        :row-key="(row: any) => row.id"
        striped
      />

      <div v-if="total > size" class="pagination-wrapper">
        <NPagination
          :page="page"
          :page-size="size"
          :item-count="total"
          @update:page="handlePageChange"
          show-quick-jumper
        />
      </div>
    </NCard>
  </div>
</template>

<style scoped>
.checkins-page {
  padding-bottom: 40px;
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a1a;
}

.table-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding-top: 20px;
}
</style>
