<template>
  <div class="partners-error">
    <p class="error-text">{{ message }}</p>
    <button class="retry-btn" @click="$emit('retry')">重试</button>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  message: string
}>()

defineEmits<{
  retry: []
}>()
</script>

<style scoped>
.partners-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 32px 0;
  gap: 16px;
}

.error-text {
  font-size: 14px;
  color: #ff4d4f;
}

.retry-btn {
  padding: 8px 24px;
  border: 1px solid #667eea;
  border-radius: 4px;
  background: #fff;
  color: #667eea;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.retry-btn:hover {
  background: #667eea;
  color: #fff;
}
</style>
