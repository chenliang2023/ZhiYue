<template>
  <header class="readerTopBar" :class="{ 'readerTopBar--scroll': readingMode === 'scroll' }">
    <div class="header-left">
      <img :src="bookCover || '/categoryPage/images/history/1_明朝那些事儿（全集）.jpg'" class="book-icon" alt="Book Cover" />
      <div class="book-info">
        <div class="book-title">{{ bookTitle }}</div>
        <div class="book-subtitle">阅读中</div>
      </div>
    </div>
    <div class="header-right">
      <router-link class="nav-link" to="/">首页</router-link>
      <router-link class="nav-link" to="/myBookshelf">我的书架</router-link>
      
      <div class="user-info-container">
        <UserAvatar :avatarUrl="userInfo.avatar" :userName="userInfo.name" />
        
        <div class="user-dropdown">
          <div class="user-name">{{ userInfo.name }}</div>
          <div class="user-email">{{ userInfo.email }}</div>
          <div class="profile-btn" @click="showProfileModal">个人信息</div>
          <div class="logout-btn" @click="handleLogout">退出登录</div>
        </div>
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
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import UserAvatar from '../UserAvatar.vue'
import ProfileModal from '../ProfileModal.vue'

const router = useRouter()

// 接收书名与翻页or滚动信息，用于顶部展示
defineProps({
  bookTitle: { type: String, default: '《书名占位》' },
  bookCover: { type: String, default: '' },
  readingMode: { type: String, default: 'paged' } // ✅新增
})

// 用户信息
const userInfo = ref({
  name: '',
  email: '',
  avatar: ''
})

const showProfileModalFlag = ref(false)

const showProfileModal = () => {
  showProfileModalFlag.value = true
}

const closeProfileModal = () => {
  showProfileModalFlag.value = false
}

const handleProfileUpdate = (updatedInfo) => {
  userInfo.value = {
    ...userInfo.value,
    ...updatedInfo
  }
  // 更新 sessionStorage
  const stored = sessionStorage.getItem('userInfo')
  if (stored) {
    const parsed = JSON.parse(stored)
    const newInfo = { ...parsed, ...updatedInfo }
    sessionStorage.setItem('userInfo', JSON.stringify(newInfo))
  }
}

const handleLogout = () => {
  sessionStorage.removeItem('userInfo')
  sessionStorage.removeItem('token')
  router.push('/')
}

// 组件挂载时从 sessionStorage 读取用户信息
onMounted(() => {
  try {
    const storedUserInfo = sessionStorage.getItem('userInfo')
    if (storedUserInfo) {
      const parsedUserInfo = JSON.parse(storedUserInfo)
      userInfo.value = {
        name: parsedUserInfo.username || parsedUserInfo.name || parsedUserInfo.email?.split('@')[0] || '',
        email: parsedUserInfo.email || '',
        avatar: parsedUserInfo.avatarUrl || parsedUserInfo.avatar || ''
      }
    }
  } catch (error) {
    console.error('读取用户信息失败:', error)
  }
})
</script>

<style scoped>
/* 左侧：书籍图标与标题 */
.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}

.book-icon {
  width: 36px;
  height: 48px; /* Adjusted aspect ratio for book cover */
  object-fit: cover;
  border-radius: 4px;
  background: linear-gradient(135deg, #6a8dff 0%, #8eb5ff 100%);
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.book-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.book-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-link);
  white-space: nowrap;
  text-overflow: ellipsis;
  overflow: hidden;
}

.book-subtitle {
  font-size: 12px;
  color: var(--text-sub);
}

/* 右侧：返回首页 / 书架 + 头像占位 */
.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-left: auto;
}

.nav-link {
  color: var(--text-link);
  text-decoration: none;
  font-size: 14px;
  padding: 6px 10px;
  border-radius: 12px;
  transition: background 0.2s ease, color 0.2s ease;
}

.nav-link:hover {
  background: var(--bg-tag);
  color: #2c4ad3;
}

/* 顶部栏骨架与背景（居中固定） */
.readerTopBar {
  position: fixed;
  top: 0;
  left: 50%;
  transform: translateX(-50%);
  height: 72px;
  width: 80%;
  max-width: calc(100vw - 224px);
  min-width: 0;
  display: flex;
  align-items: center;
  box-sizing: border-box;
  padding: 0 24px;
  z-index: 80;
  background-color: var(--bg-body);
  transition: background-color 0.2s ease-in-out;
}

/* ✅ 新增：滚动阅读态（图二）——只在 readingMode === 'scroll' 时生效 */
.readerTopBar--scroll {
  position: fixed;
  top: 0;
  left: 50%;
  transform: translateX(-50%);
  height: 73px;
  width: 80%;
  max-width: calc(100vw - 224px);
  min-width: 0;
  display: flex;
  align-items: center;
  box-sizing: border-box;
  padding: 0 24px;
  z-index: 80;
  background-color: var(--bg-card); /* 更像页面级 header */
  border-bottom: 1px solid var(--border-color); /* 底部分割线 */
}

/* 用户头像下拉菜单 */
.user-info-container {
  position: relative;
  padding-bottom: 10px; /* 增加底部内边距，防止鼠标移动到下拉菜单时断开 */
  margin-bottom: -10px;
  cursor: pointer;
}

.user-dropdown {
  position: absolute;
  top: 100%;
  right: 0;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  padding: 16px;
  min-width: 180px;
  opacity: 0;
  visibility: hidden;
  transform: translateY(-10px);
  transition: all 0.3s ease;
  z-index: 100;
  color: #333; /* 确保文字颜色 */
}

.user-info-container:hover .user-dropdown {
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
</style>