<template>
  <a
    :href="partner.website || 'javascript:void(0)'"
    :target="partner.website ? '_blank' : '_self'"
    class="partner-card"
    :class="{ 'no-link': !partner.website }"
  >
    <img
      :src="partner.logoUrl"
      :alt="partner.name"
      loading="lazy"
      @error="onImageError"
    />
  </a>
</template>

<script setup lang="ts">
import type { PartnerVO } from '@/api/home'

defineProps<{
  partner: PartnerVO
}>()

function onImageError(e: Event) {
  const img = e.target as HTMLImageElement
  img.src = 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 120 60"%3E%3Crect fill="%23e0e0e0" width="120" height="60"/%3E%3Ctext x="60" y="35" text-anchor="middle" fill="%23999" font-size="12"%3ELogo%3C/text%3E%3C/svg%3E'
}
</script>

<style scoped>
.partner-card {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 80px;
  padding: 12px;
  background: #fff;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  transition: box-shadow 0.3s ease, transform 0.3s ease;
}

.partner-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  transform: translateY(-2px);
}

.partner-card img {
  height: 100%;
  width: auto;
  max-width: 100%;
  object-fit: contain;
  filter: grayscale(100%);
  opacity: 0.7;
  transition: filter 0.3s ease, opacity 0.3s ease;
}

.partner-card:hover img {
  filter: grayscale(0%);
  opacity: 1;
}

.partner-card.no-link {
  cursor: default;
}

.partner-card.no-link:hover {
  transform: none;
  box-shadow: none;
}

@media (max-width: 767px) {
  .partner-card {
    height: 60px;
    padding: 8px;
  }
}
</style>
