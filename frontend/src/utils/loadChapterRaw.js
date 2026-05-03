import { fetchChapterContent } from '../api/chapter'

/**
 * 数据层：只请求 + 统一输出
 * 返回：{ meta, html, raw }
 */
export async function loadChapterRaw(chapterId) {
  if (!chapterId) throw new Error('chapterId 必填')

  const data = await fetchChapterContent(chapterId)

  // 直接使用后端html
  const html = data?.contentHtml || ''
  return {
    meta: {
      chapterId: data?.chapterId,
      title: data?.chapterTitle,
      order: data?.chapterOrder,
      wordCount: data?.wordCount
    },
    html,
    raw: data
  }
}