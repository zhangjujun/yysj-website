<template>
  <section class="about-hero">
    <div class="hero-container">
      <!-- 左侧：公司实景图 -->
      <div class="hero-image-wrapper">
        <img
          v-if="heroImage"
          :src="heroImage"
          alt="公司实景"
          class="hero-image"
        />
        <div v-else class="hero-image-placeholder">
          <span class="placeholder-text">公司图片</span>
        </div>
      </div>

      <!-- 右侧：公司介绍 -->
      <div class="hero-content">
        <h2 class="section-label">关于我们</h2>
        <h1 class="company-name">{{ companyName }}</h1>
        <p class="company-intro">{{ intro }}</p>
        <router-link to="/works" class="cta-button">
          了解作品
          <span class="cta-arrow">→</span>
        </router-link>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
defineProps<{
  companyName: string
  intro: string
  heroImage?: string
}>()
</script>

<style scoped>
.about-hero {
  padding: 60px 0 80px;
}

.hero-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  display: grid;
  grid-template-columns: 5fr 7fr;
  gap: 64px;
  align-items: center;
}

.hero-image-wrapper {
  border-radius: 12px;
  overflow: hidden;
  aspect-ratio: 4 / 3;
}

.hero-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.hero-image-placeholder {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #f0f0f0 0%, #e0e0e0 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.placeholder-text {
  color: #999;
  font-size: 16px;
}

.hero-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.section-label {
  font-size: 14px;
  font-weight: 500;
  color: #c9a961;
  letter-spacing: 2px;
  text-transform: uppercase;
}

.company-name {
  font-size: 36px;
  font-weight: 700;
  color: #0a0a0a;
  line-height: 1.3;
  margin: 0;
}

.company-intro {
  font-size: 16px;
  line-height: 1.8;
  color: #333;
  margin: 0;
}

.cta-button {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  margin-top: 8px;
  padding: 12px 24px;
  background: #0a0a0a;
  color: #fff;
  font-size: 14px;
  font-weight: 500;
  border-radius: 4px;
  text-decoration: none;
  width: fit-content;
  transition: background 0.2s ease;
}

.cta-button:hover {
  background: #333;
}

.cta-arrow {
  transition: transform 0.2s ease;
}

.cta-button:hover .cta-arrow {
  transform: translateX(4px);
}

/* 平板端 */
@media (max-width: 1199px) {
  .hero-container {
    gap: 40px;
  }

  .company-name {
    font-size: 28px;
  }
}

/* 移动端 */
@media (max-width: 767px) {
  .about-hero {
    padding: 40px 0 60px;
  }

  .hero-container {
    grid-template-columns: 1fr;
    gap: 32px;
  }

  .hero-image-wrapper {
    aspect-ratio: 16 / 9;
  }

  .company-name {
    font-size: 24px;
  }

  .company-intro {
    font-size: 15px;
  }
}
</style>
