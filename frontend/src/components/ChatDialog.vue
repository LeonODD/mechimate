<script setup>
import { ref, onMounted, nextTick, watch } from 'vue';
import { chatApi } from '../api';
import MessageBubble from './MessageBubble.vue';

const messages = ref([
  {
    id: 1,
    role: 'assistant',
    content: '你好！我是智启机电迎新小助手，很高兴为你服务。请问有什么可以帮助你的吗？',
    timestamp: new Date().toLocaleTimeString()
  }
]);
const inputMessage = ref('');
const isLoading = ref(false);
const chatContainer = ref(null);
const conversationId = ref(null);

const scrollToBottom = async () => {
  await nextTick();
  if (chatContainer.value) {
    chatContainer.value.scrollTop = chatContainer.value.scrollHeight;
  }
};

watch(messages, () => {
  scrollToBottom();
}, { deep: true });

const loadHistoryMessages = async () => {
  const savedConversationId = localStorage.getItem('conversationId');
  if (savedConversationId) {
    try {
      const response = await chatApi.getConversationById(savedConversationId);
      conversationId.value = savedConversationId;
      
      const messagesResponse = await chatApi.getMessagesByConversationId(savedConversationId);
      if (messagesResponse.data && messagesResponse.data.length > 0) {
        messages.value = messagesResponse.data.map(msg => ({
          id: msg.id,
          role: msg.role,
          content: msg.content,
          timestamp: msg.timestamp,
          source: msg.source
        }));
        return;
      }
    } catch (error) {
      console.warn('加载历史记录失败:', error);
    }
  }
  
  const conversations = await chatApi.getConversationList();
  if (conversations.data && conversations.data.length > 0) {
    const latestConv = conversations.data[0];
    conversationId.value = latestConv.id.toString();
    localStorage.setItem('conversationId', latestConv.id.toString());
    
    const messagesResponse = await chatApi.getMessagesByConversationId(latestConv.id);
    if (messagesResponse.data && messagesResponse.data.length > 0) {
      messages.value = messagesResponse.data.map(msg => ({
        id: msg.id,
        role: msg.role,
        content: msg.content,
        timestamp: msg.timestamp,
        source: msg.source
      }));
    }
  }
};

const sendMessage = async () => {
  const content = inputMessage.value.trim();
  if (!content || isLoading.value) return;

  const userMessage = {
    id: Date.now(),
    role: 'user',
    content,
    timestamp: new Date().toLocaleTimeString()
  };
  messages.value.push(userMessage);
  inputMessage.value = '';
  isLoading.value = true;

  try {
    if (!conversationId.value) {
      const convRes = await chatApi.createConversation('新生');
      conversationId.value = convRes.data.id.toString();
      localStorage.setItem('conversationId', conversationId.value);
    }

    const response = await chatApi.sendMessage(conversationId.value, content);
    const assistantMessage = {
      id: Date.now() + 1,
      role: 'assistant',
      content: response.data.content,
      timestamp: new Date().toLocaleTimeString(),
      source: response.data.source || 'AI'
    };
    messages.value.push(assistantMessage);
  } catch (error) {
    console.error('发送消息失败:', error);
    const errorMessage = {
      id: Date.now() + 1,
      role: 'assistant',
      content: '抱歉，我暂时无法回答你的问题，请稍后再试。',
      timestamp: new Date().toLocaleTimeString()
    };
    messages.value.push(errorMessage);
  } finally {
    isLoading.value = false;
  }
};

const handleKeyDown = (e) => {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault();
    sendMessage();
  }
};

const quickQuestions = [
  '报到时间和地点',
  '宿舍分配情况',
  '专业课程设置',
  '奖学金政策'
];

const handleQuickQuestion = (question) => {
  inputMessage.value = question;
  sendMessage();
};

onMounted(async () => {
  await loadHistoryMessages();
  scrollToBottom();
});
</script>

<template>
  <div class="chat-container">
    <div class="chat-header">
      <div class="header-title">
        <span class="title-icon">💬</span>
        <span>AI智能答疑</span>
      </div>
      <div class="header-status">
        <span class="status-dot"></span>
        <span>在线</span>
      </div>
    </div>
    
    <div ref="chatContainer" class="chat-messages">
      <MessageBubble 
        v-for="message in messages" 
        :key="message.id" 
        :message="message" 
      />
      
      <div v-if="isLoading" class="loading-indicator">
        <div class="loading-dots">
          <span></span>
          <span></span>
          <span></span>
        </div>
        <span class="loading-text">正在思考中...</span>
      </div>
    </div>
    
    <div class="quick-questions">
      <span class="quick-label">快速提问：</span>
      <button 
        v-for="question in quickQuestions" 
        :key="question"
        @click="handleQuickQuestion(question)"
        class="quick-btn"
      >
        {{ question }}
      </button>
    </div>
    
    <div class="chat-input-area">
      <textarea
        v-model="inputMessage"
        placeholder="请输入您的问题..."
        rows="2"
        @keydown="handleKeyDown"
        class="message-input"
      ></textarea>
      <button 
        @click="sendMessage" 
        :disabled="isLoading || !inputMessage.trim()"
        class="send-btn"
      >
        <span v-if="isLoading" class="btn-icon">⏳</span>
        <span v-else class="btn-icon">➤</span>
        <span>{{ isLoading ? '发送中' : '发送' }}</span>
      </button>
    </div>
  </div>
</template>

<style scoped>
.chat-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  width: 100%;
  background-color: #f5f7fa;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  background-color: #ffffff;
  border-bottom: 1px solid #e8e8e8;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.header-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
  color: #1f1f1f;
}

.title-icon {
  font-size: 20px;
}

.header-status {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #52c41a;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: #52c41a;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.chat-messages {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
}

.loading-indicator {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  background-color: #ffffff;
  border-radius: 8px;
  align-self: flex-start;
  max-width: 70%;
}

.loading-dots {
  display: flex;
  gap: 4px;
}

.loading-dots span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: #1890ff;
  animation: dotPulse 1.4s infinite ease-in-out;
}

.loading-dots span:nth-child(1) { animation-delay: -0.32s; }
.loading-dots span:nth-child(2) { animation-delay: -0.16s; }

@keyframes dotPulse {
  0%, 80%, 100% { transform: scale(0.6); opacity: 0.5; }
  40% { transform: scale(1); opacity: 1; }
}

.loading-text {
  font-size: 14px;
  color: #666666;
}

.quick-questions {
  padding: 12px 24px;
  background-color: #ffffff;
  border-top: 1px solid #e8e8e8;
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.quick-label {
  font-size: 13px;
  color: #999999;
}

.quick-btn {
  padding: 6px 14px;
  background-color: #f0f5ff;
  border: none;
  border-radius: 20px;
  font-size: 13px;
  color: #1890ff;
  cursor: pointer;
  transition: all 0.3s ease;
}

.quick-btn:hover {
  background-color: #d6e4ff;
}

.chat-input-area {
  display: flex;
  gap: 12px;
  padding: 16px 24px;
  background-color: #ffffff;
  border-top: 1px solid #e8e8e8;
}

.message-input {
  flex: 1;
  padding: 12px 16px;
  border: 1px solid #d9d9d9;
  border-radius: 8px;
  font-size: 14px;
  resize: none;
  outline: none;
  transition: border-color 0.3s ease;
}

.message-input:focus {
  border-color: #1890ff;
}

.message-input::placeholder {
  color: #999999;
}

.send-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 12px 24px;
  background-color: #1890ff;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  white-space: nowrap;
}

.send-btn:hover:not(:disabled) {
  background-color: #096dd9;
}

.send-btn:disabled {
  background-color: #d9d9d9;
  cursor: not-allowed;
}

.btn-icon {
  font-size: 16px;
}
</style>
