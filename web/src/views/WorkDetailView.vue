<template>
  <div class="work-detail-view">
    <NavBar />
    <main v-if="!loading && !error">
      <article v-if="detail">
        <WorkCover v-if="detail" :coverImage="detail.coverImage" :coverImageMedium="detail.coverImageMedium" />
        <WorkInfoCard v-if="detail" :work="detail" />
        <WorkImageGallery v-if="detail && detail.images?.length > 0" :images="detail.images" />
      </article>
      <WorkRelated v-if="related.length > 0" :works="related" />
    </main>
    <div v-if="loading" class="skeleton-wrapper">
      <div class="skeleton-cover"></div>
      <div class="skeleton-info">
        <div class="skeleton-title"></div>
        <div class="skeleton-meta"></div>
        <div class="skeleton-desc"></div>
      </div>
    </div>
    <div v-if="error" class="error-tip">{{ error }}</div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import NavBar from '@/components/NavBar.vue'
import WorkCover from '@/components/work-detail/WorkCover.vue'
import WorkInfoCard from '@/components/work-detail/WorkInfoCard.vue'
import WorkImageGallery from '@/components/work-detail/WorkImageGallery.vue'
import WorkRelated from '@/components/work-detail/WorkRelated.vue'
import { getWorkDetail, getWorkRelated } from '@/api/work-detail'
import type { WorkDetailVO, WorkRelatedVO } from '@/api/work-detail'
import { useSeoMeta } from '@/composables/useSeoMeta'

const route = useRoute()
const detail = ref<WorkDetailVO | null>(null)
const related = ref<WorkRelatedVO[]>([])
const loading = ref(true)
const error = ref<string | null>(null)

onMounted(async () => {
  const id = Number(route.params.id)
  try {
    const [detailRes, relatedRes] = await Promise.all([
      getWorkDetail(id),
      getWorkRelated(id)
    ])
    if (detailRes.data.code === 0) {
      detail.value = detailRes.data.data
    } else {
      error.value = '作品不存在或已下架'
    }
    if (relatedRes.data.code === 0) {
      related.value = relatedRes.data.data || []
    }
  } catch {
    error.value = '作品不存在或已下架'
  } finally {
    loading.value = false
  }
})

// SEO meta
watch(detail, (work) => {
  if (work) {
    const workUrl = `https://www.yysj.com/works/${work.id}`
    const description = work.brief || work.description || work.title
    const ogImage = work.coverImageMedium || work.coverImage

    // JSON-LD: ItemList + BreadcrumbList
    const jsonLd = {
      '@context': 'https://schema.org',
      '@graph': [
        {
          '@type': 'BreadcrumbList',
          '@id': `${workUrl}/#breadcrumb`,
          itemListElement: [
            {
              '@type': 'ListItem',
              position: 1,
              name: '首页',
              item: 'https://www.yysj.com/',
            },
            {
              '@type': 'ListItem',
              position: 2,
              name: '作品',
              item: 'https://www.yysj.com/works',
            },
            {
              '@type': 'ListItem',
              position: 3,
              name: work.title,
              item: workUrl,
            },
          ],
        },
        {
          '@type': 'ItemList',
          '@id': `${workUrl}/#itemlist`,
          name: `${work.categoryLabel}作品列表`,
          itemListElement: {
            '@type': 'ListItem',
            position: 1,
            url: workUrl,
            name: work.title,
          },
        },
      ],
    }

    useSeoMeta({
      title: work.title,
      description,
      keywords: work.categoryLabel,
      canonicalUrl: workUrl,
      ogImage,
      ogType: 'article',
      jsonLd,
    })
  }
}, { immediate: true })
</script>

<style scoped>
.work-detail-view {
  min-height: 100vh;
}

.skeleton-wrapper {
  padding: 40px 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.skeleton-cover {
  width: 100%;
  aspect-ratio: 16/9;
  background: linear-gradient(90deg, #e0e0e0 25%, #f0f0f0 50%, #e0e0e0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 8px;
  margin-bottom: 32px;
}

.skeleton-info {
  max-width: 800px;
}

.skeleton-title,
.skeleton-meta,
.skeleton-desc {
  background: linear-gradient(90deg, #e0e0e0 25%, #f0f0f0 50%, #e0e0e0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 4px;
  margin-bottom: 16px;
}

.skeleton-title {
  height: 36px;
  width: 60%;
}

.skeleton-meta {
  height: 20px;
  width: 40%;
}

.skeleton-desc {
  height: 80px;
  width: 100%;
}

@keyframes shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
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
