<template>
  <section class="partners-area">
    <div class="container">
      <h2 class="section-title">合作伙伴</h2>
      <div class="logo-scroll-wrapper">
        <div class="logo-track">
          <a
            v-for="partner in doubledPartners"
            :key="partner.id"
            :href="partner.website || 'javascript:void(0)'"
            :target="partner.website ? '_blank' : '_self'"
            class="logo-item"
          >
            <img :src="partner.logoUrl" :alt="partner.name" loading="lazy" />
          </a>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { PartnerVO } from '@/api/home'

const props = defineProps<{
  partners: PartnerVO[]
}>()

const doubledPartners = computed(() => [...props.partners, ...props.partners])
</script>

<style scoped>
.partners-area {
  padding: 60px 20px;
  background: #fff;
  overflow: hidden;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
}

.section-title {
  font-size: 32px;
  font-weight: 700;
  text-align: center;
  margin-bottom: 40px;
  color: #333;
}

.logo-scroll-wrapper {
  overflow: hidden;
  mask-image: linear-gradient(to right, transparent, black 10%, black 90%, transparent);
  -webkit-mask-image: linear-gradient(to right, transparent, black 10%, black 90%, transparent);
}

.logo-track {
  display: flex;
  gap: 48px;
  animation: scroll 30s linear infinite;
  width: max-content;
}

.logo-item {
  flex-shrink: 0;
  height: 60px;
  display: flex;
  align-items: center;
}

.logo-item img {
  height: 100%;
  width: auto;
  filter: grayscale(100%);
  opacity: 0.7;
  transition: filter 0.3s, opacity 0.3s;
}

.logo-item:hover img {
  filter: grayscale(0%);
  opacity: 1;
}

@keyframes scroll {
  0% { transform: translateX(0); }
  100% { transform: translateX(-50%); }
}

@media (max-width: 767px) {
  .section-title {
    font-size: 24px;
  }
  .logo-item {
    height: 40px;
  }
}
</style>
