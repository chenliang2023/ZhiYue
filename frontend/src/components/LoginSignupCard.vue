<template>

    <div class="login-card" :class="{ 'signup-mode': isSignUp }">
      <div class="card-header">
        <h2 class="card-title">{{ isSignUp ? '注册账号' : '登录' }}</h2>
        <button class="close-btn" @click="$emit('close')">×</button>
      </div>
      <div class="tab-switch">
        <span
          class="tab-item"
          :class="{ active: !isSignUp }"
          @click="isSignUp = false"
        >登录</span>
        <span
          class="tab-item"
          :class="{ active: isSignUp }"
          @click="isSignUp = true"
        >注册</span>
      </div>

      <div class="card-body">
        <!-- 登录模式下显示用户头像 -->
        <div class="user-avatar-container" v-if="!isSignUp && fetchedAvatar">
          <img :src="fetchedAvatar" alt="用户头像" class="user-avatar">
        </div>

        <transition name="form-fade" mode="out-in">
          <form @submit.prevent="isSignUp ? handleSignUp() : handleLogin()" :key="isSignUp ? 'signup' : 'login'">
            <!-- 注册时显示头像上传 -->
            <div class="form-group" v-if="isSignUp">
              <div class="avatar-upload-container">
                <div class="avatar-preview" @click="triggerAvatarUpload">
                  <img
                      v-if="avatarPreview"
                      :src="avatarPreview"
                      alt="头像预览"
                      class="avatar-preview-img"
                  >
                  <div v-else class="avatar-placeholder">
                    <span>+</span>
                    <span class="upload-text">上传头像</span>
                  </div>
                </div>
                <input
                    ref="avatarInput"
                    type="file"
                    accept="image/*"
                    @change="handleAvatarChange"
                    style="display: none;"
                >
                <div class="avatar-upload-info">
                  <span class="upload-hint">点击上传头像 (非必须，支持 JPG/PNG)</span>
                </div>
              </div>
            </div>

            <!-- 注册时显示用户名输入框 -->
            <div class="form-group" v-if="isSignUp">
              <div class="error-message" v-if="errors.name">{{ errors.name }}</div>
              <input
                class="form-input"
                :class="{ 'error-shake': errors.name }"
                placeholder="用户名"
                type="text"
                v-model="signUpForm.name"
                @input="errors.name = ''"
              >
            </div>



            <!-- 邮箱输入框 -->
            <div class="form-group">
              <div class="error-message" v-if="errors.email">{{ errors.email }}</div>
              <input
                class="form-input"
                :class="{ 'error-shake': errors.email }"
                :placeholder="isSignUp ? '邮箱' : '用户名或邮箱'"
                type="text"
                v-model="currentForm.email"
                @input="isSignUp ? (errors.email = '') : handleEmailInput()"
              >
            </div>

            <!-- 密码输入框 -->
            <div class="form-group">
              <div class="error-message" v-if="errors.password">{{ errors.password }}</div>
              <input
                class="form-input"
                :class="{ 'error-shake': errors.password }"
                placeholder="密码"
                type="password"
                v-model="currentForm.password"
                @input="errors.password = ''"
              >
            </div>

            <button 
              class="submit-btn" 
              type="submit"
              :style="{ backgroundColor: isFormValid ? 'rgb(67,190,135)' : 'rgb(171,171,171)' }"
            >
              {{ isSignUp ? '注册并登录' : '登录' }}
            </button>
          </form>
        </transition>
      </div>
    </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue';
import { login, register, uploadAvatar, getUserAvatar } from '../api/auth';

// 定义组件事件
const emit = defineEmits(['login', 'signup', 'close']);

// 控制登录/注册切换
const isSignUp = ref(false);

// 监听登录/注册模式切换，清除错误信息
watch(isSignUp, () => {
  clearErrors();
  // 切换到注册模式时清除获取的头像
  if (isSignUp.value) {
    fetchedAvatar.value = null;
  }
});

// 登录表单数据
const loginForm = ref({
  email: '', // 这里存储用户名或邮箱
  password: ''
});

// 注册表单数据
const signUpForm = ref({
  name: '',
  email: '',
  password: ''
});

// 头像相关
const avatarInput = ref(null);
const avatarPreview = ref(null);
const avatarFile = ref(null);

// 获取的用户头像
const fetchedAvatar = ref(null);

// 错误状态管理
const errors = ref({
  name: '',
  email: '',
  password: ''
});

// 计算属性，根据当前模式返回对应的表单数据
const currentForm = computed(() => {
  return isSignUp.value ? signUpForm.value : loginForm.value;
});

// 计算属性，检查表单是否有效
const isFormValid = computed(() => {
  if (isSignUp.value) {
    return signUpForm.value.name.trim() !== '' && 
           signUpForm.value.email.trim() !== '' && 
           signUpForm.value.password.trim() !== '';
  } else {
    return loginForm.value.email.trim() !== '' && 
           loginForm.value.password.trim() !== '';
  }
});

// 清除所有错误
const clearErrors = () => {
  errors.value = {
    name: '',
    email: '',
    password: ''
  };
};

// 处理邮箱输入，获取用户头像
const handleEmailInput = async () => {
  errors.value.email = '';
  
  // 只在登录模式下获取头像
  if (!isSignUp.value && loginForm.value.email.trim()) {
    try {
      const response = await getUserAvatar(loginForm.value.email.trim());
      if (response.code === '200' && response.data && response.data.avatarUrl) {
        fetchedAvatar.value = response.data.avatarUrl;
      } else {
        fetchedAvatar.value = null;
      }
    } catch (error) {
      // 如果获取头像失败（如用户不存在），不显示头像
      fetchedAvatar.value = null;
    }
  } else {
    // 清空输入时清除头像
    fetchedAvatar.value = null;
  }
};

// 头像上传相关方法
const triggerAvatarUpload = () => {
  avatarInput.value.click();
};

const handleAvatarChange = (event) => {
  const file = event.target.files[0];
  if (file) {
    // 检查文件类型
    if (!file.type.match('image.*')) {
      errors.value.name = '请选择图片文件';
      return;
    }
    
    // 检查文件大小 (限制为2MB)
    if (file.size > 2 * 1024 * 1024) {
      errors.value.name = '图片大小不能超过2MB';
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

// 验证表单并显示错误
const validateForm = () => {
  clearErrors();
  let hasError = false;
  
  // 邮箱格式验证正则表达式
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  
  if (isSignUp.value) {
    if (!signUpForm.value.name.trim()) {
      errors.value.name = '请输入用户名';
      hasError = true;
    }
    if (!signUpForm.value.email.trim()) {
      errors.value.email = '请输入邮箱';
      hasError = true;
    } else if (!emailRegex.test(signUpForm.value.email.trim())) {
      errors.value.email = '请输入有效的邮箱地址';
      hasError = true;
    }
    if (!signUpForm.value.password.trim()) {
      errors.value.password = '请输入密码';
      hasError = true;
    } else if (signUpForm.value.password.trim().length < 6) {
      errors.value.password = '密码长度至少为6位';
      hasError = true;
    }
  } else {
    if (!loginForm.value.email.trim()) {
      errors.value.email = '请输入用户名或邮箱';
      hasError = true;
    }
    if (!loginForm.value.password.trim()) {
      errors.value.password = '请输入密码';
      hasError = true;
    }
  }
  
  return !hasError;
};

// 登录处理函数
const handleLogin = async () => {
  // 验证表单
  if (!validateForm()) {
    return;
  }
  
  try {
    // 调用登录API
    const response = await login({
      account: loginForm.value.email, // 可以是用户名或邮箱
      password: loginForm.value.password
    });
    
    // 检查响应状态
    if (response.code === '200' || response.code === 200) {
      // 登录成功，检查token是否存在
      if (response.data && response.data.token) {
        emit('login', {
          token: response.data.token,
          userInfo: response.data
        });
      } else {
        // 如果没有token，可能是登录失败，抛出错误
        throw new Error('登录失败：未获取到有效的token');
      }
    } else {
      // 后端返回了非200状态码，按错误处理
      const errorCode = response.code;
      const errorMsg = response.msg || response.message || '';
      
      // 根据错误消息内容显示不同的错误信息
      if (errorCode === '400' || errorCode === 400) {
        if (errorMsg && errorMsg.includes('用户不存在') && errorMsg.includes('邮箱')) {
          errors.value.email = '用户不存在，请检查邮箱是否正确';
        } else if (errorMsg && errorMsg.includes('用户不存在') && errorMsg.includes('用户名')) {
          errors.value.email = '用户不存在，请检查用户名是否正确';
        } else if (errorMsg && errorMsg.includes('密码错误')) {
          errors.value.password = '密码错误，请重新输入';
        } else if (errorMsg && (errorMsg.includes('账号') || errorMsg.includes('用户名') || errorMsg.includes('邮箱'))) {
          errors.value.email = errorMsg;
        } else if (errorMsg && errorMsg.includes('密码')) {
          errors.value.password = errorMsg;
        } else {
          // 其他错误，显示在密码字段下方
          errors.value.password = errorMsg || '登录失败，请检查账号和密码';
        }
      } else {
        // 其他错误码的处理
        if (errorMsg && (errorMsg.includes('账号') || errorMsg.includes('用户名') || errorMsg.includes('邮箱'))) {
          errors.value.email = errorMsg;
        } else if (errorMsg && errorMsg.includes('密码')) {
          errors.value.password = errorMsg;
        } else {
          // 其他错误，显示在密码字段下方
          errors.value.password = errorMsg || '登录失败，请检查账号和密码';
        }
      }
    }
  } catch (error) {
    console.error('登录失败:', error);
    
    // 处理后端返回的错误响应格式
    if (error.response && error.response.data) {
      const errorCode = error.response.data.code;
      const errorMsg = error.response.data.msg;
      
      // 根据错误消息内容显示不同的错误信息
      if (errorCode === '400') {
        if (errorMsg && errorMsg.includes('用户不存在') && errorMsg.includes('邮箱')) {
          errors.value.email = '用户不存在，请检查邮箱是否正确';
        } else if (errorMsg && errorMsg.includes('用户不存在') && errorMsg.includes('用户名')) {
          errors.value.email = '用户不存在，请检查用户名是否正确';
        } else if (errorMsg && errorMsg.includes('密码错误')) {
          errors.value.password = '密码错误，请重新输入';
        } else if (errorMsg && (errorMsg.includes('账号') || errorMsg.includes('用户名') || errorMsg.includes('邮箱'))) {
          errors.value.email = errorMsg;
        } else if (errorMsg && errorMsg.includes('密码')) {
          errors.value.password = errorMsg;
        } else {
          // 其他错误，显示在密码字段下方
          errors.value.password = errorMsg || '登录失败，请检查账号和密码';
        }
      } else {
        // 其他错误码的处理
        if (errorMsg && (errorMsg.includes('账号') || errorMsg.includes('用户名') || errorMsg.includes('邮箱'))) {
          errors.value.email = errorMsg;
        } else if (errorMsg && errorMsg.includes('密码')) {
          errors.value.password = errorMsg;
        } else {
          // 其他错误，显示在密码字段下方
          errors.value.password = errorMsg || '登录失败，请检查账号和密码';
        }
      }
    } else {
      // 其他错误
      const errorMsg = error.message || error.toString() || '';
      if (errorMsg && (errorMsg.includes('账号') || errorMsg.includes('用户名') || errorMsg.includes('邮箱'))) {
        errors.value.email = errorMsg;
      } else {
        errors.value.password = errorMsg || '登录失败，请检查账号和密码';
      }
    }
  }
};

// 注册处理函数
const handleSignUp = async () => {
  // 验证表单
  if (!validateForm()) {
    return;
  }
  
  try {
    // 先上传头像（如果有）
    let avatarUrl = null;
    if (avatarFile.value) {
      try {
        const uploadResponse = await uploadAvatar(avatarFile.value);
        // 根据新的API规范处理上传响应
        if (uploadResponse.code !== '200') {
          throw new Error(uploadResponse.msg || '头像上传失败');
        }
        avatarUrl = uploadResponse.data.avatarUrl;
      } catch (uploadError) {
        console.error('头像上传失败:', uploadError);
        errors.value.name = '头像上传失败，请重新选择';
        return;
      }
    }
    
    // 准备注册数据
    const registerData = {
      username: signUpForm.value.name,
      email: signUpForm.value.email,
      password: signUpForm.value.password
    };
    
    // 如果有头像URL，添加到注册数据中
    if (avatarUrl) {
      registerData.avatarUrl = avatarUrl;
    }
    
    // 调用注册API
    const response = await register(registerData);
    
    // 检查响应状态
    if (response.code === '200' || response.code === 200) {
      // 注册成功，触发signup事件给父组件
      emit('signup', {
        token: response.data?.token,
        userInfo: {
          ...response.data,
          avatarUrl: avatarUrl || response.data?.avatarUrl
        },
        email: signUpForm.value.email
      });
      
      // 保存注册的邮箱，用于预填登录表单
      const registeredEmail = signUpForm.value.email;
      
      // 清空表单
      signUpForm.value = {
        name: '',
        email: '',
        password: '',
        confirmPassword: ''
      };
      
      // 清空头像相关数据
      avatarPreview.value = null;
      avatarFile.value = null;
      
      // 切换到登录模式，并预填邮箱
      loginForm.value.email = registeredEmail;
      isSignUp.value = false;
      
    } else {
      // 后端返回了非200状态码，按错误处理
      // 直接在这里处理错误，不抛出异常
      const errorCode = response.code;
      const errorMsg = response.msg || response.message || '';
      
      console.log('直接处理错误，错误码:', errorCode);
      console.log('直接处理错误，错误消息:', errorMsg);
      
      // 根据错误码显示不同的错误信息
      switch (errorCode) {
        case '400':
          // 进一步检查错误消息内容，确保错误信息显示在对应的字段
          if (errorMsg) {
            console.log('检查错误消息内容:', errorMsg);
            if (errorMsg.includes('用户名已存在')) {
              console.log('匹配到用户名已存在');
              errors.value.name = '用户名已存在，请更换一个';
            } else if (errorMsg.includes('邮箱已被注册')) {
              console.log('匹配到邮箱已被注册');
              errors.value.email = '邮箱已被注册，请使用其他邮箱';
            } else if (errorMsg.includes('邮箱格式不正确')) {
              errors.value.email = '邮箱格式不正确';
            } else if (errorMsg.includes('密码长度至少6位')) {
              errors.value.password = '密码长度至少为6位';
            } else if (errorMsg.includes('参数缺失')) {
              errors.value.email = '请填写完整的注册信息';
            } else if (errorMsg.includes('用户名')) {
              errors.value.name = errorMsg;
            } else if (errorMsg.includes('邮箱')) {
              errors.value.email = errorMsg;
            } else if (errorMsg.includes('密码')) {
              errors.value.password = errorMsg;
            } else {
              // 其他错误默认显示在密码字段
              console.log('未匹配到特定错误，显示在密码字段');
              errors.value.password = errorMsg;
            }
          } else {
            console.log('错误消息为空');
            errors.value.password = '注册失败，请稍后重试';
          }
          break;
        default:
          console.log('未匹配到错误码400，当前错误码:', errorCode);
          // 其他状态码的错误
          errors.value.password = errorMsg || '注册失败，请稍后重试';
      }
      return; // 提前返回，不执行后续的catch块
    }
    
  } catch (error) {
    console.error('注册失败:', error);
    
    // 处理后端返回的错误响应格式
    if (error.response && error.response.data) {
      const errorCode = error.response.data.code;
      const errorMsg = error.response.data.msg || error.response.data.message || '';
      
      // 调试信息 - 可以在控制台查看
      console.log('错误码:', errorCode);
      console.log('错误消息:', errorMsg);
      console.log('完整错误响应:', error.response.data);
      
      // 根据错误码显示不同的错误信息
      switch (errorCode) {
        case '400':
          // 进一步检查错误消息内容，确保错误信息显示在对应的字段
          if (errorMsg) {
            console.log('检查错误消息内容:', errorMsg);
            if (errorMsg.includes('用户名已存在')) {
              console.log('匹配到用户名已存在');
              errors.value.name = '用户名已存在，请更换一个';
            } else if (errorMsg.includes('邮箱已被注册')) {
              console.log('匹配到邮箱已被注册');
              errors.value.email = '邮箱已被注册，请使用其他邮箱';
            } else if (errorMsg.includes('邮箱格式不正确')) {
              errors.value.email = '邮箱格式不正确';
            } else if (errorMsg.includes('密码长度至少6位')) {
              errors.value.password = '密码长度至少为6位';
            } else if (errorMsg.includes('参数缺失')) {
              errors.value.email = '请填写完整的注册信息';
            } else if (errorMsg.includes('用户名')) {
              errors.value.name = errorMsg;
            } else if (errorMsg.includes('邮箱')) {
              errors.value.email = errorMsg;
            } else if (errorMsg.includes('密码')) {
              errors.value.password = errorMsg;
            } else {
              // 其他错误默认显示在密码字段
              console.log('未匹配到特定错误，显示在密码字段');
              errors.value.password = errorMsg;
            }
          } else {
            console.log('错误消息为空');
            errors.value.password = '注册失败，请稍后重试';
          }
          break;
        default:
          console.log('未匹配到错误码400，当前错误码:', errorCode);
          // 其他状态码的错误
          errors.value.password = errorMsg || '注册失败，请稍后重试';
      }
    } else {
      // 其他错误
      const errorMessage = error.message || '';
      errors.value.password = errorMessage || '注册失败，请稍后重试';
    }
  }
};

// 暴露组件数据和状态给父组件
defineExpose({
  loginForm,
  signUpForm,
  isSignUp,
  avatarPreview,
  avatarFile
});
</script>

<style scoped>
.login-container {
  font-family: "PingFang SC", "Microsoft YaHei", sans-serif;
  background-color: #f9f9f9;
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  padding: 20px;
}

.login-card {
  background-color: #fff;
  border-radius: 12px;
  border: 1px solid rgba(224, 224, 224, 0.3);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  width: 100%;
  max-width: 400px;
  padding: 30px;
  transition: max-width 0.3s ease;
  position: relative;
}

.login-card.signup-mode {
  max-width: 600px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.card-title {
  font-size: 22px;
  font-weight: 600;
  color: #333;
  margin: 0;
  transition: all 0.3s ease;
}

.close-btn {
  position: absolute;
  top: 20px;
  right: 20px;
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
  z-index: 10;
}

.close-btn:hover {
  background-color: #f5f5f5;
  color: #333;
}

.tab-switch {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
}

.tab-item {
  padding: 10px 20px;
  font-size: 16px;
  color: #666;
  cursor: pointer;
  position: relative;
  transition: color 0.2s;
}

.tab-item.active {
  color: rgb(67,190,135);
  font-weight: 500;
}

.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 0;
  width: 100%;
  height: 2px;
  background-color: rgb(67,190,135);
}

.card-body {
  margin-top: 20px;
}

/* 用户头像显示样式 */
.user-avatar-container {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
}

.user-avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid #f0f0f0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.form-group {
  margin-bottom: 20px;
}

.error-message {
  color: #ff4d4f;
  font-size: 12px;
  margin-bottom: 6px;
  height: 16px;
  line-height: 16px;
  font-weight: 500;
}

.form-input {
  width: 100%;
  height: 44px;
  border: 1px solid rgba(224, 224, 224, 0.5);
  border-radius: 8px;
  background-color: #f8f9fa;
  padding: 0 15px;
  font-size: 15px;
  color: #333;
  outline: none;
  transition: border-color 0.2s, box-shadow 0.2s;
}

.form-input:focus {
  border-color: rgb(67,190,135);
  box-shadow: 0 0 0 2px rgba(67, 190, 135, 0.1);
}

.form-input::placeholder {
  color: #999;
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

.submit-btn {
  width: 100%;
  height: 44px;
  background-color: rgb(67,190,135);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  margin-top: 10px;
}

.submit-btn:hover {
  opacity: 0.9;
  transform: scale(1.05);
}

.submit-btn:active {
  transform: translateY(1px);
}

/* 头像上传样式 */
.avatar-upload-container {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.avatar-preview {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  overflow: hidden;
  cursor: pointer;
  border: 2px dashed #ccc;
  display: flex;
  justify-content: center;
  align-items: center;
  transition: all 0.3s ease;
  margin-bottom: 10px;
}

.avatar-preview:hover {
  border-color: rgb(67,190,135);
  transform: scale(1.05);
}

.avatar-preview-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: #999;
  width: 100%;
  height: 100%;
  box-sizing: border-box;
}

.avatar-placeholder span:first-child {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 5px;
  line-height: 1;
}

.upload-text {
  font-size: 12px;
}

.avatar-upload-info {
  text-align: center;
}

.upload-hint {
  font-size: 12px;
  color: #999;
}

/* 表单切换过渡动画 */
.form-fade-enter-active,
.form-fade-leave-active {
  transition: all 0.3s ease;
}

.form-fade-enter-from {
  opacity: 0;
  transform: translateX(20px);
}

.form-fade-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}
</style>