<template>
  <section class="work-related">
    <div class="container">
      <h2 class="section-title">相关推荐</h2>
      <div class="related-grid">
        <router-link
          v-for="work in works"
          :key="work.id"
          :to="`/works/${work.id}`"
          class="related-card"
        >
          <img :src="work.coverThumb" :alt="work.title" loading="lazy" />
          <div class="card-overlay">
            <h3 class="card-title">{{ work.title }}</h3>
            <span class="card-category">{{ work.categoryLabel }}</span>
          </div>
        </router-link>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import type { WorkRelatedVO } from '@/api/work-detail'

defineProps<{
  works: WorkRelatedVO[]
}>()
</script>

<style scoped>
.work-related {
  padding: 60px 20px;
  background: #fff;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
}

.section-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin-bottom: 24px;
}

.related-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.related-card {
  position: relative;
  aspect-ratio: 4/3;
  overflow: hidden;
  border-radius: 8px;
  display: block;
  text-decoration: none;
}

.related-card img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.related-card:hover img {
  transform: scale(1.03);
}

.card-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
  padding: 16px;
  text-align: center;
}

.related-card:hover .card-overlay {
  opacity: 1;
}

.card-title {
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 8px;
}

.card-category {
  color: rgba(255, 255, 255, 0.8);
  font-size: 13px;
}

@media (max-width: 767px) {
  .related-grid {
    grid-template-columns: 1fr;
  }
}
</style>
