// 用户认证相关的API请求

import { post, get, upload, setToken } from './request';

// 用户注册
export const register = async (userData) => {
  try {
    const response = await post('/api/user/register', userData);
    
    // 根据新的API规范处理响应
    if (response.code !== '200') {
      const error = new Error(response.msg || '注册失败');
      error.code = response.code;
      throw error;
    }
    
    return response;
  } catch (error) {
    console.error('注册失败:', error);
    throw error;
  }
};

// 登录
export const login = async (credentials) => {
  try {
    const response = await post('/api/user/login', credentials);
    // 保存token到sessionStorage
    if (response.data && response.data.token) {
      setToken(response.data.token);
    }
    return response;
  } catch (error) {
    console.error('登录失败:', error);
    throw error;
  }
};

// 获取当前用户信息
export const getCurrentUser = async () => {
  try {
    const response = await get('/api/user/profile');
    return response;
  } catch (error) {
    console.error('获取用户信息失败:', error);
    throw error;
  }
};

// 上传用户头像
export const uploadAvatar = async (file) => {
  try {
    const formData = new FormData();
    formData.append('file', file);
    
    const response = await upload('/api/user/avatar/upload', formData);
    return response;
  } catch (error) {
    console.error('上传头像失败:', error);
    throw error;
  }
};

// 获取用户头像
export const getUserAvatar = async (account) => {
  try {
    const response = await get('/api/user/avatar', { account });
    return response;
  } catch (error) {
    console.error('获取用户头像失败:', error);
    throw error;
  }
};

// 修改密码
export const changePassword = async (passwordData) => {
  try {
    const response = await post('/api/user/change-password', passwordData);
    return response;
  } catch (error) {
    console.error('修改密码失败:', error);
    throw error;
  }
};

// 更新用户信息
export const updateProfile = async (profileData) => {
  try {
    // 如果有文件需要上传，先上传文件获取URL
    if (profileData.avatarFile instanceof File) {
      try {
        // 上传头像文件
        const formData = new FormData();
        formData.append('file', profileData.avatarFile);
        const uploadResponse = await upload('/api/user/avatar/upload', formData);
        
        // 检查上传是否成功
        if (uploadResponse.code !== '200') {
          throw new Error(uploadResponse.msg || '头像上传失败');
        }
        
        // 用上传后的URL替换文件对象
        profileData.avatarUrl = uploadResponse.data.avatarUrl;
        // 删除文件对象，避免发送到服务器
        delete profileData.avatarFile;
      } catch (uploadError) {
        console.error('头像上传失败:', uploadError);
        throw new Error('头像上传失败: ' + uploadError.message);
      }
    }
    
    // 使用普通的POST请求发送JSON数据
    const response = await post('/api/user/update', profileData);
    
    // 根据新的API规范处理响应
    if (response.code !== '200') {
      const error = new Error(response.msg || '更新失败');
      error.code = response.code;
      throw error;
    }
    
    return response;
  } catch (error) {
    console.error('更新用户信息失败:', error);
    throw error;
  }
};