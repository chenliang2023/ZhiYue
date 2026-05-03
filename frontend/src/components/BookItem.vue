<template>
  <div class="book-item" @click="handleBookClick">
    <div class="book-cover">
      <img :src="book.cover" :alt="book.title">
    </div>
    <div class="book-info">
      <h3>{{ book.title }}</h3>
      <p>{{ book.author }}</p>
    </div>
  </div>
</template>

<script setup>
const props = defineProps({
  book: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['bookClick'])

const handleBookClick = () => {
  emit('bookClick', props.book)
}
</script>

<style scoped>
.book-item {
  display: flex;
  align-items: center;
  background-color: white;
  border-radius: 8px;
  padding: 15px;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  gap: 15px;
  height: 100%;
  overflow: hidden;
  cursor: pointer;
}

.book-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.15);
}

.book-cover {
  width: 70px;
  height: 80px;
  overflow: hidden;
  border-radius: 4px;
  flex-shrink: 0;
}

.book-cover img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.book-info {
  flex: 1;
  text-align: left;
  min-width: 0;
}

.book-info h3 {
  font-size: 18px;
  color: #333;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.book-info p {
  font-size: 14px;
  color: #666;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .book-cover {
    width: 120px;
    height: 110px;
  }
}

@media (max-width: 480px) {
  .book-cover {
    width: 100px;
    height: 110px;
  }
}
</style>