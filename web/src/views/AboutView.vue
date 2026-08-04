<template>
  <div class="about-view">
    <NavBar />
    <main class="about-container">
      <!-- 骨架屏：首次加载 -->
      <AboutSkeleton v-if="loading" />

      <!-- 错误状态 -->
      <AboutError v-else-if="error" :message="error" @retry="loadAbout" />

      <!-- 公司信息内容 -->
      <template v-else-if="about">
        <AboutHero
          :company-name="about.companyName"
          :intro="about.intro"
          :hero-image="about.heroImage"
        />

        <AboutStats />

        <AboutTeam :members="teamMembers" />

        <AboutContact
          :phone="about.phone"
          :email="about.email"
          :address="about.address"
        />
      </template>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import NavBar from '@/components/NavBar.vue'
import AboutHero from '@/components/about/AboutHero.vue'
import AboutStats from '@/components/about/AboutStats.vue'
import AboutTeam from '@/components/about/AboutTeam.vue'
import AboutContact from '@/components/about/AboutContact.vue'
import AboutSkeleton from '@/components/about/AboutSkeleton.vue'
import AboutError from '@/components/about/AboutError.vue'
import { getAbout } from '@/api/about'
import type { AboutVO } from '@/api/about'
import { getTeamMembers } from '@/api/team-member'
import type { SiteTeamMemberVO } from '@/api/team-member'
import { useSeoMeta } from '@/composables/useSeoMeta'

const about = ref<AboutVO | null>(null)
const teamMembers = ref<SiteTeamMemberVO[]>([])
const loading = ref(true)
const error = ref<string | null>(null)

async function loadAbout() {
  loading.value = true
  error.value = null

  try {
    const [aboutRes, membersRes] = await Promise.all([getAbout(), getTeamMembers()])

    if (aboutRes.data.code === 0) {
      about.value = aboutRes.data.data
    } else {
      error.value = '公司信息加载失败'
      loading.value = false
      return
    }

    if (membersRes.data.code === 0 && membersRes.data.data) {
      teamMembers.value = membersRes.data.data
    }
  } catch {
    error.value = '公司信息加载失败，请检查网络'
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadAbout()
})

// SEO meta
useSeoMeta({
  title: '公司介绍',
  description: '了解印象品牌的公司历史、团队实力与服务理念',
  keywords: '公司介绍,品牌设计,关于我们',
  canonicalUrl: 'https://www.yysj.com/about',
})
</script>

<style scoped>
.about-view {
  min-height: 100vh;
}

.about-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px 60px;
}
</style>
