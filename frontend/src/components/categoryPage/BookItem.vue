<script setup>
import { computed } from 'vue';
import { useRouter } from 'vue-router';
import TagMasterpiece from '../icons/TagMasterpiece.vue';
import TagGoodReview from '../icons/TagGoodReview.vue';
import TagPopular from '../icons/TagPopular.vue';
import TagWorthReading from '../icons/TagWorthReading.vue';

const props = defineProps({
    book: {
        type: Object,
        required: true
    }
})

const router = useRouter();

const handleBookClick = () => {
    if (props.book.id) {
        router.push({ name: 'Reader', params: { bookId: props.book.id } });
    } else {
        // Optional: alert user that this book is not available yet
        // alert("该书籍暂未上架");
    }
};

// 新增：根据推荐率计算要显示的标签类型
const recommendationTag = computed(() => {
  const value = props.book.recommendationRate;
  if (!value) return null;

  if (value >= 93) {
    return 'masterpiece'; // 神作
  }
  if (value >= 90) {
    return 'good-review'; // 好评
  }
  if (value >= 85) {
    return 'popular'; // 人气
  }
  if (value >= 80) {
    return 'worth-reading'; // 值得一读
  }
  return null; // 低于80则不显示特殊标签
});

</script>

<template>
    <div class="book-item" @click="handleBookClick" :class="{ 'clickable': book.id }">
        <!-- 序号 -->
        <div class="book-index">{{ book.index }}</div>

        <!-- 封面图 -->
        <img :src="`/categoryPage/${book.coverImage}`" :alt="book.title" class="book-cover" />

        <!-- 书籍信息 -->
        <div class="book-info">
            <h3 class="book-title">{{ book.title }}</h3>
            <p class="book-author">{{ book.author }}</p>

            <!-- 推荐值和等级 -->
            <div class="rating-container">
                <!-- 修改部分：根据 recommendationTag 动态显示图标组件 -->
                <TagMasterpiece v-if="recommendationTag === 'masterpiece'" />
                <TagGoodReview v-else-if="recommendationTag === 'good-review'" />
                <TagPopular v-else-if="recommendationTag === 'popular'" />
                <TagWorthReading v-else-if="recommendationTag === 'worth-reading'"/>
                
                <!-- 推荐率 (保持不变) -->
                <span class="recommendation-rate">
                    推荐值: {{ book.recommendationRate }}%
                </span>

            </div>

            <!-- 简介 -->
            <p class="book-description">{{ book.description }}</p>
        </div>
    </div>
</template>

<style scoped>
.book-item {
    display: flex;
    align-items: flex-start; /* 垂直方向顶部对齐，防止序号和内容不对齐 */
    gap: 20px;
    padding: 20px;
    border-bottom: 1px solid #f0f0f0;
    transition: background-color 0.3s;
}

.book-item.clickable {
    cursor: pointer;
}

.book-item:hover {
    background-color: #fafafa;
}

.book-item:last-child {
    border-bottom: none;
}

.book-index {
    font-size: 28px;
    font-weight: bold;
    color: #ccc; /* 颜色调浅一些，不那么抢眼 */
    min-width: 40px;
    text-align: center;
    padding-top: 4px; /* 微调对齐 */
    line-height: 1;
}

.book-cover {
    width: 120px;
    height: 160px;
    object-fit: cover;
    border-radius: 4px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    transition: transform 0.3s;
    flex-shrink: 0; /* 防止封面被压缩 */
}

.book-cover:hover {
    transform: scale(1.05);
}

.book-info {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 8px;
}

.book-title {
    font-size: 20px;
    color: #333;
    margin: 0;
    cursor: pointer;
}

.book-title:hover {
    color: #4a9eff;
}

.book-author {
    color: #666;
    font-size: 14px;
    margin: 0;
}

.book-description {
    color: #666;
    font-size: 14px;
    line-height: 1.6;
    margin: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    line-clamp: 2;
    -webkit-box-orient: vertical;
}

/* 推荐值和等级样式 */
.rating-container {
    display: flex;
    align-items: center;
    gap: 12px;
    margin: 4px 0; /* 减小了上下间距 */
    flex-wrap: wrap;
}

.recommendation-rate {
    color: #666;
    font-size: 13px;
    font-weight: 500;
}

.stars {
    display: flex;
    gap: 2px;
}

.star {
    color: #ddd;
    font-size: 16px;
    transition: color 0.3s;
}

.star.filled {
    color: #FFD700;
}

/* 删除了 .rating-badge 相关的样式，因为已经不再使用 */
</style>