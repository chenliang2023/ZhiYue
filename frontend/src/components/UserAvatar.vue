<template>
  <div class="user-avatar">
    <img 
      v-if="avatarUrl" 
      :src="avatarUrl" 
      alt="用户头像" 
      class="avatar-img"
      @error="handleImgError"
    />
    <div v-else class="avatar-placeholder">
      {{ userName ? userName.charAt(0).toUpperCase() : 'U' }}
    </div>
  </div>
</template>

<script setup>
defineProps({
  avatarUrl: { type: String, default: '' },
  userName: { type: String, default: '' }
})

const handleImgError = (e) => {
  // 图片加载失败时隐藏图片，显示占位符
  e.target.style.display = 'none'
}
</script>

<style scoped>
.user-avatar {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: linear-gradient(135deg, #fbd7a0, #f5b98e);
  border: 2px solid var(--bg-card);
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  color: #fff;
  font-weight: bold;
  font-size: 14px;
}
</style>