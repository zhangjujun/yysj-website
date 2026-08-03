<template>
  <div class="partners-grid">
    <PartnersCard
      v-for="partner in partners"
      :key="partner.id"
      :partner="partner"
    />
  </div>
</template>

<script setup lang="ts">
import type { PartnerVO } from '@/api/home'
import PartnersCard from './PartnersCard.vue'

defineProps<{
  partners: PartnerVO[]
}>()
</script>

<style scoped>
.partners-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

@media (max-width: 1199px) {
  .partners-grid {
    grid-template-columns: repeat(3, 1fr);
    gap: 16px;
  }
}

@media (max-width: 767px) {
  .partners-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }
}
</style>
