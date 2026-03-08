<script setup lang="ts">
import { ref, h, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  NCard,
  NDataTable,
  NTag,
  NButton,
  NPagination,
  NSpin,
  NEmpty,
  NSpace,
  NSelect,
  useMessage,
  useDialog,
} from 'naive-ui'
import type { DataTableColumns } from 'naive-ui'
import { registrationApi } from '@/api'

const router = useRouter()
const message = useMessage()
const dialog = useDialog()

const loading = ref(false)
const registrations = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const statusFilter = ref<string | null>(null)

const statusMap: Record<string | number, { label: string; type: 'default' | 'warning' | 'success' | 'error' | 'info' }> = {
  PENDING: { label: '待审核', type: 'warning' },
  APPROVED: { label: '已通过', type: 'success' },
  REJECTED: { label: '已拒绝', type: 'error' },
  CANCELLED: { label: '已取消', type: 'default' },
  0: { label: '待审核', type: 'warning' },
  1: { label: '已通过', type: 'success' },
  2: { label: '已拒绝', type: 'error' },
  3: { label: '已取消', type: 'default' },
}

const statusOptions = [
  { label: '全部', value: null },
  { label: '待审核', value: 0 },
  { label: '已通过', value: 1 },
  { label: '已拒绝', value: 2 },
  { label: '已取消', value: 3 },
]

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
    title: '报名时间',
    key: 'createTime',
    width: 180,
    render(row) {
      return formatDateTime(row.createTime)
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
  {
    title: '备注',
    key: 'remark',
    ellipsis: { tooltip: true },
    render(row) {
      return row.remark || '-'
    },
  },
  {
    title: '操作',
    key: 'actions',
    width: 100,
    render(row) {
      if (row.status === 'PENDING' || row.status === 0) {
        return h(
          NButton,
          {
            size: 'small',
            type: 'error',
            ghost: true,
            onClick: () => handleCancel(row),
          },
          { default: () => '取消报名' }
        )
      }
      return '-'
    },
  },
]

const loadRegistrations = async () => {
  loading.value = true
  try {
    const params: any = { page: page.value, size: size.value }
    if (statusFilter.value) params.status = statusFilter.value
    const data = await registrationApi.getMyList(params)
    registrations.value = data?.records || []
    total.value = data?.total || 0
  } catch (e) {
    console.error('加载报名记录失败:', e)
  } finally {
    loading.value = false
  }
}

const handleCancel = (row: any) => {
  dialog.warning({
    title: '取消报名',
    content: `确定要取消报名「${row.activityTitle}」吗？`,
    positiveText: '确认取消',
    negativeText: '返回',
    onPositiveClick: async () => {
      try {
        await registrationApi.cancel(row.id)
        message.success('已取消报名')
        await loadRegistrations()
      } catch (e: any) {
        // Error already handled by interceptor
      }
    },
  })
}

const handlePageChange = (p: number) => {
  page.value = p
  loadRegistrations()
}

const handleFilterChange = () => {
  page.value = 1
  loadRegistrations()
}

onMounted(loadRegistrations)
</script>

<template>
  <div class="registrations-page">
    <div class="page-header">
      <h1 class="page-title">我的报名</h1>
    </div>

    <NCard class="table-card" :bordered="false">
      <div class="table-toolbar">
        <NSpace align="center">
          <span class="filter-label">状态筛选：</span>
          <NSelect
            v-model:value="statusFilter"
            :options="statusOptions"
            style="width: 140px"
            @update:value="handleFilterChange"
          />
        </NSpace>
      </div>

      <NDataTable
        :columns="columns"
        :data="registrations"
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
.registrations-page {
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

.table-toolbar {
  margin-bottom: 16px;
}

.filter-label {
  font-size: 14px;
  color: #666;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding-top: 20px;
}
</style>
