<script setup lang="ts">
import { ref, reactive, onMounted, h } from 'vue';
import { NButton, NPopconfirm, NRate } from 'naive-ui';
import type { DataTableColumns } from 'naive-ui';
import { fetchFeedbackList, fetchDeleteFeedback } from '@/service/api/feedback';

defineOptions({ name: 'FeedbackManage' });

const loading = ref(false);
const tableData = ref<any[]>([]);

const searchParams = reactive({
  keyword: ''
});

const pagination = reactive({
  page: 1,
  pageSize: 10,
  itemCount: 0,
  pageSizes: [10, 20, 50],
  showSizePicker: true,
  prefix: ({ itemCount }: { itemCount: number }) => `共 ${itemCount} 条`
});

function formatDate(dateStr: string) {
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
    title: '评分',
    key: 'rating',
    width: 160,
    render(row) {
      return h(NRate, {
        readonly: true,
        value: Number(row.rating) || 0,
        size: 'small'
      });
    }
  },
  {
    title: '内容',
    key: 'content',
    ellipsis: { tooltip: true },
    render(row) {
      return row.content || '-';
    }
  },
  {
    title: '时间',
    key: 'createTime',
    width: 170,
    render(row) {
      return formatDate(row.createTime);
    }
  },
  {
    title: '操作',
    key: 'actions',
    width: 80,
    fixed: 'right',
    render(row) {
      return h(
        NPopconfirm,
        { onPositiveClick: () => handleDelete(row.id) },
        {
          trigger: () => h(NButton, { size: 'small', type: 'error', ghost: true }, { default: () => '删除' }),
          default: () => '确定删除该反馈吗？'
        }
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

  const { data, error } = await fetchFeedbackList(params);
  loading.value = false;
  if (!error && data) {
    tableData.value = data.records || [];
    pagination.itemCount = data.total || 0;
  }
}

async function handleDelete(id: number) {
  const { error } = await fetchDeleteFeedback(id);
  if (!error) {
    window.$message?.success('删除成功');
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

    <NCard title="反馈列表" :bordered="false" class="card-wrapper">
      <NDataTable
        remote
        :columns="columns"
        :data="tableData"
        :loading="loading"
        :pagination="pagination"
        :row-key="(row: any) => row.id"
        :scroll-x="770"
        @update:page="handlePageChange"
        @update:page-size="handlePageSizeChange"
      />
    </NCard>
  </NSpace>
</template>

<style scoped></style>
