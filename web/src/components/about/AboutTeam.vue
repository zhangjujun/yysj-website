<template>
  <section class="about-team">
    <div class="team-container">
      <h2 class="section-title">团队风采</h2>
      <div class="team-grid">
        <div
          v-for="member in displayMembers"
          :key="member.name"
          class="team-card"
        >
          <div class="member-avatar-wrapper">
            <img
              v-if="member.avatar"
              :src="member.avatar"
              :alt="member.name"
              class="member-avatar"
            />
            <div v-else class="member-avatar-placeholder">
              <span>{{ member.name.charAt(0) }}</span>
            </div>
          </div>
          <h3 class="member-name">{{ member.name }}</h3>
          <p class="member-title">{{ member.title }}</p>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface TeamMember {
  name: string
  title: string
  avatar?: string
}

const props = defineProps<{
  members?: TeamMember[]
}>()

// 静态占位成员数据（FEAT-016 扩展时改为 API 读取）
const placeholderMembers: TeamMember[] = [
  { name: '李设计', title: '创意总监', avatar: '' },
  { name: '王品牌', title: '品牌策略师', avatar: '' },
]

const displayMembers = computed(() => {
  if (props.members && props.members.length > 0) {
    return props.members
  }
  return placeholderMembers
})
</script>

<style scoped>
.about-team {
  padding: 80px 0;
  background: #f7f7f5;
}

.team-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
}

.section-title {
  font-size: 28px;
  font-weight: 600;
  color: #0a0a0a;
  text-align: center;
  margin: 0 0 48px;
}

.team-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.team-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 32px 16px;
  background: #fff;
  border-radius: 12px;
  text-align: center;
}

.member-avatar-wrapper {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  overflow: hidden;
}

.member-avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.member-avatar-placeholder {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #c9a961 0%, #a08040 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 28px;
  font-weight: 600;
}

.member-name {
  font-size: 16px;
  font-weight: 600;
  color: #0a0a0a;
  margin: 0;
}

.member-title {
  font-size: 13px;
  color: #999;
  margin: 0;
}

/* 平板端 */
@media (max-width: 1199px) {
  .team-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
  }
}

/* 移动端 */
@media (max-width: 767px) {
  .about-team {
    padding: 60px 0;
  }

  .team-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .team-card {
    padding: 24px 12px;
  }

  .member-avatar-wrapper {
    width: 64px;
    height: 64px;
  }

  .member-avatar-placeholder {
    font-size: 24px;
  }

  .section-title {
    font-size: 22px;
    margin-bottom: 32px;
  }
}
</style>
