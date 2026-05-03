<template>
  <div class="login-page">
    <LoginSignupCard @login="handleLogin" @signup="handleSignup" />
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router';
import LoginSignupCard from '../components/LoginSignupCard.vue';

const router = useRouter();

// 处理登录事件
const handleLogin = (loginData) => {
  console.log('登录数据:', loginData);
  // 这里可以添加登录逻辑，如API调用
  // 示例：登录成功后跳转到首页
  // router.push('/');
};

// 处理注册事件
const handleSignup = (signupData) => {
  console.log('注册成功数据:', signupData);
  // 注册成功后可以保存token或用户信息
  if (signupData.token) {
    // 保存token到sessionStorage（如果request.js没有自动保存）
    sessionStorage.setItem('userToken', signupData.token);
  }
  // 这里可以添加其他注册成功后的逻辑
  // 示例：注册成功后跳转到首页或显示成功消息
  // router.push('/');
};
</script>

<style scoped>
.login-page {
  width: 100%;
  height: 100vh;
  background-color: #f5f5f5;
  display: flex;
  justify-content: center;
  align-items: center;
}
</style>