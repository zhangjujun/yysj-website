<template>
  <el-dialog
    v-model="visible"
    :title="isEdit ? '编辑团队成员' : '新增团队成员'"
    width="500px"
    @close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="80px"
    >
      <el-form-item label="姓名" prop="name">
        <el-input
          v-model="form.name"
          placeholder="请输入姓名"
          maxlength="20"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="职位" prop="title">
        <el-input
          v-model="form.title"
          placeholder="请输入职位"
          maxlength="50"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="头像" prop="avatar">
        <div class="avatar-upload">
          <el-avatar v-if="form.avatar" :src="form.avatar" :size="80" />
          <el-avatar v-else :size="80" icon="UserFilled" />
          <div class="avatar-tip">
            <el-button size="small" type="primary">上传头像</el-button>
            <div class="tip-text">JPG/PNG/GIF ≤2MB，自动裁剪为正方形</div>
          </div>
        </div>
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">
        {{ isEdit ? '保存' : '创建' }}
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, watch } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage } from 'element-plus'
import type { CmsTeamMemberVO } from '@/api/cms/team-member'
import { createTeamMember, updateTeamMember } from '@/api/cms/team-member'

const props = defineProps<{
  modelValue: boolean
  member?: CmsTeamMemberVO | null
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  'success': []
}>()

const formRef = ref<FormInstance>()
const submitting = ref(false)

const isEdit = ref(false)
const visible = ref(false)

const form = reactive({
  name: '',
  title: '',
  avatar: ''
})

const rules: FormRules = {
  name: [
    { required: true, message: '姓名不能为空', trigger: 'blur' },
    { max: 20, message: '姓名不能超过20个字符', trigger: 'blur' }
  ],
  title: [
    { required: true, message: '职位不能为空', trigger: 'blur' },
    { max: 50, message: '职位不能超过50个字符', trigger: 'blur' }
  ]
}

watch(
  () => props.modelValue,
  (val) => {
    visible.value = val
    if (val) {
      isEdit.value = !!props.member
      if (props.member) {
        form.name = props.member.name
        form.title = props.member.title
        form.avatar = props.member.avatar || ''
      } else {
        form.name = ''
        form.title = ''
        form.avatar = ''
      }
    }
  }
)

watch(visible, (val) => {
  emit('update:modelValue', val)
})

const handleSubmit = async () => {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  submitting.value = true
  try {
    if (isEdit.value && props.member) {
      await updateTeamMember(props.member.id, { ...form })
      ElMessage.success('保存成功')
    } else {
      await createTeamMember({ ...form })
      ElMessage.success('创建成功')
    }
    emit('success')
    handleClose()
  } catch {
    // error handled by axios interceptor
  } finally {
    submitting.value = false
  }
}

const handleClose = () => {
  formRef.value?.resetFields()
  visible.value = false
}
</script>

<style scoped>
.avatar-upload {
  display: flex;
  align-items: center;
  gap: 16px;
}

.avatar-tip {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.tip-text {
  font-size: 12px;
  color: #999;
}
</style>
