<template>
  <div class="simple-component">
    <h2>{{ title }}</h2>
    <p>{{ message }}</p>
    <button @click="handleClick">{{ buttonText }}</button>
  </div>
</template>

<script setup>
import { ref } from 'vue'

// 响应式数据
const title = ref('简单组件')
const message = ref('这是一个简单的Vue组件示例')
const buttonText = ref('点击我')

// 方法
const handleClick = () => {
  message.value = '按钮被点击了！'
}
</script>

<style scoped>
.simple-component {
  padding: 20px;
  border: 1px solid #ddd;
  border-radius: 8px;
  max-width: 400px;
  margin: 20px auto;
  text-align: center;
  background-color: #f9f9f9;
}

h2 {
  color: #42b883;
  margin-bottom: 16px;
}

p {
  margin-bottom: 16px;
  color: #333;
}

button {
  background-color: #42b883;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

button:hover {
  background-color: #369870;
}
</style>