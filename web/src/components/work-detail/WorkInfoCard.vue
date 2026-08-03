<template>
  <section class="work-info-card">
    <div class="container">
      <div class="info-header">
        <h1 class="work-title">{{ work.title }}</h1>
        <span class="category-tag">{{ work.categoryLabel }}</span>
      </div>
      <div class="work-meta">
        <span class="meta-item">发布于 {{ work.publishTime }}</span>
        <span class="meta-divider">|</span>
        <span class="meta-item">{{ work.viewCount }} 次浏览</span>
      </div>
      <div v-if="work.description" class="work-description">
        <p>{{ work.description }}</p>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import type { WorkDetailVO } from '@/api/work-detail'

defineProps<{
  work: WorkDetailVO
}>()
</script>

<style scoped>
.work-info-card {
  padding: 40px 20px;
  background: #fff;
}

.container {
  max-width: 800px;
  margin: 0 auto;
}

.info-header {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
  margin-bottom: 16px;
}

.work-title {
  font-size: 32px;
  font-weight: 700;
  color: #333;
  margin: 0;
}

.category-tag {
  display: inline-block;
  padding: 4px 12px;
  background: #f0f0f0;
  color: #666;
  border-radius: 4px;
  font-size: 13px;
}

.work-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #999;
  font-size: 14px;
  margin-bottom: 24px;
}

.meta-divider {
  color: #ddd;
}

.work-description {
  font-size: 15px;
  color: #555;
  line-height: 1.8;
  white-space: pre-wrap;
}

@media (max-width: 767px) {
  .work-title {
    font-size: 24px;
  }
  .info-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
}
</style>
