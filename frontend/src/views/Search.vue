<template>
  <div class="search-page-wrapper">
    <!-- 
      1. 头部区域 
    -->
    <header class="header-content">
      <!-- Logo -->
      <div class="logo" @click="goHome" style="cursor: pointer;">
        <img src="../assets/logo.svg" alt="logo" width="50" height="50" id="logo-pic">
        <span>知阅读书</span>
      </div>

      <!-- 搜索行：包含 返回按钮 和 搜索框 -->
      <div class="search-row">
        <!-- 返回按钮 -->
        <div class="back-btn" @click="goHome" title="返回主页">
          <svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M15 19L8 12L15 5" stroke="#666" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </div>

        <!-- 搜索框容器 -->
        <div class="search-box-wrapper">
          <SearchBox 
            v-model="keyword" 
            @search="doSearch"
          />
        </div>
      </div>

      <!-- 最近热搜 -->
      <div class="popular" style="margin-top: 30px;">
        <div style="display: flex; align-items: center; gap: 20px;">
          <div style=" color: #858585;">最近热搜</div>
          <div class="hot-search-tags">
            <span class="hot-tag" @click="handleHotClick('明朝那些事儿')">明朝那些事儿</span>
            <span class="hot-tag" @click="handleHotClick('活着')">活着</span>
            <span class="hot-tag" @click="handleHotClick('草房子')">草房子</span>
            <span class="hot-tag" @click="handleHotClick('骆驼祥子')">骆驼祥子</span>
          </div>
        </div>
      </div>
    </header>

    <!-- 
      2. 内容区域：展示搜索结果
    -->
    <main class="content">
      <div class="result-container">
        <!-- 状态提示 -->
        <div v-if="loading" class="status-msg">正在搜索...</div>
        <div v-else-if="hasSearched && bookList.length === 0" class="status-msg">
          未找到与“{{ keyword }}”相关的书籍
        </div>
        
        <!-- 书籍列表 -->
        <div v-else class="book-list">
          <div class="result-header" v-if="bookList.length > 0">
            共找到 {{ bookList.length }} 本相关书籍
          </div>

          <div 
            v-for="book in bookList" 
            :key="book.bookId" 
            class="book-row-item"
            @click="handleBookClick(book.bookId)"
          >
            <!-- 左侧封面 -->
            <div class="book-cover-wrapper">
              <img 
                :src="book.cover || defaultCover" 
                alt="封面" 
                class="book-cover"
                @error="handleImgError"
              />
            </div>
            
            <!-- 右侧信息 -->
            <div class="book-info">
              <div class="info-top">
                <!-- 标题 (高亮关键词) -->
                <h3 class="book-title" v-html="highlightKeyword(book.title)"></h3>
                <!-- 作者 (从全量列表中匹配得到的) -->
                <div class="book-author">{{ book.author }}</div>
              </div>
              
              <div class="info-bottom">
                <div class="book-desc" v-if="book.description">{{ book.description }}</div>
                <div class="book-meta">
                  <span class="meta-label">推荐值</span>
                  <span class="recommend-score">{{ book.recommendScore || '85%' }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import SearchBox from '../components/SearchBox.vue'

const route = useRoute()
const router = useRouter()

const keyword = ref('')
const bookList = ref([])
const loading = ref(false)
const hasSearched = ref(false)
const defaultCover = 'https://ts1.tc.mm.bing.net/th/id/OIP-C.BzFs4yTXl70W6LZVacM7QAAAAA?cb=ucfimg2&ucfimg=1&rs=1&pid=ImgDetMain&o=7&rm=3' 

// 【新增】本地封面映射表：BookId -> 文件名
const localCoverMap = {
  '2f5b5e71-c21e-4f9c-8e21-4d26f5c2559f': 'MingHistory.jpg',
  // 如果有其他书，继续在这里添加：
  // '其他书ID': '其他文件名.jpg'
}

// 【新增】获取封面的工具函数
const getCoverImage = (bookId) => {
  // 1. 先看有没有在映射表中定义本地图片
  const fileName = localCoverMap[bookId]
  if (fileName) {
    try {
      // 相对路径 ../assets/covers/
      return new URL(`../assets/covers/${fileName}`, import.meta.url).href
    } catch (e) {
      console.error('本地封面加载失败', e)
    }
  }
  // 2. 如果没有本地图片，返回默认图
  return defaultCover
}
// 缓存所有书籍信息 Map (key: bookId, value: bookInfo)
const allBooksMap = ref(new Map())

// 返回主页
const goHome = () => {
  router.push('/')
}

// 1. 获取所有书籍信息 (为了拿到作者名)
const fetchAllBooks = async () => {
  if (allBooksMap.value.size > 0) return // 如果已有缓存则不重复请求

  try {
    const res = await fetch('/api/book/list')
    const result = await res.json()
    if (result.code === '200' && result.data) {
      result.data.forEach(book => {
        allBooksMap.value.set(book.bookId, book)
      })
    }
  } catch (error) {
    console.error('获取书籍列表失败:', error)
  }
}

// 初始化
onMounted(async () => {
  // 页面加载时先预取书籍列表，以便后续匹配作者
  await fetchAllBooks()

  if (route.query.q) {
    keyword.value = route.query.q
    doSearch(route.query.q)
  }
})

// 监听路由参数变化
watch(() => route.query.q, (newVal) => {
  if (newVal && newVal !== keyword.value) {
    keyword.value = newVal
    doSearch(newVal)
  }
})

// 热搜点击
const handleHotClick = (tag) => {
  keyword.value = tag
  doSearch(tag)
}

// 2. 执行搜索逻辑
const doSearch = async (val) => {
  const searchTerm = val || keyword.value
  if (!searchTerm.trim()) return

  // 更新 URL query
  if (route.query.q !== searchTerm) {
    router.replace({ query: { q: searchTerm } })
  }

  loading.value = true
  hasSearched.value = true
  bookList.value = []

  try {
    // 确保字典库已加载
    await fetchAllBooks()

    // 调用搜索接口
    const res = await fetch(`/api/book/search/by-title?keyword=${encodeURIComponent(searchTerm)}`)
    const result = await res.json()

    if (result.code === '200' && result.data) {
      bookList.value = result.data.map(searchItem => {
        // A. 在全量 Map 中查找完整信息(包含作者)
        const fullBookInfo = allBooksMap.value.get(searchItem.bookId)
        
        // B. 获取作者
        let authorName = '未知作者'
        if (fullBookInfo && fullBookInfo.author) {
          authorName = fullBookInfo.author.trim()
        }

        // C. 处理标题：去掉 .epub/.txt 后缀
        const cleanTitle = (searchItem.title || '').replace(/\.[^/.]+$/, "")

        return {
          bookId: searchItem.bookId,
          title: cleanTitle,
          author: authorName,
          cover: searchItem.coverUrl || getCoverImage(searchItem.bookId), // 使用接口返回的coverUrl，如果没有则使用本地图片
          description: searchItem.description,
          recommendScore: '92%'
        }
      })
    }
  } catch (error) {
    console.error('搜索出错:', error)
  } finally {
    loading.value = false
  }
}

// 关键词高亮
const highlightKeyword = (text) => {
  if (!keyword.value) return text
  const reg = new RegExp(keyword.value, 'gi')
  return text.replace(reg, match => `<span style="color: #e8554e;">${match}</span>`)
}

const handleImgError = (e) => {
  e.target.src = defaultCover
}



const handleBookClick = (bookId) => {
  // 使用 Vue Router 跳转到阅读页
  // 这里的 params: { bookId } 对应路由配置中的 /reader/:bookId
  router.push({ 
    name: 'Reader', 
    params: { bookId: String(bookId) } 
  })
}
</script>

<style scoped>
/* 页面整体布局 */
.search-page-wrapper {
  width: 100%;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f9f9f9;
}

/* Header 区域 */
.header-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-start;
  background-color: #edeef0;
  height: 270px;
  width: 100%;
  flex-shrink: 0;
}

.logo {
  font-family: "KaiTi", "楷体", "宋体", sans-serif;
  font-size: 30px;
  font-weight: bold;
  display: flex;
  align-items: center;
  color: #181818;
  margin-top: 40px;
}

#logo-pic {
  margin-right: 10px;
}

/* 搜索行布局 */
.search-row {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-top: 30px;
  width: 700px;
  max-width: 90vw;
}

.search-box-wrapper {
  flex: 1; /* 搜索框占据剩余空间 */
}

/* 返回按钮样式 */
.back-btn {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  cursor: pointer;
  background-color: #fff;
  transition: all 0.2s ease;
  box-shadow: 0 2px 6px rgba(0,0,0,0.05);
}

.back-btn:hover {
  background-color: #e6e6e6;
  transform: translateX(-2px);
}

.back-btn svg path {
  stroke: #666;
}

.back-btn:hover svg path {
  stroke: #333;
}

/* 热搜标签样式 */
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

/* 内容区域样式 */
.content {
  flex: 1;
  display: flex;
  justify-content: center;
  padding: 40px 20px;
}

.result-container {
  width: 100%;
  max-width: 800px;
}

.status-msg {
  text-align: center;
  color: #999;
  font-size: 16px;
  margin-top: 40px;
}

.result-header {
  font-size: 14px;
  color: #999;
  margin-bottom: 15px;
  padding-left: 4px;
}

.book-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

/* 书籍列表卡片 */
.book-row-item {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  gap: 20px;
  cursor: pointer;
  transition: box-shadow 0.2s ease, transform 0.2s ease;
  border: 1px solid transparent;
}

.book-row-item:hover {
  box-shadow: 0 8px 20px rgba(0,0,0,0.06);
  transform: translateY(-2px);
}

.book-cover-wrapper {
  flex-shrink: 0;
  width: 80px;
  height: 110px;
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
  border-radius: 6px;
  overflow: hidden;
  background-color: #f0f0f0;
}

.book-cover {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.book-row-item:hover .book-cover {
  transform: scale(1.05);
}

.book-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.book-title {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin: 0 0 8px 0;
  line-height: 1.4;
}

.book-author {
  font-size: 14px;
  color: #666;
}

.info-bottom {
  margin-top: auto;
}

.book-desc {
  font-size: 13px;
  color: #888;
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.6;
}

.book-meta {
  display: flex;
  align-items: center;
  font-size: 12px;
}

.meta-label {
  color: #aaa;
  margin-right: 4px;
}

.recommend-score {
  color: #e88025;
  font-weight: bold;
  font-size: 14px;
}
</style>