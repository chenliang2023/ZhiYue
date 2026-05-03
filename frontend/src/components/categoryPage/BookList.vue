<!-- 以下是Category下面的书籍列表设计，目前已经完成初版设计 -->
<script setup>
import { ref, onMounted } from "vue";
import { watch } from "vue";
import BookItem from "./BookItem.vue";
import historyBooks from '@/assets/categoryPage/bookData/history_books.json';
import literatureBooks from '@/assets/categoryPage/bookData/literature_books.json';
import artBooks from '@/assets/categoryPage/bookData/art_books.json';
import biographyBooks from '@/assets/categoryPage/bookData/biography_books.json';
import { fetchBookList } from '@/api/chapter';

const props = defineProps({
    currentCategory: String
});

const booksMap = {
    '历史': historyBooks,
    '文学': literatureBooks,
    '艺术': artBooks,
    '人物传记': biographyBooks,
}
const books = ref(booksMap[props.currentCategory] || historyBooks);
const backendBooks = ref([]);

const matchBooksWithBackend = () => {
    if (backendBooks.value.length === 0) return;
    
    books.value.forEach(book => {
        // Simple matching logic: check if titles share common words or if one contains the other
        // For "明朝那些事儿", backend has "明朝那些事儿(当年明月).epub"
        const matched = backendBooks.value.find(b => {
            // Remove file extension and extra info for comparison
            const cleanBackendTitle = b.title.replace(/\.epub$/i, '').replace(/\(.*\)/, '');
            const cleanFrontendTitle = book.title.replace(/（.*）/, '').replace(/\(.*\)/, '');
            return cleanBackendTitle.includes(cleanFrontendTitle) || cleanFrontendTitle.includes(cleanBackendTitle);
        });
        
        if (matched) {
            book.id = matched.bookId;
        }
    });
};

onMounted(async () => {
    try {
        backendBooks.value = await fetchBookList();
        matchBooksWithBackend();
    } catch (e) {
        console.error("Failed to fetch backend books", e);
    }
});

watch(() => props.currentCategory, (newVal) => {
    books.value = booksMap[newVal] || historyBooks;
    matchBooksWithBackend();
})

</script>

<template>
    <div class="book-list-container">
        <div class="book-list">
            <BookItem v-for="book in books" :key="book.index" :book="book" />
        </div>
    </div>
</template>

<style scoped>
.book-list-container {
    background-color: white;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    overflow: hidden;
}
</style>