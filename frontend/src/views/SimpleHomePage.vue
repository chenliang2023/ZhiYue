<template>
  <div class="zhiyue-read-home">
    <header class="header">
      <div class="header-content">
        <div class="logo">
          <img src="../assets/logo.svg" alt="logo" width="50" height="50" id="logo-pic">
          <span>知阅读书</span>
        </div>
        <!-- 使用封装的搜索框组件 -->
        <div style="margin-top: 30px; width: 700px; max-width: 90vw;">
          <SearchBox 
            v-model="searchKeyword" 
            @search="handleSearch"
          />
        </div>
        <!--最近热搜-->
        <div class="popular" style="margin-top: 30px;">
          <div style="display: flex; align-items: center; gap: 20px;">
            <div style=" color: #858585;">最近热搜</div>
            <div class="hot-search-tags">
              <span class="hot-tag" @click="searchKeyword = '明朝那些事儿'; handleSearch('明朝那些事儿')">明朝那些事儿</span>
              <span class="hot-tag" @click="searchKeyword = '活着'; handleSearch('活着')">活着</span>
              <span class="hot-tag" @click="searchKeyword = '草房子'; handleSearch('草房子')">草房子</span>
              <span class="hot-tag" @click="searchKeyword = '骆驼祥子'; handleSearch('骆驼祥子')">骆驼祥子</span>
            </div>
          </div>
        </div>
      </div>
    </header>
    <main class="content">
      <div class="continue-reading">
        <div class="section-header">
          <h2 style="font-size: 20px;font-weight: bold;">继续阅读</h2>
          <div class="my-bookshelf">
            <router-link to="/myBookshelf" class="bookshelf-link">我的书架</router-link>
            <!-- 登录状态显示 -->
            <div v-if="isLoggedIn" class="user-info">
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
          </div>
        </div>
        <div class="books-grid">
          <BookItem
            v-for="book in topBooks"
            :key="book.id || book.title"
            :book="book"
            @bookClick="handleBookClick"
          />
        </div>
      </div>
      
      <!-- 猜你喜欢栏目 -->
      <div class="recommended-books">
        <div class="section-header">
          <h2 style="font-size: 20px;font-weight: bold">猜你喜欢</h2>
        </div>
        <div class="recommended-grid">
          <RecommendedBookCard
            v-for="book in recommendedBooks"
            :key="book.id || book.title"
            :book="book"
            @bookClick="handleBookClick"
          />
        </div>
      </div>
      
      <!-- 榜单部分 -->
      <div class="rankings-section">
        <div class="section-header">
          <h2 style="font-size: 20px;font-weight: bold">精选榜单</h2>
        </div>
        <div class="rankings-grid">
          <BookRankingCard
            title="新书榜"
            :books="newBooksRanking"
            @bookClick="handleBookClick"
          />
          <BookRankingCard
            title="总榜"
            :books="totalBooksRanking"
            @bookClick="handleBookClick"
          />
          <BookRankingCard
            title="神作榜"
            :books="masterWorksRanking"
            @bookClick="handleBookClick"
          />
          <BookRankingCard
            title="热读榜"
            :books="hotBooksRanking"
            @bookClick="handleBookClick"
          />
        </div>
      </div>
      
      <!-- 分类部分 -->
      <div class="categories-section">
        <div class="section-header">
          <h2 style="font-size: 20px;font-weight: bold">书籍分类</h2>
          <!-- 修改点: 添加“查看全部”链接 -->
          <a href="/categories" class="view-all-link">查看全部 ></a>
        </div>
        <div class="categories-grid-reused">
          <BookItem
            v-for="category in bookCategories"
            :key="category.id"
            :book="category"
            @bookClick="handleCategoryClick"
          />
        </div>
      </div>
    </main>
    
    <!-- 登录模态框 -->
    <div v-if="showLoginModal" class="login-modal-overlay">
      <div class="login-modal">
        <LoginSignupCard ref="loginSignupCardRef" @login="handleLogin" @signup="handleSignup" @close="closeLoginModal" />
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
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router' 
import SearchBox from '../components/SearchBox.vue'
import BookItem from '../components/BookItem.vue'
import RecommendedBookCard from '../components/RecommendedBookCard.vue'
import BookRankingCard from '../components/BookRankingCard.vue'
import LoginSignupCard from '../components/LoginSignupCard.vue'
import ProfileModal from '../components/ProfileModal.vue'

const router = useRouter() // 2. 初始化 router
// 搜索关键词
const searchKeyword = ref('')

// 登录状态管理
const isLoggedIn = ref(false)
const showLoginModal = ref(false)
const showProfileModalFlag = ref(false)
const userInfo = ref({
  name: '',
  email: '',
  avatar: ''
})

// 登录/注册卡片引用
const loginSignupCardRef = ref(null)

// 键盘事件处理函数
const handleKeyDown = (event) => {
  // 如果按下了ESC键并且登录模态框是打开的
  if (event.key === 'Escape' && showLoginModal.value) {
    attemptCloseLoginModal();
  }
};

// 添加键盘事件监听器
window.addEventListener('keydown', handleKeyDown);

// 在组件卸载时移除事件监听器
onUnmounted(() => {
  window.removeEventListener('keydown', handleKeyDown);
})

// 书籍数据
const topBooks = ref([])
const recommendedBooks = ref([])

// 榜单数据
const newBooksRanking = ref([])
const totalBooksRanking = ref([])
const masterWorksRanking = ref([])
const hotBooksRanking = ref([])

// 定义固定的分类
const bookCategories = ref([
  { id: 'novel', title: '精品小说', author: '', cover: '' },
  { id: 'literature', title: '文学大家', author: '', cover: '' },
  { id: 'history', title: '历史经典', author: '', cover: '' },
  { id: 'art', title: '艺术殿堂', author: '', cover: '' },
  { id: 'science_fiction', title: '科幻世界', author: '', cover: '' },
  { id: 'suspense', title: '悬疑推理', author: '', cover: '' },
  { id: 'biography', title: '人物传记', author: '', cover: '' },
  { id: 'economics', title: '经管励志', author: '', cover: '' },
  { id: 'philosophy', title: '哲学思辨', author: '', cover: '' },
  { id: 'life', title: '生活社科', author: '', cover: '' },
  { id: 'romance', title: '青春言情', author: '', cover: '' },
  { id: 'education', title: '教育成长', author: '', cover: '' },
]);

// 生成指定范围内的随机整数
const getRandomInt = (min, max) => {
  min = Math.ceil(min);
  max = Math.floor(max);
  return Math.floor(Math.random() * (max - min + 1)) + min;
};

// 处理搜索
const handleSearch = (keyword) => {
  if (!keyword || !keyword.trim()) return
  // 跳转到搜索页，并携带 query 参数
  router.push({ 
    path: '/search', 
    query: { q: keyword.trim() } 
  })
}

// 处理书籍点击
const handleBookClick = (book) => {
  console.log('点击书籍:', book.title)
}

// 分类点击处理函数
const handleCategoryClick = (category) => {
  console.log('点击分类:', category.title);
}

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
  // 显示登录成功提示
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

// 从JSON文件获取书籍数据
onMounted(async () => {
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
  
  try {
    const response = await fetch('/homePage/we_read_books_selenium_top_40.json')
    if (!response.ok) {
      throw new Error('Failed to fetch book data')
    }
    const allBooks = await response.json()
    
    console.log('All books data:', allBooks)
    
    // "继续阅读" - 前8本
    topBooks.value = allBooks.slice(0, 8).map((book, index) => ({
      id: book.link || `book-${index + 1}`,
      cover: book.cover_image,
      title: book.title,
      author: book.author,
      link: book.link
    }))
    
    // "猜你喜欢" - 接下来4本
    recommendedBooks.value = allBooks.slice(8, 12).map((book, index) => ({
      id: book.link || `book-${8 + index + 1}`,
      cover: book.cover_image,
      title: book.title,
      author: book.author,
      description: book.description || '这是一本值得阅读的好书，内容丰富，值得一读。',
      category: '精选推荐',
      rating: parseFloat(book.recommendation_percent) || 8.5,
      link: book.link,
      reading_count: book.reading_count || 0,
      recommendation_percent: book.recommendation_percent || '80%'
    }))
    
    // 榜单数据
    newBooksRanking.value = allBooks.slice(12, 18).map((book, index) => ({
      id: book.link || `new-book-${index + 1}`,
      cover: book.cover_image,
      title: book.title,
      author: book.author,
      recommendation_percent: book.recommendation_percent || '80%',
      reading_count: book.reading_count || 0,
      link: book.link
    }))
    
    totalBooksRanking.value = allBooks.slice(18, 24).map((book, index) => ({
      id: book.link || `total-book-${index + 1}`,
      cover: book.cover_image,
      title: book.title,
      author: book.author,
      recommendation_percent: book.recommendation_percent || '80%',
      reading_count: book.reading_count || 0,
      link: book.link
    }))
    
    masterWorksRanking.value = allBooks.slice(24, 30).map((book, index) => ({
      id: book.link || `master-book-${index + 1}`,
      cover: book.cover_image,
      title: book.title,
      author: book.author,
      recommendation_percent: book.recommendation_percent || '80%',
      reading_count: book.reading_count || 0,
      link: book.link
    }))
    
    hotBooksRanking.value = allBooks.slice(30, 36).map((book, index) => ({
      id: book.link || `hot-book-${index + 1}`,
      cover: book.cover_image,
      title: book.title,
      author: book.author,
      recommendation_percent: book.recommendation_percent || '80%',
      reading_count: book.reading_count || 0,
      link: book.link
    }))

    // 动态填充分类卡的封面和书籍数量
    bookCategories.value = bookCategories.value.map((category, index) => {
      if (allBooks[index]) {
        category.cover = allBooks[index].cover_image;
      } else {
        category.cover = 'https://via.placeholder.com/70x80?text=封面';
      }
      category.author = `共 ${getRandomInt(1000, 10000)} 本`;
      return category;
    });
    
  } catch (error) {
    console.error('Error fetching book data:', error)
  }
})
</script>

<style scoped>
/* 全局样式重置 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
.zhiyue-read-home{
  width: 100%;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}
.header-content{
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-start;
  background-color: #edeef0;
  height: 270px;
}

.logo{
  font-family: "KaiTi", "楷体", "宋体", sans-serif;
  font-size: 30px;
  font-weight: bold;
  display: flex;
  align-items: center;
  color: #181818;
  margin-top: 40px;
}

#logo-pic{
  margin-right: 10px;
}

.hot-search-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.hot-tag {
  padding: 6px 15px;
  background-color: #e8e8e8;
  border-radius: 15px;
  color: #646464;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.hot-tag:hover {
  background-color: #dddddd;
  color: #333;
  transform: translateY(-2px);
}

.content {
  color: #333;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-start;
  width: 100%;
  flex: 1;
  min-height: 800px;
  background-color: #f9f9f9;
  padding: 60px 20px;
}

.continue-reading {
  width: 100%;
  max-width: 1200px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.continue-reading h2 {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin: 0;
  text-align: left;
}

.my-bookshelf {
  display: flex;
  align-items: center;
  gap: 10px;
}

.my-bookshelf span {
  font-size: 18px;
  color: #666;
}
.bookshelf-link{
  font-size: 16px;
  color: #316be1;
  text-decoration: none;
}
.bookshelf-link:hover {
  text-decoration: underline;
}

/* 登录按钮样式 - 修改为与"我的书架"文字样式一致 */
.login-btn {
  font-size: 16px;
  color: #316be1;
  text-decoration: none;
  cursor: pointer;
  margin-left: 10px;
  padding: 0;
  background: none;
  border: none;
  border-radius: 0;
  transition: all 0.3s ease;
}

.login-btn:hover {
  text-decoration: underline;
  background: none;
  transform: none;
}

.bookshelf-link:hover {
  text-decoration: underline;
}

.books-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  grid-template-rows: 100px 100px;
  gap: 20px;
}

.recommended-books {
  width: 100%;
  max-width: 1200px;
  margin-top: 60px;
}

.recommended-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.rankings-section {
  width: 100%;
  max-width: 1200px;
  margin-top: 60px;
}

.rankings-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.categories-section {
  width: 100%;
  max-width: 1200px;
  margin-top: 60px;
  margin-bottom: 80px;
}

.categories-grid-reused {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

/* 修改点: 新增“查看全部”链接的样式 */
.view-all-link {
  font-size: 14px;
  color: #646464;
  text-decoration: none;
  cursor: pointer;
  transition: color 0.3s;
}

.view-all-link:hover {
  color: #316be1;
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
}

.login-btn:hover {
  background-color: #2458c7;
  transform: translateY(-2px);
}

/* 用户信息样式 */
.user-info {
  position: relative;
  margin-left: 10px;
}

.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: #316be1;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s ease;
  overflow: hidden;
}

.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-avatar:hover {
  transform: scale(1.05);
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
  word-break: break-all;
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
}

.logout-btn:hover {
  background-color: #e8e8e8;
  color: #333;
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
}

.profile-btn:hover {
  background-color: #e6f0ff;
}

/* 登录模态框样式 */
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

/* 确认对话框样式 */
.confirm-dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1001;
}

.confirm-dialog {
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  padding: 24px;
  max-width: 400px;
  width: 90%;
  animation: dialogFadeIn 0.3s ease;
}

@keyframes dialogFadeIn {
  from {
    opacity: 0;
    transform: scale(0.8);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

.confirm-dialog-content h3 {
  margin-top: 0;
  margin-bottom: 16px;
  color: #333;
  font-size: 18px;
  font-weight: 600;
}

.confirm-dialog-content p {
  margin: 0 0 24px 0;
  color: #666;
  font-size: 16px;
  line-height: 1.5;
}

.confirm-dialog-buttons {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.confirm-btn {
  padding: 8px 16px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  border: none;
}

.confirm-btn.cancel {
  background-color: #f5f5f5;
  color: #666;
}

.confirm-btn.cancel:hover {
  background-color: #e8e8e8;
}

.confirm-btn.confirm {
  background-color: #316be1;
  color: white;
}

.confirm-btn.confirm:hover {
  background-color: #2458c7;
}


/* 响应式设计 */
@media (max-width: 1024px) {
  .books-grid {
    grid-template-columns: repeat(3, 1fr);
    grid-template-rows: auto;
  }
  
  .recommended-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .rankings-grid {
    grid-template-columns: 1fr;
    height: auto;
  }
  
  .categories-grid-reused {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .books-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .recommended-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .rankings-grid {
    grid-template-columns: 1fr;
  }
  
  .categories-grid-reused {
    grid-template-columns: repeat(2, 1fr);
  }
  
}

@media (max-width: 480px) {
  .books-grid {
    grid-template-columns: 1fr;
  }
}
</style>