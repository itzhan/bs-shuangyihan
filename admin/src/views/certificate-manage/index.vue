<script setup lang="ts">
import { ref, reactive, onMounted, h } from 'vue';
import { NButton, NSpace, NPopconfirm } from 'naive-ui';
import type { DataTableColumns } from 'naive-ui';
import { fetchCertificateList, fetchCreateCertificate, fetchDeleteCertificate } from '@/service/api/certificate';

defineOptions({ name: 'CertificateManage' });

const loading = ref(false);
const submitLoading = ref(false);
const tableData = ref<any[]>([]);
const showModal = ref(false);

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

const defaultForm = {
  userId: null as number | null,
  volunteerName: '',
  title: '',
  certificateNo: '',
  issueDate: null as number | null
};

const formData = reactive({ ...defaultForm });

function resetForm() {
  Object.assign(formData, {
    userId: null,
    volunteerName: '',
    title: '',
    certificateNo: '',
    issueDate: null
  });
}

function formatDate(dateStr: string) {
  if (!dateStr) return '-';
  return new Date(dateStr).toLocaleDateString('zh-CN');
}

const columns: DataTableColumns<any> = [
  { title: 'ID', key: 'id', width: 60 },
  {
    title: '志愿者',
    key: 'volunteerName',
    width: 120,
    render(row) {
      return row.volunteerName || row.username || '-';
    }
  },
  { title: '标题', key: 'title', width: 200, ellipsis: { tooltip: true } },
  { title: '证书编号', key: 'certificateNo', width: 180 },
  {
    title: '颁发日期',
    key: 'issueDate',
    width: 130,
    render(row) {
      return formatDate(row.issueDate);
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
          default: () => '确定删除该证书吗？'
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

  const { data, error } = await fetchCertificateList(params);
  loading.value = false;
  if (!error && data) {
    tableData.value = data.records || [];
    pagination.itemCount = data.total || 0;
  }
}

function handleAdd() {
  resetForm();
  showModal.value = true;
}

async function handleSubmit() {
  if (!formData.title.trim()) {
    window.$message?.warning('请输入证书标题');
    return;
  }
  if (!formData.certificateNo.trim()) {
    window.$message?.warning('请输入证书编号');
    return;
  }
  submitLoading.value = true;
  const submitData: Record<string, any> = {
    ...formData,
    issueDate: formData.issueDate ? new Date(formData.issueDate).toISOString().split('T')[0] : null
  };

  const { error } = await fetchCreateCertificate(submitData);
  submitLoading.value = false;
  if (!error) {
    window.$message?.success('创建成功');
    showModal.value = false;
    loadData();
  }
}

async function handleDelete(id: number) {
  const { error } = await fetchDeleteCertificate(id);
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
            placeholder="志愿者/证书标题"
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

    <NCard title="证书列表" :bordered="false" class="card-wrapper">
      <template #header-extra>
        <NButton type="primary" @click="handleAdd">
          <template #icon><icon-mdi-plus /></template>
          颁发证书
        </NButton>
      </template>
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

    <NModal v-model:show="showModal" :mask-closable="false">
      <NCard style="width: 560px" title="颁发证书" :bordered="false" closable @close="showModal = false">
        <NForm :model="formData" label-placement="left" label-width="100">
          <NFormItem label="志愿者ID" required>
            <NInputNumber v-model:value="formData.userId" :min="1" placeholder="请输入志愿者用户ID" style="width: 100%" />
          </NFormItem>
          <NFormItem label="证书标题" required>
            <NInput v-model:value="formData.title" placeholder="请输入证书标题" />
          </NFormItem>
          <NFormItem label="证书编号" required>
            <NInput v-model:value="formData.certificateNo" placeholder="请输入证书编号" />
          </NFormItem>
          <NFormItem label="颁发日期">
            <NDatePicker v-model:value="formData.issueDate" type="date" clearable style="width: 100%" />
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
