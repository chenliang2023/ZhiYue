<template>
  <div class="book-ranking-card">
    <div class="ranking-header">
      <h3>{{ title }}</h3>
      <span class="more-link">查看更多 ></span>
    </div>
    <div class="ranking-books">
      <div 
        v-for="(book, index) in books" 
        :key="book.id || index" 
        class="ranking-item" 
        @click="handleBookClick(book)"
      >
      {{ console.log(`书名: ${book.title}, 推荐值: ${book.recommendation_percent}, 标签类型: ${getRecommendationTagType(book.recommendation_percent)}`) }}
        <div class="book-cover">
          <img 
            :src="book.cover" 
            :alt="book.title" 
            class="cover-image"
            @error="handleImageError"
          />
        </div>

        <div class="ranking-number">
          {{ index + 1 }}
        </div>

        <div class="ranking-book-info">
          <div class="book-title">{{ book.title }}</div>
          <div class="book-author">{{ book.author }}</div>
          <div class="book-stats">
            <span class="stat-item">
              推荐值 {{ book.recommendation_percent || '80%' }}
            </span>
            
            <div class="svg-tag-container">
              <TagMasterpiece v-if="getRecommendationTagType(book.recommendation_percent) === 'masterpiece'" />
              <TagGoodReview v-else-if="getRecommendationTagType(book.recommendation_percent) === 'good-review'" />
              <TagPopular v-else-if="getRecommendationTagType(book.recommendation_percent) === 'popular'" />
              <TagWorthReading v-else-if="getRecommendationTagType(book.recommendation_percent) === 'worth-reading' "/>
            </div>

          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
/* ======== 修改点: 更新导入路径以匹配 ./icons/ 文件夹 ======== */
import TagMasterpiece from './icons/TagMasterpiece.vue';
import TagGoodReview from './icons/TagGoodReview.vue';
import TagPopular from './icons/TagPopular.vue';
import TagWorthReading from './icons/TagWorthReading.vue';

// 定义组件接收的属性
const props = defineProps({
  title: {
    type: String,
    required: true
  },
  books: {
    type: Array,
    required: true,
    default: () => []
  }
})

// 定义组件发射的事件
const emit = defineEmits(['bookClick'])

// 处理书籍点击事件
const handleBookClick = (book) => {
  emit('bookClick', book)
}

// 处理图片加载错误
const handleImageError = (event) => {
  event.target.src = 'https://via.placeholder.com/60x80?text=No+Cover'
}

// 根据推荐值返回对应的标签类型
const getRecommendationTagType = (percentString) => {
  if (!percentString) return null;

  const value = parseFloat(percentString);

  if (value >= 93) {
    return 'masterpiece';
  }
  if (value >= 90) {
    return 'good-review';
  }
  if (value >= 85) {
    return 'popular';
  }
  if (value >= 80) {
    return 'worth-reading'; // 值得一读
  }
  return null; // 低于80则不显示特殊标签
};

</script>

<style scoped>
.book-ranking-card {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  height: 100%;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.ranking-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.ranking-header h3 {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin: 0;
}

.more-link {
  font-size: 14px;
  color: #646464;
  cursor: pointer;
  transition: color 0.3s;
}

.more-link:hover {
  color: #316be1;
}

.ranking-books {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.ranking-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 0;
  cursor: pointer;
  transition: background-color 0.2s;
  border-radius: 4px;
  flex: 1;
  min-width: 0;
}

.ranking-item:hover {
  background-color: #f5f5f5;
}

.ranking-number {
  font-size: 18px;
  font-weight: bold;
  color: #666666;
  flex-shrink: 0;
}

.book-cover {
  flex-shrink: 0;
}

.cover-image {
  width: 60px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.ranking-book-info {
  flex: 1;
  min-width: 0;
}

.book-title {
  font-size: 15px;
  color: #333;
  font-weight: 500;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.book-author {
  font-size: 13px;
  color: #999;
  margin-bottom: 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.book-stats {
  display: flex;
  align-items: center; 
  gap: 8px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #999;
}

.svg-tag-container {
  display: flex;
  align-items: center;
  height: 16px;
}
</style>