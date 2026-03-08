<script setup lang="ts">
import { $t } from '@/locales';

defineOptions({
  name: 'CreativityBanner'
});
</script>

<template>
  <NCard :title="$t('page.home.creativity')" :bordered="false" size="small" class="h-full card-wrapper">
    <div class="h-full flex-col flex-center gap-16px py-24px">
      <div class="text-64px">🌍</div>
      <p class="text-16px text-center text-#666 leading-28px max-w-280px">
        "保护环境，从我做起。<br>每一次志愿行动，<br>都是对地球最好的守护。"
      </p>
      <div class="flex gap-8px text-24px">
        <span>🌱</span>
        <span>🌳</span>
        <span>💧</span>
        <span>♻️</span>
        <span>🐦</span>
      </div>
    </div>
  </NCard>
</template>

<style scoped></style>
