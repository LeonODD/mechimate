<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';

const router = useRouter();
const posts = ref([]);
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);
const category = ref('');
const categories = ['全部', '学习交流', '生活分享', '问答求助', '二手交易', '校园活动'];

const fetchPosts = async () => {
  try {
    const params = new URLSearchParams({
      page: currentPage.value,
      size: pageSize.value
    });
    if (category.value && category.value !== '全部') {
      params.append('category', category.value);
    }

    const response = await fetch(`/api/posts?${params}`);
    const data = await response.json();

    if (data.code === 200) {
      posts.value = data.data.content;
      total.value = data.data.totalElements;
    }
  } catch (err) {
    console.error('获取帖子列表失败:', err);
  }
};

const handlePageChange = (page) => {
  currentPage.value = page;
  fetchPosts();
};

const viewPost = (postId) => {
  router.push(`/post/${postId}`);
};

const formatDate = (dateString) => {
  const date = new Date(dateString);
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  });
};

onMounted(() => {
  fetchPosts();
});
</script>

<template>
  <div class="forum-container">
    <div class="forum-header">
      <h1 class="forum-title">💬 讨论区</h1>
      <button class="create-btn" @click="$router.push('/post/create')">
        ✏️ 发布帖子
      </button>
    </div>

    <div class="category-filter">
      <button
        v-for="cat in categories"
        :key="cat"
        :class="['category-btn', { active: category === cat || (cat === '全部' && !category) }]"
        @click="category = cat === '全部' ? '' : cat; currentPage = 1; fetchPosts()"
      >
        {{ cat }}
      </button>
    </div>

    <div class="post-list">
      <div
        v-for="post in posts"
        :key="post.id"
        class="post-item"
        @click="viewPost(post.id)"
      >
        <div class="post-main">
          <div class="post-badges">
            <span v-if="post.isTop" class="badge top">置顶</span>
            <span v-if="post.isElite" class="badge elite">精华</span>
            <span class="badge category">{{ post.category }}</span>
          </div>
          <h3 class="post-title">{{ post.title }}</h3>
          <p class="post-content">{{ post.content.substring(0, 100) }}...</p>
          <div class="post-meta">
            <span class="author">👤 {{ post.username }}</span>
            <span class="time">🕐 {{ formatDate(post.createdAt) }}</span>
            <span class="views">👁️ {{ post.viewCount }}</span>
            <span class="comments">💬 {{ post.commentCount }}</span>
            <span class="likes">❤️ {{ post.likeCount }}</span>
          </div>
        </div>
      </div>

      <div v-if="posts.length === 0" class="empty-state">
        <p>暂无帖子</p>
      </div>
    </div>

    <div class="pagination" v-if="total > pageSize">
      <button
        @click="handlePageChange(currentPage - 1)"
        :disabled="currentPage === 1"
      >
        上一页
      </button>
      <span class="page-info">
        第 {{ currentPage }} / {{ Math.ceil(total / pageSize) }} 页
      </span>
      <button
        @click="handlePageChange(currentPage + 1)"
        :disabled="currentPage >= Math.ceil(total / pageSize)"
      >
        下一页
      </button>
    </div>
  </div>
</template>

<style scoped>
.forum-container {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.forum-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.forum-title {
  font-size: 28px;
  color: #333;
}

.create-btn {
  padding: 10px 20px;
  background-color: #1890ff;
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.create-btn:hover {
  background-color: #096dd9;
}

.category-filter {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.category-btn {
  padding: 8px 16px;
  background-color: white;
  border: 1px solid #ddd;
  border-radius: 20px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.category-btn.active {
  background-color: #1890ff;
  color: white;
  border-color: #1890ff;
}

.post-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.post-item {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: box-shadow 0.3s;
}

.post-item:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.post-badges {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
}

.badge {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.badge.top {
  background-color: #ff4d4f;
  color: white;
}

.badge.elite {
  background-color: #faad14;
  color: white;
}

.badge.category {
  background-color: #f0f0f0;
  color: #666;
}

.post-title {
  font-size: 18px;
  color: #333;
  margin: 8px 0;
}

.post-content {
  font-size: 14px;
  color: #666;
  margin: 8px 0;
  line-height: 1.6;
}

.post-meta {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #999;
  margin-top: 8px;
}

.empty-state {
  text-align: center;
  padding: 60px;
  color: #999;
  font-size: 16px;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  margin-top: 30px;
}

.pagination button {
  padding: 8px 16px;
  background-color: white;
  border: 1px solid #ddd;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
}

.pagination button:hover:not(:disabled) {
  background-color: #1890ff;
  color: white;
  border-color: #1890ff;
}

.pagination button:disabled {
  cursor: not-allowed;
  opacity: 0.5;
}

.page-info {
  font-size: 14px;
  color: #666;
}
</style>
