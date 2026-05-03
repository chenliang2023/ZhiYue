// src/api/bookmark.js
import { get, post } from './request'

// 5.1 添加书签
export function addBookmark(data) {
  // data: { bookId, chapterId, firstWordPos, title, note }
  return post('/api/book/bookmark/add', data)
}

// 5.2 获取书籍书签列表
export function getBookmarkList(bookId) {
  return get(`/api/book/bookmark/list/${bookId}`)
}

// 5.3 删除书签
export function deleteBookmark(data) {
  // data: { bookmarkId }
  return post('/api/book/bookmark/delete', data)
}