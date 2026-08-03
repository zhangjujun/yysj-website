<template>
  <section class="work-image-gallery">
    <div class="container">
      <h2 class="section-title">详情图组</h2>
      <div class="images-grid">
        <div
          v-for="(image, index) in images"
          :key="image.id"
          class="image-item"
          @click="openPreview(index)"
        >
          <img :src="image.imageThumb" :alt="`详情图 ${index + 1}`" loading="lazy" />
        </div>
      </div>
    </div>
    <el-image
      v-if="previewVisible"
      :src="previewUrl"
      :preview-src-list="previewList"
      :initial-index="previewIndex"
      fit="contain"
      class="preview-image"
      @close="closePreview"
    />
  </section>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { ElImage } from 'element-plus'
import type { WorkImageVO } from '@/api/work-detail'

const props = defineProps<{
  images: WorkImageVO[]
}>()

const previewVisible = ref(false)
const previewIndex = ref(0)

const previewUrl = computed(() => props.images[previewIndex.value]?.imageUrl || '')
const previewList = computed(() => props.images.map(img => img.imageUrl))

function openPreview(index: number) {
  previewIndex.value = index
  previewVisible.value = true
}

function closePreview() {
  previewVisible.value = false
}
</script>

<style scoped>
.work-image-gallery {
  padding: 40px 20px;
  background: #fafafa;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
}

.section-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin-bottom: 24px;
}

.images-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.image-item {
  aspect-ratio: 4/3;
  overflow: hidden;
  border-radius: 8px;
  cursor: pointer;
}

.image-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.image-item:hover img {
  transform: scale(1.03);
}

.preview-image {
  display: block;
}

@media (max-width: 767px) {
  .images-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
