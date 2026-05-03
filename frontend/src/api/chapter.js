// src/api/chapter.js

const API_PREFIX = '/api/book'

// 通用请求封装
async function request(url, options = {}) {
  // 获取token
  const token = sessionStorage.getItem('userToken');
  
  const headers = { 
    'Content-Type': 'application/json', 
    ...(options.headers || {}) 
  };

  // 如果有token，添加到请求头
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }

  // 注意：实际开发中可能需要配置 base URL，例如 import.meta.env.VITE_API_URL + url
  const resp = await fetch(url, {
    headers,
    ...options
  })

  if (!resp.ok) {
    throw new Error(`HTTP ${resp.status}`)
  }

  const payload = await resp.json()
  const { code, msg, data } = payload

  // 兼容 code 为字符串 "200" 或数字 200 的情况
  if (code !== '200' && code !== 200) {
    throw new Error(msg || '接口返回错误')
  }

  return data
}

// 2.1 获取所有书籍列表 (新增)
export function fetchBookList() {
  return request(`${API_PREFIX}/list`)
}

// 2.2 获取书籍目录
export function fetchCatalog(bookId) {
  if (!bookId) {
    return Promise.reject(new Error('bookId 必填'))
  }
  return request(`${API_PREFIX}/catalog/${encodeURIComponent(bookId)}`)
}

// 2.3 书内搜索接口
export function searchInBook({ bookId, keyword, pageNum = 1, pageSize = 10 }) {
  if (!bookId || !keyword) {
    return Promise.reject(new Error('bookId 与 keyword 均为必填'))
  }

  const params = new URLSearchParams({
    bookId,
    keyword,
    pageNum: String(pageNum),
    pageSize: String(pageSize)
  })

  return request(`${API_PREFIX}/search/by-content?${params.toString()}`)
}

// 3.1 获取章节完整内容
export function fetchChapterContent(chapterId) {
  if (!chapterId) {
    return Promise.reject(new Error('chapterId 必填'))
  }

  const params = new URLSearchParams({ chapterId })
  return request(`${API_PREFIX}/chapter/content?${params.toString()}`)
}

// 6.1 获取书籍阅读概览
export function getReadingOverview(bookId) {
  if (!bookId) {
    return Promise.reject(new Error('bookId 必填'))
  }
  return request(`${API_PREFIX}/overview/${encodeURIComponent(bookId)}`)
}

// 6.2 保存阅读进度
export function saveReadingProgress(bookId, data) {
  if (!bookId) {
    return Promise.reject(new Error('bookId 必填'))
  }
  return request(`${API_PREFIX}/reading-progress/${encodeURIComponent(bookId)}`, {
    method: 'POST',
    body: JSON.stringify(data)
  })
}