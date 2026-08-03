<template>
  <div class="works-tabs">
    <button
      v-for="tab in tabs"
      :key="tab.value"
      :class="['tab-btn', { active: modelValue === tab.value }]"
      @click="$emit('update:modelValue', tab.value)"
    >
      {{ tab.label }}
    </button>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  modelValue: string
}>()

defineEmits<{
  'update:modelValue': [value: string]
}>()

const tabs = [
  { label: '全部', value: '' },
  { label: '画册设计', value: 'album' },
  { label: '易拉宝设计', value: 'rollup' },
]
</script>

<style scoped>
.works-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 32px;
}

.tab-btn {
  padding: 8px 24px;
  border: 1px solid #e5e5e5;
  border-radius: 4px;
  background: #fff;
  color: #666;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.tab-btn:hover {
  border-color: #667eea;
  color: #667eea;
}

.tab-btn.active {
  background: #667eea;
  border-color: #667eea;
  color: #fff;
  font-weight: 600;
}
</style>
