<template>
  <div class="novel-cover" :class="{ 'has-image': imageUrl, 'is-horizontal': horizontal }">
    <div class="cover-wrapper">
      <img
        v-if="imageUrl && !imageError"
        :src="imageUrl"
        :alt="title"
        class="cover-image"
        loading="lazy"
        @error="handleImageError"
      />
      <img v-else :src="DEFAULT_COVER" :alt="title" class="cover-image" />
      <div
        v-if="showBadge && (price === 0 || price > 0)"
        class="cover-badge"
        :class="{ paid: price > 0 && !isPurchased }"
      >
        <span v-if="price === 0" class="badge-text">免费</span>
        <span v-else-if="isPurchased" class="badge-text">已购买</span>
        <span v-else class="badge-text">{{ price }}币</span>
      </div>

      <div v-if="price > 0 && isPurchased" class="cover-overlay purchased-overlay">
        <span class="purchased-text">已购买</span>
      </div>
      <div v-else class="cover-overlay">
        <button class="overlay-btn" @click.stop="handleClick">
          <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M5 3L19 12L5 21V3Z" fill="currentColor" />
          </svg>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
  import { ref, computed } from 'vue'
  import { useRouter } from 'vue-router'
  import { getFileUrl } from '@/utils/request'

  const router = useRouter()

  const DEFAULT_COVER = '/default-cover.jpg'

  const props = defineProps({
    src: {
      type: String,
      default: '',
    },
    title: {
      type: String,
      default: '',
    },
    price: {
      type: Number,
      default: 0,
    },
    isPurchased: {
      type: Boolean,
      default: false,
    },
    showBadge: {
      type: Boolean,
      default: true,
    },
    width: {
      type: String,
      default: '120px',
    },
    height: {
      type: String,
      default: '160px',
    },
    horizontal: {
      type: Boolean,
      default: false,
    },
    novelId: {
      type: [String, Number],
      default: '',
    },
  })

  const emit = defineEmits(['click'])

  const imageError = ref(false)

  const imageUrl = computed(() => {
    if (!props.src || imageError.value) return ''
    return getFileUrl(props.src)
  })

  const displayText = computed(() => {
    return props.title?.charAt(0)?.toUpperCase() || '书'
  })

  const placeholderStyle = computed(() => ({
    width: props.width,
    height: props.height,
  }))

  const handleImageError = () => {
    imageError.value = true
  }

  const handleClick = () => {
    emit('click')
    if (props.novelId) {
      router.push(`/novel/${props.novelId}`)
    }
  }
</script>

<style scoped>
  .novel-cover {
    position: relative;
    flex-shrink: 0;
  }

  .cover-wrapper {
    position: relative;
    width: v-bind(width);
    height: v-bind(height);
    border-radius: var(--radius-lg);
    overflow: hidden;
    box-shadow: var(--shadow-md);
    transition: all var(--transition-normal);
  }

  .novel-cover:hover .cover-wrapper {
    transform: translateY(-4px);
    box-shadow: var(--shadow-lg);
  }

  .cover-image {
    width: 100%;
    height: 100%;
    object-fit: contain;
    transition: transform var(--transition-slow);
  }

  .novel-cover:hover .cover-image {
    transform: scale(1.05);
  }

  .cover-placeholder {
    position: relative;
    width: 100%;
    height: 100%;
    background: linear-gradient(145deg, var(--color-ink) 0%, var(--color-ink-light) 100%);
    border-radius: var(--radius-lg);
    overflow: hidden;
  }

  .placeholder-pattern {
    position: absolute;
    inset: 0;
    opacity: 0.08;
    background-image:
      linear-gradient(45deg, transparent 40%, var(--color-paper) 40%, var(--color-paper) 60%, transparent 60%),
      linear-gradient(-45deg, transparent 40%, var(--color-paper) 40%, var(--color-paper) 60%, transparent 60%);
    background-size: 20px 20px;
  }

  .placeholder-content {
    position: absolute;
    inset: 0;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .placeholder-char {
    font-family: var(--font-display);
    font-size: 42px;
    font-weight: var(--font-weight-bold);
    color: var(--color-paper);
    text-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
    user-select: none;
  }

  .cover-badge {
    position: absolute;
    top: var(--spacing-2);
    left: var(--spacing-2);
    padding: 2px 8px;
    font-size: var(--font-size-xs);
    font-weight: var(--font-weight-semibold);
    color: white;
    background: var(--color-success);
    border-radius: var(--radius-sm);
    z-index: 2;
  }

  .cover-badge.paid {
    background: var(--color-vermilion);
  }

  .cover-overlay {
    position: absolute;
    inset: 0;
    background: rgba(0, 0, 0, 0.4);
    display: flex;
    align-items: center;
    justify-content: center;
    opacity: 0;
    transition: opacity var(--transition-normal);
    z-index: 3;
  }

  .cover-overlay.purchased-overlay {
    background: rgba(0, 0, 0, 0.6);
    opacity: 1;
  }

  .purchased-text {
    color: white;
    font-size: 18px;
    font-weight: bold;
    text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
  }

  .novel-cover:hover .cover-overlay {
    opacity: 1;
  }

  .overlay-btn {
    width: 48px;
    height: 48px;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.95);
    color: var(--color-ink);
    display: flex;
    align-items: center;
    justify-content: center;
    transform: scale(0.8);
    transition: all var(--transition-normal);
  }

  .overlay-btn svg {
    width: 20px;
    height: 20px;
    margin-left: 2px;
  }

  .novel-cover:hover .overlay-btn {
    transform: scale(1);
  }

  .overlay-btn:hover {
    background: white;
    transform: scale(1.1);
  }

  .novel-cover.is-horizontal .cover-wrapper {
    width: v-bind('props.horizontal ? props.height : props.width');
    height: v-bind('props.horizontal ? props.width : props.height');
  }

  .novel-cover.is-horizontal .cover-wrapper {
    width: 160px;
    height: 120px;
  }

  .novel-cover.is-horizontal .placeholder-char {
    font-size: 36px;
  }
</style>
