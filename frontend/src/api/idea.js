// src/api/idea.js

// 1. 引入 getToken
import { getToken } from './request'

const API_PREFIX = '/api/book'
// --- 1. 复制通用的 request 封装 (保持与 chapter.js 一致) ---

// --- 修改 request 封装 ---
async function request(url, options = {}) {
  // 2. ✅ 动态获取 Token
  const token = getToken()

  // 3. ✅ 构建 Headers
  const headers = {
    'Content-Type': 'application/json',
    ...(options.headers || {})
  }

  // 4. ✅ 如果 Token 存在，则添加到请求头
  if (token) {
    headers['Authorization'] = `Bearer ${token}`
  }

  // 发起请求
  const resp = await fetch(url, {
    headers, // 使用构建好的动态 headers
    ...options
  })

  // --- 以下逻辑保持不变 ---
  if (!resp.ok) {
    // 💡 建议：在这里可以处理 401 过期逻辑 (可选)
    // if (resp.status === 401) { location.href = '/login'; }
    throw new Error(`HTTP ${resp.status}`)
  }

  const payload = await resp.json()
  const { code, msg, data } = payload

  // 兼容 code 为字符串 "200" 或数字 200
  if (code !== '200' && code !== 200) {
    throw new Error(msg || '接口返回错误')
  }

  return data
}

// --- 2. 具体的业务接口 ---

// src/api/idea.js 修改后的代码

// 4.1 新增批注 / 想法
export function addIdea(data) {
  return request(`${API_PREFIX}/idea`, {
    method: 'POST',
    body: JSON.stringify({
      ...data, // 🌟 建议：直接展开 data，这样你在组件传什么，后台就能收到什么
      startPos: Number(data.startPos), // 保持类型转换
      endPos: Number(data.endPos),
      visibility: data.visibility || 'PRIVATE'
    })
  })
}

// 4.2 编辑批注 / 想法 (这里你之前写对了，是直接传 data)
export function updateIdea(ideaId, data) {
  return request(`${API_PREFIX}/idea/${ideaId}`, {
    method: 'PUT',
    body: JSON.stringify(data) // 只要这里 data 包含 color 就能成功
  })
}
// 4.3 获取章节内的所有批注 / 想法
export function getChapterIdeas({ bookId, chapterId }) {
  if (!bookId || !chapterId) {
    return Promise.reject(new Error('bookId 和 chapterId 必填'))
  }

  const params = new URLSearchParams({
    bookId,
    chapterId
  })

  return request(`${API_PREFIX}/idea/list?${params.toString()}`, {
    method: 'GET'
  })
}


// 4.5 删除批注 / 想法
export function deleteIdea(ideaId) {
  return request(`${API_PREFIX}/idea/delete`, {
    method: 'POST',
    body: JSON.stringify({ ideaId })
  })
}
//4.4
// src/api/idea.js

// 修改 4.4 接口定义
export function getAllBookIdeas(params) {
  // 这里的 params 预期是一个对象: { bookId, pageNum, pageSize }
  if (typeof params === 'string') {
    params = { bookId: params }; // 兼容以前只传 ID 的情况
  }
  
  if (!params.bookId) return Promise.reject(new Error('bookId 必填'))

  // 使用 URLSearchParams 自动处理对象转 URL 参数
  const searchParams = new URLSearchParams(params)

  return request(`${API_PREFIX}/idea/all?${searchParams.toString()}`, {
    method: 'GET'
  })
}
// 🌟 [新增] 4.6 获取公开的想法 (别人的想法)
export function getPublicIdeas({ bookId, chapterId }) {
  const params = new URLSearchParams({
    bookId,
    chapterId // 加上章节ID，只获取本章的公开想法
  })
  
  // 这个接口通常不需要 token，或者 token 可选
  return request(`${API_PREFIX}/idea/public?${params.toString()}`, {
    method: 'GET'
  })
}
// 4.7 点赞 / 取消点赞
export function toggleLike(ideaId) {
  return request(`${API_PREFIX}/idea/${ideaId}/like`, {
    method: 'POST'
  })
}

// 4.8 获取点赞状态与数量 (可选，如果列表接口没返回这些信息，需要单独调用)
export function getLikeStatus(ideaId) {
  return request(`${API_PREFIX}/idea/${ideaId}/like/status`, {
    method: 'GET'
  })
}

// 4.9 添加评论
export function addComment(ideaId, content) {
  return request(`${API_PREFIX}/idea/${ideaId}/comment`, {
    method: 'POST',
    body: JSON.stringify({ content })
  })
}

// 4.10 获取评论列表
export function getCommentList(ideaId) {
  return request(`${API_PREFIX}/idea/${ideaId}/comment/list`, {
    method: 'GET'
  })
}

// 4.11 删除评论
export function deleteComment(commentId) {
  // 注意：接口文档中参数是 form-data 还是 query 还是 body？
  // 文档说是 POST 请求，参数 commentId，通常放在 body 或 query。
  // 这里假设放在 query，如果是 body JSON 请自行调整
  const params = new URLSearchParams({ commentId })
  return request(`${API_PREFIX}/idea/comment/delete?${params.toString()}`, {
    method: 'POST'
  })
}