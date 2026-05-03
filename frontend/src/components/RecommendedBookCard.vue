<template>
  <div class="recommended-book-card" @click="handleBookClick">
    <div class="book-cover-container">
      <img 
        :src="book.cover" 
        :alt="book.title" 
        class="book-cover"
        :title="book.title"
      >
    </div>
    <div class="book-info">
      <h2 class="book-title">{{ book.title }}</h2>
      <p class="book-author">{{ book.author }}</p>
      <p class="book-description">{{ truncatedDescription }}</p>
      <div class="book-meta">
        <span class="book-rating">{{ book.rating }}分</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { defineProps, defineEmits, computed } from 'vue'

// 定义组件接收的属性
const props = defineProps({
  book: {
    type: Object,
    required: true,
    default: () => ({
      id: '',
      cover: '',
      title: '',
      author: '',
      description: '',
      category: '',
      rating: 0
    })
  }
})

// 定义组件发射的事件
const emit = defineEmits(['bookClick'])

// 计算属性：截取描述文字，最多20个字
const truncatedDescription = computed(() => {
  if (!props.book.description) return ''
  return props.book.description.length > 20 ? props.book.description.substring(0, 20) + '...' : props.book.description
})

// 处理书籍点击事件
const handleBookClick = () => {
  emit('bookClick', props.book)
}
</script>

<style scoped>
.recommended-book-card {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background-color: white;
  border-radius: 8px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  height: auto;
}

.recommended-book-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
}

.book-cover-container {
  display: flex;
  justify-content: center;
  margin-bottom: 16px;
}

.book-cover {
  width: 120px;
  height: 168px;
  object-fit: cover;
  border-radius: 4px;
}

.book-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  overflow: hidden;
}

.book-title {
  font-size: 18px;
  color: #333;
  margin: 0 0 8px 0;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
}

.book-author {
  font-size: 14px;
  color: #666;
  margin: 0 0 8px 0;
}

.book-description {
  font-size: 14px;
  color: #888;
  line-height: 1.6;
  margin: 0 0 12px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
}

.book-meta {
  display: flex;
  justify-content: right;
  align-items: center;
  margin-top: auto;
}

.book-category {
  font-size: 13px;
  background-color: #e8f0fe;
  padding: 4px 8px;
  border-radius: 4px;
}

.book-rating {
  font-size: 14px;
  color: #858585;
  font-weight: bold;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .book-cover {
    width: 100px;
    height: 140px;
  }
  
  .book-info {
    text-align: center;
  }
  
  .book-meta {
    justify-content: center;
    gap: 20px;
  }
}
</style>