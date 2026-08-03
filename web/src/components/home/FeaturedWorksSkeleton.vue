<template>
  <section class="featured-works-skeleton">
    <div class="container">
      <h2 class="section-title">精选作品</h2>
      <div class="works-grid">
        <div v-for="n in 6" :key="n" class="work-skeleton-card">
          <div class="skeleton-img"></div>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.featured-works-skeleton {
  padding: 80px 20px;
  background: #f5f5f5;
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

.work-skeleton-card {
  aspect-ratio: 4 / 3;
  border-radius: 8px;
  overflow: hidden;
}

.skeleton-img {
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, #e0e0e0 25%, #f0f0f0 50%, #e0e0e0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}

@keyframes shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

@media (max-width: 767px) {
  .works-grid {
    grid-template-columns: 1fr;
  }
}
</style>
