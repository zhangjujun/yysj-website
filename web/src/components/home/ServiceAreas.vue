<template>
  <section class="service-areas">
    <div class="container">
      <h2 class="section-title">服务领域</h2>
      <div class="services-grid">
        <div
          v-for="(service, index) in services"
          :key="service.name"
          ref="serviceRefs"
          class="service-card"
          :style="{ opacity: visibleItems[index] ? 1 : 0, transform: visibleItems[index] ? 'translateY(0)' : 'translateY(20px)' }"
        >
          <div class="service-icon">{{ service.icon }}</div>
          <h3 class="service-name">{{ service.name }}</h3>
          <p class="service-desc">{{ service.desc }}</p>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'

const services = [
  { name: '画册设计', icon: '📖', desc: '为企业量身打造品牌形象画册，提升品牌价值与市场竞争力。' },
  { name: '品牌视觉', icon: '🎨', desc: '从Logo到整套VI系统，构建统一且有记忆点的品牌形象。' },
  { name: '易拉宝设计', icon: '📜', desc: '活动展会物料设计，精准传达信息，吸引目标受众。' }
]

const serviceRefs = ref<HTMLElement[]>([])
const visibleItems = ref<boolean[]>([false, false, false])
let observer: IntersectionObserver | null = null

onMounted(() => {
  observer = new IntersectionObserver(
    (entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          const index = serviceRefs.value.indexOf(entry.target as HTMLElement)
          if (index !== -1) {
            setTimeout(() => {
              visibleItems.value[index] = true
            }, index * 100)
            observer?.unobserve(entry.target)
          }
        }
      })
    },
    { threshold: 0.2 }
  )

  serviceRefs.value.forEach((el) => {
    if (el) observer?.observe(el)
  })
})

onUnmounted(() => {
  observer?.disconnect()
})
</script>

<style scoped>
.service-areas {
  padding: 80px 20px;
  background: #fafafa;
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

.services-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 32px;
}

.service-card {
  background: #fff;
  border-radius: 12px;
  padding: 32px;
  text-align: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: opacity 0.5s ease, transform 0.5s ease;
}

.service-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.service-name {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 12px;
  color: #333;
}

.service-desc {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

@media (max-width: 767px) {
  .services-grid {
    grid-template-columns: 1fr;
  }
  .section-title {
    font-size: 24px;
  }
}
</style>
