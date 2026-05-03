// src/api/ai.js

import { getToken } from './request' // 1. 引入获取Token的方法

const API_PREFIX = '/api/ai'

// --- 1. 通用 request 封装 ---
async function request(url, options = {}) {
  // 2. 动态获取 Token
  const token = getToken()

  // 3. 构建 Headers
  const headers = {
    'Content-Type': 'application/json',
    ...(options.headers || {})
  }

  // 4. 如果有 Token，则添加到请求头
  if (token) {
    headers['Authorization'] = `Bearer ${token}`
  }

  // 发起请求
  const resp = await fetch(url, {
    headers,
    ...options
  })

  // HTTP 错误处理
  if (!resp.ok) {
    if (resp.status === 401) {
      console.error('AI接口调用失败: 未登录或Token过期')
    }
    throw new Error(`HTTP ${resp.status}`)
  }

  const payload = await resp.json()
  const { code, msg, data } = payload

  // 业务状态码处理（兼容字符串与数字）
  if (code !== '200' && code !== 200) {
    throw new Error(msg || '接口返回错误')
  }

  return data
}
// --- 2. AI 相关业务接口 ---

/**
 * 2.1 通用 AI 问答
 * POST /api/ai/ask
 * @param {Object} data
 * @param {string} data.question
 */
export function askAI(data) {
  if (!data?.question) {
    return Promise.reject(new Error('question 不能为空'))
  }

  return request(`${API_PREFIX}/ask`, {
    method: 'POST',
    body: JSON.stringify({
      question: data.question
    })
  })
}

/**
 * 2.2 章节内 AI 问答
 * POST /api/ai/ask/chapter
 * @param {Object} data
 * @param {string} data.question
 * @param {string} data.chapterId
 */
export function askChapterAI(data) {
  if (!data?.question || !data?.chapterId) {
    return Promise.reject(new Error('question 和 chapterId 必填'))
  }

  return request(`${API_PREFIX}/ask/chapter`, {
    method: 'POST',
    body: JSON.stringify({
      question: data.question,
      chapterId: data.chapterId
    })
  })
}
