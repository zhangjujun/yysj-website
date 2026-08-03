<template>
  <div class="about-error">
    <div class="error-icon">⚠️</div>
    <p class="error-message">{{ message }}</p>
    <button class="retry-button" @click="$emit('retry')">
      重试
    </button>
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
.about-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 24px;
  gap: 16px;
}

.error-icon {
  font-size: 48px;
}

.error-message {
  font-size: 15px;
  color: #ff4d4f;
  text-align: center;
  margin: 0;
}

.retry-button {
  margin-top: 8px;
  padding: 10px 24px;
  background: #fff;
  color: #0a0a0a;
  border: 1px solid #e5e5e5;
  border-radius: 4px;
  font-size: 14px;
  cursor: pointer;
  transition: border-color 0.2s ease, background 0.2s ease;
}

.retry-button:hover {
  border-color: #0a0a0a;
  background: #fafafa;
}
</style>
