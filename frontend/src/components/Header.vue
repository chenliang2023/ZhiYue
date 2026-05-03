<template>
  <header class="header">
    <div class="header-inner">
      <!-- 左侧 Logo -->
      <div class="header-left">
        <img
            class="logo"
            src="../assets/logo.svg"
            alt="知阅读书 Logo"
        />
        <h1 class="title">知阅读书</h1>
      </div>

      <!-- 中间搜索框 -->
      <div class="header-center">
        <div class="search-box">
          <svg
              xmlns="http://www.w3.org/2000/svg"
              class="icon"
              fill="none"
              viewBox="0 0 24 24"
              stroke="currentColor"
          >
            <path
                stroke-linecap="round"
                stroke-linejoin="round"
                stroke-width="2"
                d="M21 21l-4.35-4.35m1.65-5.15A7 7 0 1110 3a7 7 0 018.3 8.3z"
            />
          </svg>
          <input
              v-model="keyword"
              type="text"
              placeholder="搜索"
              class="search-input"
              @keydown.enter="handleSearch"
          />
        </div>
      </div>

      <!-- 右侧导航 -->
      <nav class="header-right">
        <router-link to="/" class="nav-link">首页</router-link>
        <span class="sep">|</span>
        <span class="nav-link">传书到手机</span>
        <span class="sep">|</span>
        <span class="nav-link">墨水屏版</span>
        <span class="sep">|</span>
        <span class="nav-link">手机版</span>
        <span class="sep">|</span>

        <!-- 用户头像 -->
        <div class="user-info" v-if="isLoggedIn">
          <div class="user-avatar" v-if="userInfo.avatar">
            <img :src="userInfo.avatar" alt="用户头像" class="avatar-img">
          </div>
          <div class="user-avatar" v-else>
            {{ userInfo.name ? userInfo.name.charAt(0).toUpperCase() : 'U' }}
          </div>
          <div class="user-dropdown">
            <div class="user-name">{{ userInfo.name }}</div>
            <div class="user-email">{{ userInfo.email }}</div>
            <div class="profile-btn" @click="showProfileModal">个人信息</div>
            <div class="logout-btn" @click="handleLogout">退出登录</div>
          </div>
        </div>
        <!-- 未登录状态显示登录按钮 -->
        <div v-else class="login-btn" @click="showLoginModal = true">登录</div>
      </nav>
    </div>
    
    <!-- 登录模态框 -->
    <div v-if="showLoginModal" class="login-modal-overlay">
      <div class="login-modal">
        <LoginSignupCard @login="handleLogin" @signup="handleSignup" @close="closeLoginModal" />
      </div>
    </div>
    
    <!-- 个人信息模态框 -->
    <ProfileModal 
      v-if="showProfileModalFlag" 
      :isVisible="showProfileModalFlag"
      :userInfo="userInfo"
      @close="closeProfileModal"
      @update="handleProfileUpdate"
    />
  </header>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import LoginSignupCard from "./LoginSignupCard.vue";
import ProfileModal from "./ProfileModal.vue";

const router = useRouter();
const keyword = ref("");

// 登录状态管理
const isLoggedIn = ref(false);
const showLoginModal = ref(false);
const showProfileModalFlag = ref(false);
const userInfo = ref({
  name: '',
  email: '',
  avatar: ''
});

// 搜索处理函数
const handleSearch = () => {
  if (keyword.value.trim()) {
    router.push({ 
      path: '/search', 
      query: { q: keyword.value.trim() } 
    });
  }
};

// 登录处理函数
const handleLogin = (loginData) => {
  console.log('登录信息:', loginData);
  // 保存用户信息到session存储
  if (loginData.token) {
    sessionStorage.setItem('userToken', loginData.token);
  }
  if (loginData.userInfo) {
    sessionStorage.setItem('userInfo', JSON.stringify(loginData.userInfo));
  }
  // 更新登录状态
  isLoggedIn.value = true;
  userInfo.value = {
    name: loginData.userInfo?.username || loginData.userInfo?.name || loginData.email?.split('@')[0],
    email: loginData.userInfo?.email || loginData.email,
    avatar: loginData.userInfo?.avatarUrl || loginData.userInfo?.avatar || ''
  };
  // 关闭登录模态框
  showLoginModal.value = false;
};

// 注册处理函数
const handleSignup = (signupData) => {
  console.log('注册信息:', signupData);
  // 保存用户信息到session存储
  if (signupData.token) {
    sessionStorage.setItem('userToken', signupData.token);
  }
  if (signupData.userInfo) {
    sessionStorage.setItem('userInfo', JSON.stringify(signupData.userInfo));
  }
  // 更新登录状态
  isLoggedIn.value = true;
  userInfo.value = {
    name: signupData.userInfo?.username || signupData.userInfo?.name || signupData.name,
    email: signupData.userInfo?.email || signupData.email,
    avatar: signupData.userInfo?.avatarUrl || signupData.userInfo?.avatar || ''
  };
  // 关闭登录模态框
  showLoginModal.value = false;
};

// 退出登录
const handleLogout = () => {
  isLoggedIn.value = false;
  userInfo.value = {
    name: '',
    email: '',
    avatar: ''
  };
  // 清除session存储中的用户信息
  sessionStorage.removeItem('userToken');
  sessionStorage.removeItem('userInfo');
};

// 显示个人信息模态框
const showProfileModal = () => {
  showProfileModalFlag.value = true;
};

// 关闭个人信息模态框
const closeProfileModal = () => {
  showProfileModalFlag.value = false;
};

// 关闭登录模态框
const closeLoginModal = () => {
  showLoginModal.value = false;
};

// 处理个人信息更新
const handleProfileUpdate = (updatedUserInfo) => {
  // 更新本地用户信息
  userInfo.value = {
    name: updatedUserInfo.username || updatedUserInfo.name || userInfo.value.name,
    email: updatedUserInfo.email || userInfo.value.email,
    avatar: updatedUserInfo.avatarUrl || updatedUserInfo.avatar || userInfo.value.avatar
  };
  
  // 更新sessionStorage中的用户信息
  const savedUserInfo = JSON.parse(sessionStorage.getItem('userInfo') || '{}');
  const updatedSessionInfo = {
    ...savedUserInfo,
    username: updatedUserInfo.username || savedUserInfo.username,
    name: updatedUserInfo.name || savedUserInfo.name || updatedUserInfo.username,
    email: updatedUserInfo.email || savedUserInfo.email,
    avatarUrl: updatedUserInfo.avatarUrl || savedUserInfo.avatarUrl,
    avatar: updatedUserInfo.avatar || savedUserInfo.avatar || updatedUserInfo.avatarUrl
  };
  sessionStorage.setItem('userInfo', JSON.stringify(updatedSessionInfo));
};

// 组件挂载时检查登录状态
onMounted(() => {
  // 从session存储中获取用户信息
  const savedToken = sessionStorage.getItem('userToken');
  const savedUserInfo = sessionStorage.getItem('userInfo');
  
  if (savedToken && savedUserInfo) {
    try {
      const parsedUserInfo = JSON.parse(savedUserInfo);
      isLoggedIn.value = true;
      userInfo.value = {
        name: parsedUserInfo.username || parsedUserInfo.name || parsedUserInfo.email?.split('@')[0] || '用户',
        email: parsedUserInfo.email || '',
        avatar: parsedUserInfo.avatarUrl || parsedUserInfo.avatar || ''
      };
    } catch (error) {
      console.error('解析用户信息失败:', error);
      // 清除无效数据
      sessionStorage.removeItem('userToken');
      sessionStorage.removeItem('userInfo');
    }
  }
});
</script>

<style scoped>
/* 顶部整体 */
.header {
  width: 100%;
  background-color: #fff;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
  font-family: "PingFang SC", "Microsoft YaHei", sans-serif;
}

/* 内部布局更紧凑 */
.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 6px 20px; /* 缩小上下空白 */
  display: flex;
  align-items: center;
  justify-content: space-between;
}

/* 左侧 Logo */
.header-left {
  display: flex;
  align-items: center;
}

.logo {
  width: 36px;
  height: 36px;
  margin-right: 10px;
}

.title {
  font-size: 20px; /* 放大字体 */
  font-weight: 600;
  color: #222;
}

/* 搜索框 */
.header-center {
  flex: 1;
  display: flex;
  justify-content: center;
}

.search-box {
  display: flex;
  align-items: center;
  width: clamp(240px, 40vw, 560px);
  background-color: #f5f6f8;
  border-radius: 999px;
  border: 1px solid #e0e0e0;
  padding: 8px 14px; /* 减少内边距使更紧凑 */
  transition: box-shadow 0.2s, width 0.3s ease;
}

.search-box:hover {
  box-shadow: 0 0 0 2px rgba(0, 122, 255, 0.1);
}

.icon {
  width: 20px;
  height: 20px;
  color: #999;
  margin-right: 8px;
}

.search-input {
  border: none;
  outline: none;
  background: transparent;
  flex: 1;
  font-size: 15px;
  color: #333;
}

.search-input::placeholder {
  color: #aaa;
}

/* 右侧导航 */
.header-right {
  display: flex;
  align-items: center;
  font-size: 15px;
  color: #444;
}

.nav-link {
  color: #444;
  cursor: default;
  padding: 0 5px;
  text-decoration: none;
  transition: color 0.2s;
}

.nav-link:hover {
  color: #2d8cf0;
}

.login-link {
  color: #2d8cf0;
  font-weight: 500;
}

.sep {
  color: #ccc;
  margin: 0 6px;
}

/* 头像 */
.avatar-box {
  margin-left: 14px;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: 1px solid #ddd;
}

/* 用户信息样式 */
.user-info {
  position: relative;
  display: flex;
  align-items: center;
  cursor: pointer;
  margin-left: 10px;
}

.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: #316be1;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: bold;
  font-size: 16px;
  overflow: hidden;
  transition: all 0.3s ease;
}

.user-avatar:hover {
  transform: scale(1.05);
}

.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-dropdown {
  position: absolute;
  top: 100%;
  right: 0;
  margin-top: 8px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  padding: 12px;
  min-width: 180px;
  opacity: 0;
  visibility: hidden;
  transform: translateY(-10px);
  transition: all 0.3s ease;
  z-index: 100;
}

.user-info:hover .user-dropdown {
  opacity: 1;
  visibility: visible;
  transform: translateY(0);
}

.user-name {
  font-weight: 600;
  margin-bottom: 4px;
  color: #333;
}

.user-email {
  font-size: 12px;
  color: #666;
  margin-bottom: 12px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 180px;
}

.profile-btn {
  padding: 6px 12px;
  background-color: #f0f7ff;
  border-radius: 4px;
  font-size: 14px;
  color: #316be1;
  cursor: pointer;
  transition: all 0.2s ease;
  text-align: center;
  margin-bottom: 8px;
  display: block;
  width: 100%;
  border: none;
}

.profile-btn:hover {
  background-color: #e6f0ff;
}

.logout-btn {
  padding: 6px 12px;
  background-color: #f5f5f5;
  border-radius: 4px;
  font-size: 14px;
  color: #666;
  cursor: pointer;
  transition: all 0.2s ease;
  text-align: center;
  display: block;
  width: 100%;
  border: none;
}

.logout-btn:hover {
  background-color: #e8e8e8;
  color: #333;
}

/* 登录按钮样式 */
.login-btn {
  padding: 6px 16px;
  background-color: #316be1;
  color: white;
  border-radius: 16px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-left: 10px;
  border: none;
}

.login-btn:hover {
  background-color: #2458c7;
  transform: translateY(-2px);
}

/* 模态框样式 */
.login-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.login-modal {
  animation: modalFadeIn 0.3s ease;
  max-width: 90vw;
  max-height: 90vh;
  width: auto;
  min-width: 400px;
}

@keyframes modalFadeIn {
  from {
    opacity: 0;
    transform: scale(0.9);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

/* 小屏适配 */
@media (max-width: 768px) {
  .header-inner {
    flex-wrap: wrap;
    justify-content: center;
    padding: 8px;
  }
  .header-center {
    order: 3;
    width: 100%;
    margin-top: 6px;
  }
  .search-box {
    width: 80%;
  }
}
</style>