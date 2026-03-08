<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue';
import * as echarts from 'echarts';
import { fetchDashboardStats } from '@/service/api/dashboard';

defineOptions({ name: 'Dashboard' });

const loading = ref(false);

const stats = ref({
  totalVolunteers: 0,
  totalActivities: 0,
  totalRegistrations: 0,
  totalHours: 0
});

const categoryDistribution = ref<{ name: string; value: number }[]>([]);
const monthlyActivities = ref<{ month: string; count: number }[]>([]);
const topVolunteers = ref<any[]>([]);
const recentActivities = ref<any[]>([]);

const pieChartRef = ref<HTMLElement | null>(null);
const lineChartRef = ref<HTMLElement | null>(null);
let pieChart: echarts.ECharts | null = null;
let lineChart: echarts.ECharts | null = null;

function getActivityStatusTag(status: number) {
  const map: Record<number, { label: string; type: 'default' | 'success' | 'warning' | 'error' | 'info' }> = {
    0: { label: '草稿', type: 'default' },
    1: { label: '招募中', type: 'info' },
    2: { label: '进行中', type: 'warning' },
    3: { label: '已完成', type: 'success' },
    4: { label: '已取消', type: 'error' }
  };
  return map[status] || { label: '未知', type: 'default' };
}

function formatDate(dateStr: string) {
  if (!dateStr) return '-';
  return new Date(dateStr).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  });
}

function initPieChart() {
  if (!pieChartRef.value) return;
  pieChart = echarts.init(pieChartRef.value);
  pieChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { orient: 'vertical', left: 'left', top: 'center' },
    series: [
      {
        name: '活动分类',
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['60%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 2 },
        label: { show: false, position: 'center' },
        emphasis: { label: { show: true, fontSize: 16, fontWeight: 'bold' } },
        labelLine: { show: false },
        data: categoryDistribution.value
      }
    ]
  });
}

function initLineChart() {
  if (!lineChartRef.value) return;
  lineChart = echarts.init(lineChartRef.value);
  lineChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: monthlyActivities.value.map(item => item.month),
      axisLabel: { fontSize: 11 }
    },
    yAxis: { type: 'value', minInterval: 1 },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '12%', containLabel: true },
    series: [
      {
        name: '活动数量',
        type: 'line',
        smooth: true,
        data: monthlyActivities.value.map(item => item.count),
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(24, 144, 255, 0.3)' },
            { offset: 1, color: 'rgba(24, 144, 255, 0.02)' }
          ])
        },
        lineStyle: { width: 2, color: '#1890ff' },
        itemStyle: { color: '#1890ff' }
      }
    ]
  });
}

function handleResize() {
  pieChart?.resize();
  lineChart?.resize();
}

async function loadData() {
  loading.value = true;
  const { data, error } = await fetchDashboardStats();
  loading.value = false;
  if (!error && data) {
    stats.value = {
      totalVolunteers: data.totalVolunteers ?? 0,
      totalActivities: data.totalActivities ?? 0,
      totalRegistrations: data.totalRegistrations ?? 0,
      totalHours: data.totalHours ?? 0
    };
    categoryDistribution.value = data.categoryDistribution ?? [];
    monthlyActivities.value = data.monthlyActivities ?? [];
    topVolunteers.value = data.topVolunteers ?? [];
    recentActivities.value = data.recentActivities ?? [];

    await nextTick();
    initPieChart();
    initLineChart();
  }
}

onMounted(() => {
  loadData();
  window.addEventListener('resize', handleResize);
});

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize);
  pieChart?.dispose();
  lineChart?.dispose();
});
</script>

<template>
  <NSpace vertical :size="16">
    <!-- 统计卡片 -->
    <NGrid :x-gap="16" :y-gap="16" cols="1 s:2 m:4" responsive="screen">
      <NGi>
        <NCard :bordered="false" class="card-wrapper">
          <NStatistic label="总志愿者数" :value="stats.totalVolunteers">
            <template #prefix>
              <NIcon size="24" color="#18a058">
                <icon-mdi-account-group />
              </NIcon>
            </template>
            <template #suffix>人</template>
          </NStatistic>
        </NCard>
      </NGi>
      <NGi>
        <NCard :bordered="false" class="card-wrapper">
          <NStatistic label="总活动数" :value="stats.totalActivities">
            <template #prefix>
              <NIcon size="24" color="#2080f0">
                <icon-mdi-calendar-check />
              </NIcon>
            </template>
            <template #suffix>个</template>
          </NStatistic>
        </NCard>
      </NGi>
      <NGi>
        <NCard :bordered="false" class="card-wrapper">
          <NStatistic label="总报名数" :value="stats.totalRegistrations">
            <template #prefix>
              <NIcon size="24" color="#f0a020">
                <icon-mdi-clipboard-list />
              </NIcon>
            </template>
            <template #suffix>次</template>
          </NStatistic>
        </NCard>
      </NGi>
      <NGi>
        <NCard :bordered="false" class="card-wrapper">
          <NStatistic label="累计志愿时长" :value="stats.totalHours">
            <template #prefix>
              <NIcon size="24" color="#d03050">
                <icon-mdi-clock-outline />
              </NIcon>
            </template>
            <template #suffix>小时</template>
          </NStatistic>
        </NCard>
      </NGi>
    </NGrid>

    <!-- 图表区域 -->
    <NGrid :x-gap="16" :y-gap="16" cols="1 m:2" responsive="screen">
      <NGi>
        <NCard title="每月活动趋势" :bordered="false" class="card-wrapper">
          <div ref="lineChartRef" class="chart-container"></div>
        </NCard>
      </NGi>
      <NGi>
        <NCard title="活动分类分布" :bordered="false" class="card-wrapper">
          <div ref="pieChartRef" class="chart-container"></div>
        </NCard>
      </NGi>
    </NGrid>

    <!-- 排行与最近活动 -->
    <NGrid :x-gap="16" :y-gap="16" cols="1 m:2" responsive="screen">
      <NGi>
        <NCard title="志愿者时长排行" :bordered="false" class="card-wrapper">
          <NList bordered>
            <NListItem v-for="(vol, index) in topVolunteers" :key="vol.id">
              <template #prefix>
                <NAvatar
                  :style="{
                    backgroundColor: index === 0 ? '#f0a020' : index === 1 ? '#a0a0a0' : index === 2 ? '#cd7f32' : '#e0e0e0'
                  }"
                  round
                  size="small"
                >
                  {{ index + 1 }}
                </NAvatar>
              </template>
              <NThing :title="vol.nickname || vol.username">
                <template #description>
                  <NText depth="3">累计 {{ vol.totalHours ?? 0 }} 小时</NText>
                </template>
              </NThing>
            </NListItem>
            <NEmpty v-if="topVolunteers.length === 0" description="暂无数据" />
          </NList>
        </NCard>
      </NGi>
      <NGi>
        <NCard title="最近活动" :bordered="false" class="card-wrapper">
          <NList bordered>
            <NListItem v-for="act in recentActivities" :key="act.id">
              <NThing :title="act.title">
                <template #description>
                  <NSpace :size="8">
                    <NTag :type="getActivityStatusTag(act.status).type" size="small">
                      {{ getActivityStatusTag(act.status).label }}
                    </NTag>
                    <NText depth="3">{{ formatDate(act.startTime) }}</NText>
                  </NSpace>
                </template>
              </NThing>
            </NListItem>
            <NEmpty v-if="recentActivities.length === 0" description="暂无数据" />
          </NList>
        </NCard>
      </NGi>
    </NGrid>
  </NSpace>
</template>

<style scoped>
.chart-container {
  width: 100%;
  height: 320px;
}
</style>
