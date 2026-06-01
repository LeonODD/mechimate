<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { postsApi, commentsApi } from '../api';

const route = useRoute();
const router = useRouter();
const post = ref(null);
const comments = ref([]);
const newComment = ref('');
const loading = ref(true);
const isLiking = ref(false);
const likedPosts = ref(new Set());
const likedComments = ref(new Set());
const replyingTo = ref(null);
const replyContent = ref('');

const fetchPostDetail = async () => {
  try {
    const response = await fetch(`/api/posts/${route.params.id}`);
    const data = await response.json();

    if (data.code === 200) {
      post.value = data.data;
      comments.value = data.data.comments || [];
    }
  } catch (err) {
    console.error('获取帖子详情失败:', err);
  } finally {
    loading.value = false;
  }
};

const checkLogin = () => {
  const token = localStorage.getItem('token');
  if (!token) {
    window.dispatchEvent(new CustomEvent('open-login-modal'));
    return false;
  }
  return true;
};

const handleLikePost = async () => {
  if (!checkLogin()) return;
  if (isLiking.value) return;
  
  const postId = post.value.id;
  const isLiked = likedPosts.value.has(postId);
  
  isLiking.value = true;
  
  try {
    if (isLiked) {
      await postsApi.unlikePost(postId);
      post.value.likeCount = Math.max(0, post.value.likeCount - 1);
      likedPosts.value.delete(postId);
    } else {
      await postsApi.likePost(postId);
      post.value.likeCount += 1;
      likedPosts.value.add(postId);
    }
  } catch (err) {
    console.error('点赞操作失败:', err);
  } finally {
    isLiking.value = false;
  }
};

const submitComment = async () => {
  if (!checkLogin()) return;
  if (!newComment.value.trim()) return;

  const token = localStorage.getItem('token');

  try {
    const response = await fetch('/api/comments', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify({
        postId: route.params.id,
        content: newComment.value
      })
    });

    const data = await response.json();

    if (data.code === 200) {
      newComment.value = '';
      await fetchPostDetail();
    } else {
      alert(data.message || '评论失败');
    }
  } catch (err) {
    console.error('评论失败:', err);
  }
};

const handleLikeComment = async (commentId) => {
  if (!checkLogin()) return;
  
  const isLiked = likedComments.value.has(commentId);
  
  try {
    if (isLiked) {
      await commentsApi.unlikeComment(commentId);
      const comment = comments.value.find(c => c.id === commentId);
      if (comment) {
        comment.likeCount = Math.max(0, comment.likeCount - 1);
      }
      likedComments.value.delete(commentId);
    } else {
      await commentsApi.likeComment(commentId);
      const comment = comments.value.find(c => c.id === commentId);
      if (comment) {
        comment.likeCount += 1;
      }
      likedComments.value.add(commentId);
    }
  } catch (err) {
    console.error('评论点赞失败:', err);
  }
};

const handleReplyClick = (comment) => {
  replyingTo.value = comment;
  replyContent.value = '';
};

const cancelReply = () => {
  replyingTo.value = null;
  replyContent.value = '';
};

const submitReply = async () => {
  if (!checkLogin()) return;
  if (!replyContent.value.trim()) return;

  const token = localStorage.getItem('token');

  try {
    const response = await fetch(`/api/comments/${replyingTo.value.id}/reply`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify({
        content: replyContent.value
      })
    });

    const data = await response.json();

    if (data.code === 200) {
      cancelReply();
      await fetchPostDetail();
    } else {
      alert(data.message || '回复失败');
    }
  } catch (err) {
    console.error('回复失败:', err);
  }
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
  fetchPostDetail();
});
</script>

<template>
  <div class="post-detail-container">
    <div v-if="loading" class="loading">加载中...</div>

    <div v-else-if="post" class="post-detail">
      <button class="back-btn" @click="router.push('/forum')">← 返回列表</button>

      <div class="post-header">
        <div class="post-badges">
          <span v-if="post.isTop" class="badge top">置顶</span>
          <span v-if="post.isElite" class="badge elite">精华</span>
          <span class="badge category">{{ post.category }}</span>
        </div>
        <h1 class="post-title">{{ post.title }}</h1>
        <div class="post-meta">
          <span class="author">👤 {{ post.username }}</span>
          <span class="time">🕐 {{ formatDate(post.createdAt) }}</span>
          <span class="views">👁️ {{ post.viewCount }}</span>
        </div>
      </div>

      <div class="post-content" v-html="post.content"></div>

      <div class="post-tags" v-if="post.tags">
        <span v-for="tag in post.tags.split(',')" :key="tag" class="tag">
          {{ tag }}
        </span>
      </div>

      <div class="post-actions">
        <button 
          class="action-btn" 
          :class="{ 'liked': likedPosts.has(post.id) }"
          @click="handleLikePost"
          :disabled="isLiking"
        >
          👍 点赞 {{ post.likeCount }}
        </button>
        <button class="action-btn">💬 评论 {{ post.commentCount }}</button>
      </div>

      <div class="comments-section">
        <h2 class="comments-title">💬 评论区</h2>

        <div class="comment-form">
          <textarea
            v-model="newComment"
            placeholder="写下你的评论..."
            rows="4"
          ></textarea>
          <button class="submit-btn" @click="submitComment">发表评论</button>
        </div>

        <div class="comments-list">
          <div v-for="comment in comments" :key="comment.id" class="comment-item">
            <div class="comment-header">
              <span class="comment-author">👤 {{ comment.username }}</span>
              <span class="comment-time">{{ formatDate(comment.createdAt) }}</span>
            </div>
            <div class="comment-content">{{ comment.content }}</div>
            
            <div v-if="comment.replies && comment.replies.length > 0" class="comment-replies">
              <div v-for="reply in comment.replies" :key="reply.id" class="reply-item">
                <div class="reply-header">
                  <span class="reply-author">👤 {{ reply.username }}</span>
                  <span class="reply-time">{{ formatDate(reply.createdAt) }}</span>
                </div>
                <div class="reply-content">{{ reply.content }}</div>
              </div>
            </div>
            
            <div class="comment-actions">
              <button class="reply-btn" @click="handleReplyClick(comment)">回复</button>
              <button 
                class="like-btn" 
                :class="{ 'liked': likedComments.has(comment.id) }"
                @click="handleLikeComment(comment.id)"
              >
                👍 {{ comment.likeCount }}
              </button>
            </div>
            
            <div v-if="replyingTo && replyingTo.id === comment.id" class="reply-form">
              <textarea
                v-model="replyContent"
                :placeholder="`回复 @${comment.username}...`"
                rows="2"
              ></textarea>
              <div class="reply-actions">
                <button class="cancel-btn" @click="cancelReply">取消</button>
                <button class="submit-btn" @click="submitReply">发送回复</button>
              </div>
            </div>
          </div>

          <div v-if="comments.length === 0" class="empty-comments">
            暂无评论，快来抢沙发吧！
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.post-detail-container {
  padding: 24px;
  max-width: 900px;
  margin: 0 auto;
}

.loading {
  text-align: center;
  padding: 60px;
  color: #999;
}

.back-btn {
  padding: 8px 16px;
  background-color: white;
  border: 1px solid #ddd;
  border-radius: 6px;
  cursor: pointer;
  margin-bottom: 20px;
  transition: all 0.3s;
}

.back-btn:hover {
  background-color: #1890ff;
  color: white;
  border-color: #1890ff;
}

.post-detail {
  background: white;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.post-header {
  margin-bottom: 24px;
}

.post-badges {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.badge {
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 13px;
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
  font-size: 28px;
  color: #333;
  margin: 16px 0;
  line-height: 1.4;
}

.post-meta {
  display: flex;
  gap: 20px;
  font-size: 14px;
  color: #999;
}

.post-content {
  font-size: 15px;
  line-height: 1.8;
  color: #333;
  margin: 24px 0;
  white-space: pre-wrap;
}

.post-tags {
  display: flex;
  gap: 8px;
  margin: 16px 0;
}

.tag {
  padding: 4px 12px;
  background-color: #f0f5ff;
  color: #1890ff;
  border-radius: 4px;
  font-size: 13px;
}

.post-actions {
  display: flex;
  gap: 12px;
  margin: 24px 0;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

.action-btn {
  padding: 8px 20px;
  background-color: #f0f0f0;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.action-btn:hover {
  background-color: #1890ff;
  color: white;
}

.action-btn.liked {
  background-color: #ff4d4f;
  color: white;
}

.comments-section {
  margin-top: 40px;
}

.comments-title {
  font-size: 20px;
  color: #333;
  margin-bottom: 20px;
}

.comment-form {
  margin-bottom: 30px;
}

.comment-form textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  resize: vertical;
  margin-bottom: 12px;
  box-sizing: border-box;
}

.comment-form textarea:focus {
  outline: none;
  border-color: #1890ff;
}

.submit-btn {
  padding: 10px 24px;
  background-color: #1890ff;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: background-color 0.3s;
}

.submit-btn:hover {
  background-color: #096dd9;
}

.comments-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.comment-item {
  padding: 16px;
  background-color: #fafafa;
  border-radius: 8px;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.comment-author {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.comment-time {
  font-size: 13px;
  color: #999;
}

.comment-content {
  font-size: 14px;
  color: #333;
  line-height: 1.6;
  margin-bottom: 12px;
}

.comment-replies {
  margin-left: 20px;
  padding-left: 16px;
  border-left: 3px solid #e8e8e8;
  margin-bottom: 12px;
}

.reply-item {
  margin-bottom: 12px;
}

.reply-item:last-child {
  margin-bottom: 0;
}

.reply-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 4px;
}

.reply-author {
  font-size: 13px;
  font-weight: 500;
  color: #666;
}

.reply-time {
  font-size: 12px;
  color: #999;
}

.reply-content {
  font-size: 13px;
  color: #555;
  line-height: 1.5;
}

.comment-actions {
  display: flex;
  gap: 12px;
}

.reply-btn,
.like-btn {
  padding: 4px 12px;
  background-color: white;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
  transition: all 0.3s;
}

.reply-btn:hover,
.like-btn:hover {
  background-color: #1890ff;
  color: white;
  border-color: #1890ff;
}

.like-btn.liked {
  background-color: #ff4d4f;
  color: white;
  border-color: #ff4d4f;
}

.reply-form {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px dashed #ddd;
}

.reply-form textarea {
  width: 100%;
  padding: 8px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 13px;
  resize: vertical;
  margin-bottom: 8px;
  box-sizing: border-box;
}

.reply-form textarea:focus {
  outline: none;
  border-color: #1890ff;
}

.reply-actions {
  display: flex;
  gap: 8px;
  justify-content: flex-end;
}

.cancel-btn {
  padding: 6px 16px;
  background-color: white;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
  transition: all 0.3s;
}

.cancel-btn:hover {
  background-color: #f5f5f5;
}

.empty-comments {
  text-align: center;
  padding: 40px;
  color: #999;
  font-size: 14px;
}
</style>