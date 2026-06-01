<script setup>
import { ref, onMounted, onUnmounted } from 'vue';
import Sidebar from './components/Sidebar.vue';
import LoginModal from './components/LoginModal.vue';
import RegisterModal from './components/RegisterModal.vue';

const isLoggedIn = ref(!!localStorage.getItem('token'));
const currentUser = ref(JSON.parse(localStorage.getItem('user') || 'null'));
const showLoginModal = ref(false);
const showRegisterModal = ref(false);

const handleLoginSuccess = () => {
  isLoggedIn.value = true;
  currentUser.value = JSON.parse(localStorage.getItem('user') || 'null');
};

const handleRegisterSuccess = () => {
  showRegisterModal.value = false;
  showLoginModal.value = true;
};

const openLoginModal = () => {
  showLoginModal.value = true;
  showRegisterModal.value = false;
};

const openRegisterModal = () => {
  showRegisterModal.value = true;
  showLoginModal.value = false;
};

const handleOpenLoginModal = () => {
  openLoginModal();
};

onMounted(() => {
  window.addEventListener('open-login-modal', handleOpenLoginModal);
});

onUnmounted(() => {
  window.removeEventListener('open-login-modal', handleOpenLoginModal);
});
</script>

<template>
  <div class="app-container">
    <Sidebar 
      v-if="$route.path !== '/login'" 
      :is-logged-in="isLoggedIn" 
      :current-user="currentUser"
      @login="openLoginModal"
    />
    <main class="main-content">
      <router-view 
        :is-logged-in="isLoggedIn"
        @login="openLoginModal"
        @register="openRegisterModal"
      />
    </main>
    <LoginModal 
      :visible="showLoginModal" 
      @close="showLoginModal = false"
      @login-success="handleLoginSuccess"
      @register="openRegisterModal"
    />
    <RegisterModal 
      :visible="showRegisterModal" 
      @close="showRegisterModal = false"
      @register-success="handleRegisterSuccess"
      @login="openLoginModal"
    />
  </div>
</template>

<style scoped>
.app-container {
  display: flex;
  height: 100vh;
}

.main-content {
  flex: 1;
  overflow: auto;
  background-color: #f5f7fa;
  margin-left: 220px;
  min-height: 100vh;
  width: calc(100% - 220px);
  position: relative;
}
</style>