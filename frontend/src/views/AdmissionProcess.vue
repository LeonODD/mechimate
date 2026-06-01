<script setup>
import { ref } from 'vue'

const activeStep = ref(0)

const steps = [
  {
    id: 1,
    title: '网上注册',
    icon: '📝',
    description: '登录迎新系统完成个人信息注册',
    details: [
      '登录武汉理工大学迎新系统',
      '填写个人基本信息',
      '上传证件照片',
      '确认报到信息'
    ],
    tips: '请提前准备好身份证、录取通知书等材料照片'
  },
  {
    id: 2,
    title: '资格审核',
    icon: '✅',
    description: '提交材料进行资格审核',
    details: [
      '提交录取通知书电子版',
      '上传身份证正反面照片',
      '提交高考成绩单',
      '等待审核结果通知'
    ],
    tips: '审核一般在1-3个工作日内完成，请耐心等待'
  },
  {
    id: 3,
    title: '宿舍分配',
    icon: '🏠',
    description: '查看宿舍分配结果',
    details: [
      '登录迎新系统查看宿舍安排',
      '了解宿舍位置和室友信息',
      '准备宿舍生活用品',
      '可选：申请宿舍调整'
    ],
    tips: '建议提前联系室友，协调行李搬运事宜'
  },
  {
    id: 4,
    title: '现场报到',
    icon: '📍',
    description: '到校现场办理报到手续',
    details: [
      '前往学院报到处核验身份',
      '领取校园卡和资料袋',
      '办理住宿登记',
      '领取军训服装'
    ],
    tips: '建议错峰报到，避免排队等候'
  },
  {
    id: 5,
    title: '体检与缴费',
    icon: '🏥',
    description: '完成体检和费用缴纳',
    details: [
      '前往校医院进行体检',
      '通过迎新系统缴纳学费',
      '办理学生医保',
      '领取体检报告'
    ],
    tips: '体检前请保持空腹，建议提前预约'
  },
  {
    id: 6,
    title: '开学典礼',
    icon: '🎊',
    description: '参加开学典礼和入学教育',
    details: [
      '参加学院开学典礼',
      '听取校领导讲话',
      '学习校规校纪',
      '认识辅导员和班主任'
    ],
    tips: '请提前到达会场，遵守会场纪律'
  }
]

const nextStep = () => {
  if (activeStep.value < steps.length - 1) {
    activeStep.value++
  }
}

const prevStep = () => {
  if (activeStep.value > 0) {
    activeStep.value--
  }
}

const goToStep = (index) => {
  activeStep.value = index
}
</script>

<template>
  <div class="admission-page">
    <div class="page-header">
      <h1 class="page-title">
        <span class="title-icon">📋</span>
        入学流程
      </h1>
      <p class="page-desc">按照以下步骤完成入学报到，如有疑问可随时咨询AI助手</p>
    </div>
    
    <div class="progress-bar">
      <div class="progress-track">
        <div 
          class="progress-fill" 
          :style="{ width: `${((activeStep + 1) / steps.length) * 100}%` }"
        ></div>
      </div>
      <div class="progress-steps">
        <div 
          v-for="(step, index) in steps" 
          :key="step.id"
          :class="['progress-step', { active: index === activeStep, completed: index < activeStep }]"
          @click="goToStep(index)"
        >
          <span class="step-icon">{{ step.icon }}</span>
          <span class="step-number">{{ step.id }}</span>
        </div>
      </div>
    </div>
    
    <div class="step-content">
      <div class="step-nav">
        <button 
          @click="prevStep" 
          :disabled="activeStep === 0"
          class="nav-btn prev"
        >
          ← 上一步
        </button>
        <div class="step-info">
          <span>步骤 {{ activeStep + 1 }} / {{ steps.length }}</span>
        </div>
        <button 
          @click="nextStep" 
          :disabled="activeStep === steps.length - 1"
          class="nav-btn next"
        >
          下一步 →
        </button>
      </div>
      
      <div class="step-card">
        <div class="step-header">
          <span class="step-icon-large">{{ steps[activeStep].icon }}</span>
          <div class="step-title-wrap">
            <h2>{{ steps[activeStep].title }}</h2>
            <p>{{ steps[activeStep].description }}</p>
          </div>
        </div>
        
        <div class="step-details">
          <h3>操作步骤</h3>
          <ul class="detail-list">
            <li 
              v-for="(detail, index) in steps[activeStep].details" 
              :key="index"
            >
              <span class="detail-number">{{ index + 1 }}</span>
              <span>{{ detail }}</span>
            </li>
          </ul>
        </div>
        
        <div class="step-tips">
          <span class="tips-icon">💡</span>
          <span>{{ steps[activeStep].tips }}</span>
        </div>
      </div>
    </div>
    
    <div class="step-list">
      <div 
        v-for="(step, index) in steps" 
        :key="step.id"
        :class="['step-item', { active: index === activeStep }]"
        @click="goToStep(index)"
      >
        <span class="step-badge">{{ step.id }}</span>
        <div class="step-content">
          <h4>{{ step.title }}</h4>
          <p>{{ step.description }}</p>
        </div>
        <span class="step-arrow">›</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.admission-page {
  padding: 32px;
  max-width: 900px;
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

.progress-bar {
  margin-bottom: 32px;
}

.progress-track {
  height: 6px;
  background-color: #e8e8e8;
  border-radius: 3px;
  margin-bottom: 24px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background-color: #1890ff;
  border-radius: 3px;
  transition: width 0.3s ease;
}

.progress-steps {
  display: flex;
  justify-content: space-between;
}

.progress-step {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  transition: all 0.3s ease;
}

.step-icon {
  font-size: 24px;
  margin-bottom: 8px;
  opacity: 0.5;
}

.progress-step.active .step-icon,
.progress-step.completed .step-icon {
  opacity: 1;
}

.step-number {
  font-size: 12px;
  color: #999999;
}

.progress-step.active .step-number,
.progress-step.completed .step-number {
  color: #1890ff;
  font-weight: 500;
}

.step-content {
  margin-bottom: 32px;
}

.step-nav {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.nav-btn {
  padding: 10px 20px;
  border: 1px solid #d9d9d9;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
  background-color: white;
}

.nav-btn:hover:not(:disabled) {
  border-color: #1890ff;
  color: #1890ff;
}

.nav-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.nav-btn.next {
  background-color: #1890ff;
  color: white;
  border-color: #1890ff;
}

.nav-btn.next:hover:not(:disabled) {
  background-color: #096dd9;
}

.step-info {
  font-size: 14px;
  color: #666666;
}

.step-card {
  background-color: #ffffff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.step-header {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.step-icon-large {
  font-size: 40px;
}

.step-title-wrap h2 {
  font-size: 20px;
  font-weight: 600;
  color: #1f1f1f;
  margin: 0 0 8px 0;
}

.step-title-wrap p {
  font-size: 14px;
  color: #666666;
  margin: 0;
}

.step-details {
  margin-bottom: 20px;
}

.step-details h3 {
  font-size: 16px;
  font-weight: 600;
  color: #1f1f1f;
  margin-bottom: 12px;
}

.detail-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.detail-list li {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px dashed #f0f0f0;
}

.detail-list li:last-child {
  border-bottom: none;
}

.detail-number {
  width: 24px;
  height: 24px;
  background-color: #e6f7ff;
  color: #1890ff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  flex-shrink: 0;
}

.step-tips {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 16px;
  background-color: #fffbe6;
  border-radius: 8px;
}

.tips-icon {
  font-size: 18px;
}

.step-tips span:last-child {
  font-size: 14px;
  color: #faad14;
  line-height: 1.5;
}

.step-list {
  background-color: #ffffff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.step-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.step-item:last-child {
  border-bottom: none;
}

.step-item:hover {
  background-color: #fafafa;
}

.step-item.active {
  background-color: #e6f7ff;
}

.step-badge {
  width: 32px;
  height: 32px;
  background-color: #1890ff;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
}

.step-content h4 {
  font-size: 15px;
  font-weight: 500;
  color: #1f1f1f;
  margin: 0 0 4px 0;
}

.step-content p {
  font-size: 13px;
  color: #666666;
  margin: 0;
}

.step-arrow {
  margin-left: auto;
  font-size: 20px;
  color: #999999;
}
</style>