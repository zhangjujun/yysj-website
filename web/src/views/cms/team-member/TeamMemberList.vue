<template>
  <div class="cms-team-member-page">
    <!-- 简单CMS顶部导航 -->
    <div class="cms-header">
      <span class="cms-title">团队成员管理</span>
      <el-button type="primary" @click="handleAdd">新增成员</el-button>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input
        v-model="searchName"
        placeholder="搜索姓名"
        style="width: 240px"
        clearable
        @clear="loadMembers"
        @keyup.enter="loadMembers"
      >
        <template #append>
          <el-button icon="Search" @click="loadMembers" />
        </template>
      </el-input>
    </div>

    <!-- 表格 -->
    <el-table
      v-loading="loading"
      :data="members"
      stripe
      style="width: 100%"
    >
      <el-table-column type="index" label="序号" width="60" />
      <el-table-column prop="name" label="姓名" min-width="100" />
      <el-table-column prop="title" label="职位" min-width="120" />
      <el-table-column label="头像" width="80">
        <template #default="{ row }">
          <el-avatar v-if="row.avatar" :src="row.avatar" :size="40" />
          <el-avatar v-else :size="40" icon="UserFilled" />
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="handleEdit(row)">
            编辑
          </el-button>
          <el-button type="danger" link size="small" @click="handleDelete(row)">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadMembers"
        @current-change="loadMembers"
      />
    </div>

    <!-- 表单弹窗 -->
    <TeamMemberForm
      v-model="formVisible"
      :member="selectedMember"
      @success="loadMembers"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import TeamMemberForm from './TeamMemberForm.vue'
import {
  pageTeamMembers,
  deleteTeamMember,
  type CmsTeamMemberVO
} from '@/api/cms/team-member'

const members = ref<CmsTeamMemberVO[]>([])
const loading = ref(false)
const searchName = ref('')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const formVisible = ref(false)
const selectedMember = ref<CmsTeamMemberVO | null>(null)

async function loadMembers() {
  loading.value = true
  try {
    const res = await pageTeamMembers(
      searchName.value || undefined,
      pageNum.value,
      pageSize.value
    )
    if (res.data.code === 0) {
      members.value = res.data.data.records
      total.value = res.data.data.total
    }
  } finally {
    loading.value = false
  }
}

function handleAdd() {
  selectedMember.value = null
  formVisible.value = true
}

function handleEdit(row: CmsTeamMemberVO) {
  selectedMember.value = { ...row }
  formVisible.value = true
}

async function handleDelete(row: CmsTeamMemberVO) {
  try {
    await ElMessageBox.confirm(`确定删除成员「${row.name}」吗？`, '删除确认', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
    const res = await deleteTeamMember(row.id)
    if (res.data.code === 0) {
      ElMessage.success('删除成功')
      loadMembers()
    }
  } catch {
    // user cancelled
  }
}

onMounted(() => {
  loadMembers()
})
</script>

<style scoped>
.cms-team-member-page {
  padding: 24px;
  min-height: 100vh;
  background: #f5f7fa;
}

.cms-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 16px 24px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.cms-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.search-bar {
  margin-bottom: 16px;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
