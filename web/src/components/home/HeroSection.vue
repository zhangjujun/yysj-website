<template>
  <section class="hero-section" :style="{ backgroundImage: `url(${hero.image})` }">
    <div class="hero-overlay"></div>
    <div class="hero-content">
      <h1 class="hero-title">{{ hero.title }}</h1>
      <p class="hero-subtitle">{{ hero.subtitle }}</p>
      <router-link to="/works" class="hero-cta">查看作品</router-link>
    </div>
  </section>
</template>

<script setup lang="ts">
import type { HeroVO } from '@/api/home'

defineProps<{
  hero: HeroVO
}>()
</script>

<style scoped>
.hero-section {
  position: relative;
  height: 100vh;
  background-size: cover;
  background-position: center;
  display: flex;
  align-items: center;
  justify-content: center;
}

.hero-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
}

.hero-content {
  position: relative;
  z-index: 1;
  text-align: center;
  color: #fff;
}

.hero-title {
  font-size: 48px;
  font-weight: 700;
  margin-bottom: 16px;
}

.hero-subtitle {
  font-size: 24px;
  margin-bottom: 32px;
  opacity: 0.9;
}

.hero-cta {
  display: inline-block;
  padding: 12px 32px;
  background: #fff;
  color: #333;
  text-decoration: none;
  border-radius: 4px;
  font-size: 16px;
  font-weight: 500;
  transition: background 0.3s;
}

.hero-cta:hover {
  background: #f0f0f0;
}

@media (max-width: 767px) {
  .hero-title {
    font-size: 32px;
  }
  .hero-subtitle {
    font-size: 18px;
  }
}
</style>
