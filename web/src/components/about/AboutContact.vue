<template>
  <section class="about-contact">
    <div class="contact-container">
      <h2 class="section-title">联系我们</h2>
      <div class="contact-grid">
        <a v-if="phone" :href="`tel:${phone}`" class="contact-item">
          <span class="contact-icon">📞</span>
          <div class="contact-info">
            <span class="contact-label">电话</span>
            <span class="contact-value">{{ phone }}</span>
          </div>
        </a>

        <a v-if="email" :href="`mailto:${email}`" class="contact-item">
          <span class="contact-icon">✉️</span>
          <div class="contact-info">
            <span class="contact-label">邮箱</span>
            <span class="contact-value">{{ email }}</span>
          </div>
        </a>

        <div v-if="address" class="contact-item">
          <span class="contact-icon">📍</span>
          <div class="contact-info">
            <span class="contact-label">地址</span>
            <span class="contact-value">{{ address }}</span>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
defineProps<{
  phone?: string
  email?: string
  address?: string
}>()
</script>

<style scoped>
.about-contact {
  padding: 60px 0;
  background: #f7f7f5;
}

.contact-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
}

.section-title {
  font-size: 28px;
  font-weight: 600;
  color: #0a0a0a;
  text-align: center;
  margin: 0 0 40px;
}

.contact-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.contact-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 24px;
  background: #fff;
  border-radius: 8px;
  text-decoration: none;
  transition: box-shadow 0.2s ease;
}

a.contact-item:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.contact-icon {
  font-size: 24px;
  flex-shrink: 0;
}

.contact-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.contact-label {
  font-size: 12px;
  color: #999;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.contact-value {
  font-size: 15px;
  color: #333;
  line-height: 1.5;
}

/* 平板端 */
@media (max-width: 1199px) {
  .contact-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }

  .contact-item {
    padding: 20px;
  }
}

/* 移动端 */
@media (max-width: 767px) {
  .about-contact {
    padding: 40px 0;
  }

  .contact-grid {
    grid-template-columns: 1fr;
  }

  .section-title {
    font-size: 22px;
    margin-bottom: 24px;
  }
}
</style>
