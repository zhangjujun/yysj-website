<template>
  <div class="about-skeleton">
    <!-- Hero 区骨架 -->
    <div class="skeleton-hero">
      <div class="skeleton-image skeleton-pulse"></div>
      <div class="skeleton-content">
        <div class="skeleton-label skeleton-pulse"></div>
        <div class="skeleton-title skeleton-pulse"></div>
        <div class="skeleton-text skeleton-pulse"></div>
        <div class="skeleton-text skeleton-pulse short"></div>
        <div class="skeleton-button skeleton-pulse"></div>
      </div>
    </div>

    <!-- Stats 区骨架 -->
    <div class="skeleton-stats">
      <div v-for="i in 4" :key="i" class="skeleton-stat-card skeleton-pulse"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
withDefaults(
  defineProps<{
    count?: number
  }>(),
  { count: 4 }
)
</script>

<style scoped>
.about-skeleton {
  max-width: 1200px;
  margin: 0 auto;
  padding: 80px 24px 60px;
}

.skeleton-hero {
  display: grid;
  grid-template-columns: 5fr 7fr;
  gap: 64px;
  margin-bottom: 80px;
}

.skeleton-image {
  aspect-ratio: 4 / 3;
  border-radius: 12px;
}

.skeleton-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
  justify-content: center;
}

.skeleton-label {
  width: 80px;
  height: 14px;
  border-radius: 4px;
}

.skeleton-title {
  width: 240px;
  height: 36px;
  border-radius: 4px;
}

.skeleton-text {
  width: 100%;
  height: 16px;
  border-radius: 4px;
}

.skeleton-text.short {
  width: 60%;
}

.skeleton-button {
  width: 120px;
  height: 40px;
  border-radius: 4px;
  margin-top: 8px;
}

.skeleton-pulse {
  background: linear-gradient(90deg, #e8e8e8 25%, #f5f5f5 50%, #e8e8e8 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}

.skeleton-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.skeleton-stat-card {
  height: 120px;
  border-radius: 12px;
}

@keyframes shimmer {
  0% {
    background-position: 200% 0;
  }
  100% {
    background-position: -200% 0;
  }
}

/* 平板端 */
@media (max-width: 1199px) {
  .skeleton-hero {
    grid-template-columns: 5fr 7fr;
    gap: 40px;
  }

  .skeleton-stats {
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
  }
}

/* 移动端 */
@media (max-width: 767px) {
  .about-skeleton {
    padding: 40px 24px 40px;
  }

  .skeleton-hero {
    grid-template-columns: 1fr;
    gap: 24px;
  }

  .skeleton-image {
    aspect-ratio: 16 / 9;
  }

  .skeleton-stats {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }
}
</style>
