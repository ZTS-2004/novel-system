<template>
  <div class="quick-access">
    <div class="quick-access-grid">
      <div 
        v-for="item in items" 
        :key="item.id"
        class="quick-access-item"
        @click="handleClick(item)"
      >
        <div class="access-icon" :style="{ background: item.iconBg }">
          <component :is="item.icon" />
        </div>
        <span class="access-label">{{ item.label }}</span>
        <span class="access-badge" v-if="item.badge">{{ item.badge }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { 
  BookOpen, 
  Clock, 
  Star, 
  ShoppingBag, 
  Wallet, 
  Ticket,
  History,
  Favorite
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const props = defineProps({
  items: {
    type: Array,
    default: () => [
      { 
        id: 'shelf', 
        label: '我的书架', 
        icon: BookOpen, 
        iconBg: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
        link: '/user?tab=shelf'
      },
      { 
        id: 'history', 
        label: '阅读历史', 
        icon: History, 
        iconBg: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
        link: '/user?tab=history'
      },
      { 
        id: 'favorite', 
        label: '我的收藏', 
        icon: Favorite, 
        iconBg: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
        link: '/user?tab=favorites'
      },
      { 
        id: 'wallet', 
        label: '充值中心', 
        icon: Wallet, 
        iconBg: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)',
        link: '/user?tab=wallet',
        badge: '优惠'
      }
    ]
  }
})

const emit = defineEmits(['click'])

const handleClick = (item) => {
  if (item.requireLogin && !userStore.isLoggedIn) {
    router.push('/login')
    return
  }
  
  if (item.link) {
    router.push(item.link)
  }
  
  emit('click', item)
}
</script>

<style scoped>
.quick-access {
  width: 100%;
  padding: var(--spacing-6) 0;
  margin-bottom: var(--spacing-6);
}

.quick-access-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--spacing-4);
  max-width: 1200px;
  margin: 0 auto;
}

.quick-access-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--spacing-3);
  padding: var(--spacing-5) var(--spacing-4);
  background: var(--color-bg-secondary);
  border-radius: var(--radius-xl);
  border: 1px solid var(--color-border-light);
  cursor: pointer;
  transition: all var(--transition-fast);
  position: relative;
}

.quick-access-item:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
  border-color: transparent;
}

.quick-access-item:active {
  transform: translateY(-2px);
}

.access-icon {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: var(--shadow-md);
  transition: all var(--transition-fast);
}

.access-icon :deep(svg) {
  width: 24px;
  height: 24px;
}

.quick-access-item:hover .access-icon {
  transform: scale(1.1) rotate(5deg);
}

.access-label {
  font-size: var(--font-size-sm);
  color: var(--color-text-primary);
  font-weight: var(--font-weight-medium);
  text-align: center;
  line-height: var(--line-height-normal);
}

.access-badge {
  position: absolute;
  top: var(--spacing-2);
  right: var(--spacing-2);
  padding: 2px 6px;
  background: var(--color-vermilion);
  color: white;
  font-size: 10px;
  font-weight: var(--font-weight-semibold);
  border-radius: var(--radius-full);
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.05);
  }
}

@media (max-width: 768px) {
  .quick-access-grid {
    grid-template-columns: repeat(4, 1fr);
    gap: var(--spacing-2);
  }

  .quick-access-item {
    padding: var(--spacing-3) var(--spacing-2);
    gap: var(--spacing-2);
  }

  .access-icon {
    width: 40px;
    height: 40px;
  }

  .access-icon :deep(svg) {
    width: 20px;
    height: 20px;
  }

  .access-label {
    font-size: 11px;
  }

  .access-badge {
    padding: 1px 4px;
    font-size: 9px;
  }
}

@media (max-width: 480px) {
  .quick-access {
    padding: var(--spacing-4) 0;
  }

  .quick-access-grid {
    grid-template-columns: repeat(4, 1fr);
  }

  .access-label {
    display: block;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    max-width: 100%;
  }
}
</style>
