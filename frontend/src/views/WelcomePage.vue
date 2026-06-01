<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { notificationApi } from '../api'

const router = useRouter()

const notifications = ref([])
const unreadCount = ref(0)

const features = [
  {
    icon: '🤖',
    title: 'AI智能答疑',
    description: '7x24小时在线解答，自然语言交互，精准回答您的问题',
    color: '#1890ff'
  },
  {
    icon: '📋',
    title: '入学流程',
    description: '图文结合的分步引导，AI自动推送对应步骤',
    color: '#52c41a'
  },
  {
    icon: '🎓',
    title: '专业介绍',
    description: '详细介绍机电专业方向、课程设置、培养方案',
    color: '#faad14'
  },
  {
    icon: '❓',
    title: '常见问题',
    description: '自动整理高频疑问，方便快速查阅',
    color: '#f5222d'
  }
]

const quickActions = [
  { icon: '📅', text: '报到时间', link: '#admission' },
  { icon: '🏠', text: '宿舍查询', link: '#faq' },
  { icon: '📚', text: '课程安排', link: '#major' },
  { icon: '💰', text: '奖助学金', link: '#faq' }
]

const handleQuickAction = (link) => {
  const pageMap = {
    '#admission': '/admission',
    '#faq': '/faq',
    '#major': '/major'
  }
  const path = pageMap[link] || '/welcome'
  router.push(path)
}

onMounted(async () => {
  try {
    const res = await notificationApi.getNotifications()
    notifications.value = res.data.slice(0, 3)
    const countRes = await notificationApi.getUnreadCount()
    unreadCount.value = countRes.data
  } catch (error) {
    console.error('获取通知失败:', error)
  }
})
</script>

<template>
  <div class="welcome-page">
    <div class="hero-section">
      <div class="hero-content">
        <div class="hero-title">
          <span class="title-icon">🤖</span>
          <div>
            <h1>智启机电</h1>
            <p class="title-sub">迎新小助手</p>
          </div>
        </div>
        <p class="hero-desc">
          欢迎来到武汉理工大学机电工程学院！<br/>
          我是你的专属迎新助手，将陪伴你顺利开启大学生活
        </p>
        <div class="hero-actions">
          <button class="btn-primary" @click="router.push('/chat')">开始咨询</button>
          <button class="btn-secondary" @click="router.push('/admission')">查看流程</button>
        </div>
      </div>
      <div class="hero-visual">
        <div class="visual-card">
          <div class="card-icon">🎯</div>
          <div class="card-info">
            <span class="card-value">1000+</span>
            <span class="card-label">服务新生</span>
          </div>
        </div>
        <div class="visual-card">
          <div class="card-icon">⚡</div>
          <div class="card-info">
            <span class="card-value">3秒</span>
            <span class="card-label">平均响应</span>
          </div>
        </div>
      </div>
    </div>
    
    <div class="features-section">
      <h2 class="section-title">核心功能</h2>
      <div class="features-grid">
        <div 
          v-for="feature in features" 
          :key="feature.title" 
          class="feature-card"
        >
          <div class="feature-icon" :style="{ background: feature.color + '15' }">
            <span>{{ feature.icon }}</span>
          </div>
          <h3 class="feature-title">{{ feature.title }}</h3>
          <p class="feature-desc">{{ feature.description }}</p>
        </div>
      </div>
    </div>
    
    <div class="quick-section">
      <h2 class="section-title">快捷入口</h2>
      <div class="quick-grid">
        <div 
          v-for="action in quickActions" 
          :key="action.text" 
          class="quick-card"
          @click="handleQuickAction(action.link)"
        >
          <span class="quick-icon">{{ action.icon }}</span>
          <span class="quick-text">{{ action.text }}</span>
        </div>
      </div>
    </div>
    
    <div class="notifications-section">
      <div class="section-header">
        <h2 class="section-title">最新通知</h2>
        <span v-if="unreadCount > 0" class="unread-badge">{{ unreadCount }} 未读</span>
      </div>
      <div class="notifications-list">
        <div 
          v-for="notification in notifications" 
          :key="notification.id" 
          class="notification-item"
        >
          <div class="notification-icon">📢</div>
          <div class="notification-content">
            <h4 class="notification-title">{{ notification.title }}</h4>
            <p class="notification-desc">{{ notification.content }}</p>
            <span class="notification-time">{{ notification.createdAt }}</span>
          </div>
        </div>
        <div v-if="notifications.length === 0" class="empty-notice">
          暂无通知
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.welcome-page {
  padding: 32px;
  max-width: 1200px;
  margin: 0 auto;
}

.hero-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #1a365d 0%, #2c5282 100%);
  border-radius: 16px;
  padding: 48px;
  margin-bottom: 32px;
  color: white;
}

.hero-content {
  flex: 1;
}

.hero-title {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}

.title-icon {
  font-size: 48px;
}

.hero-title h1 {
  font-size: 36px;
  margin: 0;
}

.title-sub {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.8);
  margin: 4px 0 0 0;
}

.hero-desc {
  font-size: 16px;
  line-height: 1.8;
  margin-bottom: 24px;
  color: rgba(255, 255, 255, 0.9);
}

.hero-actions {
  display: flex;
  gap: 12px;
}

.btn-primary {
  padding: 12px 28px;
  background-color: #4299e1;
  border: none;
  border-radius: 8px;
  color: white;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-primary:hover {
  background-color: #3182ce;
}

.btn-secondary {
  padding: 12px 28px;
  background-color: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 8px;
  color: white;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-secondary:hover {
  background-color: rgba(255, 255, 255, 0.3);
}

.hero-visual {
  display: flex;
  gap: 16px;
}

.visual-card {
  background-color: rgba(255, 255, 255, 0.15);
  border-radius: 12px;
  padding: 20px 24px;
  text-align: center;
  min-width: 120px;
}

.card-icon {
  font-size: 28px;
  margin-bottom: 8px;
}

.card-value {
  display: block;
  font-size: 24px;
  font-weight: 600;
}

.card-label {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.8);
}

.features-section, .quick-section, .notifications-section {
  margin-bottom: 32px;
}

.section-title {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 16px;
  color: #1f1f1f;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.unread-badge {
  padding: 4px 12px;
  background-color: #f5222d;
  color: white;
  font-size: 12px;
  border-radius: 10px;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.feature-card {
  background-color: #ffffff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
}

.feature-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.feature-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-bottom: 16px;
}

.feature-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 8px;
  color: #1f1f1f;
}

.feature-desc {
  font-size: 14px;
  color: #666666;
  line-height: 1.6;
  margin: 0;
}

.quick-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

.quick-card {
  display: flex;
  align-items: center;
  gap: 10px;
  background-color: #ffffff;
  border-radius: 8px;
  padding: 16px 20px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.quick-card:hover {
  background-color: #f0f5ff;
}

.quick-icon {
  font-size: 20px;
}

.quick-text {
  font-size: 14px;
  color: #1f1f1f;
}

.notifications-list {
  background-color: #ffffff;
  border-radius: 12px;
  padding: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.notification-item {
  display: flex;
  gap: 12px;
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
  transition: background-color 0.3s ease;
}

.notification-item:last-child {
  border-bottom: none;
}

.notification-item:hover {
  background-color: #fafafa;
}

.notification-icon {
  font-size: 20px;
}

.notification-title {
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 4px;
  color: #1f1f1f;
}

.notification-desc {
  font-size: 13px;
  color: #666666;
  margin-bottom: 6px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.notification-time {
  font-size: 12px;
  color: #999999;
}

.empty-notice {
  text-align: center;
  padding: 32px;
  color: #999999;
  font-size: 14px;
}
</style>