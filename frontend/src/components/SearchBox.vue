<template>
  <!-- 
    1. @submit.prevent: 阻止表单默认提交刷新页面，触发 search 事件
  -->
  <form class="form" @submit.prevent="handleSearch">
    <!-- 搜索按钮 type="submit" 触发表单提交 -->
    <button type="submit" class="search-btn">
      <svg width="17" height="16" fill="none" xmlns="http://www.w3.org/2000/svg" role="img" aria-labelledby="search">
        <path d="M7.667 12.667A5.333 5.333 0 107.667 2a5.333 5.333 0 000 10.667zM14.334 14l-2.9-2.9" stroke="currentColor" stroke-width="1.333" stroke-linecap="round" stroke-linejoin="round"></path>
      </svg>
    </button>
    
    <!-- 
      2. :value + @input: 实现 v-model
    -->
    <input 
      class="input" 
      placeholder="需要搜索书籍吗？" 
      type="text"
      :value="modelValue" 
      @input="$emit('update:modelValue', $event.target.value)"
    >
    
    <!-- 
      3. 清除按钮 type="button" 防止触发 submit，点击清空
    -->
    <button class="reset" type="button" @click="handleClear">
      <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
        <path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12"></path>
      </svg>
    </button>
  </form>
</template>

<script setup>
// 接收父组件传入的值
const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  }
})

// 定义事件
const emit = defineEmits(['update:modelValue', 'search'])

// 处理搜索（回车或点击放大镜）
const handleSearch = () => {
  emit('search', props.modelValue)
}

// 处理清除
const handleClear = () => {
  emit('update:modelValue', '')
  // 可选：如果需要在清除后自动触发搜索空值（重置列表），取消下面注释
  // emit('search', '') 
}
</script>

<style scoped>
/* From Uiverse.io by satyamchaudharydev */
.form button {
  border: none;
  background: none;
  color: #8b8ba7;
  cursor: pointer; /* 新增：让鼠标变手型 */
}

/* styling of whole input container */
.form {
  --timing: 0.3s;
  /* 修改：宽度改为 100%，由父组件容器决定宽度，更灵活 */
  --width-of-input: 100%; 
  --height-of-input: 50px;
  --border-height: 2px;
  --input-bg: #fff;
  --border-color: #afafaf;
  --border-radius: 30px;
  --after-border-radius: 1px;
  position: relative;
  width: var(--width-of-input);
  height: var(--height-of-input);
  display: flex;
  align-items: center;
  padding-inline: 0.8em;
  border-radius: var(--border-radius);
  transition: border-radius 0.5s ease;
  background: var(--input-bg,#fff);
}

/* styling of Input */
.input {
  font-size: 0.9rem;
  background-color: transparent;
  width: 100%;
  height: 100%;
  padding-inline: 0.5em;
  padding-block: 0.7em;
  border: none;
}

/* styling of animated border */
.form:before {
  content: "";
  position: absolute;
  background: var(--border-color);
  transform: scaleX(0);
  transform-origin: center;
  width: 100%;
  height: var(--border-height);
  left: 0;
  bottom: 0;
  border-radius: 1px;
  transition: transform var(--timing) ease;
}

/* Hover on Input */
.form:focus-within {
  border-radius: var(--after-border-radius);
}

input:focus {
  outline: none;
}

/* here is code of animated border */
.form:focus-within:before {
  transform: scale(1);
}

/* styling of close button */
.reset {
  border: none;
  background: none;
  opacity: 0;
  visibility: hidden;
  transition: opacity 0.2s; /* 新增过渡 */
}

/* close button shown when input has text (Vue value binding compatible via CSS trick) */
input:not(:placeholder-shown) ~ .reset {
  opacity: 1;
  visibility: visible;
}

/* sizing svg icons */
.form svg {
  width: 17px;
  margin-top: 3px;
}
</style>