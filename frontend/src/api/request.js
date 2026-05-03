// 统一的API请求模块，自动添加token到请求头

// API基础URL
const BASE_URL = '';

// 获取存储在sessionStorage中的token
const getToken = () => {
  return sessionStorage.getItem('userToken');
};

// 保存token到sessionStorage
const setToken = (token) => {
  sessionStorage.setItem('userToken', token);
};

// 清除token
const removeToken = () => {
  sessionStorage.removeItem('userToken');
};

// 统一的请求方法
const request = async (url, options = {}) => {
  // 获取token
  const token = getToken();
  
  // 设置默认请求头
  const defaultHeaders = {};
  
  // 只有当body不是FormData时才设置Content-Type为application/json
  if (!(options.body instanceof FormData)) {
    defaultHeaders['Content-Type'] = 'application/json';
  }
  
  // 如果有token，添加到请求头
  if (token) {
    defaultHeaders['Authorization'] = `Bearer ${token}`;
  }
  
  // 合并请求头
  const headers = {
    ...defaultHeaders,
    ...options.headers,
  };
  
  // 构建完整的URL
  const fullUrl = url.startsWith('http') ? url : `${BASE_URL}${url}`;
  
  // 构建请求配置
  const config = {
    ...options,
    headers,
  };
  
  try {
    const response = await fetch(fullUrl, config);
    
    // 检查响应状态
    if (!response.ok) {
      // 如果是401错误，可能是token过期，清除token并跳转到登录页
      if (response.status === 401) {
        removeToken();
        window.location.href = '/login';
        throw new Error('登录已过期，请重新登录');
      }
      
      // 其他错误
      const errorData = await response.json().catch(() => ({}));
      const error = new Error(errorData.message || errorData.msg || `请求失败，状态码: ${response.status}`);
      error.response = {
        status: response.status,
        data: errorData
      };
      throw error;
    }
    
    // 解析响应数据
    const data = await response.json();
    return data;
  } catch (error) {
    console.error('API请求错误:', error);
    throw error;
  }
};

// GET请求
export const get = (url, params = {}) => {
  // 将参数转换为查询字符串
  const queryString = Object.keys(params)
    .map(key => `${encodeURIComponent(key)}=${encodeURIComponent(params[key])}`)
    .join('&');
  
  // 如果有参数，添加到URL
  const fullUrl = queryString ? `${url}?${queryString}` : url;
  
  return request(fullUrl, { method: 'GET' });
};

// POST请求
export const post = (url, data = {}) => {
  return request(url, {
    method: 'POST',
    body: JSON.stringify(data),
  });
};

// PUT请求
export const put = (url, data = {}) => {
  return request(url, {
    method: 'PUT',
    body: JSON.stringify(data),
  });
};

// DELETE请求
export const del = (url) => {
  return request(url, { method: 'DELETE' });
};

// 文件上传请求
export const upload = (url, formData) => {
  const token = getToken();
  
  const headers = {};
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }
  // 文件上传不需要设置Content-Type，让浏览器自动设置
  
  return request(url, {
    method: 'POST',
    body: formData,
    headers,
  });
};

// 导出token相关方法
export { getToken, setToken, removeToken };

// 默认导出request方法
export default request;