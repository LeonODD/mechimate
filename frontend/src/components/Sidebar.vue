<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()

const props = defineProps({
  currentPage: {
    type: String,
    default: 'welcome'
  },
  isLoggedIn: {
    type: Boolean,
    default: false
  },
  currentUser: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['login'])

const menuItems = [
  { id: 'welcome', name: '首页', icon: '🏠', path: '/welcome' },
  { id: 'chat', name: '智能答疑', icon: '💬', path: '/chat' },
  { id: 'forum', name: '讨论留言', icon: '📝', path: '/forum' },
  { id: 'admission', name: '入学流程', icon: '📋', path: '/admission' },
  { id: 'major', name: '专业介绍', icon: '🎓', path: '/major' },
  { id: 'faq', name: '常见问题', icon: '❓', path: '/faq' }
]

const handleClick = (item) => {
  router.push(item.path)
}

const handleLogin = () => {
  emit('login')
}

const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  window.location.reload()
}
</script>

<template>
  <aside class="sidebar">
    <div class="sidebar-header">
      <div class="logo">
        <span class="logo-icon">🤖</span>
        <span class="logo-text">智启机电</span>
      </div>
      <p class="logo-subtitle">迎新小助手</p>
    </div>
    
    <nav class="sidebar-nav">
      <ul class="nav-list">
        <li 
          v-for="item in menuItems" 
          :key="item.id"
          :class="{ active: route.path === item.path }"
          @click="handleClick(item)"
          class="nav-item"
        >
          <span class="nav-icon">{{ item.icon }}</span>
          <span class="nav-text">{{ item.name }}</span>
        </li>
      </ul>
    </nav>
    
    <div class="sidebar-footer">
      <div v-if="isLoggedIn && currentUser" class="user-info">
        <div class="avatar">👤</div>
        <div class="user-detail">
          <span class="user-name">{{ currentUser.username }}</span>
          <span class="user-type">{{ currentUser.userType === 'student' ? '学生' : currentUser.userType === 'teacher' ? '教师' : '管理员' }}</span>
        </div>
        <button class="logout-btn" @click="handleLogout">退出</button>
      </div>
      <div v-else class="login-section">
        <button class="login-btn" @click="handleLogin">登录</button>
        <span class="guest-tip">游客模式</span>
      </div>
    </div>
  </aside>
</template>

<style scoped>
.sidebar {
  width: 220px;
  background: linear-gradient(180deg, #1a365d 0%, #2c5282 100%);
  color: white;
  display: flex;
  flex-direction: column;
  height: 100vh;
  position: fixed;
  left: 0;
  top: 0;
}

.sidebar-header {
  padding: 24px 16px;
  text-align: center;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.logo {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-bottom: 4px;
}

.logo-icon {
  font-size: 28px;
}

.logo-text {
  font-size: 18px;
  font-weight: 600;
}

.logo-subtitle {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.7);
  margin: 0;
}

.sidebar-nav {
  flex: 1;
  padding: 16px 0;
}

.nav-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.nav-item {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  border-left: 3px solid transparent;
}

.nav-item:hover {
  background-color: rgba(255, 255, 255, 0.1);
}

.nav-item.active {
  background-color: rgba(255, 255, 255, 0.15);
  border-left-color: #4299e1;
}

.nav-icon {
  font-size: 18px;
  margin-right: 10px;
}

.nav-text {
  font-size: 14px;
}

.sidebar-footer {
  padding: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.user-detail {
  display: flex;
  flex-direction: column;
  flex: 1;
}

.user-name {
  font-size: 14px;
  font-weight: 500;
}

.user-type {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.7);
}

.logout-btn {
  background: none;
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: white;
  padding: 6px 12px;
  border-radius: 4px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.logout-btn:hover {
  background: rgba(255, 255, 255, 0.1);
}

.login-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.login-btn {
  width: 100%;
  padding: 10px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: opacity 0.3s;
}

.login-btn:hover {
  opacity: 0.9;
}

.guest-tip {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
}
</style>
