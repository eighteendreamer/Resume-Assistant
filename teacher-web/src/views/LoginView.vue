<script setup lang="ts">
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { NButton, NForm, NFormItem, NInput, useMessage } from 'naive-ui'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const message = useMessage()
const auth = useAuthStore()

const formValue = reactive({
  account: 'teacher01',
  password: '123456'
})

async function handleLogin() {
  try {
    await auth.login(formValue.account, formValue.password)
    message.success('登录成功')
    router.replace('/dashboard')
  } catch (error) {
    message.error(error instanceof Error ? error.message : '登录失败')
  }
}
</script>

<template>
  <div class="login-page">
    <div class="login-panel surface">
      <div class="login-kicker">Teacher Console</div>
      <h1 class="login-title">毕业设计教师工作台</h1>
      <p class="login-copy">
        用统一的网页端处理学生管理、模板维护和过程性文档评阅。
      </p>

      <n-form label-placement="top" :model="formValue" class="login-form">
        <n-form-item label="教师账号">
          <n-input v-model:value="formValue.account" placeholder="请输入教师账号" />
        </n-form-item>
        <n-form-item label="登录密码">
          <n-input
            v-model:value="formValue.password"
            type="password"
            show-password-on="click"
            placeholder="请输入登录密码"
            @keydown.enter.prevent="handleLogin"
          />
        </n-form-item>
        <n-button type="primary" size="large" block :loading="auth.loading" @click="handleLogin">
          进入教师端
        </n-button>
      </n-form>

      <div class="login-footnote">默认账号：`teacher01` / `123456`</div>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 24px;
  background:
    radial-gradient(circle at top left, rgba(47, 107, 255, 0.26), transparent 28%),
    radial-gradient(circle at bottom right, rgba(111, 168, 255, 0.18), transparent 24%),
    linear-gradient(180deg, #f5f9ff 0%, #e7f0ff 100%);
}

.login-panel {
  width: min(100%, 460px);
  padding: 34px;
}

.login-kicker {
  color: #6280c5;
  font-size: 12px;
  letter-spacing: 0.18em;
  text-transform: uppercase;
}

.login-title {
  margin: 12px 0 0;
  font-size: 38px;
  line-height: 1.05;
  letter-spacing: -0.05em;
}

.login-copy {
  margin: 14px 0 0;
  color: var(--text-soft);
  line-height: 1.8;
}

.login-form {
  margin-top: 28px;
}

.login-footnote {
  margin-top: 18px;
  color: var(--text-soft);
  font-size: 13px;
}
</style>
