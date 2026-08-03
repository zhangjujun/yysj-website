<template>
  <section class="about-stats" ref="statsRef">
    <div class="stats-container">
      <h2 class="section-title">核心数据</h2>
      <div class="stats-grid">
        <div
          v-for="stat in stats"
          :key="stat.label"
          class="stat-card"
        >
          <span class="stat-value">{{ displayValues[stat.label] || '0' }}</span>
          <span class="stat-label">{{ stat.label }}</span>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'

const stats = [
  { value: '10+', label: '年份' },
  { value: '200+', label: '作品' },
  { value: '50+', label: '客户' },
  { value: '98%', label: '好评' },
]

const displayValues = ref<Record<string, string>>({
  '年份': '0',
  '作品': '0',
  '客户': '0',
  '好评': '0',
})

let observer: IntersectionObserver | null = null
let hasAnimated = false
const statsRef = ref<HTMLElement | null>(null)

function parseNumeric(value: string): { prefix: string; num: number; suffix: string } {
  const match = value.match(/^(\D*)(\d+)(\D*)$/)
  if (!match) return { prefix: '', num: 0, suffix: value }
  return { prefix: match[1], num: parseInt(match[2], 10), suffix: match[3] }
}

function animateCountUp(stat: { value: string; label: string }) {
  const { prefix, num, suffix } = parseNumeric(stat.value)
  const duration = 2000
  const startTime = performance.now()

  function tick(currentTime: number) {
    const elapsed = currentTime - startTime
    const progress = Math.min(elapsed / duration, 1)
    // easeOutExpo
    const eased = progress === 1 ? 1 : 1 - Math.pow(2, -10 * progress)
    const current = Math.round(eased * num)
    displayValues.value[stat.label] = `${prefix}${current}${suffix}`

    if (progress < 1) {
      requestAnimationFrame(tick)
    } else {
      displayValues.value[stat.label] = stat.value
    }
  }

  requestAnimationFrame(tick)
}

function startAnimation() {
  if (hasAnimated) return
  hasAnimated = true
  stats.forEach(stat => animateCountUp(stat))
}

onMounted(() => {
  observer = new IntersectionObserver(
    (entries) => {
      entries.forEach(entry => {
        if (entry.isIntersecting) {
          startAnimation()
          observer?.disconnect()
        }
      })
    },
    { threshold: 0.3 }
  )
  if (statsRef.value) {
    observer.observe(statsRef.value)
  }
})

onUnmounted(() => {
  observer?.disconnect()
})
</script>

<style scoped>
.about-stats {
  padding: 80px 0;
  background: #fff;
}

.stats-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
}

.section-title {
  font-size: 28px;
  font-weight: 600;
  color: #0a0a0a;
  text-align: center;
  margin: 0 0 48px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.stat-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 32px 16px;
  background: #f7f7f5;
  border-radius: 12px;
  text-align: center;
}

.stat-value {
  font-size: 48px;
  font-weight: 700;
  color: #0a0a0a;
  line-height: 1;
}

.stat-label {
  font-size: 14px;
  color: #666;
  letter-spacing: 1px;
}

/* 平板端 */
@media (max-width: 1199px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
  }

  .stat-value {
    font-size: 40px;
  }
}

/* 移动端 */
@media (max-width: 767px) {
  .about-stats {
    padding: 60px 0;
  }

  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .stat-value {
    font-size: 32px;
  }

  .stat-card {
    padding: 24px 12px;
  }

  .section-title {
    font-size: 22px;
    margin-bottom: 32px;
  }
}
</style>
