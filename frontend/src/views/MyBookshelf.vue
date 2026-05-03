<template>
  <Header />
  <div class="shelf_container">
    <div class="shelf_header">
      <h2 class="shelf_title">我的书架</h2>
      <div class="shelf_download_app">
        <div class="shelf_download_app_link">
          <span class="shelf_download_app_icon"></span>
        </div>
      </div>
    </div>

    <div class="shelf_list">
      <div class="shelfBook" v-for="book in books" :key="book.title" @click="handleBookClick(book)">
        <div class="wr_bookCover">
          <img :src="book.cover" :alt="book.title" class="wr_bookCover_img" />
        </div>
        <div class="title">{{ book.title }}</div>
      </div>

      <div class="shelfBook shelfBook_add" @click="goToCategories">
        <div class="shelfBook_add_cover">+</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import Header from "@/components/Header.vue";
import { useRouter } from 'vue-router';
import { onMounted, ref } from 'vue';
import { fetchBookList } from '@/api/chapter';

const router = useRouter();

const books = ref([
  {
    title: "明朝那些事儿",
    cover: "/categoryPage/images/history/1_明朝那些事儿（全集）.jpg",
    id: "" // Will be populated on mount
  }
]);

onMounted(async () => {
  try {
    const bookList = await fetchBookList();
    const targetBook = bookList.find(b => b.title.includes("明朝那些事儿"));
    if (targetBook) {
      books.value[0].id = targetBook.bookId;
    }
  } catch (error) {
    console.error("Failed to fetch book list:", error);
  }
});

const handleBookClick = (book) => {
  if (book.id) {
    router.push({ name: 'Reader', params: { bookId: book.id } });
  } else {
    console.warn("Book ID not found for:", book.title);
    // Fallback or alert user
    alert("书籍正在加载中，请稍后再试");
  }
};

const goToCategories = () => {
  router.push({ name: 'Category' });
};
</script>

<style scoped>
.shelf_container {
  max-width: 1100px;
  margin: 40px auto;
  padding: 0 20px;
}

/* 顶部标题栏 */
.shelf_header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.shelf_title {
  font-size: 22px;
  font-weight: 600;
  color: #222;
}


/* 书籍网格 */
.shelf_list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: 20px;
}

.shelfBook {
  text-align: center;
  cursor: pointer;
}

.wr_bookCover {
  width: 100%;
  aspect-ratio: 3/4.2;
  border-radius: 6px;
  overflow: hidden;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.08);
}

.wr_bookCover_img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.title {
  margin-top: 8px;
  font-size: 14px;
  color: #333;
  line-height: 1.3;
}

/* 添加按钮样式 */
.shelfBook_add_cover {
  width: 100%;
  aspect-ratio: 3/4.2;
  border-radius: 6px;
  border: 2px dashed #ccc;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: #bbb;
  cursor: pointer;
  transition: all 0.3s;
}

.shelfBook_add_cover:hover {
  border-color: #007aff;
  color: #007aff;
}
</style>
