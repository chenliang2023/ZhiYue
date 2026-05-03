<script setup>
import { ref } from 'vue';
import Sidebar from '../components/categoryPage/Sidebar.vue'
import BookList from '../components/categoryPage/BookList.vue';
import Header from '../components/Header.vue';

// 保存当前分类
const currentCategory = ref('历史')
// 定义一个函数来处理分类的变化
const handleCategoryChange = (category) => {
  currentCategory.value = category
}
</script>

<template>
  <div class="page-wrapper">
    <Header/>
    <div class="app-container">
      <Sidebar @category-change="handleCategoryChange" />
      <main class="main-content">
        <BookList :currentCategory="currentCategory" />
      </main>
    </div>
  </div>
</template>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.page-wrapper {
  display: flex;
  flex-direction: column;
  padding: 0;
}

/* 让 Header 固定在顶部 */
:deep(.header) {
  position: sticky;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
}

.app-container {
  display: flex;
  min-height: 100vh;
  background-color: #f5f5f5;
  /* margin-top: 54.2px; Header 高度 */
}

.main-content {
  flex: 1;
  padding: 0px;
  margin-left: 220px; /* 为固定的侧边栏留出空间 */
  overflow-y: auto;
}
</style>