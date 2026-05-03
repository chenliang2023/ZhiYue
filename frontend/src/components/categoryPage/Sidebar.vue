<!-- 以下是Category下面的边栏设计，目前已经完成初版设计 -->
<script setup>
import { ref } from 'vue';

const categories = ref([
    '历史', '文学', '艺术', '人物传记', '哲学宗教', '计算机', '心理', '社会文化', '个人成长', '经济理财', '政治军事', '童书', '教育学习', '科学技术', '生活百科', '期刊杂志', '原版书', '医学健康', '男生小说', '女生小说'
]);

const activeCategory = ref('历史');
const emit = defineEmits(['category-change']);

const handleCategoryClick = (category) => {
    activeCategory.value = category
    emit('category-change', category)
};
</script>

<template>
    <aside class="sidebar">
        <h2 class="sidebar-title">分类</h2>
        <nav class="category-list">
            <div v-for="(item, index) in categories" 
                :key="index" 
                class="category-item"
                :class="{ active: activeCategory === item }" 
                @click="handleCategoryClick(item)">
                {{ item }}
            </div>
        </nav>
    </aside>
</template>

<style scoped>
.sidebar {
    position: fixed;
    left: 0;
    /* top: 70px; 从 Header 下方开始（Header 高度约 70px） */
    width: 220px;
    height: calc(100vh - 30px); /* 减去 Header 的高度 */
    background: linear-gradient(135deg, #ffffff 0%, #f8f9fa 100%);
    border-right: 1px solid #e8e8e8;
    padding: 24px 0;
    flex-shrink: 0;
    overflow-y: auto;
    overflow-x: hidden;
    z-index: 99; /* 低于 Header 的 z-index */
    box-shadow: 2px 0 12px rgba(0, 0, 0, 0.06);
    backdrop-filter: blur(10px);
    -webkit-backdrop-filter: blur(10px);
    scrollbar-width: none;
    -ms-overflow-style: none;
}

.sidebar::-webkit-scrollbar {
    width: 6px;
}

.sidebar::-webkit-scrollbar-track {
    background: transparent;
}

.sidebar::-webkit-scrollbar-thumb {
    background: transparent;
    border-radius: 3px;
    transition: background 0.3s;
}

/* 鼠标悬停时显示滚动条 */
.sidebar:hover::-webkit-scrollbar-thumb {
    background: rgba(0, 0, 0, 0.2);
}

.sidebar:hover::-webkit-scrollbar-thumb:hover {
    background: rgba(0, 0, 0, 0.3);
}

.sidebar-title {
    padding: 12px 24px;
    font-size: 18px;
    color: #333;
    font-weight: 600;
    margin: 0 0 16px 0;
    letter-spacing: 0.5px;
    position: relative;
}

.sidebar-title::after {
    content: '';
    position: absolute;
    left: 24px;
    right: 24px;
    bottom: -8px;
    height: 2px;
    background: linear-gradient(90deg, #4a9eff 0%, transparent 100%);
}

.category-list {
    margin-top: 8px;
    padding: 0 12px;
}

.category-item {
    padding: 14px 16px;
    margin-bottom: 6px;
    cursor: pointer;
    transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
    color: #555;
    user-select: none;
    border-radius: 10px;
    font-size: 15px;
    position: relative;
    overflow: hidden;
}

.category-item::before {
    content: '';
    position: absolute;
    left: 0;
    top: 50%;
    transform: translateY(-50%);
    width: 3px;
    height: 0;
    background: #4a9eff;
    border-radius: 0 2px 2px 0;
    transition: height 0.25s cubic-bezier(0.4, 0, 0.2, 1);
}

.category-item:hover {
    background-color: rgba(74, 158, 255, 0.08);
    color: #333;
    transform: translateX(4px);
    box-shadow: 0 2px 8px rgba(74, 158, 255, 0.12);
}

.category-item:hover::before {
    height: 60%;
}

.category-item.active {
    background: linear-gradient(135deg, #4a9eff 0%, #357ae8 100%);
    color: white;
    font-weight: 500;
    transform: translateX(4px);
    box-shadow: 0 4px 12px rgba(74, 158, 255, 0.3);
}

.category-item.active::before {
    height: 100%;
    width: 4px;
    background: rgba(255, 255, 255, 0.8);
}

.category-item:active {
    transform: translateX(2px) scale(0.98);
}
</style>
