<template>
  <footer class="site-footer">
    <div class="container">
      <div class="footer-content">
        <div class="contact-info">
          <h3 class="footer-title">联系我们</h3>
          <p>电话：{{ phone || '暂无' }}</p>
          <p>邮箱：{{ email || '暂无' }}</p>
          <p>地址：{{ address || '暂无' }}</p>
        </div>
        <div class="copyright">
          <p>&copy; {{ currentYear }} 印象品牌. All rights reserved.</p>
        </div>
      </div>
    </div>
  </footer>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const phone = ref('')
const email = ref('')
const address = ref('')
const currentYear = ref(new Date().getFullYear())
</script>

<style scoped>
.site-footer {
  background: #222;
  color: #fff;
  padding: 48px 20px 24px;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
}

.footer-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.footer-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 16px;
}

.contact-info p {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
  margin-bottom: 8px;
  line-height: 1.5;
}

.copyright {
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  padding-top: 24px;
  text-align: center;
}

.copyright p {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
}
</style>
