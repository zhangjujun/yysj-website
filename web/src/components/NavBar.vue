<template>
  <header :class="['nav-bar', { 'nav-bar--scrolled': isScrolled }]">
    <nav class="nav-bar__container" aria-label="主导航">
      <!-- Brand -->
      <router-link to="/" class="nav-bar__brand">
        {{ brandName }}
      </router-link>

      <!-- Desktop Menu -->
      <div class="nav-bar__menu" v-if="!isMobile">
        <router-link
          v-for="item in menuItems"
          :key="item.route"
          :to="item.route"
          class="nav-bar__item"
          active-class="nav-bar__item--active"
        >
          {{ item.label }}
        </router-link>
      </div>

      <!-- Mobile Hamburger -->
      <button
        class="nav-bar__hamburger"
        @click="toggleMobileMenu"
        v-if="isMobile"
        aria-label="打开菜单"
      >
        <span class="hamburger-line"></span>
        <span class="hamburger-line"></span>
        <span class="hamburger-line"></span>
      </button>
    </nav>

    <!-- Mobile Drawer -->
    <el-drawer
      v-model="mobileMenuOpen"
      direction="rtl"
      size="60%"
      :show-close="false"
      :with-header="false"
      class="nav-bar__drawer"
    >
      <div class="drawer-content">
        <router-link
          v-for="item in menuItems"
          :key="item.route"
          :to="item.route"
          class="drawer-item"
          active-class="drawer-item--active"
          @click="mobileMenuOpen = false"
        >
          {{ item.label }}
        </router-link>
      </div>
    </el-drawer>
  </header>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'

export interface NavigationItem {
  label: string
  route: string
  icon?: string
}

interface Props {
  brandName: string
  menuItems: NavigationItem[]
}

defineProps<Props>()

// Scroll state
const isScrolled = ref(false)

// Mobile state
const isMobile = ref(false)
const mobileMenuOpen = ref(false)

const handleScroll = () => {
  isScrolled.value = window.scrollY > 100
}

const checkMobile = () => {
  isMobile.value = window.innerWidth < 768
}

const toggleMobileMenu = () => {
  mobileMenuOpen.value = !mobileMenuOpen.value
}

onMounted(() => {
  window.addEventListener('scroll', handleScroll)
  window.addEventListener('resize', checkMobile)
  checkMobile()
})

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll)
  window.removeEventListener('resize', checkMobile)
})
</script>

<style scoped>
.nav-bar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 60px;
  z-index: 1000;
  background: transparent;
  transition: background-color 0.3s ease, box-shadow 0.3s ease;
}

.nav-bar--scrolled {
  background: #fff;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.nav-bar__container {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
  padding: 0 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.nav-bar__brand {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  text-decoration: none;
}

.nav-bar__menu {
  display: flex;
  gap: 32px;
}

.nav-bar__item {
  font-size: 15px;
  color: #666;
  text-decoration: none;
  transition: color 0.2s ease;
}

.nav-bar__item:hover {
  color: #667eea;
}

.nav-bar__item--active {
  color: #667eea;
  font-weight: 600;
}

.nav-bar__hamburger {
  display: none;
  flex-direction: column;
  justify-content: center;
  gap: 5px;
  width: 32px;
  height: 32px;
  background: none;
  border: none;
  cursor: pointer;
  padding: 4px;
}

.hamburger-line {
  display: block;
  width: 100%;
  height: 2px;
  background: #333;
  border-radius: 1px;
}

/* Mobile Drawer Styles */
.drawer-content {
  padding: 60px 20px 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.drawer-item {
  font-size: 16px;
  color: #333;
  text-decoration: none;
  padding: 12px 0;
  border-bottom: 1px solid #eee;
  transition: color 0.2s ease;
}

.drawer-item:hover {
  color: #667eea;
}

.drawer-item--active {
  color: #667eea;
  font-weight: 600;
}

/* Mobile Responsive */
@media (max-width: 767px) {
  .nav-bar__menu {
    display: none;
  }

  .nav-bar__hamburger {
    display: flex;
  }

  .nav-bar__brand {
    font-size: 18px;
  }
}
</style>
