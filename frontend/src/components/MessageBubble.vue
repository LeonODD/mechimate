<script setup>
import { computed } from 'vue';
import { marked } from 'marked';

const props = defineProps({
  message: {
    type: Object,
    required: true
  }
});

const renderedContent = computed(() => {
  if (props.message.role === 'user') {
    return props.message.content;
  }
  let content = props.message.content;
  content = content.trim();
  content = content.replace(/\n{2,}/g, '\n');
  content = content.replace(/^[ \t]*\n/gm, '');
  return marked(content, {
    breaks: true,
    gfm: true
  });
});
</script>

<template>
  <div :class="['message-item', message.role]">
    <div class="avatar-wrapper">
      <span class="avatar">{{ message.role === 'user' ? '👤' : '🤖' }}</span>
    </div>
    <div class="message-content">
      <div class="message-bubble">
        <div v-if="message.role === 'user'" class="message-text">{{ message.content }}</div>
        <div v-else class="message-text markdown-content" v-html="renderedContent"></div>
        <div v-if="message.source" class="message-source">
          来源：{{ message.source === 'knowledge_base' ? '知识库' : 'AI生成' }}
        </div>
      </div>
      <span class="message-time">{{ message.timestamp }}</span>
    </div>
  </div>
</template>

<style scoped>
.message-item {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.message-item.user {
  flex-direction: row-reverse;
}

.avatar-wrapper {
  flex-shrink: 0;
}

.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  background-color: #e8e8e8;
}

.user .avatar {
  background-color: #1890ff;
  color: white;
}

.message-content {
  max-width: 70%;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.user .message-content {
  align-items: flex-end;
}

.message-bubble {
  padding: 8px 12px;
  border-radius: 12px;
  background-color: #ffffff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.user .message-bubble {
  background-color: #1890ff;
  color: white;
}

.message-text {
  margin: 0;
  font-size: 14px;
  line-height: 18px;
  white-space: pre-wrap;
  word-break: break-word;
}

.user .message-text {
  color: white;
}

.message-source {
  font-size: 12px;
  color: #999999;
  margin-top: 1px;
  padding-top: 1px;
  border-top: 1px solid #f0f0f0;
}

.user .message-source {
  color: rgba(255, 255, 255, 0.7);
  border-top-color: rgba(255, 255, 255, 0.2);
}

.message-time {
  font-size: 12px;
  color: #999999;
}

.markdown-content :deep(h1),
.markdown-content :deep(h2),
.markdown-content :deep(h3),
.markdown-content :deep(h4) {
  margin: 2px 0 0 0;
  font-weight: 600;
  line-height: 18px;
}

.markdown-content :deep(h1) { font-size: 18px; }
.markdown-content :deep(h2) { font-size: 16px; }
.markdown-content :deep(h3) { font-size: 15px; }
.markdown-content :deep(h4) { font-size: 14px; }

.markdown-content :deep(p) {
  margin: 0;
  line-height: 18px;
}

.markdown-content :deep(ul),
.markdown-content :deep(ol) {
  padding-left: 20px;
  margin: 0;
}

.markdown-content :deep(li) {
  margin: 0;
  line-height: 18px;
}

.markdown-content :deep(table) {
  width: 100%;
  border-collapse: collapse;
  margin: 2px 0;
  font-size: 13px;
}

.markdown-content :deep(th),
.markdown-content :deep(td) {
  border: 1px solid #e8e8e8;
  padding: 1px 4px;
  text-align: left;
  line-height: 18px;
}

.markdown-content :deep(th) {
  background-color: #f5f7fa;
  font-weight: 600;
}

.markdown-content :deep(tr:nth-child(even)) {
  background-color: #fafafa;
}

.markdown-content :deep(code) {
  background-color: #f0f0f0;
  padding: 2px 6px;
  border-radius: 4px;
  font-family: monospace;
  font-size: 13px;
}

.markdown-content :deep(pre) {
  background-color: #2d2d2d;
  color: #f8f8f2;
  padding: 6px;
  border-radius: 8px;
  overflow-x: auto;
  margin: 2px 0;
}

.markdown-content :deep(pre code) {
  background: none;
  color: inherit;
  padding: 0;
}

.markdown-content :deep(blockquote) {
  border-left: 4px solid #1890ff;
  padding-left: 6px;
  margin: 2px 0;
  color: #666;
  line-height: 18px;
}

.markdown-content :deep(a) {
  color: #1890ff;
  text-decoration: none;
}

.markdown-content :deep(a:hover) {
  text-decoration: underline;
}

.markdown-content :deep(hr) {
  border: none;
  border-top: 1px solid #e8e8e8;
  margin: 2px 0;
}
</style>