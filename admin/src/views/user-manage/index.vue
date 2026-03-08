<script setup lang="ts">
import { ref, reactive, onMounted, h } from 'vue';
import { NTag, NButton, NSpace, NPopconfirm } from 'naive-ui';
import type { DataTableColumns } from 'naive-ui';
import { fetchUserList, fetchUpdateUserStatus } from '@/service/api/user';

defineOptions({ name: 'UserManage' });

const loading = ref(false);
const tableData = ref<any[]>([]);

const searchParams = reactive({
  keyword: '',
  role: null as string | null,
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

const roleOptions = [
  { label: '全部', value: '' },
  { label: '管理员', value: 'admin' },
  { label: '志愿者', value: 'volunteer' }
];

const statusOptions = [
  { label: '全部', value: '' },
  { label: '正常', value: '1' },
  { label: '禁用', value: '0' }
];

function formatDate(dateStr: string) {
  if (!dateStr) return '-';
  return new Date(dateStr).toLocaleString('zh-CN');
}

const columns: DataTableColumns<any> = [
  { title: 'ID', key: 'id', width: 60 },
  { title: '用户名', key: 'username', width: 120 },
  { title: '昵称', key: 'nickname', width: 120 },
  { title: '手机号', key: 'phone', width: 130 },
  {
    title: '角色',
    key: 'role',
    width: 100,
    render(row) {
      const map: Record<string, { label: string; type: 'info' | 'success' }> = {
        admin: { label: '管理员', type: 'info' },
        volunteer: { label: '志愿者', type: 'success' }
      };
      const item = map[row.role] || { label: row.role, type: 'info' as const };
      return h(NTag, { type: item.type, size: 'small' }, { default: () => item.label });
    }
  },
  {
    title: '状态',
    key: 'status',
    width: 80,
    render(row) {
      const isActive = Number(row.status) === 1;
      return h(
        NTag,
        { type: isActive ? 'success' : 'error', size: 'small' },
        { default: () => (isActive ? '正常' : '禁用') }
      );
    }
  },
  {
    title: '累计时长',
    key: 'totalHours',
    width: 100,
    render(row) {
      return `${row.totalHours ?? 0} 小时`;
    }
  },
  {
    title: '操作',
    key: 'actions',
    width: 120,
    render(row) {
      const isActive = Number(row.status) === 1;
      return h(
        NPopconfirm,
        {
          onPositiveClick: () => handleToggleStatus(row)
        },
        {
          trigger: () =>
            h(
              NButton,
              { size: 'small', type: isActive ? 'error' : 'success', ghost: true },
              { default: () => (isActive ? '禁用' : '启用') }
            ),
          default: () => `确定${isActive ? '禁用' : '启用'}该用户吗？`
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
  if (searchParams.role) params.role = searchParams.role;
  if (searchParams.status) params.status = searchParams.status;

  const { data, error } = await fetchUserList(params);
  loading.value = false;
  if (!error && data) {
    tableData.value = data.records || [];
    pagination.itemCount = data.total || 0;
  }
}

async function handleToggleStatus(row: any) {
  const newStatus = Number(row.status) === 1 ? '0' : '1';
  const { error } = await fetchUpdateUserStatus(row.id, newStatus);
  if (!error) {
    window.$message?.success('操作成功');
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
  searchParams.role = null;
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
            placeholder="用户名/昵称/手机号"
            clearable
            @keydown.enter="handleSearch"
          />
        </NFormItem>
        <NFormItem label="角色">
          <NSelect
            v-model:value="searchParams.role"
            :options="roleOptions"
            placeholder="请选择"
            clearable
            style="width: 120px"
          />
        </NFormItem>
        <NFormItem label="状态">
          <NSelect
            v-model:value="searchParams.status"
            :options="statusOptions"
            placeholder="请选择"
            clearable
            style="width: 120px"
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

    <NCard title="用户列表" :bordered="false" class="card-wrapper">
      <NDataTable
        remote
        :columns="columns"
        :data="tableData"
        :loading="loading"
        :pagination="pagination"
        :row-key="(row: any) => row.id"
        :scroll-x="860"
        @update:page="handlePageChange"
        @update:page-size="handlePageSizeChange"
      />
    </NCard>
  </NSpace>
</template>

<style scoped></style>
