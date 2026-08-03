<template>
  <div class="partners-skeleton">
    <div v-for="i in count" :key="i" class="skeleton-card"></div>
  </div>
</template>

<script setup lang="ts">
withDefaults(
  defineProps<{
    count?: number
  }>(),
  { count: 8 }
)
</script>

<style scoped>
.partners-skeleton {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.skeleton-card {
  height: 80px;
  background: linear-gradient(90deg, #e0e0e0 25%, #f0f0f0 50%, #e0e0e0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 8px;
}

@keyframes shimmer {
  0% {
    background-position: 200% 0;
  }
  100% {
    background-position: -200% 0;
  }
}

@media (max-width: 1199px) {
  .partners-skeleton {
    grid-template-columns: repeat(3, 1fr);
    gap: 16px;
  }
}

@media (max-width: 767px) {
  .partners-skeleton {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .skeleton-card {
    height: 60px;
  }
}
</style>
