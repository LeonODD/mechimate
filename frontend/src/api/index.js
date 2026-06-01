const BASE_URL = process.env.NODE_ENV === 'production' 
  ? '/api' 
  : 'http://localhost:8080/api'

const request = async (url, options = {}) => {
  const config = {
    baseURL: BASE_URL,
    url,
    headers: {
      'Content-Type': 'application/json',
      ...options.headers
    },
    ...options
  }

  try {
    const response = await fetch(`${config.baseURL}${config.url}`, {
      method: config.method || 'GET',
      headers: config.headers,
      body: config.body ? JSON.stringify(config.body) : null,
      credentials: 'include'
    })
    
    const data = await response.json()
    
    if (response.ok) {
      return data
    } else {
      throw new Error(data.message || '请求失败')
    }
  } catch (error) {
    console.error('API请求错误:', error)
    throw error
  }
}

export const chatApi = {
  sendMessage: async (conversationId, content) => {
    return await request('/chat/message', {
      method: 'POST',
      body: { conversationId, content }
    })
  },

  getConversationList: async () => {
    return await request('/chat/conversations')
  },

  getConversationById: async (conversationId) => {
    return await request(`/chat/conversations/${conversationId}`)
  },

  createConversation: async (userType = '新生') => {
    return await request('/chat/conversations', {
      method: 'POST',
      body: { userType }
    })
  },

  deleteConversation: async (conversationId) => {
    return await request(`/chat/conversations/${conversationId}`, {
      method: 'DELETE'
    })
  }
}

export const faqApi = {
  getAllFAQs: async () => {
    return await request('/faq')
  },

  getFAQsByCategory: async (category) => {
    return await request(`/faq/category/${category}`)
  },

  searchFAQs: async (keyword) => {
    return await request(`/faq/search?keyword=${encodeURIComponent(keyword)}`)
  },

  getFAQById: async (id) => {
    return await request(`/faq/${id}`)
  },

  updateFAQViews: async (id) => {
    return await request(`/faq/${id}/views`, {
      method: 'PUT'
    })
  }
}

export const knowledgeApi = {
  getAllKnowledge: async () => {
    return await request('/knowledge')
  },

  getKnowledgeByCategory: async (category) => {
    return await request(`/knowledge/category/${category}`)
  },

  searchKnowledge: async (keyword) => {
    return await request(`/knowledge/search?keyword=${encodeURIComponent(keyword)}`)
  },

  getKnowledgeById: async (id) => {
    return await request(`/knowledge/${id}`)
  }
}

export const notificationApi = {
  getNotifications: async () => {
    return await request('/notifications')
  },

  getUnreadCount: async () => {
    return await request('/notifications/unread/count')
  },

  markAsRead: async (notificationId) => {
    return await request(`/notifications/${notificationId}/read`, {
      method: 'PUT'
    })
  },

  markAllAsRead: async () => {
    return await request('/notifications/read/all', {
      method: 'PUT'
    })
  }
}

export const statisticApi = {
  getQuestionStats: async () => {
    return await request('/statistics/questions')
  },

  getCategoryStats: async () => {
    return await request('/statistics/categories')
  },

  getDailyStats: async (days = 7) => {
    return await request(`/statistics/daily?days=${days}`)
  }
}

export const userApi = {
  login: async (username, password) => {
    return await request('/user/login', {
      method: 'POST',
      body: { username, password }
    })
  },

  logout: async () => {
    return await request('/user/logout', {
      method: 'POST'
    })
  },

  getCurrentUser: async () => {
    return await request('/user/current')
  },

  register: async (userInfo) => {
    return await request('/user/register', {
      method: 'POST',
      body: userInfo
    })
  }
}

export const postsApi = {
  getAllPosts: async (params = {}) => {
    const queryParams = new URLSearchParams(params).toString()
    return await request(`/posts${queryParams ? '?' + queryParams : ''}`)
  },

  getPostById: async (id) => {
    return await request(`/posts/${id}`)
  },

  createPost: async (postData) => {
    return await request('/posts', {
      method: 'POST',
      body: postData
    })
  },

  updatePost: async (id, postData) => {
    return await request(`/posts/${id}`, {
      method: 'PUT',
      body: postData
    })
  },

  deletePost: async (id) => {
    return await request(`/posts/${id}`, {
      method: 'DELETE'
    })
  },

  likePost: async (id) => {
    return await request(`/posts/${id}/like`, {
      method: 'POST'
    })
  },

  unlikePost: async (id) => {
    return await request(`/posts/${id}/unlike`, {
      method: 'POST'
    })
  }
}

export const commentsApi = {
  getCommentsByPostId: async (postId) => {
    return await request(`/comments/post/${postId}`)
  },

  createComment: async (commentData) => {
    return await request('/comments', {
      method: 'POST',
      body: commentData
    })
  },

  updateComment: async (id, commentData) => {
    return await request(`/comments/${id}`, {
      method: 'PUT',
      body: commentData
    })
  },

  deleteComment: async (id) => {
    return await request(`/comments/${id}`, {
      method: 'DELETE'
    })
  },

  likeComment: async (id) => {
    return await request(`/comments/${id}/like`, {
      method: 'POST'
    })
  },

  unlikeComment: async (id) => {
    return await request(`/comments/${id}/unlike`, {
      method: 'POST'
    })
  },

  replyComment: async (id, replyData) => {
    return await request(`/comments/${id}/reply`, {
      method: 'POST',
      body: replyData
    })
  }
}