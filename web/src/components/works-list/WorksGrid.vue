<template>
  <div class="works-grid">
    <WorksCard v-for="work in works" :key="work.id" :work="work" />
  </div>
</template>

<script setup lang="ts">
import type { FeaturedWorkVO } from '@/api/home'
import WorksCard from './WorksCard.vue'

defineProps<{
  works: FeaturedWorkVO[]
}>()
</script>

<style scoped>
.works-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

@media (max-width: 991px) {
  .works-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
  }
}

@media (max-width: 767px) {
  .works-grid {
    grid-template-columns: 1fr;
    gap: 12px;
  }
}
</style>
