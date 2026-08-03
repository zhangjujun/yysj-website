<template>
  <section class="featured-works">
    <div class="container">
      <h2 class="section-title">精选作品</h2>
      <div v-if="works.length > 0" class="works-grid">
        <router-link
          v-for="work in works"
          :key="work.id"
          :to="`/works/${work.id}`"
          class="work-card"
        >
          <img :src="work.coverThumb" :alt="work.title" loading="lazy" />
          <div class="work-overlay">
            <h3 class="work-title">{{ work.title }}</h3>
            <span class="work-category">{{ work.categoryLabel }}</span>
            <p v-if="work.brief" class="work-brief">{{ truncateBrief(work.brief) }}</p>
          </div>
        </router-link>
      </div>
      <div v-else class="empty-state">暂无精选作品</div>
    </div>
  </section>
</template>

<script setup lang="ts">
import type { FeaturedWorkVO } from '@/api/home'

defineProps<{
  works: FeaturedWorkVO[]
}>()

function truncateBrief(brief: string): string {
  if (brief.length <= 100) return brief
  return brief.slice(0, 100) + '…'
}
</script>

<style scoped>
.featured-works {
  padding: 80px 20px;
  background: #fff;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
}

.section-title {
  font-size: 32px;
  font-weight: 700;
  text-align: center;
  margin-bottom: 48px;
  color: #333;
}

.works-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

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
  transition: transform 0.3s;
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
  transition: opacity 0.3s;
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
}

.empty-state {
  text-align: center;
  color: #999;
  font-size: 16px;
  padding: 48px 0;
}

@media (max-width: 767px) {
  .works-grid {
    grid-template-columns: 1fr;
  }
  .section-title {
    font-size: 24px;
  }
}
</style>
