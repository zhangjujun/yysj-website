<template>
  <div class="contact-page">
    <div class="contact-container">
      <h1 class="page-title">联系我们</h1>
      <p class="page-subtitle">如果您有任何问题或合作意向，欢迎填写表单联系我们</p>

      <!-- 公司信息（可选展示） -->
      <div v-if="companyInfo" class="company-info">
        <h3>{{ companyInfo.companyName }}</h3>
        <p><span class="label">电话：</span>{{ companyInfo.phone }}</p>
        <p><span class="label">邮箱：</span>{{ companyInfo.email }}</p>
        <p><span class="label">地址：</span>{{ companyInfo.address }}</p>
      </div>

      <!-- 联系表单 -->
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        class="contact-form"
        label-width="80px"
        @submit.prevent="handleSubmit"
      >
        <el-form-item label="姓名" prop="name">
          <el-input
            v-model="form.name"
            placeholder="请输入您的姓名"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input
            v-model="form.email"
            placeholder="请输入您的邮箱"
            maxlength="50"
          />
        </el-form-item>

        <el-form-item label="留言" prop="message">
          <el-input
            v-model="form.message"
            type="textarea"
            placeholder="请输入您想咨询的内容..."
            :rows="5"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            :loading="submitting"
            native-type="submit"
            @click="handleSubmit"
          >
            提交留言
          </el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage } from 'element-plus'
import { submitContact, getCompanyInfo, type ContactForm } from '@/api/contact'
import { useSeoMeta } from '@/composables/useSeoMeta'

const formRef = ref<FormInstance>()
const submitting = ref(false)
const companyInfo = ref<{
  companyName: string
  phone: string
  email: string
  address: string
} | null>(null)

const form = reactive<ContactForm>({
  name: '',
  email: '',
  message: ''
})

const validateEmail = (_rule: unknown, value: string, callback: (error?: Error) => void) => {
  if (!value) {
    callback(new Error('邮箱不能为空'))
    return
  }
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  if (!emailRegex.test(value)) {
    callback(new Error('请输入有效的邮箱格式'))
    return
  }
  callback()
}

const rules: FormRules = {
  name: [
    { required: true, message: '姓名不能为空', trigger: 'blur' },
    { min: 2, max: 50, message: '姓名长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, validator: validateEmail, trigger: 'blur' }
  ],
  message: [
    { max: 500, message: '留言不能超过 500 字符', trigger: 'blur' }
  ]
}

const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
  } catch {
    return
  }

  submitting.value = true
  try {
    await submitContact(form)
    ElMessage.success('提交成功，我们会尽快与您联系！')
    resetForm()
  } catch (e) {
    // error handled by axios interceptor
  } finally {
    submitting.value = false
  }
}

const resetForm = () => {
  formRef.value?.resetFields()
}

const loadCompanyInfo = async () => {
  try {
    const res = await getCompanyInfo()
    if (res.code === 0 && res.data) {
      companyInfo.value = res.data
    }
  } catch {
    // optional, fail silently
  }
}

onMounted(() => {
  loadCompanyInfo()
})

// SEO meta
watch(companyInfo, (info) => {
  useSeoMeta({
    title: '联系我们',
    description: '欢迎联系印象品牌，如果您有任何问题或合作意向，欢迎填写表单联系我们',
    keywords: '联系我们,品牌设计,合作咨询',
    canonicalUrl: 'https://www.yysj.com/contact-us',
    ogImage: undefined, // og:image 由首页 SEO meta 提供，此处不单独设置
  })
}, { immediate: true })
</script>

<style scoped>
.contact-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 60px 20px;
  display: flex;
  justify-content: center;
  align-items: flex-start;
}

.contact-container {
  background: #fff;
  border-radius: 12px;
  padding: 48px;
  width: 100%;
  max-width: 600px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
}

.page-title {
  font-size: 32px;
  font-weight: 600;
  color: #333;
  text-align: center;
  margin-bottom: 8px;
}

.page-subtitle {
  text-align: center;
  color: #666;
  font-size: 14px;
  margin-bottom: 32px;
}

.company-info {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 32px;
  border-left: 4px solid #667eea;
}

.company-info h3 {
  font-size: 18px;
  color: #333;
  margin-bottom: 12px;
}

.company-info p {
  font-size: 14px;
  color: #666;
  line-height: 1.8;
  margin: 0;
}

.company-info .label {
  font-weight: 500;
  color: #333;
}

.contact-form {
  margin-top: 24px;
}

:deep(.el-button--primary) {
  background-color: #667eea;
  border-color: #667eea;
}

:deep(.el-button--primary:hover) {
  background-color: #5a6fd6;
  border-color: #5a6fd6;
}
</style>
