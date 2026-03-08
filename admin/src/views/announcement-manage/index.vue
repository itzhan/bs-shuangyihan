<script setup lang="ts">
import { ref, reactive, onMounted, h } from 'vue';
import { NTag, NButton, NSpace, NPopconfirm } from 'naive-ui';
import type { DataTableColumns } from 'naive-ui';
import {
  fetchAnnouncementList,
  fetchCreateAnnouncement,
  fetchUpdateAnnouncement,
  fetchDeleteAnnouncement
} from '@/service/api/announcement';

defineOptions({ name: 'AnnouncementManage' });

const loading = ref(false);
const submitLoading = ref(false);
const tableData = ref<any[]>([]);
const showModal = ref(false);
const isEdit = ref(false);
const editId = ref<number | null>(null);

const searchParams = reactive({
  keyword: '',
  type: null as string | null
});

const pagination = reactive({
  page: 1,
  pageSize: 10,
  itemCount: 0,
  pageSizes: [10, 20, 50],
  showSizePicker: true,
  prefix: ({ itemCount }: { itemCount: number }) => `共 ${itemCount} 条`
});

const typeMap: Record<number, { label: string; type: 'info' | 'warning' }> = {
  0: { label: '系统公告', type: 'info' },
  1: { label: '活动通知', type: 'warning' }
};

const typeOptions = [
  { label: '系统公告', value: 0 },
  { label: '活动通知', value: 1 }
];

const typeFilterOptions = [
  { label: '系统公告', value: '0' },
  { label: '活动通知', value: '1' }
];

const defaultForm = {
  title: '',
  type: 0,
  content: '',
  status: 1,
  isTop: 0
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
  { title: '标题', key: 'title', width: 200, ellipsis: { tooltip: true } },
  {
    title: '类型',
    key: 'type',
    width: 100,
    render(row) {
      const item = typeMap[Number(row.type)] || { label: '未知', type: 'info' as const };
      return h(NTag, { type: item.type, size: 'small' }, { default: () => item.label });
    }
  },
  {
    title: '发布者',
    key: 'publisherName',
    width: 100,
    render(row) {
      return row.publisherName || row.publisher || '-';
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
        { type: isActive ? 'success' : 'default', size: 'small' },
        { default: () => (isActive ? '已发布' : '草稿') }
      );
    }
  },
  {
    title: '置顶',
    key: 'isTop',
    width: 70,
    render(row) {
      return Number(row.isTop) === 1
        ? h(NTag, { type: 'warning', size: 'small' }, { default: () => '置顶' })
        : h(NTag, { size: 'small', bordered: false }, { default: () => '否' });
    }
  },
  {
    title: '发布时间',
    key: 'createTime',
    width: 170,
    render(row) {
      return formatDate(row.createTime);
    }
  },
  {
    title: '操作',
    key: 'actions',
    width: 160,
    fixed: 'right',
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
            default: () => '确定删除该公告吗？'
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
  if (searchParams.type !== null && searchParams.type !== '') params.type = searchParams.type;

  const { data, error } = await fetchAnnouncementList(params);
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
  formData.type = Number(row.type);
  formData.content = row.content || '';
  formData.status = Number(row.status);
  formData.isTop = Number(row.isTop);
  showModal.value = true;
}

async function handleSubmit() {
  if (!formData.title.trim()) {
    window.$message?.warning('请输入公告标题');
    return;
  }
  if (!formData.content.trim()) {
    window.$message?.warning('请输入公告内容');
    return;
  }
  submitLoading.value = true;
  let result;
  if (isEdit.value && editId.value !== null) {
    result = await fetchUpdateAnnouncement(editId.value, { ...formData });
  } else {
    result = await fetchCreateAnnouncement({ ...formData });
  }
  submitLoading.value = false;
  if (!result.error) {
    window.$message?.success(isEdit.value ? '更新成功' : '创建成功');
    showModal.value = false;
    loadData();
  }
}

async function handleDelete(id: number) {
  const { error } = await fetchDeleteAnnouncement(id);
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
  searchParams.type = null;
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
            placeholder="公告标题"
            clearable
            @keydown.enter="handleSearch"
          />
        </NFormItem>
        <NFormItem label="类型">
          <NSelect
            v-model:value="searchParams.type"
            :options="typeFilterOptions"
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

    <NCard title="公告列表" :bordered="false" class="card-wrapper">
      <template #header-extra>
        <NButton type="primary" @click="handleAdd">
          <template #icon><icon-mdi-plus /></template>
          新增公告
        </NButton>
      </template>
      <NDataTable
        remote
        :columns="columns"
        :data="tableData"
        :loading="loading"
        :pagination="pagination"
        :row-key="(row: any) => row.id"
        :scroll-x="940"
        @update:page="handlePageChange"
        @update:page-size="handlePageSizeChange"
      />
    </NCard>

    <NModal v-model:show="showModal" :mask-closable="false">
      <NCard
        style="width: 640px"
        :title="isEdit ? '编辑公告' : '新增公告'"
        :bordered="false"
        closable
        @close="showModal = false"
      >
        <NForm :model="formData" label-placement="left" label-width="80">
          <NFormItem label="标题" required>
            <NInput v-model:value="formData.title" placeholder="请输入公告标题" />
          </NFormItem>
          <NFormItem label="类型">
            <NSelect v-model:value="formData.type" :options="typeOptions" />
          </NFormItem>
          <NFormItem label="内容" required>
            <NInput
              v-model:value="formData.content"
              type="textarea"
              placeholder="请输入公告内容"
              :rows="6"
            />
          </NFormItem>
          <NGrid :cols="2" :x-gap="16">
            <NGi>
              <NFormItem label="状态">
                <NSwitch v-model:value="formData.status" :checked-value="1" :unchecked-value="0">
                  <template #checked>发布</template>
                  <template #unchecked>草稿</template>
                </NSwitch>
              </NFormItem>
            </NGi>
            <NGi>
              <NFormItem label="置顶">
                <NSwitch v-model:value="formData.isTop" :checked-value="1" :unchecked-value="0">
                  <template #checked>是</template>
                  <template #unchecked>否</template>
                </NSwitch>
              </NFormItem>
            </NGi>
          </NGrid>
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
