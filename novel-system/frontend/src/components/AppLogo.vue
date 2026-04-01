<template>
  <div
    class="logo"
    @click="$router.push('/home')"
  >
    <div class="logo-icon">
      <svg
        viewBox="0 0 40 40"
        fill="none"
        xmlns="http://www.w3.org/2000/svg"
      >
        <rect
          x="4"
          y="6"
          width="24"
          height="30"
          rx="2"
          fill="currentColor"
          class="book-left"
        />
        <rect
          x="12"
          y="6"
          width="24"
          height="30"
          rx="2"
          fill="currentColor"
          class="book-right"
        />
        <path
          d="M20 6V36"
          stroke="var(--color-bg-primary)"
          stroke-width="1.5"
        />
        <rect
          x="8"
          y="10"
          width="8"
          height="1.5"
          rx="0.75"
          fill="var(--color-paper)"
        />
        <rect
          x="8"
          y="14"
          width="6"
          height="1"
          rx="0.5"
          fill="var(--color-paper)"
          opacity="0.6"
        />
        <rect
          x="24"
          y="10"
          width="8"
          height="1.5"
          rx="0.75"
          fill="var(--color-paper)"
        />
        <rect
          x="24"
          y="14"
          width="6"
          height="1"
          rx="0.5"
          fill="var(--color-paper)"
          opacity="0.6"
        />
      </svg>
    </div>
    <div class="logo-text">
      <span class="logo-title">{{ title }}</span>
      <span
        v-if="subtitle"
        class="logo-subtitle"
      >{{ subtitle }}</span>
    </div>
  </div>
</template>

<script setup>
defineProps({
  title: {
    type: String,
    default: '墨韵'
  },
  subtitle: {
    type: String,
    default: '书阁'
  }
})
</script>

<style scoped>
.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  transition: transform var(--transition-fast);
}

.logo:hover {
  transform: scale(1.02);
}

.logo-icon {
  width: 36px;
  height: 36px;
  color: var(--color-ink);
  flex-shrink: 0;
}

.logo-icon svg {
  width: 100%;
  height: 100%;
}

.logo-text {
  display: flex;
  flex-direction: column;
  line-height: 1.1;
}

.logo-title {
  font-size: 18px;
  font-weight: 700;
  font-family: var(--font-display);
  color: var(--color-ink);
  letter-spacing: var(--letter-spacing-tight);
}

.logo-subtitle {
  font-size: 11px;
  font-weight: 500;
  color: var(--color-ink-light);
  letter-spacing: var(--letter-spacing-wide);
}
</style>
