<template>
  <div
    class="skeleton-list"
    :class="[`skeleton-${type}`]"
  >
    <template v-if="type === 'grid'">
      <div
        v-for="i in count"
        :key="i"
        class="skeleton-grid-item"
      >
        <div class="skeleton-cover el-skeleton-item">
          <el-skeleton-item
            variant="image"
            style="width: 100%; height: 100%;"
          />
        </div>
        <div class="skeleton-info">
          <el-skeleton-item
            variant="text"
            style="width: 80%; height: 20px;"
          />
          <el-skeleton-item
            variant="text"
            style="width: 50%; height: 14px; margin-top: 8px;"
          />
          <el-skeleton-item
            variant="text"
            style="width: 100%; height: 14px; margin-top: 8px;"
          />
          <el-skeleton-item
            variant="text"
            style="width: 60%; height: 14px; margin-top: 8px;"
          />
        </div>
      </div>
    </template>

    <template v-else-if="type === 'detail'">
      <div class="skeleton-detail">
        <div class="skeleton-hero">
          <div class="skeleton-cover-large el-skeleton-item">
            <el-skeleton-item
              variant="image"
              style="width: 100%; height: 100%;"
            />
          </div>
          <div class="skeleton-details">
            <el-skeleton-item
              variant="h1"
              style="width: 200px; height: 32px;"
            />
            <el-skeleton-item
              variant="text"
              style="width: 120px; height: 20px; margin-top: 16px;"
            />
            <div class="skeleton-stats">
              <el-skeleton-item
                variant="text"
                style="width: 60px; height: 16px;"
              />
              <el-skeleton-item
                variant="text"
                style="width: 60px; height: 16px;"
              />
              <el-skeleton-item
                variant="text"
                style="width: 60px; height: 16px;"
              />
            </div>
            <div class="skeleton-actions">
              <el-skeleton-item
                variant="button"
                style="width: 120px; height: 40px;"
              />
              <el-skeleton-item
                variant="button"
                style="width: 100px; height: 40px; margin-left: 12px;"
              />
            </div>
          </div>
        </div>
        <div class="skeleton-intro">
          <el-skeleton-item
            variant="h3"
            style="width: 80px; height: 24px;"
          />
          <el-skeleton-item
            variant="text"
            style="width: 100%; height: 16px; margin-top: 12px;"
          />
          <el-skeleton-item
            variant="text"
            style="width: 90%; height: 16px; margin-top: 8px;"
          />
          <el-skeleton-item
            variant="text"
            style="width: 95%; height: 16px; margin-top: 8px;"
          />
        </div>
      </div>
    </template>

    <template v-else>
      <div
        v-for="i in count"
        :key="i"
        class="skeleton-list-item"
      >
        <el-skeleton-item
          variant="image"
          style="width: 60px; height: 80px;"
        />
        <div class="skeleton-item-info">
          <el-skeleton-item
            variant="text"
            style="width: 60%; height: 18px;"
          />
          <el-skeleton-item
            variant="text"
            style="width: 40%; height: 14px; margin-top: 8px;"
          />
          <el-skeleton-item
            variant="text"
            style="width: 80%; height: 14px; margin-top: 8px;"
          />
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ElSkeletonItem } from 'element-plus'

defineProps({
  type: {
    type: String,
    default: 'list',
    validator: (val) => ['list', 'grid', 'detail'].includes(val)
  },
  count: {
    type: Number,
    default: 6
  }
})
</script>

<style scoped>
.skeleton-list {
  width: 100%;
}

.skeleton-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 24px;
}

.skeleton-grid-item {
  display: flex;
  gap: 12px;
}

.skeleton-cover {
  width: 90px;
  height: 120px;
  border-radius: var(--border-radius-lg);
  overflow: hidden;
  flex-shrink: 0;
}

.skeleton-info {
  flex: 1;
  padding-top: 8px;
}

.skeleton-detail {
  padding: 24px;
}

.skeleton-hero {
  display: flex;
  gap: 32px;
}

.skeleton-cover-large {
  width: 180px;
  height: 240px;
  border-radius: var(--border-radius-xl);
  overflow: hidden;
  flex-shrink: 0;
}

.skeleton-details {
  flex: 1;
  padding-top: 16px;
}

.skeleton-stats {
  display: flex;
  gap: 24px;
  margin-top: 24px;
}

.skeleton-actions {
  display: flex;
  margin-top: 32px;
}

.skeleton-intro {
  margin-top: 40px;
  padding: 24px;
  background: var(--bg-secondary);
  border-radius: var(--border-radius-lg);
}

.skeleton-list-item {
  display: flex;
  gap: 16px;
  padding: 16px 0;
  border-bottom: 1px solid var(--border-light);
}

.skeleton-item-info {
  flex: 1;
}
</style>
