<script setup>
import { ref } from 'vue'

const activeTab = ref('undergraduate')

const tabs = [
  { id: 'undergraduate', name: '本科专业', icon: '🎓' },
  { id: 'graduate', name: '研究生', icon: '👨‍🎓' }
]

const undergraduateMajors = [
  {
    id: 1,
    name: '机械工程',
    code: '080201',
    icon: '⚙️',
    description: '国家级特色专业，湖北省品牌专业',
    features: ['智能制造', '机器人技术', '先进制造工艺'],
    courses: ['机械设计', '机械原理', 'CAD/CAM', '数控技术'],
    employment: '机械工程师、产品设计师、智能制造工程师'
  },
  {
    id: 2,
    name: '机械电子工程',
    code: '080204',
    icon: '🤖',
    description: '机械与电子技术的交叉融合专业',
    features: ['机电一体化', '自动化控制', '嵌入式系统'],
    courses: ['电路原理', '控制工程', '单片机原理', '传感器技术'],
    employment: '机电工程师、自动化工程师、嵌入式开发工程师'
  },
  {
    id: 3,
    name: '工业工程',
    code: '082601',
    icon: '📊',
    description: '培养工业系统优化与管理人才',
    features: ['生产管理', '供应链优化', '质量管理'],
    courses: ['运筹学', '生产计划', '物流工程', '质量管理'],
    employment: '工业工程师、生产主管、供应链经理'
  },
  {
    id: 4,
    name: '测控技术与仪器',
    code: '080301',
    icon: '🔧',
    description: '专注测量与控制技术的专业',
    features: ['精密测量', '仪器设计', '检测技术'],
    courses: ['误差理论', '测控电路', '仪器设计', '信号处理'],
    employment: '仪器工程师、测试工程师、计量工程师'
  }
]

const graduateMajors = [
  {
    id: 1,
    name: '机械工程',
    code: '080200',
    icon: '🔬',
    description: '一级学科博士点，涵盖多个研究方向',
    directions: ['智能制造与机器人', '先进材料加工', '装备设计理论', '工业工程'],
    advisors: '现有博士生导师28人，硕士生导师65人',
    research: '国家级科研平台3个，省部级平台5个'
  },
  {
    id: 2,
    name: '仪器科学与技术',
    code: '080400',
    icon: '📡',
    description: '湖北省重点学科，特色鲜明',
    directions: ['精密测量技术', '智能传感系统', '仪器仪表工程'],
    advisors: '现有博士生导师8人，硕士生导师22人',
    research: '拥有精密测量与控制实验室'
  },
  {
    id: 3,
    name: '工业工程',
    code: '082600',
    icon: '💼',
    description: '新兴交叉学科，就业前景广阔',
    directions: ['生产系统优化', '物流与供应链', '人因工程'],
    advisors: '现有博士生导师5人，硕士生导师15人',
    research: '与多家企业建立产学研合作基地'
  }
]

const researchAreas = [
  { name: '智能制造与机器人', count: 12 },
  { name: '先进材料加工', count: 8 },
  { name: '装备设计理论', count: 10 },
  { name: '精密测量技术', count: 6 },
  { name: '工业工程与管理', count: 7 }
]
</script>

<template>
  <div class="major-page">
    <div class="page-header">
      <h1 class="page-title">
        <span class="title-icon">🎓</span>
        专业介绍
      </h1>
      <p class="page-desc">了解机电工程学院各专业的培养方案与发展前景</p>
    </div>
    
    <div class="tab-container">
      <div 
        v-for="tab in tabs" 
        :key="tab.id"
        :class="['tab-item', { active: activeTab === tab.id }]"
        @click="activeTab = tab.id"
      >
        <span class="tab-icon">{{ tab.icon }}</span>
        <span>{{ tab.name }}</span>
      </div>
    </div>
    
    <div v-if="activeTab === 'undergraduate'" class="content-section">
      <div class="majors-grid">
        <div 
          v-for="major in undergraduateMajors" 
          :key="major.id" 
          class="major-card"
        >
          <div class="card-header">
            <span class="major-icon">{{ major.icon }}</span>
            <div class="major-info">
              <h3>{{ major.name }}</h3>
              <span class="major-code">{{ major.code }}</span>
            </div>
          </div>
          
          <p class="major-desc">{{ major.description }}</p>
          
          <div class="major-section">
            <h4>培养特色</h4>
            <div class="feature-tags">
              <span 
                v-for="feature in major.features" 
                :key="feature" 
                class="tag"
              >
                {{ feature }}
              </span>
            </div>
          </div>
          
          <div class="major-section">
            <h4>核心课程</h4>
            <ul class="course-list">
              <li v-for="course in major.courses" :key="course">
                {{ course }}
              </li>
            </ul>
          </div>
          
          <div class="major-section">
            <h4>就业方向</h4>
            <p class="employment">{{ major.employment }}</p>
          </div>
        </div>
      </div>
    </div>
    
    <div v-else class="content-section">
      <div class="graduate-intro">
        <div 
          v-for="major in graduateMajors" 
          :key="major.id" 
          class="graduate-card"
        >
          <div class="card-header">
            <span class="major-icon">{{ major.icon }}</span>
            <div class="major-info">
              <h3>{{ major.name }}</h3>
              <span class="major-code">{{ major.code }}</span>
            </div>
          </div>
          
          <p class="major-desc">{{ major.description }}</p>
          
          <div class="major-section">
            <h4>研究方向</h4>
            <div class="feature-tags">
              <span 
                v-for="direction in major.directions" 
                :key="direction" 
                class="tag"
              >
                {{ direction }}
              </span>
            </div>
          </div>
          
          <div class="info-row">
            <div class="info-item">
              <span class="info-label">导师队伍</span>
              <span class="info-value">{{ major.advisors }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">科研平台</span>
              <span class="info-value">{{ major.research }}</span>
            </div>
          </div>
        </div>
      </div>
      
      <div class="research-section">
        <h3>主要研究方向</h3>
        <div class="research-chart">
          <div 
            v-for="area in researchAreas" 
            :key="area.name" 
            class="chart-item"
          >
            <div class="chart-label">{{ area.name }}</div>
            <div class="chart-bar">
              <div 
                class="chart-fill" 
                :style="{ width: `${(area.count / 12) * 100}%` }"
              ></div>
            </div>
            <div class="chart-count">{{ area.count }}个课题组</div>
          </div>
        </div>
      </div>
    </div>
    
    <div class="contact-section">
      <div class="contact-card">
        <div class="contact-icon">📞</div>
        <div class="contact-info">
          <h3>咨询方式</h3>
          <p>如需了解更多专业信息，可联系学院教学办</p>
          <div class="contact-details">
            <span>电话：027-87858123</span>
            <span>邮箱：jdx@whut.edu.cn</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.major-page {
  padding: 32px;
  max-width: 1100px;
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

.tab-container {
  display: flex;
  justify-content: center;
  gap: 24px;
  margin-bottom: 32px;
}

.tab-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  background-color: #ffffff;
  border: 2px solid #e8e8e8;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 15px;
  color: #666666;
}

.tab-item.active {
  border-color: #1890ff;
  background-color: #e6f7ff;
  color: #1890ff;
}

.tab-icon {
  font-size: 18px;
}

.content-section {
  margin-bottom: 32px;
}

.majors-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.major-card {
  background-color: #ffffff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.card-header {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.major-icon {
  font-size: 36px;
}

.major-info h3 {
  font-size: 18px;
  font-weight: 600;
  color: #1f1f1f;
  margin: 0 0 4px 0;
}

.major-code {
  font-size: 12px;
  color: #999999;
}

.major-desc {
  font-size: 14px;
  color: #666666;
  line-height: 1.6;
  margin-bottom: 20px;
}

.major-section {
  margin-bottom: 16px;
}

.major-section h4 {
  font-size: 14px;
  font-weight: 600;
  color: #1f1f1f;
  margin-bottom: 10px;
}

.feature-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tag {
  padding: 6px 12px;
  background-color: #f0f5ff;
  color: #1890ff;
  border-radius: 4px;
  font-size: 13px;
}

.course-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.course-list li {
  padding: 6px 12px;
  background-color: #fafafa;
  border-radius: 4px;
  font-size: 13px;
  color: #666666;
}

.employment {
  font-size: 13px;
  color: #666666;
  line-height: 1.6;
  margin: 0;
}

.graduate-intro {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-bottom: 32px;
}

.graduate-card {
  background-color: #ffffff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.info-row {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 12px;
  color: #999999;
}

.info-value {
  font-size: 13px;
  color: #666666;
}

.research-section {
  background-color: #ffffff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.research-section h3 {
  font-size: 18px;
  font-weight: 600;
  color: #1f1f1f;
  margin-bottom: 20px;
}

.research-chart {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.chart-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.chart-label {
  width: 120px;
  font-size: 14px;
  color: #666666;
  flex-shrink: 0;
}

.chart-bar {
  flex: 1;
  height: 24px;
  background-color: #f0f0f0;
  border-radius: 4px;
  overflow: hidden;
}

.chart-fill {
  height: 100%;
  background-color: #1890ff;
  border-radius: 4px;
  transition: width 0.3s ease;
}

.chart-count {
  width: 80px;
  font-size: 14px;
  color: #999999;
  text-align: right;
}

.contact-section {
  margin-top: 32px;
}

.contact-card {
  display: flex;
  align-items: center;
  gap: 16px;
  background: linear-gradient(135deg, #1a365d 0%, #2c5282 100%);
  border-radius: 12px;
  padding: 24px;
  color: white;
}

.contact-icon {
  font-size: 40px;
}

.contact-info h3 {
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 8px 0;
}

.contact-info p {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
  margin: 0 0 12px 0;
}

.contact-details {
  display: flex;
  gap: 24px;
}

.contact-details span {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
}
</style>