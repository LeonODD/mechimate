import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/welcome'
  },
  {
    path: '/chat',
    name: 'Chat',
    component: () => import('../views/Chat.vue')
  },
  {
    path: '/forum',
    name: 'ForumList',
    component: () => import('../views/ForumList.vue')
  },
  {
    path: '/post/create',
    name: 'CreatePost',
    component: () => import('../views/CreatePost.vue')
  },
  {
    path: '/post/:id',
    name: 'PostDetail',
    component: () => import('../views/PostDetail.vue')
  },
  {
    path: '/welcome',
    name: 'Welcome',
    component: () => import('../views/WelcomePage.vue')
  },
  {
    path: '/admission',
    name: 'Admission',
    component: () => import('../views/AdmissionProcess.vue')
  },
  {
    path: '/major',
    name: 'Major',
    component: () => import('../views/MajorIntroduction.vue')
  },
  {
    path: '/faq',
    name: 'FAQ',
    component: () => import('../views/FAQList.vue')
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

export default router;