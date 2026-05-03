<template>
  <Teleport to="body">
    <Transition name="pop">
      <div
        v-if="open"
        class="note-popover"
        ref="popoverEl"
        :style="[popoverStyle, themeVars]"
        @click.stop
      >
        <!-- 1. 书籍信息头部 (参考目录) -->
        <div class="note-header">
          <div class="book-cover-shadow">
            <img :src="resolvedCover" alt="封面" class="book-cover" />
          </div>
          <div class="book-meta">
            <div class="book-title">{{ bookInfo.title }}</div>
            <div class="book-author">{{ bookInfo.author }}</div>
          </div>
        </div>

        <div class="note-divider"></div>

        <!-- 2. 统计信息 -->
        <div class="note-stats">
          共 {{ totalCount }} 条笔记
        </div>

        <!-- 3. 笔记列表 -->
        <div class="panel-content custom-scrollbar">
          <div v-if="loading" class="loading-state">
            <div class="loading-spinner"></div>
            <span>加载笔记中...</span>
          </div>
          
          <div v-else-if="groupedNotes.length === 0" class="empty-state">
            <div class="empty-text">这本书还没有记过笔记</div>
          </div>
          
          <div v-else v-for="group in groupedNotes" :key="group.chapterId" class="chapter-group">
            <div class="chapter-label">{{ group.chapterTitle }}</div>
            
            <div 
              v-for="note in group.notes" 
              :key="note.ideaId" 
              class="note-card"
              @click="handleJump(note)"
            >
              <div class="note-quote" :style="{ borderLeftColor: note.color || 'var(--accent-color)' }">
                {{ note.selectedText }}
              </div>
              <div v-if="note.idea" class="note-comment">
                {{ note.idea }}
              </div>
              <div class="note-footer">
                <span class="time">{{ formatTime(note.createTime) }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { getAllBookIdeas } from '@/api/idea'
import MingHistoryCover from '/categoryPage/images/history/1_明朝那些事儿（全集）.jpg'

const props = defineProps({
  open: Boolean,
  isDark: Boolean,
  bookInfo: Object,
  panelTop: Number,
  panelHeight: Number,
  rightOffset: Number,
  catalog: { type: Array, default: () => [] },
})

const emit = defineEmits(['update:open', 'jump'])

const loading = ref(false)
const allNotes = ref([])
const popoverEl = ref(null)

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  // 将 "2025-12-17T20:31:05.792" 变为 "2025-12-17 20:31"
  return timeStr.replace('T', ' ').split('.')[0].substring(0, 16)
}
// 样式对齐
const popoverStyle = computed(() => ({
  position: 'fixed',
  top: `${props.panelTop}px`,
  right: `${props.rightOffset}px`,
  height: `${props.panelHeight}px`,
  maxHeight: `${props.panelHeight}px`
}))

const themeVars = computed(() => {
  return props.isDark
    ? {
        '--bg-card': '#1e1e1e',
        '--bg-hover': '#2c2c2c',
        '--bg-header': '#1e1e1e',
        '--bg-tag': '#2c2c2c',
        '--text-main': '#d4d4d4',
        '--text-sub': '#888888',
        '--accent-color': '#d4a366',
        '--shadow-color': 'rgba(0,0,0,0.6)',
        '--border-color': '#333333'
      }
    : {
        '--bg-card': '#ffffff',
        '--bg-hover': '#f7f8fb',
        '--bg-header': '#f7f7f8',
        '--bg-tag': '#eef1f6',
        '--text-main': '#1f1f1f',
        '--text-sub': '#8a8a8a',
        '--accent-color': '#b8894b',
        '--shadow-color': 'rgba(15, 18, 34, 0.08)',
        '--border-color': '#e0e0e0'
      }
})

const resolvedCover = computed(() => {
  // 1. 获取传入的 bookId
  const id = props.bookInfo?.bookId
  
  // 2. 映射表：Key 必须是字符串，且与数据库 bookId 一致
  const localCoverMap = {
    '2f5b5e71-c21e-4f9c-8e21-4d26f5c2559f': MingHistoryCover,
    'd0316db5-2a3b-4012-9448-209e737786c2': MingHistoryCover,
    // 如果你本地测试用的 ID 是 "b1"，也加进去试试
    'b1': MingHistoryCover 
  }

  // 3. 匹配逻辑
  if (id && localCoverMap[id]) {
    return localCoverMap[id]
  }

  // 4. 这里的 coverUrl 是后端返回的完整 URL 
  const coverUrl = props.bookInfo?.cover
  if (coverUrl && (coverUrl.startsWith('http') || coverUrl.startsWith('data:'))) {
    return coverUrl
  }

  // 5. 兜底默认图
  return 'https://ts1.tc.mm.bing.net/th/id/OIP-C.BzFs4yTXl70W6LZVacM7QAAAAA?cb=ucfimg2&ucfimg=1&rs=1&pid=ImgDetMain&o=7&rm=3'
})
const groupedNotes = computed(() => {
  // 1. 先声明一个空对象用来存放分组结果
  const groups = {}
  
  // 2. 遍历所有的笔记
  allNotes.value.forEach(note => {
    const cId = String(note.chapterId)
    
    if (!groups[cId]) {
      // 在目录中查找对应的章节标题（兜底方案）
      const chapterInCatalog = props.catalog.find(c => String(c.chapterId) === cId)
      
      groups[cId] = {
        chapterId: cId,
        chapterTitle: note.chapterTitle || chapterInCatalog?.chapterTitle || chapterInCatalog?.title || `章节 ${cId}`,
        notes: []
      }
    }
    groups[cId].notes.push(note)
  })

  // 3. 获取目录的 ID 顺序，用于排序
  const sortedChapterIds = props.catalog.map(c => String(c.chapterId))
  
  // 4. 【关键】这里的 return 必须在 computed 的回调函数内部
  return Object.values(groups).sort((a, b) => {
    return sortedChapterIds.indexOf(a.chapterId) - sortedChapterIds.indexOf(b.chapterId)
  })
}) // <--- 确保 computed 的括号在这里结束

const totalCount = computed(() => allNotes.value.length)

const fetchNotes = async () => {
  if (!props.bookInfo?.bookId) return
  loading.value = true
  try {
    // 1. 这里传对象是正确的，配合上面修改后的 api/idea.js
    const res = await getAllBookIdeas({
      bookId: props.bookInfo.bookId,
      pageNum: 1,
      pageSize: 1000 
    })
    
    // 2. 🚩 关键检查点：
    // 根据你上一条消息的日志：后端返回的是 {total: 45, list: Array(10)}
    // 且你的 api/idea.js 中的 request 函数最后 return 了 data
    // 如果拦截器直接返回了业务 data，那么 res 就是 { total, list }
    allNotes.value = res.list || []
    
    console.log('当前成功获取到的笔记数量:', allNotes.value.length)
  } catch (e) {
    console.error('加载笔记失败', e)
  } finally {
    loading.value = false
  }
}
watch(() => props.open, (val) => {
  if (val) fetchNotes()
})

// 找到 handleJump 函数，替换为以下内容：
const handleJump = (note) => {
  // 1. 获取起始位置 (后端字段通常是 rangeStart 或 startPos)
  const start = Number(note.rangeStart ?? note.startPos ?? 0)
  
  // 2. 计算长度 (优先利用 rangeEnd - rangeStart，如果没有则用选中文本的长度)
  let len = 0
  const end = Number(note.rangeEnd ?? note.endPos ?? 0)
  
  if (end > start) {
    len = end - start
  } else if (note.selectedText) {
    len = note.selectedText.length
  }

  // 3. 触发事件，传递 ReaderPage 需要的三个核心参数
  emit('jump', {
    chapterId: note.chapterId,
    startPos: start, // 告诉它跳到哪
    length: len      // 告诉它高亮多长
  })
}
const containsTarget = (target) => {
  return popoverEl.value?.contains(target)
}
defineExpose({ containsTarget })
</script>

<style scoped>
.note-popover {
  width: 380px; /* 略窄于目录，更显精致 */
  background-color: var(--bg-card);
  border-radius: 20px;
  box-shadow: 0 8px 24px var(--shadow-color);
  display: flex;
  flex-direction: column;
  z-index: 2100;
  overflow: hidden;
  transform-origin: top right;
}

/* 头部样式对齐目录 */
.note-header {
  padding: 20px 20px 14px; /* 缩减内边距，位置上移 */
  display: flex;
  align-items: flex-end;
  gap: 14px;
  flex-shrink: 0;
}

.book-cover-shadow {
  width: 50px; /* 稍微缩小一点 */
  height: 72px;
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  border-radius: 4px;
  overflow: hidden;
}

.book-cover {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.book-meta {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  padding-bottom: 2px;
}

.book-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-main);
  margin-bottom: 4px;
  line-height: 1.3;
}

.book-author {
  font-size: 12px;
  color: var(--text-sub);
}

.note-divider {
  height: 1px;
  background-color: var(--border-color);
  margin: 0 20px;
}

.note-stats {
  padding: 10px 20px;
  font-size: 12px;
  color: var(--text-sub);
}

.panel-content {
  flex: 1;
  overflow-y: auto;
  padding: 0 0 20px;
}

/* 章节标签 */
.chapter-label {
  padding: 12px 20px 8px;
  font-size: 13px;
  color: var(--text-sub);
  background-color: var(--bg-header);
  position: sticky;
  top: 0;
  z-index: 2;
}

/* 笔记卡片优化：上移感主要来自 margin 和 padding 的精简 */
.note-card {
  margin: 12px 20px;
  padding: 12px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.note-card:hover {
  border-color: var(--accent-color);
  transform: translateY(-2px); /* 悬浮时微动，增加质感 */
  box-shadow: 0 4px 12px var(--shadow-color);
}

.note-quote {
  font-size: 14px;
  line-height: 1.6;
  color: var(--text-main);
  border-left: 3px solid var(--accent-color);
  padding-left: 10px;
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.note-comment {
  font-size: 14px;
  background: var(--bg-tag);
  padding: 10px;
  border-radius: 8px;
  color: var(--text-main);
  margin-top: 8px;
  word-break: break-all;
}

.note-footer {
  margin-top: 10px;
  text-align: right;
  font-size: 11px;
  color: var(--text-sub);
}

/* 状态样式 */
.loading-state, .empty-state {
  padding: 60px 20px;
  text-align: center;
  color: var(--text-sub);
}

.loading-spinner {
  width: 20px;
  height: 20px;
  border: 2px solid var(--border-color);
  border-top-color: var(--accent-color);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  margin: 0 auto 10px;
}

@keyframes spin { to { transform: rotate(360deg); } }

/* 动画对齐目录 */
.pop-enter-active, .pop-leave-active {
  transition: opacity 0.2s ease, transform 0.2s cubic-bezier(0.16, 1, 0.3, 1);
}
.pop-enter-from, .pop-leave-to {
  opacity: 0;
  transform: scale(0.95) translateX(10px);
}
</style>