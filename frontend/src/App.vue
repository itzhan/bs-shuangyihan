<script setup lang="ts">
import { NMessageProvider, NDialogProvider } from 'naive-ui'
import { RouterView } from 'vue-router'
</script>

<template>
  <NMessageProvider>
    <NDialogProvider>
      <RouterView />
    </NDialogProvider>
  </NMessageProvider>
</template>
