<template>
  <div class="wr_tooltip_container" ref="wrapEl">
    <button
      title="目录"
      class="readerControls_item catalog"
      :class="{ 'active-btn': open }"
      @click.stop="emit('request-open')"
    >
      <Menu class="icon" />
    </button>
    <div v-if="!open" class="wr_tooltip_item wr_tooltip_item--right">目录</div>

    <!-- ✅ Teleport：避免 fixed 被祖先 transform 影响 -->
    <Teleport to="body">
      <Transition name="pop">
        <div
          v-if="open"
          class="catalog-popover"
          ref="popoverEl"
          :style="[popoverStyle, themeVars]"
          @click.stop
        >
          <div class="catalog-search">
            <Search class="search-icon" @click="emitSearch" />
            <input
              v-model="searchKeyword"
              class="search-input"
              type="text"
              placeholder="搜索关键词..."
              @keyup.enter="emitSearch"
            />
            <button v-if="searchKeyword" class="search-cancel" type="button" @click="clearSearch">
              取消
            </button>
          </div>

          <div class="catalog-header">
            <div class="book-cover-shadow">
              <img :src="resolvedCover" alt="封面" class="book-cover" />
            </div>
            <div class="book-meta">
              <div class="book-title">{{ bookInfo.title }}</div>
              <div class="book-author">{{ bookInfo.author }}</div>
            </div>
          </div>

          <div class="catalog-divider"></div>

          <div v-if="activeKeywordComputed" class="search-mode-container">
            <div v-if="searchLoading && searchResults.length === 0" class="search-loading-state">
              <div class="loading-spinner"></div>
              <span>正在翻阅书籍...</span>
            </div>

            <div v-else-if="searchResults.length > 0" class="search-list" @scroll="handleSearchScroll">
              <div class="search-count">
                共找到 {{ searchResults.length }} 处包含“<span class="highlight-text">{{ activeKeywordComputed }}</span>”的内容
              </div>
              <ul>
                <li
                  v-for="result in searchResults"
                  :key="result.chapterId + '-' + result.startPos + '-' + result.endPos"
                  class="search-item"
                  @click="handleSearchResultClick(result)"
                >
                  <div class="search-title" v-html="highlight(result.chapterTitle)"></div>
                  <div class="search-snippet" v-html="highlight(result.snippet)"></div>
                </li>
              </ul>

              <div v-if="searchLoading" class="search-loading-more">加载更多...</div>
              <div v-else-if="!searchHasMore" class="search-end">已显示全部结果</div>
            </div>

            <div v-else class="search-empty">
              <div class="empty-icon-wrapper"><Search class="empty-icon" /></div>
              <div class="empty-text">未找到与“{{ activeKeywordComputed }}”相关的内容</div>
              <div class="empty-subtext">请尝试更换关键词，或检查输入是否有误</div>
            </div>
          </div>

          <div v-else class="catalog-list">
            <div class="catalog-count">共 {{ catalog.length }} 章</div>
            <ul>
              <li
                v-for="chapter in catalog"
                :key="chapter.chapterId"
                class="catalog-item"
                :class="[
                  'level-' + (chapter.level || 1),
                  { active: chapter.chapterId === currentChapterId }
                ]"
                @click="handleChapterClick(chapter.chapterId)"
              >
                <div class="catalog-item-content">
                  <span class="chapter-text">{{ chapter.chapterTitle }}</span>
                  <span v-if="chapter.chapterId === currentChapterId" class="current-indicator">当前</span>
                </div>
              </li>
            </ul>
          </div>
        </div>
      </Transition>
    </Teleport>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { inject } from 'vue'
import { useRoute } from 'vue-router'
import { Menu, Search } from '@element-plus/icons-vue'
import MingHistoryCover from '../../../assets/covers/MingHistory.jpg'

const props = defineProps({
  open: { type: Boolean, default: false },
  isDark: Boolean,
  catalog: { type: Array, default: () => [] },
  bookInfo: { type: Object, default: () => ({ title: '', author: '', cover: '', coverUrl: '', bookId: '' }) },
  currentChapterId: { type: [String, Number], default: '' },
  searchResults: { type: Array, default: () => [] },
  searchLoading: { type: Boolean, default: false },
  searchHasMore: { type: Boolean, default: false },
  activeKeyword: { type: String, default: '' },

  // ✅ 对齐参数
  panelTop: { type: Number, default: 72 },
  panelHeight: { type: Number, default: 600 },
  rightOffset: { type: Number, default: 110 }
})
const readerNavigator = inject('readerNavigator')
const handleSearchResultClick = (result) => {
  if (!readerNavigator) return

  const { chapterId, startPos } = result
  if (!chapterId || typeof startPos !== 'number') return

  // 1. 计算长度
  const len = result.length || activeKeywordComputed.value?.length || 0
  
  // 2. 跳转
  readerNavigator.goToPosition(chapterId, startPos, len)

  // 3. ✅ 新增：关闭面板
  emit('update:open', false) 
}

const emit = defineEmits([
  'update:open',
  'chapter-change',
  'search',
  'load-more-search',
  'request-open'
])

const route = useRoute()
const wrapEl = ref(null)
const popoverEl = ref(null)

/** ✅ 给父组件“点外关闭”用（Teleport 后必须同时判断 popover） */
const containsTarget = (target) => {
  const w = wrapEl.value
  const p = popoverEl.value
  return !!(w && w.contains(target)) || !!(p && p.contains(target))
}
defineExpose({ containsTarget })

const themeVars = computed(() => {
  return props.isDark
    ? {
        '--bg-card': '#1e1e1e',
        '--bg-hover': '#2c2c2c',
        '--bg-header': '#1e1e1e',
        '--bg-tag': '#2c2c2c',
        '--text-main': '#d4d4d4',
        '--text-sub': '#888888',
        '--text-link': '#a0a0a0',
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
        '--text-link': '#2c3e50',
        '--accent-color': '#b8894b',
        '--shadow-color': 'rgba(15, 18, 34, 0.08)',
        '--border-color': '#e0e0e0'
      }
})

const popoverStyle = computed(() => ({
  position: 'fixed',
  top: `${props.panelTop}px`,
  right: `${props.rightOffset}px`,
  height: `${props.panelHeight}px`,
  maxHeight: `${props.panelHeight}px`
}))

const localCoverMap = {
  '2f5b5e71-c21e-4f9c-8e21-4d26f5c2559f': MingHistoryCover
}
const resolvedCover = computed(() => {
  const id = props.bookInfo.bookId || props.bookInfo.id || route.params.bookId
  if (id && localCoverMap[id]) return localCoverMap[id]
  if (props.bookInfo.coverUrl && (props.bookInfo.coverUrl.startsWith('http') || props.bookInfo.coverUrl.startsWith('data:'))) {
    return props.bookInfo.coverUrl
  }
  // 兼容旧的 cover 字段
  if (props.bookInfo.cover && (props.bookInfo.cover.startsWith('http') || props.bookInfo.cover.startsWith('data:'))) {
    return props.bookInfo.cover
  }
  return 'https://ts1.tc.mm.bing.net/th/id/OIP-C.BzFs4yTXl70W6LZVacM7QAAAAA?cb=ucfimg2&ucfimg=1&rs=1&pid=ImgDetMain&o=7&rm=3'
})

const searchKeyword = ref('')
const activeKeywordComputed = computed(() => props.activeKeyword || searchKeyword.value || '')

const emitSearch = () => {
  const keyword = searchKeyword.value.trim()
  emit('search', keyword)
}

// 防抖函数
const debounce = (fn, delay) => {
  let timer = null
  return (...args) => {
    if (timer) clearTimeout(timer)
    timer = setTimeout(() => {
      fn.apply(this, args)
    }, delay)
  }
}

// 监听输入实现热搜索（防抖 300ms）
watch(searchKeyword, debounce((newVal) => {
  emit('search', newVal.trim())
}, 300))

const clearSearch = () => {
  searchKeyword.value = ''
  emit('search', '')
}

const handleChapterClick = (chapterId) => {
  emit('chapter-change', chapterId)
  
  // 3. ✅ 新增：关闭面板
  emit('update:open', false) 
}
const handleSearchScroll = (event) => {
  if (!props.searchHasMore || props.searchLoading) return
  const el = event.target
  if (!el) return
  const nearBottom = el.scrollTop + el.clientHeight >= el.scrollHeight - 40
  if (nearBottom) emit('load-more-search')
}

const escapeRegExp = (str = '') => str.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')
const highlight = (text = '') => {
  const keyword = activeKeywordComputed.value.trim()
  if (!keyword) return text
  const regex = new RegExp(escapeRegExp(keyword), 'gi')
  return String(text || '').replace(regex, (m) => `<mark class="highlight">${m}</mark>`)
}
</script>

<style scoped>
/* ✅ 外观保持不变：只移除“抢定位”的 position/top/right/max-height 等（由 popoverStyle 控制） */

.wr_tooltip_container {
  position: relative;
  --offset: 6px;
  margin-bottom: 24px;
}

.readerControls_item {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  border: none;
  background-color: var(--bg-card);
  box-shadow: 0 4px 12px var(--shadow-color);
  color: var(--text-sub);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;
  padding: 0;
  position: relative;
}

.readerControls_item:hover,
.readerControls_item.active-btn {
  background-color: var(--bg-hover);
  color: var(--accent-color);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.15);
}

.icon {
  width: 20px;
  height: 20px;
  color: inherit;
}

.readerControls_item.catalog .icon {
  width: 26px;
  height: 26px;
}

.wr_tooltip_item {
  position: absolute;
  right: 56px;
  top: 50%;
  transform: translateY(-50%);
  background: rgba(0, 0, 0, 0.78);
  color: #ffffff;
  padding: 6px 10px;
  border-radius: 8px;
  font-size: 12px;
  white-space: nowrap;
  opacity: 0;
  pointer-events: none;
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.wr_tooltip_container:hover .wr_tooltip_item {
  opacity: 1;
  transform: translate(-4px, -50%);
}

.catalog-popover {
  width: 420px;
  background-color: var(--bg-card);
  border-radius: 20px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.2);
  display: flex;
  flex-direction: column;
  z-index: 2100;
  overflow: hidden; 
  transform-origin: top right;
}

/* .catalog-popover::after {
  content: '';
  position: absolute;
  top: 20px;
  right: -6px;
  width: 12px;
  height: 12px;
  background: var(--bg-card);
  transform: rotate(45deg);
  border-radius: 2px;
  z-index: -1;
} */

/* 内部滚动吃满高度 */
.search-mode-container,
.catalog-list,
.search-list {
  flex: 1;
  min-height: 0;
}

.catalog-search {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 20px 10px;
  background: var(--bg-card);
  border-bottom: 1px solid var(--border-color);
}

.search-icon {
  width: 18px;
  height: 18px;
  color: var(--text-sub);
  flex-shrink: 0;
  cursor: pointer;
}
.search-icon:hover {
  color: var(--accent-color);
}

.search-input {
  flex: 1;
  height: 36px;
  border: 1px solid var(--border-color);
  border-radius: 18px;
  padding: 0 12px;
  background: var(--bg-header);
  color: var(--text-main);
  font-size: 14px;
  outline: none;
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}
.search-input::placeholder {
  color: var(--text-sub);
}
.search-input:focus {
  border-color: var(--accent-color);
  box-shadow: 0 0 0 3px rgba(184, 137, 75, 0.18);
}

.search-cancel {
  margin-left: 4px;
  background: transparent;
  border: none;
  color: var(--accent-color);
  cursor: pointer;
  font-size: 14px;
  padding: 0 4px;
}

.search-list {
  overflow-y: auto;
  padding: 8px 0 16px;
}

.search-count {
  padding: 10px 20px 6px;
  font-size: 12px;
  color: var(--text-sub);
}

.search-item {
  padding: 10px 16px 12px 20px;
  border-bottom: 1px solid var(--border-color);
  cursor: pointer;
  transition: background-color 0.2s ease;
}
.search-item:hover {
  background: var(--bg-hover);
}

.search-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-main);
  margin-bottom: 6px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.search-snippet {
  font-size: 13px;
  line-height: 1.5;
  color: var(--text-sub);
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.highlight {
  color: var(--accent-color);
  font-weight: 700;
  background: transparent;
}

.catalog-header {
  padding: 24px 20px 16px;
  display: flex;
  align-items: flex-end;
  gap: 14px;
  flex-shrink: 0;
  color: var(--text-main);
}

.book-cover-shadow {
  width: 60px;
  height: 86px;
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
  height: 80px;
  padding-bottom: 2px;
}

.book-title {
  font-size: 17px;
  font-weight: 600;
  color: var(--text-main);
  margin-bottom: 6px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.book-author {
  font-size: 12px;
  color: var(--text-sub);
}

.catalog-divider {
  height: 1px;
  background-color: var(--border-color);
  margin: 0 20px;
  flex-shrink: 0;
}

.catalog-list {
  overflow-y: auto;
  padding: 8px 0 16px;
  overscroll-behavior: contain;
}

.catalog-count {
  padding: 12px 20px 4px;
  font-size: 12px;
  color: var(--text-sub);
}

.catalog-list ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.catalog-item {
  padding: 10px 16px 10px 0;
  cursor: pointer;
  display: flex;
  align-items: center;
  color: var(--text-main);
  transition: background-color 0.2s, color 0.2s;
  line-height: 1.5;
  position: relative;
}

.catalog-item.level-1 {
  padding-left: 20px;
  font-weight: 600;
  font-size: 15px;
  margin-top: 4px;
}
.catalog-item.level-2 {
  padding-left: 36px;
  font-weight: 400;
  font-size: 14px;
  color: var(--text-main);
}
.catalog-item.level-3 {
  padding-left: 52px;
  font-size: 13px;
  color: var(--text-sub);
}

.catalog-item.active {
  background-color: var(--bg-hover);
}
.catalog-item.active .chapter-text {
  color: var(--accent-color);
  font-weight: 500;
}

.catalog-item.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 16px;
  background-color: var(--accent-color);
  border-radius: 0 2px 2px 0;
}

.catalog-item:hover {
  background-color: var(--bg-hover);
}

.catalog-item-content {
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chapter-text {
  flex: 1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.current-indicator {
  font-size: 11px;
  color: var(--accent-color);
  border: 1px solid var(--accent-color);
  padding: 0 3px;
  border-radius: 3px;
  margin-left: 8px;
  flex-shrink: 0;
}

/* 搜索空态/加载态 */
.search-mode-container {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  position: relative;
}

.search-empty {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  text-align: center;
  color: var(--text-sub);
  min-height: 650px;
}

.empty-icon-wrapper {
  width: 80px;
  height: 80px;
  background-color: var(--bg-hover);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16px;
}

.empty-icon {
  width: 40px;
  height: 40px;
  color: #a0a0a0;
}

.empty-text {
  font-size: 15px;
  font-weight: 500;
  color: var(--text-main);
  margin-bottom: 8px;
}

.empty-subtext {
  font-size: 13px;
  color: #999;
}

.highlight-text {
  color: var(--accent-color);
  font-weight: bold;
}

.search-loading-state {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  color: var(--text-sub);
  font-size: 13px;
}

.loading-spinner {
  width: 24px;
  height: 24px;
  border: 3px solid var(--bg-hover);
  border-top-color: var(--accent-color);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

.search-loading-more {
  padding: 10px;
  text-align: center;
  font-size: 12px;
  color: var(--text-sub);
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

/* 动画 */
.pop-enter-active,
.pop-leave-active {
  transition: opacity 0.2s ease, transform 0.2s cubic-bezier(0.16, 1, 0.3, 1);
}
.pop-enter-from,
.pop-leave-to {
  opacity: 0;
  transform: scale(0.95) translateX(10px);
}
</style>