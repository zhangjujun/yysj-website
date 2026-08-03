<template>
  <div class="home-view">
    <NavBar />
    <main>
      <HeroSection v-if="!loading && !error" :hero="homeData.hero" />
      <HeroSectionSkeleton v-else-if="loading" />
      <FeaturedWorks
        v-if="!loading && !error"
        :works="homeData.featuredWorks"
      />
      <FeaturedWorksSkeleton v-else-if="loading" />
      <ServiceAreas />
      <PartnersArea
        v-if="!loading && !error && homeData.partners.length > 0"
        :partners="homeData.partners"
      />
      <SiteFooter />
    </main>
    <div v-if="error" class="error-tip">{{ error }}</div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import NavBar from '@/components/NavBar.vue'
import HeroSection from '@/components/home/HeroSection.vue'
import HeroSectionSkeleton from '@/components/home/HeroSectionSkeleton.vue'
import FeaturedWorks from '@/components/home/FeaturedWorks.vue'
import FeaturedWorksSkeleton from '@/components/home/FeaturedWorksSkeleton.vue'
import ServiceAreas from '@/components/home/ServiceAreas.vue'
import PartnersArea from '@/components/home/PartnersArea.vue'
import SiteFooter from '@/components/home/SiteFooter.vue'
import { getHomeData } from '@/api/home'
import type { SiteHomeVO } from '@/api/home'

const homeData = ref<SiteHomeVO>({
  hero: { title: '', subtitle: '', image: '' },
  featuredWorks: [],
  partners: []
})
const loading = ref(true)
const error = ref<string | null>(null)

onMounted(async () => {
  try {
    const res = await getHomeData()
    if (res.data.code === 0) {
      homeData.value = res.data.data
    } else {
      error.value = '首页加载失败，请刷新重试'
    }
  } catch {
    error.value = '首页加载失败，请刷新重试'
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.home-view {
  min-height: 100vh;
}

.error-tip {
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background: rgba(0, 0, 0, 0.8);
  color: #fff;
  padding: 16px 24px;
  border-radius: 8px;
  font-size: 14px;
  z-index: 9999;
}
</style>
