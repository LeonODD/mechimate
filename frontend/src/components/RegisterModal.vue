<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['close', 'register-success'])

const formData = ref({
  username: '',
  password: '',
  confirmPassword: '',
  email: '',
  phone: '',
  userType: 'student'
})
const error = ref('')
const isLoading = ref(false)

watch(() => props.visible, (newVal) => {
  if (newVal) {
    formData.value = {
      username: '',
      password: '',
      confirmPassword: '',
      email: '',
      phone: '',
      userType: 'student'
    }
    error.value = ''
  }
})

const handleRegister = async () => {
  if (!formData.value.username || !formData.value.password || !formData.value.email) {
    error.value = '请填写必填项'
    return
  }

  if (formData.value.password !== formData.value.confirmPassword) {
    error.value = '两次输入的密码不一致'
    return
  }

  if (formData.value.password.length < 6) {
    error.value = '密码长度至少为6位'
    return
  }

  isLoading.value = true
  error.value = ''

  try {
    const response = await fetch('/api/auth/register', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(formData.value)
    })

    const data = await response.json()

    if (data.code === 200) {
      emit('register-success')
      emit('close')
    } else {
      error.value = data.message || '注册失败'
    }
  } catch (err) {
    error.value = '网络错误，请稍后重试'
  } finally {
    isLoading.value = false
  }
}

const handleLogin = () => {
  emit('close')
}
</script>

<template>
  <Teleport to="body">
    <div v-if="visible" class="modal-overlay" @click.self="emit('close')">
      <div class="modal-content">
        <button class="close-btn" @click="emit('close')">×</button>
        <h2 class="modal-title">注册</h2>
        <form @submit.prevent="handleRegister" class="register-form">
          <div class="form-group">
            <label>用户名 *</label>
            <input 
              v-model="formData.username" 
              type="text" 
              placeholder="请输入用户名"
              :disabled="isLoading"
            />
          </div>
          <div class="form-group">
            <label>密码 *</label>
            <input 
              v-model="formData.password" 
              type="password" 
              placeholder="请输入密码（至少6位）"
              :disabled="isLoading"
            />
          </div>
          <div class="form-group">
            <label>确认密码 *</label>
            <input 
              v-model="formData.confirmPassword" 
              type="password" 
              placeholder="请再次输入密码"
              :disabled="isLoading"
            />
          </div>
          <div class="form-group">
            <label>邮箱 *</label>
            <input 
              v-model="formData.email" 
              type="email" 
              placeholder="请输入邮箱"
              :disabled="isLoading"
            />
          </div>
          <div class="form-group">
            <label>手机号</label>
            <input 
              v-model="formData.phone" 
              type="tel" 
              placeholder="请输入手机号"
              :disabled="isLoading"
            />
          </div>
          <div class="form-group">
            <label>用户类型</label>
            <select v-model="formData.userType" :disabled="isLoading">
              <option value="student">学生</option>
              <option value="teacher">教师</option>
              <option value="admin">管理员</option>
            </select>
          </div>
          <div v-if="error" class="error-message">{{ error }}</div>
          <button type="submit" class="register-btn" :disabled="isLoading">
            {{ isLoading ? '注册中...' : '注册' }}
          </button>
          <div class="form-footer">
            <span>已有账号？</span>
            <button type="button" class="login-link" @click="handleLogin">
              立即登录
            </button>
          </div>
        </form>
      </div>
    </div>
  </Teleport>
</template>

<style scoped>
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  animation: fadeIn 0.2s ease;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.modal-content {
  background: white;
  padding: 40px;
  border-radius: 12px;
  width: 450px;
  max-height: 90vh;
  overflow-y: auto;
  position: relative;
  animation: slideIn 0.3s ease;
}

@keyframes slideIn {
  from { 
    opacity: 0;
    transform: translateY(-20px);
  }
  to { 
    opacity: 1;
    transform: translateY(0);
  }
}

.close-btn {
  position: absolute;
  top: 15px;
  right: 15px;
  width: 30px;
  height: 30px;
  border: none;
  background: #f0f0f0;
  border-radius: 50%;
  font-size: 20px;
  cursor: pointer;
  color: #666;
  transition: all 0.2s;
}

.close-btn:hover {
  background: #e0e0e0;
  color: #333;
}

.modal-title {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
  font-size: 24px;
}

.form-group {
  margin-bottom: 15px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  color: #666;
  font-size: 14px;
}

.form-group input,
.form-group select {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  box-sizing: border-box;
}

.form-group input:focus,
.form-group select:focus {
  outline: none;
  border-color: #667eea;
}

.form-group input:disabled,
.form-group select:disabled {
  background: #f5f5f5;
  cursor: not-allowed;
}

.error-message {
  color: #ff4d4f;
  margin-bottom: 15px;
  font-size: 14px;
  text-align: center;
}

.register-btn {
  width: 100%;
  padding: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 16px;
  cursor: pointer;
  transition: opacity 0.3s;
}

.register-btn:hover:not(:disabled) {
  opacity: 0.9;
}

.register-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.form-footer {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
  color: #666;
}

.login-link {
  background: none;
  border: none;
  color: #667eea;
  cursor: pointer;
  font-weight: 500;
  margin-left: 5px;
}

.login-link:hover {
  text-decoration: underline;
}
</style>