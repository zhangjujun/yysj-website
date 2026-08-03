<template>
  <div class="partners-view">
    <NavBar />
    <main class="partners-container">
      <h1 class="page-title">合作伙伴</h1>

      <!-- 骨架屏：首次加载 -->
      <PartnersSkeleton v-if="loading" />

      <!-- 错误状态 -->
      <PartnersError v-else-if="error" :message="error" @retry="loadPartners" />

      <!-- 空状态 -->
      <PartnersEmpty v-else-if="partners.length === 0" />

      <!-- 合作伙伴网格 -->
      <template v-else>
        <PartnersGrid :partners="partners" />
      </template>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import NavBar from '@/components/NavBar.vue'
import PartnersGrid from '@/components/partners-list/PartnersGrid.vue'
import PartnersSkeleton from '@/components/partners-list/PartnersSkeleton.vue'
import PartnersEmpty from '@/components/partners-list/PartnersEmpty.vue'
import PartnersError from '@/components/partners-list/PartnersError.vue'
import { getPartners } from '@/api/partners'
import type { PartnerVO } from '@/api/home'
import { useSeoMeta } from '@/composables/useSeoMeta'

const partners = ref<PartnerVO[]>([])
const loading = ref(true)
const error = ref<string | null>(null)

async function loadPartners() {
  loading.value = true
  error.value = null

  try {
    const res = await getPartners()
    if (res.data.code === 0) {
      partners.value = res.data.data
    } else {
      error.value = '合作伙伴加载失败'
    }
  } catch {
    error.value = '合作伙伴加载失败，请检查网络'
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadPartners()
})

// SEO meta
useSeoMeta({
  title: '合作伙伴',
  description: '展示印象品牌过往服务合作伙伴',
  keywords: '合作伙伴,品牌设计,客户',
  canonicalUrl: 'https://www.yysj.com/partners',
})
</script>

<style scoped>
.partners-view {
  min-height: 100vh;
}

.partners-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 80px 24px 60px;
}

.page-title {
  font-size: 32px;
  font-weight: 700;
  color: #333;
  margin-bottom: 32px;
  text-align: center;
}
</style>
