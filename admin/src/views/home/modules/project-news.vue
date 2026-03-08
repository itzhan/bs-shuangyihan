<script setup lang="ts">
import { computed } from 'vue';
import { $t } from '@/locales';

defineOptions({
  name: 'ProjectNews'
});

interface NewsItem {
  id: number;
  content: string;
  time: string;
  icon: string;
}

const newses = computed<NewsItem[]>(() => [
  { id: 1, content: $t('page.home.projectNews.desc1'), time: '2026-02-01 09:00:00', icon: '📢' },
  { id: 2, content: $t('page.home.projectNews.desc2'), time: '2026-02-06 10:00:00', icon: '📋' },
  { id: 3, content: $t('page.home.projectNews.desc3'), time: '2026-01-20 09:00:00', icon: '✅' },
  { id: 4, content: $t('page.home.projectNews.desc4'), time: '2025-12-10 10:00:00', icon: '🏆' },
  { id: 5, content: $t('page.home.projectNews.desc5'), time: '2026-01-10 10:00:00', icon: '📣' }
]);
</script>

<template>
  <NCard :title="$t('page.home.projectNews.title')" :bordered="false" size="small" segmented class="card-wrapper">
    <template #header-extra>
      <a class="text-primary" href="javascript:;">{{ $t('page.home.projectNews.moreNews') }}</a>
    </template>
    <NList>
      <NListItem v-for="item in newses" :key="item.id">
        <template #prefix>
          <div class="size-48px flex-center rd-1/2 bg-primary-50 text-24px">{{ item.icon }}</div>
        </template>
        <NThing :title="item.content" :description="item.time" />
      </NListItem>
    </NList>
  </NCard>
</template>

<style scoped></style>
