<template>
  <div is-horizontal="true">
    <!-- 1. 目录（拆到组件） -->
    <CatalogPanel
      ref="catalogCompRef"
      :is-dark="isDark"
      :catalog="catalog"
      :book-info="bookInfo"
      :current-chapter-id="currentChapterId"
      :search-results="searchResults"
      :search-loading="searchLoading"
      :search-has-more="searchHasMore"
      :active-keyword="activeKeyword"
      :panel-top="panelTop"
      :panel-height="panelHeight"
      :right-offset="rightOffset"
      v-model:open="showCatalog"
      @chapter-change="emit('chapter-change', $event)"
      @search="emit('search', $event)"
      @load-more-search="emit('load-more-search')"
      @request-open="handleOpenCatalog"
    />

    <!-- 2. AI 问书 -->
    <div class="wr_tooltip_container">
      <button class="readerControls_item" @click="toggleAi">
        <MagicStick class="icon" />
      </button>
      <div class="wr_tooltip_item wr_tooltip_item--right">AI 问书</div>
    </div>

    <!-- 3. 笔记（预留入口） -->
    <div class="wr_tooltip_container">
  <button 
    class="readerControls_item wr_note" 
    :class="{ 'active-btn': showNotePanel }"
    @click="handleOpenNote"
  >
    <EditPen class="icon" />
  </button>
  <div class="wr_tooltip_item wr_tooltip_item--right">笔记</div>
</div>

<!-- 添加 NotePanel 组件 -->
<NotePanel
  ref="noteCompRef"
  v-model:open="showNotePanel"
  :is-dark="isDark"
  :book-info="bookInfo" 
  :catalog="catalog"  
  :panel-top="panelTop"
  :panel-height="panelHeight"
  :right-offset="rightOffset"
  @jump="handleNoteJump"
/>
    <!-- 4. 关闭书友想法（预留入口） -->
  <!-- 4. 关闭书友想法 -->
  <div class="wr_tooltip_container">
    <button 
      class="readerControls_item"
      :class="{ 'active-btn': !showAllIdeas }"
      @click="emit('toggle-show-all-ideas')"
    >
      <!-- 根据状态切换图标 -->
      <component :is="showAllIdeas ? View : Hide" class="icon" />
    </button>
    <div class="wr_tooltip_item wr_tooltip_item--right">
      {{ showAllIdeas ? '隐藏书友想法' : '显示书友想法' }}
    </div>
  </div>

    <!-- 5. 上下滚动阅读（预留入口） -->
    <div class="wr_tooltip_container">
      <button
        class="readerControls_item isHorizontalReader"
        :class="{ 'active-btn': props.readingMode === 'scroll' }"
        @click="emit('toggle-reading-mode')"
      >
        <Grid class="icon" />
      </button>
      <div class="wr_tooltip_item wr_tooltip_item--right">上下滚动阅读</div>
    </div>

    <!-- 6. 字号（拆到组件） -->
    <FontPanel
      ref="fontCompRef"
      :is-dark="isDark"
      :panel-top="panelTop"
      :panel-height="panelHeight"
      :right-offset="rightOffset"
      v-model:open="showFontPanel"
      @update-font="emit('update-font', $event)"
      @request-open="handleOpenFont"
    />

    <!-- 7. 深色模式切换 -->
    <div class="wr_tooltip_container">
      <button
        class="readerControls_item dark"
        :class="{ 'active-btn': isDark }"
        @click="emit('toggle-theme')"
      >
        <component :is="isDark ? Moon : Sunny" class="icon" />
      </button>
      <div class="wr_tooltip_item wr_tooltip_item--right">
        {{ isDark ? '浅色' : '深色' }}
      </div>
    </div>

    <!-- ✅ AI 面板：仍然在 Toolbar 内（你原来怎么用就怎么用） -->
    <AiPanel
      ref="aiCompRef"
      v-model="aiOpen"
      :is-dark="isDark"
      :book-title="bookInfo?.title"
      :chapter-id="currentChapterId"
      :chapter-title="currentChapterTitle"
      :panel-top="panelTop"
      :panel-height="panelHeight"
      :right-offset="rightOffset"
    />
  </div>
</template>

<script setup>
import { computed, ref, onMounted, onBeforeUnmount } from 'vue'
import { MagicStick, EditPen, Hide, Grid, Sunny, Moon,View } from '@element-plus/icons-vue'
import CatalogPanel from './toolbar/CatalogPanel.vue'
import FontPanel from './toolbar/FontPanel.vue'
import AiPanel from './toolbar/AiPanel.vue'
import NotePanel from './toolbar/NotePanel.vue'

const props = defineProps({
  isDark: Boolean,
  catalog: { type: Array, default: () => [] },
  bookInfo: { type: Object, default: () => ({ title: '', author: '', cover: '', coverUrl: '', bookId: '' }) },
  currentChapterId: { type: [String, Number], default: '' },

  searchResults: { type: Array, default: () => [] },
  searchLoading: { type: Boolean, default: false },
  searchHasMore: { type: Boolean, default: false },
  activeKeyword: { type: String, default: '' },

  // ✅ 从 ReaderPage 传入：阅读窗口的 top/height
  panelTop: { type: Number, default: 72 },
  panelHeight: { type: Number, default: 600 },

  // ✅ 统一右侧对齐偏移（Catalog/Font 共用）
  rightOffset: { type: Number, default: 155 },

  // 添加滚动阅读的状态信息
  readingMode: { type: String, default: 'paged' },
  showAllIdeas: { type: Boolean, default: true } 
})

const emit = defineEmits([
  'toggle-theme',
  'toggle-reading-mode', // 添加滚动状态信息 
  'chapter-change',
  'search',
  'load-more-search',
   'toggle-show-all-ideas',
  'update-font',
  'note-jump' 
])

const showCatalog = ref(false)
const showFontPanel = ref(false)
const aiOpen = ref(false)
const aiCompRef = ref(null)
const catalogCompRef = ref(null)
const fontCompRef = ref(null)
const showNotePanel = ref(false)
const noteCompRef = ref(null)

const currentChapterTitle = computed(() => {
  const c = props.catalog?.find((x) => String(x.chapterId) === String(props.currentChapterId))
  return c?.chapterTitle || c?.title || ''
})

const handleOpenCatalog = () => {
  showCatalog.value = !showCatalog.value
  if (showCatalog.value) {
    showFontPanel.value = false
    aiOpen.value = false
    showNotePanel.value = false
  }
}
const handleOpenFont = () => {
  showFontPanel.value = !showFontPanel.value
  if (showFontPanel.value) {
    showCatalog.value = false
    aiOpen.value = false
  }
}
const toggleAi = () => {
  aiOpen.value = !aiOpen.value
  if (aiOpen.value) {
    showCatalog.value = false
    showFontPanel.value = false
  }
}
// 开关笔记面板
const handleOpenNote = () => {
  showNotePanel.value = !showNotePanel.value
  if (showNotePanel.value) {
    showCatalog.value = false
    showFontPanel.value = false
    aiOpen.value = false
  }
}

// 处理笔记跳转
const handleNoteJump = (payload) => {
  // 关闭想法面板（可选，通常跳转后关闭面板体验更好）
  showNotePanel.value = false 
  
  // 向 ReaderPage 转发
  emit('note-jump', payload)
}
/**
 * ✅ 修复 FontPanel “点一下就退出”：
 * - 子组件通过 defineExpose 暴露了 containsTarget()
 * - 父组件捕获阶段 pointerdown 时，直接问子组件“这个 target 是否属于你”
 * - Teleport 到 body 后也能正确判断
 */
const handleGlobalPointerDown = (e) => {
  const target = e.target

  if (showCatalog.value) {
    const ok = catalogCompRef.value?.containsTarget?.(target)
    if (!ok) showCatalog.value = false
  }

  if (showFontPanel.value) {
    const ok = fontCompRef.value?.containsTarget?.(target)
    if (!ok) showFontPanel.value = false
  }

  if (aiOpen.value) {
    const ok = aiCompRef.value?.containsTarget?.(target)
    if (!ok) aiOpen.value = false
  }

  if (showNotePanel.value) {
    const ok = noteCompRef.value?.containsTarget?.(target)
    if (!ok) showNotePanel.value = false
  }
}

onMounted(() => {
  document.addEventListener('pointerdown', handleGlobalPointerDown)
})
onBeforeUnmount(() => {
  document.removeEventListener('pointerdown', handleGlobalPointerDown)
})
</script>

<style scoped>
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

.wr_tooltip_item {
  position: absolute;
  right: 56px;
  top: 50%;
  z-index: 2200;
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
  z-index: 2200;
}
.readerControls_item.active-btn {
  background-color: var(--bg-hover);
  color: var(--accent-color);
}
</style>
