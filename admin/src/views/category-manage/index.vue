<script setup lang="ts">
import { ref, reactive, onMounted, h } from 'vue';
import { NTag, NButton, NSpace, NPopconfirm } from 'naive-ui';
import type { DataTableColumns } from 'naive-ui';
import { fetchCategoryList, fetchCreateCategory, fetchUpdateCategory, fetchDeleteCategory } from '@/service/api/category';

defineOptions({ name: 'CategoryManage' });

const loading = ref(false);
const submitLoading = ref(false);
const tableData = ref<any[]>([]);
const showModal = ref(false);
const isEdit = ref(false);
const editId = ref<number | null>(null);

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

const formData = reactive({
  name: '',
  description: '',
  sort: 0,
  status: 1
});

function resetForm() {
  formData.name = '';
  formData.description = '';
  formData.sort = 0;
  formData.status = 1;
}

const columns: DataTableColumns<any> = [
  { title: 'ID', key: 'id', width: 60 },
  { title: '名称', key: 'name', width: 150 },
  {
    title: '描述',
    key: 'description',
    ellipsis: { tooltip: true }
  },
  { title: '排序', key: 'sort', width: 80 },
  {
    title: '状态',
    key: 'status',
    width: 80,
    render(row) {
      const isActive = Number(row.status) === 1;
      return h(
        NTag,
        { type: isActive ? 'success' : 'error', size: 'small' },
        { default: () => (isActive ? '启用' : '禁用') }
      );
    }
  },
  {
    title: '操作',
    key: 'actions',
    width: 160,
    render(row) {
      return h(NSpace, { size: 8 }, () => [
        h(
          NButton,
          { size: 'small', type: 'primary', ghost: true, onClick: () => handleEdit(row) },
          { default: () => '编辑' }
        ),
        h(
          NPopconfirm,
          { onPositiveClick: () => handleDelete(row.id) },
          {
            trigger: () => h(NButton, { size: 'small', type: 'error', ghost: true }, { default: () => '删除' }),
            default: () => '确定删除该分类吗？'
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

  const { data, error } = await fetchCategoryList(params);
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
  formData.name = row.name;
  formData.description = row.description || '';
  formData.sort = row.sort ?? 0;
  formData.status = Number(row.status);
  showModal.value = true;
}

async function handleSubmit() {
  if (!formData.name.trim()) {
    window.$message?.warning('请输入分类名称');
    return;
  }
  submitLoading.value = true;
  let result;
  if (isEdit.value && editId.value !== null) {
    result = await fetchUpdateCategory(editId.value, { ...formData });
  } else {
    result = await fetchCreateCategory({ ...formData });
  }
  submitLoading.value = false;
  if (!result.error) {
    window.$message?.success(isEdit.value ? '更新成功' : '创建成功');
    showModal.value = false;
    loadData();
  }
}

async function handleDelete(id: number) {
  const { error } = await fetchDeleteCategory(id);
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
            placeholder="分类名称"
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

    <NCard title="分类列表" :bordered="false" class="card-wrapper">
      <template #header-extra>
        <NButton type="primary" @click="handleAdd">
          <template #icon><icon-mdi-plus /></template>
          新增分类
        </NButton>
      </template>
      <NDataTable
        remote
        :columns="columns"
        :data="tableData"
        :loading="loading"
        :pagination="pagination"
        :row-key="(row: any) => row.id"
        :scroll-x="600"
        @update:page="handlePageChange"
        @update:page-size="handlePageSizeChange"
      />
    </NCard>

    <NModal v-model:show="showModal" :mask-closable="false">
      <NCard
        style="width: 520px"
        :title="isEdit ? '编辑分类' : '新增分类'"
        :bordered="false"
        closable
        @close="showModal = false"
      >
        <NForm :model="formData" label-placement="left" label-width="80">
          <NFormItem label="名称" required>
            <NInput v-model:value="formData.name" placeholder="请输入分类名称" />
          </NFormItem>
          <NFormItem label="描述">
            <NInput v-model:value="formData.description" type="textarea" placeholder="请输入描述" :rows="3" />
          </NFormItem>
          <NFormItem label="排序">
            <NInputNumber v-model:value="formData.sort" :min="0" placeholder="数值越小越靠前" style="width: 100%" />
          </NFormItem>
          <NFormItem label="状态">
            <NSwitch v-model:value="formData.status" :checked-value="1" :unchecked-value="0">
              <template #checked>启用</template>
              <template #unchecked>禁用</template>
            </NSwitch>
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
