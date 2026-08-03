<template>
  <div id="app">
    <NavBar :brand-name="brandName" :menu-items="menuItems" />
    <main class="main-content">
      <router-view />
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import NavBar from '@/components/NavBar.vue'
import type { NavigationItem } from '@/components/NavBar.vue'
import http from '@/utils/http'

const brandName = ref('印象品牌')
const menuItems = ref<NavigationItem[]>([
  { label: '首页', route: '/' },
  { label: '公司介绍', route: '/about' },
  { label: '优秀作品', route: '/works' },
  { label: '合作伙伴', route: '/partners' },
  { label: '联系我们', route: '/contact-us' }
])

interface SiteCompanyVO {
  companyName: string
  phone: string
  email: string
  address: string
}

onMounted(async () => {
  try {
    const res = await http.get<SiteCompanyVO>('/v1/site/company') as unknown as { code: number; data: SiteCompanyVO }
    if (res.code === 0 && res.data) {
      brandName.value = res.data.companyName
    }
  } catch {
    // use default brand name
  }
})
</script>

<style scoped>
.main-content {
  padding-top: 60px;
}
</style>
