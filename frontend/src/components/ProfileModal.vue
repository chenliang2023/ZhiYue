<template>
  <div class="profile-modal" v-if="isVisible">
    <div class="profile-card">
      <div class="profile-header">
        <h2>个人信息</h2>
        <button class="close-btn" @click="closeModal">×</button>
      </div>
      
      <div class="profile-content">
        <!-- 头像部分 -->
        <div class="avatar-section">
          <div class="avatar-container" @click="triggerFileInput">
            <img 
              v-if="avatarPreview || userInfo.avatar || userInfo.avatarUrl"
              :src="avatarPreview || userInfo.avatar || userInfo.avatarUrl" 
              alt="用户头像" 
              class="avatar-img"
            >
            <div v-else class="upload-placeholder">
              <span>+</span>
            </div>
            <div class="avatar-overlay">
              <span>{{ avatarPreview || userInfo.avatar || userInfo.avatarUrl ? '更换头像' : '上传头像' }}</span>
            </div>
          </div>
          <input 
            ref="fileInput" 
            type="file" 
            accept="image/*" 
            @change="handleAvatarChange"
            style="display: none;"
          >
        </div>
        
        <!-- 表单部分 -->
        <form @submit.prevent="handleSubmit">
          <div class="form-group">
            <label>用户名</label>
            <input 
              type="text" 
              v-model="form.username" 
              class="form-input"
              :class="{ 'error-shake': errors.username }"
              placeholder="请输入用户名"
              @input="errors.username = ''"
            >
            <div class="error-message" v-if="errors.username">{{ errors.username }}</div>
          </div>
          
          <div class="form-group">
            <label>邮箱</label>
            <input 
              type="text" 
              v-model="form.email" 
              class="form-input"
              :class="{ 'error-shake': errors.email }"
              placeholder="请输入邮箱"
              @input="errors.email = ''"
            >
            <div class="error-message" v-if="errors.email">{{ errors.email }}</div>
          </div>
          
          <div class="form-group">
            <label>修改密码</label>
            <input 
              type="password" 
              v-model="form.password" 
              class="form-input"
              :class="{ 'error-shake': errors.password }"
              placeholder="留空则不修改密码"
              @input="errors.password = ''"
            >
            <div class="error-message" v-if="errors.password">{{ errors.password }}</div>
          </div>
          
          <div class="form-group" v-if="form.password">
            <label>确认密码</label>
            <input 
              type="password" 
              v-model="form.confirmPassword" 
              class="form-input"
              placeholder="请再次输入密码"
            >
          </div>
          
          <div class="form-group" v-if="errors.general">
            <div class="error-message general-error">{{ errors.general }}</div>
          </div>
          
          <div class="form-actions">
            <button type="button" class="cancel-btn" @click="closeModal">取消</button>
            <button type="submit" class="save-btn" :disabled="isSubmitting">
              {{ isSubmitting ? '保存中...' : '保存' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, watch } from 'vue';
import { updateProfile, uploadAvatar, getCurrentUser } from '../api/auth';

// 组件属性
const props = defineProps({
  isVisible: {
    type: Boolean,
    default: false
  },
  userInfo: {
    type: Object,
    required: true
  }
});

// 组件事件
const emit = defineEmits(['close', 'update']);

// 文件输入引用
const fileInput = ref(null);

// 表单数据
const form = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: ''
});

// 错误状态管理
const errors = reactive({
  username: '',
  email: '',
  password: '',
  general: ''
});

// 头像预览
const avatarPreview = ref(null);

// 提交状态
const isSubmitting = ref(false);

// 头像文件
const avatarFile = ref(null);

// 清除所有错误
const clearErrors = () => {
  errors.username = '';
  errors.email = '';
  errors.password = '';
  errors.general = '';
};

// 监听userInfo变化，更新表单数据
watch(() => props.userInfo, (newUserInfo) => {
  if (newUserInfo) {
    form.username = newUserInfo.username || newUserInfo.name || '';
    form.email = newUserInfo.email || '';
    form.password = '';
    form.confirmPassword = '';
    avatarPreview.value = null;
    avatarFile.value = null;
  }
}, { immediate: true });

// 触发文件选择
const triggerFileInput = () => {
  fileInput.value.click();
};

// 处理头像选择
const handleAvatarChange = (event) => {
  const file = event.target.files[0];
  if (file) {
    // 检查文件类型
    if (!file.type.match('image.*')) {
      alert('请选择图片文件');
      return;
    }
    
    // 检查文件大小 (限制为2MB)
    if (file.size > 2 * 1024 * 1024) {
      alert('图片大小不能超过2MB');
      return;
    }
    
    avatarFile.value = file;
    
    // 创建预览
    const reader = new FileReader();
    reader.onload = (e) => {
      avatarPreview.value = e.target.result;
    };
    reader.readAsDataURL(file);
  }
};

// 验证表单
const validateForm = () => {
  clearErrors();
  let hasError = false;
  
  if (!form.username.trim()) {
    errors.username = '请输入用户名';
    hasError = true;
  }
  
  if (!form.email.trim()) {
    errors.email = '请输入邮箱';
    hasError = true;
  }
  
  // 邮箱格式验证
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  if (form.email.trim() && !emailRegex.test(form.email.trim())) {
    errors.email = '请输入有效的邮箱地址';
    hasError = true;
  }
  
  // 如果输入了密码，验证密码和确认密码
  if (form.password) {
    if (form.password.length < 6) {
      errors.password = '密码长度至少为6位';
      hasError = true;
    }
    
    if (form.password !== form.confirmPassword) {
      errors.password = '两次输入的密码不一致';
      hasError = true;
    }
  }
  
  return !hasError;
};

// 处理表单提交
const handleSubmit = async () => {
  if (!validateForm()) {
    return;
  }
  
  isSubmitting.value = true;
  
  try {
    // 更新用户信息
    const updateData = {};
    
    // 只有当值发生变化时才添加到更新数据中
    if (form.username !== (props.userInfo.username || props.userInfo.name)) {
      updateData.username = form.username;
    }
    
    if (form.email !== props.userInfo.email) {
      updateData.email = form.email;
    }
    
    // 如果有新密码，添加到更新数据中
    if (form.password) {
      updateData.password = form.password;
    }
    
    // 如果有新头像，直接添加文件对象到更新数据中
    if (avatarFile.value) {
      updateData.avatarFile = avatarFile.value;
    }
    
    // 只有当有数据需要更新时才调用API
    if (Object.keys(updateData).length > 0) {
      await updateProfile(updateData);
      
      // 更新成功后，重新获取最新的用户信息
      try {
        const userInfoResponse = await getCurrentUser();
        
        // 触发更新事件，传递从服务器获取的最新用户信息
        emit('update', {
          ...userInfoResponse.data,
          username: userInfoResponse.data.username || userInfoResponse.data.name,
          name: userInfoResponse.data.username || userInfoResponse.data.name, // 兼容不同版本的字段
          email: userInfoResponse.data.email,
          avatarUrl: userInfoResponse.data.avatarUrl || userInfoResponse.data.avatar
        });
        
        alert('个人信息更新成功！');
      } catch (fetchError) {
        console.error('获取最新用户信息失败:', fetchError);
        // 如果获取最新信息失败，仍然使用表单中的数据
        emit('update', {
          ...props.userInfo,
          username: form.username,
          name: form.username, // 兼容不同版本的字段
          email: form.email,
          avatarUrl: props.userInfo.avatarUrl || props.userInfo.avatar
        });
        
        alert('个人信息更新成功，但获取最新信息失败，请刷新页面查看最新状态');
      }
    } else {
      // 没有需要更新的数据
      alert('没有需要更新的信息');
    }
    
    // 关闭模态框
    closeModal();
  } catch (error) {
    console.error('更新个人信息失败:', error);
    
    // 处理后端返回的错误响应格式
    let errorMsg = '';
    
    // 尝试从不同位置获取错误消息
    if (error.response && error.response.data) {
      const errorCode = error.response.data.code;
      errorMsg = error.response.data.msg || error.response.data.message || '';
      
      // 根据错误消息内容显示不同的错误信息
      if (errorCode === '400') {
        if (errorMsg.includes('用户名已被占用')) {
          errors.username = '用户名已被占用，请更换一个';
        } else if (errorMsg.includes('邮箱已被占用')) {
          errors.email = '邮箱已被占用，请使用其他邮箱';
        } else if (errorMsg.includes('用户名已存在')) {
          errors.username = '用户名已被占用，请更换一个';
        } else if (errorMsg.includes('邮箱已被注册')) {
          errors.email = '邮箱已被占用，请使用其他邮箱';
        } else if (errorMsg.includes('用户名')) {
          errors.username = errorMsg;
        } else if (errorMsg.includes('邮箱')) {
          errors.email = errorMsg;
        } else if (errorMsg.includes('密码')) {
          errors.password = errorMsg;
        } else {
          // 其他错误默认显示在密码字段
          errors.general = errorMsg || '更新失败，请稍后再试';
        }
      } else {
        // 其他状态码的错误
        errors.general = errorMsg || '更新失败，请稍后再试';
      }
    } else {
      // 尝试直接从error对象获取错误消息
      errorMsg = error.message || error.toString() || '';
      
      // 根据错误消息内容显示不同的错误信息
      if (errorMsg.includes('用户名已被占用')) {
        errors.username = '用户名已被占用，请更换一个';
      } else if (errorMsg.includes('邮箱已被占用')) {
        errors.email = '邮箱已被占用，请使用其他邮箱';
      } else if (errorMsg.includes('用户名已存在')) {
        errors.username = '用户名已被占用，请更换一个';
      } else if (errorMsg.includes('邮箱已被注册')) {
        errors.email = '邮箱已被占用，请使用其他邮箱';
      } else if (errorMsg.includes('用户名')) {
        errors.username = errorMsg;
      } else if (errorMsg.includes('邮箱')) {
        errors.email = errorMsg;
      } else if (errorMsg.includes('密码')) {
        errors.password = errorMsg;
      } else {
        // 其他错误默认显示在通用错误字段
        errors.general = errorMsg || '更新失败，请稍后再试';
      }
    }
  } finally {
    isSubmitting.value = false;
  }
};

// 关闭模态框
const closeModal = () => {
  emit('close');
};
</script>

<style scoped>
.profile-modal {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.profile-card {
  background-color: white;
  border-radius: 12px;
  width: 90%;
  max-width: 500px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.profile-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #f0f0f0;
}

.profile-header h2 {
  margin: 0;
  font-size: 20px;
  color: #333;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  color: #999;
  cursor: pointer;
  padding: 0;
  width: 30px;
  height: 30px;
  display: flex;
  justify-content: center;
  align-items: center;
  border-radius: 50%;
  transition: all 0.2s;
}

.close-btn:hover {
  background-color: #f5f5f5;
  color: #333;
}

.profile-content {
  padding: 24px;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 30px;
  padding-top: 10px;
}

.avatar-container {
  position: relative;
  width: 150px;
  height: 150px;
  border-radius: 50%;
  overflow: hidden;
  margin: 0 auto 20px;
  cursor: pointer;
  border: 3px solid #f0f0f0;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  transition: transform 0.2s ease;
}

.avatar-container:hover {
  transform: scale(1.02);
}

.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  color: white;
  display: flex;
  justify-content: center;
  align-items: center;
  opacity: 0;
  transition: opacity 0.2s;
}

.avatar-container:hover .avatar-overlay {
  opacity: 1;
}

.upload-placeholder {
  width: 100%;
  height: 100%;
  background-color: #f5f5f5;
  display: flex;
  justify-content: center;
  align-items: center;
  color: #999;
  font-size: 48px;
  font-weight: 300;
  line-height: 0.8;
  text-align: center;
  position: relative;
  top: -2px;
  box-sizing: border-box;
  border-radius: 50%;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #333;
}

.error-message {
  color: #ff4d4f;
  font-size: 12px;
  margin-bottom: 6px;
  height: 16px;
  line-height: 16px;
  font-weight: 500;
}

.general-error {
  text-align: center;
  margin-bottom: 10px;
}

.form-input {
  width: 100%;
  height: 40px;
  padding: 0 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}

.form-input:focus {
  outline: none;
  border-color: #43be87;
  box-shadow: 0 0 0 2px rgba(67, 190, 135, 0.2);
}

.form-input.error-shake {
  border-color: #ff4d4f;
  box-shadow: 0 0 0 2px rgba(255, 77, 79, 0.2);
  animation: shake 0.5s ease-in-out;
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  10%, 30%, 50%, 70%, 90% { transform: translateX(-2px); }
  20%, 40%, 60%, 80% { transform: translateX(2px); }
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;
}

.cancel-btn, .save-btn {
  padding: 8px 16px;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.cancel-btn {
  background-color: #f5f5f5;
  color: #666;
  border: 1px solid #ddd;
}

.cancel-btn:hover {
  background-color: #eaeaea;
}

.save-btn {
  background-color: #43be87;
  color: white;
  border: none;
}

.save-btn:hover {
  background-color: #3ca577;
}

.save-btn:disabled {
  background-color: #a0d0bb;
  cursor: not-allowed;
}
</style>