<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';

const router = useRouter();
const title = ref('');
const content = ref('');
const category = ref('学习交流');
const tags = ref('');
const error = ref('');
const isLoading = ref(false);

const categories = ['学习交流', '生活分享', '问答求助', '二手交易', '校园活动'];

const handleSubmit = async () => {
  if (!title.value.trim()) {
    error.value = '请输入标题';
    return;
  }

  if (!content.value.trim()) {
    error.value = '请输入内容';
    return;
  }

  const token = localStorage.getItem('token');
  if (!token) {
    error.value = '请先登录';
    return;
  }

  isLoading.value = true;
  error.value = '';

  try {
    const response = await fetch('/api/posts', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify({
        title: title.value,
        content: content.value,
        category: category.value,
        tags: tags.value
      })
    });

    const data = await response.json();

    if (data.code === 200) {
      router.push('/forum');
    } else {
      error.value = data.message || '发布失败';
    }
  } catch (err) {
    error.value = '网络错误，请稍后重试';
  } finally {
    isLoading.value = false;
  }
};

const handleCancel = () => {
  router.push('/forum');
};
</script>

<template>
  <div class="create-post-container">
    <div class="create-post-box">
      <h1 class="page-title">✏️ 发布帖子</h1>
      
      <form @submit.prevent="handleSubmit" class="post-form">
        <div class="form-group">
          <label>标题 *</label>
          <input 
            v-model="title" 
            type="text" 
            placeholder="请输入帖子标题"
            maxlength="100"
            :disabled="isLoading"
          />
        </div>

        <div class="form-group">
          <label>分类 *</label>
          <select v-model="category" :disabled="isLoading">
            <option v-for="cat in categories" :key="cat" :value="cat">
              {{ cat }}
            </option>
          </select>
        </div>

        <div class="form-group">
          <label>标签</label>
          <input 
            v-model="tags" 
            type="text" 
            placeholder="请输入标签，多个标签用逗号分隔"
            :disabled="isLoading"
          />
        </div>

        <div class="form-group">
          <label>内容 *</label>
          <textarea 
            v-model="content" 
            placeholder="请输入帖子内容"
            rows="12"
            :disabled="isLoading"
          ></textarea>
        </div>

        <div v-if="error" class="error-message">{{ error }}</div>

        <div class="form-actions">
          <button type="button" class="cancel-btn" @click="handleCancel" :disabled="isLoading">
            取消
          </button>
          <button type="submit" class="submit-btn" :disabled="isLoading">
            {{ isLoading ? '发布中...' : '发布帖子' }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<style scoped>
.create-post-container {
  padding: 24px;
  max-width: 900px;
  margin: 0 auto;
}

.create-post-box {
  background: white;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.page-title {
  font-size: 28px;
  color: #333;
  margin-bottom: 30px;
  text-align: center;
}

.post-form {
  max-width: 700px;
  margin: 0 auto;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  color: #333;
  font-size: 15px;
  font-weight: 500;
}

.form-group input,
.form-group select,
.form-group textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  box-sizing: border-box;
  transition: border-color 0.3s;
}

.form-group input:focus,
.form-group select:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #1890ff;
}

.form-group input:disabled,
.form-group select:disabled,
.form-group textarea:disabled {
  background: #f5f5f5;
  cursor: not-allowed;
}

.form-group textarea {
  resize: vertical;
  min-height: 200px;
  font-family: inherit;
  line-height: 1.6;
}

.error-message {
  color: #ff4d4f;
  margin-bottom: 15px;
  font-size: 14px;
  text-align: center;
}

.form-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
  margin-top: 30px;
}

.cancel-btn,
.submit-btn {
  padding: 12px 30px;
  border-radius: 6px;
  font-size: 15px;
  cursor: pointer;
  transition: all 0.3s;
}

.cancel-btn {
  background-color: white;
  border: 1px solid #ddd;
  color: #666;
}

.cancel-btn:hover:not(:disabled) {
  background-color: #f5f5f5;
}

.submit-btn {
  background-color: #1890ff;
  border: none;
  color: white;
}

.submit-btn:hover:not(:disabled) {
  background-color: #096dd9;
}

.cancel-btn:disabled,
.submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>