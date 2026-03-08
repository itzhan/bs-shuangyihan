<script setup lang="ts">
import { ref, reactive, onMounted, h } from 'vue';
import { NTag, NButton, NSpace, NPopconfirm } from 'naive-ui';
import type { DataTableColumns } from 'naive-ui';
import { fetchRegistrationList, fetchReviewRegistration } from '@/service/api/registration';

defineOptions({ name: 'RegistrationManage' });

const loading = ref(false);
const tableData = ref<any[]>([]);

const searchParams = reactive({
  keyword: '',
  status: null as string | null
});

const pagination = reactive({
  page: 1,
  pageSize: 10,
  itemCount: 0,
  pageSizes: [10, 20, 50],
  showSizePicker: true,
  prefix: ({ itemCount }: { itemCount: number }) => `共 ${itemCount} 条`
});

const statusMap: Record<number, { label: string; type: 'default' | 'info' | 'warning' | 'success' | 'error' }> = {
  0: { label: '待审核', type: 'warning' },
  1: { label: '已通过', type: 'success' },
  2: { label: '已拒绝', type: 'error' },
  3: { label: '已取消', type: 'default' }
};

const statusFilterOptions = [
  { label: '待审核', value: '0' },
  { label: '已通过', value: '1' },
  { label: '已拒绝', value: '2' },
  { label: '已取消', value: '3' }
];

function formatDate(dateStr: string) {
  if (!dateStr) return '-';
  return new Date(dateStr).toLocaleString('zh-CN');
}

const columns: DataTableColumns<any> = [
  { title: 'ID', key: 'id', width: 60 },
  { title: '活动标题', key: 'activityTitle', width: 180, ellipsis: { tooltip: true } },
  { title: '志愿者', key: 'volunteerName', width: 100 },
  { title: '手机号', key: 'phone', width: 130 },
  {
    title: '状态',
    key: 'status',
    width: 90,
    render(row) {
      const item = statusMap[Number(row.status)] || { label: '未知', type: 'default' as const };
      return h(NTag, { type: item.type, size: 'small' }, { default: () => item.label });
    }
  },
  {
    title: '备注',
    key: 'remark',
    width: 150,
    ellipsis: { tooltip: true },
    render(row) {
      return row.remark || '-';
    }
  },
  {
    title: '审核时间',
    key: 'reviewTime',
    width: 170,
    render(row) {
      return formatDate(row.reviewTime);
    }
  },
  {
    title: '操作',
    key: 'actions',
    width: 160,
    fixed: 'right',
    render(row) {
      if (Number(row.status) !== 0) {
        return h(NTag, { size: 'small', bordered: false }, { default: () => '已审核' });
      }
      return h(NSpace, { size: 8 }, () => [
        h(
          NPopconfirm,
          { onPositiveClick: () => handleReview(row.id, '1') },
          {
            trigger: () => h(NButton, { size: 'small', type: 'success', ghost: true }, { default: () => '通过' }),
            default: () => '确定通过该报名申请吗？'
          }
        ),
        h(
          NPopconfirm,
          { onPositiveClick: () => handleReview(row.id, '2') },
          {
            trigger: () => h(NButton, { size: 'small', type: 'error', ghost: true }, { default: () => '拒绝' }),
            default: () => '确定拒绝该报名申请吗？'
          }
        )
      ]);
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
  if (searchParams.status !== null && searchParams.status !== '') params.status = searchParams.status;

  const { data, error } = await fetchRegistrationList(params);
  loading.value = false;
  if (!error && data) {
    tableData.value = data.records || [];
    pagination.itemCount = data.total || 0;
  }
}

async function handleReview(id: number, status: string) {
  const { error } = await fetchReviewRegistration(id, { status });
  if (!error) {
    window.$message?.success(status === '1' ? '已通过' : '已拒绝');
    loadData();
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
  searchParams.status = null;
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
            placeholder="活动标题/志愿者"
            clearable
            @keydown.enter="handleSearch"
          />
        </NFormItem>
        <NFormItem label="状态">
          <NSelect
            v-model:value="searchParams.status"
            :options="statusFilterOptions"
            placeholder="请选择"
            clearable
            style="width: 130px"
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

    <NCard title="报名列表" :bordered="false" class="card-wrapper">
      <NDataTable
        remote
        :columns="columns"
        :data="tableData"
        :loading="loading"
        :pagination="pagination"
        :row-key="(row: any) => row.id"
        :scroll-x="1040"
        @update:page="handlePageChange"
        @update:page-size="handlePageSizeChange"
      />
    </NCard>
  </NSpace>
</template>

<style scoped></style>
