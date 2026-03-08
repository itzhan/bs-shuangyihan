<script setup lang="ts">
import { ref, reactive, onMounted, h } from 'vue';
import { NTag, NButton, NSpace, NPopconfirm } from 'naive-ui';
import type { DataTableColumns } from 'naive-ui';
import {
  fetchActivityList,
  fetchCreateActivity,
  fetchUpdateActivity,
  fetchDeleteActivity,
  fetchUpdateActivityStatus
} from '@/service/api/activity';
import { fetchPublicCategories } from '@/service/api/category';

defineOptions({ name: 'ActivityManage' });

const loading = ref(false);
const submitLoading = ref(false);
const tableData = ref<any[]>([]);
const showModal = ref(false);
const isEdit = ref(false);
const editId = ref<number | null>(null);
const categoryOptions = ref<{ label: string; value: number }[]>([]);

const searchParams = reactive({
  keyword: '',
  status: null as string | null,
  categoryId: null as number | null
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
  0: { label: '草稿', type: 'default' },
  1: { label: '招募中', type: 'info' },
  2: { label: '进行中', type: 'warning' },
  3: { label: '已完成', type: 'success' },
  4: { label: '已取消', type: 'error' }
};

const statusFilterOptions = [
  { label: '草稿', value: '0' },
  { label: '招募中', value: '1' },
  { label: '进行中', value: '2' },
  { label: '已完成', value: '3' },
  { label: '已取消', value: '4' }
];

const defaultForm = {
  title: '',
  categoryId: null as number | null,
  location: '',
  startTime: null as number | null,
  endTime: null as number | null,
  maxParticipants: 50,
  description: '',
  contactPhone: '',
  status: 0
};

const formData = reactive({ ...defaultForm });

function resetForm() {
  Object.assign(formData, { ...defaultForm });
}

function formatDate(dateStr: string) {
  if (!dateStr) return '-';
  return new Date(dateStr).toLocaleString('zh-CN');
}

const columns: DataTableColumns<any> = [
  { title: 'ID', key: 'id', width: 60 },
  { title: '标题', key: 'title', width: 180, ellipsis: { tooltip: true } },
  {
    title: '分类',
    key: 'categoryName',
    width: 100,
    render(row) {
      return row.categoryName || '-';
    }
  },
  { title: '地点', key: 'location', width: 120, ellipsis: { tooltip: true } },
  {
    title: '活动时间',
    key: 'startTime',
    width: 180,
    render(row) {
      return formatDate(row.startTime);
    }
  },
  {
    title: '报名/上限',
    key: 'registeredCount',
    width: 100,
    render(row) {
      return `${row.registeredCount ?? 0}/${row.maxParticipants ?? '-'}`;
    }
  },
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
    title: '操作',
    key: 'actions',
    width: 280,
    fixed: 'right',
    render(row) {
      const status = Number(row.status);
      const btns = [];

      btns.push(
        h(NButton, { size: 'small', type: 'primary', ghost: true, onClick: () => handleEdit(row) }, { default: () => '编辑' })
      );

      if (status === 0) {
        btns.push(
          h(
            NPopconfirm,
            { onPositiveClick: () => handleStatusChange(row.id, '1') },
            {
              trigger: () => h(NButton, { size: 'small', type: 'info', ghost: true }, { default: () => '发布' }),
              default: () => '确定发布该活动吗？'
            }
          )
        );
      }
      if (status === 1) {
        btns.push(
          h(
            NPopconfirm,
            { onPositiveClick: () => handleStatusChange(row.id, '4') },
            {
              trigger: () => h(NButton, { size: 'small', type: 'warning', ghost: true }, { default: () => '取消' }),
              default: () => '确定取消该活动吗？'
            }
          )
        );
      }
      if (status === 2) {
        btns.push(
          h(
            NPopconfirm,
            { onPositiveClick: () => handleStatusChange(row.id, '3') },
            {
              trigger: () => h(NButton, { size: 'small', type: 'success', ghost: true }, { default: () => '完成' }),
              default: () => '确定完成该活动吗？'
            }
          )
        );
      }

      btns.push(
        h(
          NPopconfirm,
          { onPositiveClick: () => handleDelete(row.id) },
          {
            trigger: () => h(NButton, { size: 'small', type: 'error', ghost: true }, { default: () => '删除' }),
            default: () => '确定删除该活动吗？'
          }
        )
      );

      return h(NSpace, { size: 8 }, () => btns);
    }
  }
];

async function loadCategories() {
  const { data, error } = await fetchPublicCategories();
  if (!error && data) {
    categoryOptions.value = (data as any[]).map((c: any) => ({ label: c.name, value: c.id }));
  }
}

async function loadData() {
  loading.value = true;
  const params: Record<string, any> = {
    page: pagination.page,
    size: pagination.pageSize
  };
  if (searchParams.keyword) params.keyword = searchParams.keyword;
  if (searchParams.status !== null && searchParams.status !== '') params.status = searchParams.status;
  if (searchParams.categoryId !== null) params.categoryId = searchParams.categoryId;

  const { data, error } = await fetchActivityList(params);
  loading.value = false;
  if (!error && data) {
    tableData.value = data.records || [];
    pagination.itemCount = data.total || 0;
  }
}

function handleAdd() {
  isEdit.value = false;
  editId.value = null;
  resetForm();
  showModal.value = true;
}

function handleEdit(row: any) {
  isEdit.value = true;
  editId.value = row.id;
  formData.title = row.title;
  formData.categoryId = row.categoryId;
  formData.location = row.location || '';
  formData.startTime = row.startTime ? new Date(row.startTime).getTime() : null;
  formData.endTime = row.endTime ? new Date(row.endTime).getTime() : null;
  formData.maxParticipants = row.maxParticipants ?? 50;
  formData.description = row.description || '';
  formData.contactPhone = row.contactPhone || '';
  formData.status = Number(row.status);
  showModal.value = true;
}

async function handleSubmit() {
  if (!formData.title.trim()) {
    window.$message?.warning('请输入活动标题');
    return;
  }
  submitLoading.value = true;
  const submitData: Record<string, any> = {
    ...formData,
    startTime: formData.startTime ? new Date(formData.startTime).toISOString() : null,
    endTime: formData.endTime ? new Date(formData.endTime).toISOString() : null
  };

  let result;
  if (isEdit.value && editId.value !== null) {
    result = await fetchUpdateActivity(editId.value, submitData);
  } else {
    result = await fetchCreateActivity(submitData);
  }
  submitLoading.value = false;
  if (!result.error) {
    window.$message?.success(isEdit.value ? '更新成功' : '创建成功');
    showModal.value = false;
    loadData();
  }
}

async function handleStatusChange(id: number, status: string) {
  const { error } = await fetchUpdateActivityStatus(id, status);
  if (!error) {
    window.$message?.success('状态更新成功');
    loadData();
  }
}

async function handleDelete(id: number) {
  const { error } = await fetchDeleteActivity(id);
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
  searchParams.status = null;
  searchParams.categoryId = null;
  pagination.page = 1;
  loadData();
}

onMounted(() => {
  loadCategories();
  loadData();
});
</script>

<template>
  <NSpace vertical :size="16">
    <NCard :bordered="false" class="card-wrapper">
      <NForm inline label-placement="left" :show-feedback="false">
        <NFormItem label="关键词">
          <NInput
            v-model:value="searchParams.keyword"
            placeholder="活动标题/地点"
            clearable
            @keydown.enter="handleSearch"
          />
        </NFormItem>
        <NFormItem label="分类">
          <NSelect
            v-model:value="searchParams.categoryId"
            :options="categoryOptions"
            placeholder="请选择"
            clearable
            style="width: 140px"
          />
        </NFormItem>
        <NFormItem label="状态">
          <NSelect
            v-model:value="searchParams.status"
            :options="statusFilterOptions"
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

    <NCard title="活动列表" :bordered="false" class="card-wrapper">
      <template #header-extra>
        <NButton type="primary" @click="handleAdd">
          <template #icon><icon-mdi-plus /></template>
          新增活动
        </NButton>
      </template>
      <NDataTable
        remote
        :columns="columns"
        :data="tableData"
        :loading="loading"
        :pagination="pagination"
        :row-key="(row: any) => row.id"
        :scroll-x="1100"
        @update:page="handlePageChange"
        @update:page-size="handlePageSizeChange"
      />
    </NCard>

    <NModal v-model:show="showModal" :mask-closable="false">
      <NCard
        style="width: 680px"
        :title="isEdit ? '编辑活动' : '新增活动'"
        :bordered="false"
        closable
        @close="showModal = false"
      >
        <NForm :model="formData" label-placement="left" label-width="100">
          <NFormItem label="活动标题" required>
            <NInput v-model:value="formData.title" placeholder="请输入活动标题" />
          </NFormItem>
          <NFormItem label="活动分类">
            <NSelect v-model:value="formData.categoryId" :options="categoryOptions" placeholder="请选择分类" clearable />
          </NFormItem>
          <NFormItem label="活动地点">
            <NInput v-model:value="formData.location" placeholder="请输入活动地点" />
          </NFormItem>
          <NGrid :cols="2" :x-gap="16">
            <NGi>
              <NFormItem label="开始时间">
                <NDatePicker
                  v-model:value="formData.startTime"
                  type="datetime"
                  clearable
                  style="width: 100%"
                />
              </NFormItem>
            </NGi>
            <NGi>
              <NFormItem label="结束时间">
                <NDatePicker
                  v-model:value="formData.endTime"
                  type="datetime"
                  clearable
                  style="width: 100%"
                />
              </NFormItem>
            </NGi>
          </NGrid>
          <NGrid :cols="2" :x-gap="16">
            <NGi>
              <NFormItem label="人数上限">
                <NInputNumber v-model:value="formData.maxParticipants" :min="1" style="width: 100%" />
              </NFormItem>
            </NGi>
            <NGi>
              <NFormItem label="联系电话">
                <NInput v-model:value="formData.contactPhone" placeholder="联系电话" />
              </NFormItem>
            </NGi>
          </NGrid>
          <NFormItem label="活动描述">
            <NInput
              v-model:value="formData.description"
              type="textarea"
              placeholder="请输入活动描述"
              :rows="4"
            />
          </NFormItem>
        </NForm>
        <template #footer>
          <NSpace justify="end">
            <NButton @click="showModal = false">取消</NButton>
            <NButton type="primary" :loading="submitLoading" @click="handleSubmit">确定</NButton>
          </NSpace>
        </template>
      </NCard>
    </NModal>
  </NSpace>
</template>

<style scoped></style>
