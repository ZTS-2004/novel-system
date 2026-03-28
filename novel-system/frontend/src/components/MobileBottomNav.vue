<template>
  <div class="mobile-bottom-nav" :class="{ 'show': show }">
    <div class="nav-overlay" @click="$emit('close')"></div>
    <div class="nav-content">
      <div class="nav-item" @click="navigateTo('/home')">
        <div class="nav-icon" :class="{ active: isActive('/home') }">
          <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M3 10L12 3L21 10V20C21 20.5523 20.5523 21 20 21H15V14H9V21H4C3.44772 21 3 20.5523 3 20V10Z" 
                  :stroke="isActive('/home') ? 'var(--color-ink)' : 'currentColor'" 
                  stroke-width="2" 
                  stroke-linecap="round" 
                  stroke-linejoin="round"/>
          </svg>
        </div>
        <span class="nav-label" :class="{ active: isActive('/home') }">首页</span>
      </div>

      <div class="nav-item" @click="navigateTo('/hot')">
        <div class="nav-icon" :class="{ active: isActive('/hot') }">
          <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M17.657 16.657L13.414 20.9C12.633 21.681 11.367 21.681 10.586 20.9L6.343 16.657C3.808 14.122 3.808 10.028 6.343 7.493C8.878 4.958 12.972 4.958 15.507 7.493C17.261 9.247 17.896 11.712 17.414 14.035" 
                  :stroke="isActive('/hot') ? 'var(--color-ink)' : 'currentColor'" 
                  stroke-width="2" 
                  stroke-linecap="round" 
                  stroke-linejoin="round"/>
            <path d="M12 11V15M12 15L10 13M12 15L14 13" 
                  :stroke="isActive('/hot') ? 'var(--color-ink)' : 'currentColor'" 
                  stroke-width="2" 
                  stroke-linecap="round" 
                  stroke-linejoin="round"/>
          </svg>
        </div>
        <span class="nav-label" :class="{ active: isActive('/hot') }">排行</span>
      </div>

      <div class="nav-item" @click="navigateToShelf">
        <div class="nav-icon" :class="{ active: isActive('/shelf') }">
          <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M4 19.5A2.5 2.5 0 016.5 17H20" 
                  :stroke="isActive('/shelf') ? 'var(--color-ink)' : 'currentColor'" 
                  stroke-width="2" 
                  stroke-linecap="round" 
                  stroke-linejoin="round"/>
            <path d="M6.5 2H20V22H6.5A2.5 2.5 0 014 19.5V4.5A2.5 2.5 0 016.5 2Z" 
                  :stroke="isActive('/shelf') ? 'var(--color-ink)' : 'currentColor'" 
                  stroke-width="2" 
                  stroke-linecap="round" 
                  stroke-linejoin="round"/>
          </svg>
        </div>
        <span class="nav-label" :class="{ active: isActive('/shelf') }">书架</span>
      </div>

      <div class="nav-item" @click="navigateTo('/user')">
        <div class="nav-icon" :class="{ active: isActive('/user') }">
          <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M20 21V19C20 17.9391 19.5786 16.9217 18.8284 16.1716C18.0783 15.4214 17.0609 15 16 15H8C6.93913 15 5.92172 15.4214 5.17157 16.1716C4.42143 16.9217 4 17.9391 4 19V21" 
                  :stroke="isActive('/user') ? 'var(--color-ink)' : 'currentColor'" 
                  stroke-width="2" 
                  stroke-linecap="round" 
                  stroke-linejoin="round"/>
            <circle cx="12" cy="7" r="4" 
                    :stroke="isActive('/user') ? 'var(--color-ink)' : 'currentColor'" 
                    stroke-width="2" 
                    stroke-linecap="round" 
                    stroke-linejoin="round"/>
          </svg>
        </div>
        <span class="nav-label" :class="{ active: isActive('/user') }">我的</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()

defineProps({
  show: {
    type: Boolean,
    default: false
  }
})

defineEmits(['close'])

const isActive = (path) => {
  if (path === '/shelf') {
    return route.path.includes('shelf')
  }
  return route.path === path || route.path.startsWith(path + '/')
}

const navigateTo = (path) => {
  router.push(path)
  emit('close')
}

const navigateToShelf = () => {
  router.push('/user?tab=shelf')
  emit('close')
}
</script>

<style scoped>
.mobile-bottom-nav {
  display: none;
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 1000;
}

@media (max-width: 768px) {
  .mobile-bottom-nav {
    display: block;
  }
}

.nav-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 70px;
  background: rgba(0, 0, 0, 0.5);
  opacity: 0;
  animation: fadeIn 0.3s forwards;
}

.nav-content {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 70px;
  background: var(--color-bg-secondary);
  border-top: 1px solid var(--color-border-light);
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
  display: flex;
  justify-content: space-around;
  align-items: center;
  padding-bottom: env(safe-area-inset-bottom);
  animation: slideUp 0.3s ease-out;
}

.nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  padding: 8px 16px;
  cursor: pointer;
  transition: all 0.2s ease;
  min-width: 60px;
}

.nav-item:active {
  transform: scale(0.95);
}

.nav-icon {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-text-tertiary);
  transition: all 0.2s ease;
}

.nav-icon svg {
  width: 100%;
  height: 100%;
}

.nav-icon.active {
  color: var(--color-ink);
  transform: scale(1.1);
}

.nav-label {
  font-size: 11px;
  color: var(--color-text-tertiary);
  font-weight: 500;
  transition: all 0.2s ease;
}

.nav-label.active {
  color: var(--color-ink);
  font-weight: 600;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes slideUp {
  from {
    transform: translateY(100%);
  }
  to {
    transform: translateY(0);
  }
}
</style>
