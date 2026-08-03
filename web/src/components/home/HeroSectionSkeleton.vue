<template>
  <section class="hero-skeleton">
    <div class="skeleton-overlay"></div>
    <div class="skeleton-content">
      <div class="skeleton-title"></div>
      <div class="skeleton-subtitle"></div>
      <div class="skeleton-cta"></div>
    </div>
  </section>
</template>

<style scoped>
.hero-skeleton {
  position: relative;
  height: 100vh;
  background: #1a1a1a;
  display: flex;
  align-items: center;
  justify-content: center;
}

.skeleton-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
}

.skeleton-content {
  position: relative;
  z-index: 1;
  text-align: center;
  width: 400px;
}

.skeleton-title,
.skeleton-subtitle,
.skeleton-cta {
  background: linear-gradient(90deg, #333 25%, #444 50%, #333 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 4px;
  margin: 0 auto 16px;
}

.skeleton-title {
  height: 48px;
  width: 80%;
}

.skeleton-subtitle {
  height: 24px;
  width: 60%;
}

.skeleton-cta {
  height: 44px;
  width: 120px;
  margin-top: 24px;
}

@keyframes shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}
</style>
