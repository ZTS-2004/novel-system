<template>
  <div id="app">
    <router-view />
    <CustomerService v-if="isLoggedIn" />
  </div>
</template>

<script setup lang="ts">
  import { computed } from 'vue'
  import CustomerService from '@/components/CustomerService.vue'
  import { useUserStore } from '@/stores/user'

  const userStore = useUserStore()
  const isLoggedIn = computed(() => userStore.isLoggedIn)
</script>

<style>
  * {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
  }

  html {
    font-size: 14px;
  }

  body {
    font-family:
      -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
    background-color: #faf6f0;
    color: #1a1a1a;
    -webkit-font-smoothing: antialiased;
    -moz-osx-font-smoothing: grayscale;
  }

  #app {
    min-height: 100vh;
  }
</style>
