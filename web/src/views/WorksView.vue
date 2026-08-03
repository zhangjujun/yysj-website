<template>
  <div class="works-view">
    <NavBar />
    <main class="works-container">
      <h1 class="page-title">优秀作品</h1>
      <WorksTabs v-model="category" />

      <!-- 骨架屏：首次加载 -->
      <WorksSkeleton v-if="loading" />

      <!-- 错误状态 -->
      <WorksError v-else-if="error" :message="error" @retry="loadWorks" />

      <!-- 空状态 -->
      <WorksEmpty v-else-if="works.length === 0" />

      <!-- 作品网格 -->
      <template v-else>
        <WorksGrid :works="works" />
        <WorksLoadingMore v-if="loadingMore" />
        <div v-else-if="!hasMore" class="works-end">没有更多作品了</div>
      </template>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import NavBar from '@/components/NavBar.vue'
import WorksTabs from '@/components/works-list/WorksTabs.vue'
import WorksGrid from '@/components/works-list/WorksGrid.vue'
import WorksSkeleton from '@/components/works-list/WorksSkeleton.vue'
import WorksEmpty from '@/components/works-list/WorksEmpty.vue'
import WorksLoadingMore from '@/components/works-list/WorksLoadingMore.vue'
import WorksError from '@/components/works-list/WorksError.vue'
import { getWorksList } from '@/api/works'
import type { FeaturedWorkVO } from '@/api/home'
import { useSeoMeta } from '@/composables/useSeoMeta'

const route = useRoute()
const router = useRouter()

const works = ref<FeaturedWorkVO[]>([])
const loading = ref(true)
const loadingMore = ref(false)
const pageNum = ref(1)
const hasMore = ref(true)
const category = ref('')
const error = ref<string | null>(null)

// Intersection Observer for infinite scroll
let sentinel: HTMLElement | null = null
let observer: IntersectionObserver | null = null

function setupObserver() {
  if (observer) observer.disconnect()
  sentinel = document.querySelector('.works-end') || document.querySelector('.works-container')
  if (!sentinel) return

  observer = new IntersectionObserver(
    (entries) => {
      if (entries[0].isIntersecting && hasMore.value && !loading.value && !loadingMore.value) {
        pageNum.value++
        loadWorks(true)
      }
    },
    { rootMargin: '200px' }
  )
  observer.observe(sentinel)
}

async function loadWorks(isLoadMore = false) {
  if (!isLoadMore) {
    loading.value = true
    error.value = null
  } else {
    loadingMore.value = true
  }

  try {
    const res = await getWorksList({
      category: category.value || undefined,
      pageNum: pageNum.value,
      pageSize: 12,
    })
    if (res.data.code === 0) {
      const data = res.data.data
      if (pageNum.value === 1) {
        works.value = data.list
      } else {
        works.value.push(...data.list)
      }
      hasMore.value = data.hasMore
      if (hasMore.value) {
        // Reobserve new sentinel after DOM update
        setTimeout(setupObserver, 100)
      }
    } else {
      error.value = '作品加载失败'
    }
  } catch {
    error.value = '作品加载失败，请检查网络'
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

function onCategoryChange(val: string) {
  router.replace({ query: val ? { category: val } : {} })
}

watch(category, (val) => {
  pageNum.value = 1
  works.value = []
  hasMore.value = true
  loadWorks()
  onCategoryChange(val)
})

onMounted(() => {
  // Restore category from URL
  const urlCategory = (route.query.category as string) || ''
  category.value = urlCategory

  loadWorks().then(() => {
    setTimeout(setupObserver, 100)
  })
})

onUnmounted(() => {
  if (observer) observer.disconnect()
})

// SEO meta
useSeoMeta({
  title: '优秀作品',
  description: '展示印象品牌画册设计、易拉宝设计作品',
  keywords: '画册设计,易拉宝设计,品牌设计,作品展示',
  canonicalUrl: 'https://www.yysj.com/works',
})
</script>

<style scoped>
.works-view {
  min-height: 100vh;
}

.works-container {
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

.works-end {
  text-align: center;
  padding: 24px 0;
  font-size: 14px;
  color: #999;
}
</style>
