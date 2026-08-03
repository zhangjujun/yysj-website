<template>
  <section class="work-cover">
    <img
      :src="coverImageMedium || coverImage"
      :alt="'作品封面'"
      class="cover-image"
      loading="lazy"
    />
  </section>
</template>

<script setup lang="ts">
defineProps<{
  coverImage: string
  coverImageMedium?: string
}>()
</script>

<style scoped>
.work-cover {
  width: 100%;
}

.cover-image {
  width: 100%;
  height: auto;
  display: block;
  max-height: 70vh;
  object-fit: contain;
  background: #f5f5f5;
}
</style>
