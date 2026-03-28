<template>
  <div class="stats-section">
    <div class="stats-container">
      <div class="stats-item" v-for="stat in stats" :key="stat.id">
        <div class="stats-icon" :style="{ color: stat.iconColor }">
          <component :is="stat.icon" />
        </div>
        <div class="stats-content">
          <div class="stats-value">
            <CountUp :value="stat.value" :suffix="stat.suffix" />
          </div>
          <div class="stats-label">{{ stat.label }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Book, User, Star, Update } from '@element-plus/icons-vue'

const stats = ref([
  { 
    id: 'novels', 
    label: '连载小说', 
    value: 100000, 
    suffix: '+',
    icon: Book,
    iconColor: '#667eea'
  },
  { 
    id: 'authors', 
    label: '入驻作者', 
    value: 50000, 
    suffix: '+',
    icon: User,
    iconColor: '#f093fb'
  },
  { 
    id: 'rating', 
    label: '好评率', 
    value: 98, 
    suffix: '%',
    icon: Star,
    iconColor: '#fa709a'
  },
  { 
    id: 'updates', 
    label: '24H 更新', 
    value: 2000, 
    suffix: '+',
    icon: Update,
    iconColor: '#4facfe'
  }
])
</script>

<script>
import { defineComponent, h } from 'vue'

const CountUp = defineComponent({
  props: {
    value: {
      type: Number,
      required: true
    },
    suffix: {
      type: String,
      default: ''
    }
  },
  setup(props) {
    const formatNumber = (num) => {
      if (num >= 10000) {
        return (num / 10000).toFixed(1) + '万'
      }
      return num.toString()
    }

    return () => h('span', formatNumber(props.value) + props.suffix)
  }
})
</script>

<style scoped>
.stats-section {
  width: 100%;
  padding: var(--spacing-10) 0;
  margin: var(--spacing-8) auto;
  background: linear-gradient(135deg, var(--color-bg-tertiary) 0%, var(--color-bg-secondary) 100%);
  border-radius: var(--radius-xl);
  border: 1px solid var(--color-border-light);
}

.stats-container {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--spacing-6);
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 var(--spacing-4);
}

.stats-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-4);
  padding: var(--spacing-5);
  background: var(--color-bg-secondary);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  transition: all var(--transition-fast);
}

.stats-item:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
}

.stats-icon {
  width: 48px;
  height: 48px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-bg-tertiary);
  border-radius: var(--radius);
}

.stats-icon :deep(svg) {
  width: 24px;
  height: 24px;
}

.stats-content {
  flex: 1;
}

.stats-value {
  font-size: var(--font-size-2xl);
  font-weight: var(--font-weight-bold);
  color: var(--color-ink);
  margin-bottom: 2px;
  line-height: var(--line-height-tight);
}

.stats-label {
  font-size: var(--font-size-sm);
  color: var(--color-text-tertiary);
}

@media (max-width: 768px) {
  .stats-section {
    padding: var(--spacing-6) 0;
    margin: var(--spacing-4) auto;
  }

  .stats-container {
    grid-template-columns: repeat(2, 1fr);
    gap: var(--spacing-3);
  }

  .stats-item {
    padding: var(--spacing-3);
    gap: var(--spacing-2);
  }

  .stats-icon {
    width: 40px;
    height: 40px;
  }

  .stats-icon :deep(svg) {
    width: 20px;
    height: 20px;
  }

  .stats-value {
    font-size: var(--font-size-lg);
  }

  .stats-label {
    font-size: 11px;
  }
}

@media (max-width: 480px) {
  .stats-container {
    grid-template-columns: repeat(2, 1fr);
  }

  .stats-item {
    flex-direction: column;
    text-align: center;
    padding: var(--spacing-4);
  }

  .stats-icon {
    margin-bottom: var(--spacing-1);
  }
}
</style>
