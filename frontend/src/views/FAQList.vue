<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { faqApi } from '../api'

const router = useRouter()

const searchKeyword = ref('')
const activeCategory = ref('all')

const categories = [
  { id: 'all', name: '全部', icon: '📋' },
  { id: '报到', name: '报到相关', icon: '📍' },
  { id: '专业', name: '专业相关', icon: '🎓' },
  { id: '生活', name: '校园生活', icon: '🏠' },
  { id: '政策', name: '政策咨询', icon: '📜' },
  { id: '军训', name: '军训相关', icon: '🎖️' }
]

const faqs = ref([
  {
    id: 1,
    question: '报到时间是什么时候？',
    answer: '2024年本科新生报到时间为9月8日-9月9日，研究生新生报到时间为9月10日-9月11日。请携带录取通知书、身份证等相关材料准时到校。',
    category: '报到',
    views: 1256,
    keywords: '报到时间,入学时间'
  },
  {
    id: 2,
    question: '宿舍是如何分配的？',
    answer: '宿舍由学院根据专业、班级统一分配，4人/间，配有独立卫生间、空调、书桌等设施。可以在迎新系统中查询宿舍分配结果。',
    category: '生活',
    views: 987,
    keywords: '宿舍分配,住宿'
  },
  {
    id: 3,
    question: '机电学院有哪些本科专业？',
    answer: '机电工程学院本科专业包括：机械工程、机械电子工程、工业工程、测控技术与仪器。各专业均为国家级或省级特色专业。',
    category: '专业',
    views: 865,
    keywords: '专业设置,本科专业'
  },
  {
    id: 4,
    question: '奖学金有哪些种类？',
    answer: '学校设立多种奖学金：国家奖学金（8000元/年）、国家励志奖学金（5000元/年）、校一等奖学金（3000元/年）、校二等奖学金（2000元/年）、校三等奖学金（1000元/年）等。',
    category: '政策',
    views: 745,
    keywords: '奖学金,助学金'
  },
  {
    id: 5,
    question: '军训安排是怎样的？',
    answer: '军训通常在开学后进行，为期约2周。内容包括队列训练、军事理论学习、内务整理等。请准备舒适的运动鞋和防晒用品。',
    category: '军训',
    views: 623,
    keywords: '军训时间,军训内容'
  },
  {
    id: 6,
    question: '如何办理校园卡？',
    answer: '新生报到时在学院报到处领取校园卡，初始密码为身份证后六位。校园卡可用于就餐、借书、门禁等，可在校园卡服务中心办理挂失、充值等业务。',
    category: '生活',
    views: 534,
    keywords: '校园卡,一卡通'
  },
  {
    id: 7,
    question: '转专业的条件是什么？',
    answer: '大一学年成绩排名专业前30%的学生可申请转专业，需通过转入学院的考核。转专业申请时间通常在大一第二学期末。',
    category: '政策',
    views: 445,
    keywords: '转专业,专业调整'
  },
  {
    id: 8,
    question: '报到需要携带哪些材料？',
    answer: '请携带：录取通知书、身份证及复印件、高中毕业证、免冠证件照（一寸、二寸各若干）、户口迁移证（自愿）、党团组织关系证明、费用相关凭证等。',
    category: '报到',
    views: 398,
    keywords: '报到材料,入学材料'
  },
  {
    id: 9,
    question: '食堂分布在哪里？',
    answer: '学校有多个食堂：西院一食堂、西院二食堂、东院学生食堂、南湖食堂等。各食堂提供不同风味的餐饮，支持校园卡和移动支付。',
    category: '生活',
    views: 356,
    keywords: '食堂,餐饮'
  },
  {
    id: 10,
    question: '研究生培养方案在哪里查看？',
    answer: '研究生培养方案可在学院官网"教学培养"栏目查看，也可咨询研究生辅导员获取纸质版。培养方案包含课程设置、学分要求、开题答辩等重要信息。',
    category: '专业',
    views: 289,
    keywords: '培养方案,研究生'
  }
])

const filteredFaqs = computed(() => {
  let result = faqs.value
  
  if (activeCategory.value !== 'all') {
    result = result.filter(faq => faq.category === activeCategory.value)
  }
  
  if (searchKeyword.value.trim()) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(faq => 
      faq.question.toLowerCase().includes(keyword) || 
      faq.answer.toLowerCase().includes(keyword)
    )
  }
  
  return result.sort((a, b) => b.views - a.views)
})

const toggleFaq = (faq) => {
  faq.expanded = !faq.expanded
}

const handleSearch = () => {
}
</script>

<template>
  <div class="faq-page">
    <div class="page-header">
      <h1 class="page-title">
        <span class="title-icon">❓</span>
        常见问题
      </h1>
      <p class="page-desc">新生入学常见问题解答，快速找到您需要的信息</p>
    </div>
    
    <div class="search-section">
      <div class="search-box">
        <span class="search-icon">🔍</span>
        <input 
          v-model="searchKeyword"
          type="text" 
          placeholder="搜索问题..."
          @keyup.enter="handleSearch"
          class="search-input"
        />
        <button v-if="searchKeyword" @click="searchKeyword = ''" class="clear-btn">✕</button>
      </div>
    </div>
    
    <div class="category-tabs">
      <div 
        v-for="category in categories" 
        :key="category.id"
        :class="['category-tab', { active: activeCategory === category.id }]"
        @click="activeCategory = category.id"
      >
        <span class="tab-icon">{{ category.icon }}</span>
        <span>{{ category.name }}</span>
      </div>
    </div>
    
    <div class="faq-list">
      <div 
        v-for="faq in filteredFaqs" 
        :key="faq.id" 
        class="faq-item"
        @click="toggleFaq(faq)"
      >
        <div class="faq-header">
          <span class="faq-icon">💡</span>
          <div class="faq-info">
            <h3 class="faq-question">{{ faq.question }}</h3>
            <div class="faq-meta">
              <span class="category-tag">{{ faq.category }}</span>
              <span class="view-count">👁️ {{ faq.views }}</span>
            </div>
          </div>
          <span :class="['expand-icon', { expanded: faq.expanded }]">▼</span>
        </div>
        
        <div :class="['faq-content', { expanded: faq.expanded }]">
          <p>{{ faq.answer }}</p>
        </div>
      </div>
      
      <div v-if="filteredFaqs.length === 0" class="empty-state">
        <span class="empty-icon">🔍</span>
        <p>没有找到相关问题</p>
        <button class="ask-btn" @click="router.push('/forum')">向AI助手提问</button>
      </div>
    </div>
    
    <div class="suggest-section">
      <div class="suggest-card">
        <span class="suggest-icon">💬</span>
        <div class="suggest-content">
          <h3>没有找到您的问题？</h3>
          <p>可以尝试使用AI智能答疑功能，获取更精准的解答</p>
        </div>
        <button class="suggest-btn" @click="router.push('/forum')">去咨询</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.faq-page {
  padding: 32px;
  max-width: 800px;
  margin: 0 auto;
}

.page-header {
  text-align: center;
  margin-bottom: 32px;
}

.page-title {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-size: 28px;
  font-weight: 600;
  color: #1f1f1f;
  margin-bottom: 8px;
}

.title-icon {
  font-size: 28px;
}

.page-desc {
  font-size: 14px;
  color: #666666;
  margin: 0;
}

.search-section {
  margin-bottom: 24px;
}

.search-box {
  display: flex;
  align-items: center;
  background-color: #ffffff;
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  padding: 12px 16px;
  gap: 12px;
}

.search-icon {
  font-size: 18px;
}

.search-input {
  flex: 1;
  border: none;
  outline: none;
  font-size: 14px;
  color: #1f1f1f;
}

.search-input::placeholder {
  color: #999999;
}

.clear-btn {
  background: none;
  border: none;
  font-size: 16px;
  color: #999999;
  cursor: pointer;
  padding: 4px;
}

.clear-btn:hover {
  color: #666666;
}

.category-tabs {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
  flex-wrap: wrap;
}

.category-tab {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 16px;
  background-color: #ffffff;
  border: 1px solid #e8e8e8;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 14px;
  color: #666666;
}

.category-tab:hover {
  border-color: #1890ff;
  color: #1890ff;
}

.category-tab.active {
  background-color: #1890ff;
  border-color: #1890ff;
  color: white;
}

.tab-icon {
  font-size: 14px;
}

.faq-list {
  margin-bottom: 32px;
}

.faq-item {
  background-color: #ffffff;
  border-radius: 12px;
  margin-bottom: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: all 0.3s ease;
}

.faq-item:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.faq-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 20px;
}

.faq-icon {
  font-size: 20px;
}

.faq-info {
  flex: 1;
}

.faq-question {
  font-size: 15px;
  font-weight: 500;
  color: #1f1f1f;
  margin: 0 0 8px 0;
}

.faq-meta {
  display: flex;
  gap: 12px;
}

.category-tag {
  padding: 4px 10px;
  background-color: #f0f5ff;
  color: #1890ff;
  border-radius: 4px;
  font-size: 12px;
}

.view-count {
  font-size: 12px;
  color: #999999;
}

.expand-icon {
  font-size: 12px;
  color: #999999;
  transition: transform 0.3s ease;
}

.expand-icon.expanded {
  transform: rotate(180deg);
}

.faq-content {
  padding: 0 20px 20px;
  max-height: 0;
  overflow: hidden;
  transition: all 0.3s ease;
}

.faq-content.expanded {
  max-height: 500px;
}

.faq-content p {
  font-size: 14px;
  color: #666666;
  line-height: 1.8;
  margin: 0;
}

.empty-state {
  text-align: center;
  padding: 48px;
  background-color: #ffffff;
  border-radius: 12px;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  display: block;
}

.empty-state p {
  font-size: 14px;
  color: #666666;
  margin-bottom: 16px;
}

.ask-btn {
  padding: 12px 24px;
  background-color: #1890ff;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.ask-btn:hover {
  background-color: #096dd9;
}

.suggest-section {
  margin-top: 32px;
}

.suggest-card {
  display: flex;
  align-items: center;
  gap: 16px;
  background: linear-gradient(135deg, #1a365d 0%, #2c5282 100%);
  border-radius: 12px;
  padding: 24px;
  color: white;
}

.suggest-icon {
  font-size: 36px;
}

.suggest-content h3 {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 8px 0;
}

.suggest-content p {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
  margin: 0;
}

.suggest-btn {
  margin-left: auto;
  padding: 12px 24px;
  background-color: white;
  color: #1a365d;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.suggest-btn:hover {
  background-color: rgba(255, 255, 255, 0.9);
}
</style>