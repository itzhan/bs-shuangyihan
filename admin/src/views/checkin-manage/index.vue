<script setup lang="ts">
import { ref, reactive, onMounted, h } from 'vue';
import { NTag } from 'naive-ui';
import type { DataTableColumns } from 'naive-ui';
import { fetchCheckinList } from '@/service/api/checkin';

defineOptions({ name: 'CheckinManage' });

const loading = ref(false);
const tableData = ref<any[]>([]);

const searchParams = reactive({
  keyword: '',
  activityId: null as number | null
});

const pagination = reactive({
  page: 1,
  pageSize: 10,
  itemCount: 0,
  pageSizes: [10, 20, 50],
  showSizePicker: true,
  prefix: ({ itemCount }: { itemCount: number }) => `共 ${itemCount} 条`
});

function formatDateTime(dateStr: string) {
  if (!dateStr) return '-';
  return new Date(dateStr).toLocaleString('zh-CN');
}

const columns: DataTableColumns<any> = [
  { title: 'ID', key: 'id', width: 60 },
  {
    title: '活动',
    key: 'activityTitle',
    width: 180,
    ellipsis: { tooltip: true },
    render(row) {
      return row.activityTitle || '-';
    }
  },
  {
    title: '志愿者',
    key: 'volunteerName',
    width: 120,
    render(row) {
      return row.volunteerName || row.username || '-';
    }
  },
  {
    title: '签到时间',
    key: 'checkinTime',
    width: 170,
    render(row) {
      return formatDateTime(row.checkinTime);
    }
  },
  {
    title: '签退时间',
    key: 'checkoutTime',
    width: 170,
    render(row) {
      return formatDateTime(row.checkoutTime);
    }
  },
  {
    title: '时长(小时)',
    key: 'duration',
    width: 100,
    render(row) {
      if (row.duration === null || row.duration === undefined) return '-';
      return `${Number(row.duration).toFixed(1)}`;
    }
  },
  {
    title: '状态',
    key: 'status',
    width: 90,
    render(row) {
      const hasCheckout = !!row.checkoutTime;
      return h(
        NTag,
        { type: hasCheckout ? 'success' : 'warning', size: 'small' },
        { default: () => (hasCheckout ? '已签退' : '已签到') }
      );
    }
  }
];

async function loadData() {
  loading.value = true;
  const params: Record<string, any> = {
    page: pagination.page,
    size: pagination.pageSize
  };
  if (searchParams.keyword) params.keyword = searchParams.keyword;
  if (searchParams.activityId !== null) params.activityId = searchParams.activityId;

  const { data, error } = await fetchCheckinList(params);
  loading.value = false;
  if (!error && data) {
    tableData.value = data.records || [];
    pagination.itemCount = data.total || 0;
  }
}

function handlePageChange(page: number) {
  pagination.page = page;
  loadData();
}

function handlePageSizeChange(pageSize: number) {
  pagination.pageSize = pageSize;
  pagination.page = 1;
  loadData();
}

function handleSearch() {
  pagination.page = 1;
  loadData();
}

function handleReset() {
  searchParams.keyword = '';
  searchParams.activityId = null;
  pagination.page = 1;
  loadData();
}

onMounted(() => loadData());
</script>

<template>
  <NSpace vertical :size="16">
    <NCard :bordered="false" class="card-wrapper">
      <NForm inline label-placement="left" :show-feedback="false">
        <NFormItem label="关键词">
          <NInput
            v-model:value="searchParams.keyword"
            placeholder="活动名称/志愿者"
            clearable
            @keydown.enter="handleSearch"
          />
        </NFormItem>
        <NFormItem>
          <NSpace>
            <NButton type="primary" @click="handleSearch">
              <template #icon><icon-mdi-magnify /></template>
              搜索
            </NButton>
            <NButton @click="handleReset">
              <template #icon><icon-mdi-refresh /></template>
              重置
            </NButton>
          </NSpace>
        </NFormItem>
      </NForm>
    </NCard>

    <NCard title="签到记录" :bordered="false" class="card-wrapper">
      <NDataTable
        remote
        :columns="columns"
        :data="tableData"
        :loading="loading"
        :pagination="pagination"
        :row-key="(row: any) => row.id"
        :scroll-x="890"
        @update:page="handlePageChange"
        @update:page-size="handlePageSizeChange"
      />
    </NCard>
  </NSpace>
</template>

<style scoped></style>
