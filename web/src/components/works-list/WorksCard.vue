<template>
  <router-link :to="`/works/${work.id}`" class="work-card">
    <img :src="work.coverThumb" :alt="work.title" loading="lazy" />
    <div class="work-overlay">
      <h3 class="work-title">{{ work.title }}</h3>
      <span class="work-category">{{ work.categoryLabel }}</span>
      <p v-if="work.brief" class="work-brief">{{ truncateBrief(work.brief) }}</p>
      <span class="work-cta">查看详情 →</span>
    </div>
  </router-link>
</template>

<script setup lang="ts">
import type { FeaturedWorkVO } from '@/api/home'

defineProps<{
  work: FeaturedWorkVO
}>()

function truncateBrief(brief: string): string {
  if (brief.length <= 60) return brief
  return brief.slice(0, 60) + '…'
}
</script>

<style scoped>
.work-card {
  position: relative;
  aspect-ratio: 4 / 3;
  overflow: hidden;
  border-radius: 8px;
  cursor: pointer;
  display: block;
  text-decoration: none;
}

.work-card img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease-out;
}

.work-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease-out;
  padding: 16px;
  text-align: center;
}

.work-card:hover .work-overlay {
  opacity: 1;
}

.work-card:hover img {
  transform: scale(1.03);
}

.work-title {
  color: #fff;
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 8px;
}

.work-category {
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
  margin-bottom: 8px;
}

.work-brief {
  color: rgba(255, 255, 255, 0.7);
  font-size: 13px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 8px;
}

.work-cta {
  color: #fff;
  font-size: 13px;
  font-weight: 500;
}
</style>
