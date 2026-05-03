<template>
    <div
      class="reader-page"
      :style="{
        '--toolbar-right-offset': toolbarRightOffset + 'px',
        '--header-height': headerHeight + 'px'
      }"
      :class="[
        { 'dark-mode': isDark },
        readingMode === 'scroll' ? 'wr_scrollReader' : 'wr_horizontalReader'
      ]"
       @click="handlePageClick" 
    >
    <ReaderHeader 
      :book-title="bookInfo.title" 
      :book-cover="bookInfo.cover"
      :chapter-title="chapterTitle" 
      :reading-mode="readingMode"
    />
    <div class="wr_various_font_provider_wrapper">
      <div class="readerChapterContent_container">
        <div class="readerChapterContent">
          <LoadingSpinner v-if="loading" />
          <!-- 阅读正文区域 -->
          <div class="renderTargetContainer" ref="renderBoxRef">
            <ReaderContent
              ref="readerContentRef"
              :book-id="bookId"
              :chapter-id="currentChapterId"
              :chapter-title="chapterTitle"
              :chapter-html="rawHtml"
              :page-index="currentPageIndex"
              :page-total="totalPages"
              :reading-mode="readingMode"
              :show-all-ideas="showAllIdeas"
              @prev-page="handlePrevPage"
              @next-page="handleNextPage"
              :reader-style="readerStyle"
            />
          </div>

          <!-- 悬浮工具栏：目录 / 搜索 / 主题等控制 -->
          <div class="readerControls">
            <ReaderToolbar
              :is-dark="isDark"
              :catalog="catalogList"
              :book-info="bookInfo"
              :current-chapter-id="currentChapterId"
              :search-results="searchResults"
              :search-loading="searchLoading"
              :search-has-more="searchHasMore"
              :active-keyword="activeSearchKeyword"
              :panel-top="toolbarPanelTop"
              :panel-height="toolbarPanelHeight"
              @toggle-theme="handleThemeToggle"
              @chapter-change="handleChapterChange"
              @search="handleSearch"
              @load-more-search="handleSearchLoadMore"
              @update-font="onFontUpdate"
              :right-offset="toolbarRightOffset"

              :reading-mode="readingMode"
              @toggle-reading-mode="toggleReadingMode"
              @note-jump="handleNoteJump" 

               :show-all-ideas="showAllIdeas"
              @toggle-show-all-ideas="toggleShowAllIdeas"
            />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { provide } from 'vue'
import { useRoute } from 'vue-router'
import { fetchCatalog, fetchBookList, searchInBook, fetchChapterContent, getReadingOverview } from '../api/chapter'
import { loadChapterRaw } from '../utils'
import { measureColumns } from '../utils/measureColumns'
import ReaderHeader from '../components/ReaderPage/ReaderHeader.vue'
import ReaderContent from '../components/ReaderPage/ReaderContent.vue'
import ReaderToolbar from '../components/ReaderPage/ReaderToolbar.vue'
import LoadingSpinner from '../components/LoadingSpinner.vue'
import { buildIndexToDomMapper } from '../utils/indexDomMapper'

// 基础状态：路由、书籍信息、目录
const route = useRoute()
const bookId = ref('')
const bookInfo = ref({ title: '加载中...', author: '', cover: '' })
const catalogList = ref([])
const currentChapterId = ref('')
const chapterTitle = ref('')
const hasRestoredProgress = ref(false)
const loading = ref(false)

// 正文与分页状态（基于真实 HTML 测量）
const rawHtml = ref('')
const htmlMetrics = ref(null)
const currentPageIndex = ref(0)
const totalPages = computed(() =>
  readingMode.value === 'scroll' ? 1 : (htmlMetrics.value?.pageCount || 1)
)

async function preparePagedChapterIfNeeded() {
  if (readingMode.value !== 'paged') return

  await nextTick()

  let metrics = measureColumns(renderBoxRef.value)
  if (!metrics || !metrics._colStep) return

  const { layoutEl, _colStep } = metrics

  // ✅ 关键：计算“整章总列数”
  const totalColumns = Math.round(layoutEl.scrollWidth / _colStep)

  console.log('[Pagination]', {
    totalColumns,
    perPageColumns: metrics.columnCount
  })

  // ✅ 如果总列数是奇数，补 1 列
  if (totalColumns % 2 === 1) {
    rawHtml.value += BLANK_COLUMN_HTML

    await nextTick()

    // 重新测量（此时一定是偶数列）
    metrics = measureColumns(renderBoxRef.value)
  }

  htmlMetrics.value = metrics
}


// 搜索状态
const searchResults = ref([])
const searchTotal = ref(0)
const searchPageNum = ref(1)
const searchLoading = ref(false)
const activeSearchKeyword = ref('')
const searchPageSize = 10
const searchHasMore = computed(() => searchResults.value.length < searchTotal.value)

// 翻页辅助：跨章回退时跳到上一章最后一页
const jumpToLastPage = ref(false)

// 新增：保存翻页/滚动状态
const readingMode = ref('paged') // 'paged' | 'scroll'、
const headerHeight = 72

const toggleReadingMode = () => {
  readingMode.value = readingMode.value === 'scroll' ? 'paged' : 'scroll'
}

// DOM 引用与监听句柄
const readerContentRef = ref(null)
let resizeObserver = null
let debounceTimer = null

// ✅ 新增：阅读窗口 DOM + 传给 Toolbar 的高度/顶部
const renderBoxRef = ref(null)
const toolbarPanelTop = ref(72)
const toolbarPanelHeight = ref(600)
const toolbarRightOffset = ref(110) // ✅ 新增：让弹窗贴阅读区域右边
// a. 定义状态，默认显示所有人的想法
const showAllIdeas = ref(true)
// 1. 定义高亮的名称常量
const HIGHLIGHT_KEY = 'search-persist'
/**
 * 设置常驻高亮（不会自动消失）
 */
//const skipNextClickClear = ref(false)
function setHighlight(range) {
  if (!range || !CSS.highlights) return

  // 清除旧的
  if (CSS.highlights.has(HIGHLIGHT_KEY)) {
    CSS.highlights.delete(HIGHLIGHT_KEY)
  }

  const highlight = new Highlight(range)
  CSS.highlights.set(HIGHLIGHT_KEY, highlight)
  
  // 【关键修改】设置标记：高亮刚出现时，忽略接下来的第一次点击
  // skipNextClickClear.value = true 
}
/**
 * 清除高亮（供外部点击事件调用）
 */
function clearHighlight() {
  if (CSS.highlights && CSS.highlights.has(HIGHLIGHT_KEY)) {
    CSS.highlights.delete(HIGHLIGHT_KEY)
  }
}
const toggleShowAllIdeas = () => {
  showAllIdeas.value = !showAllIdeas.value
  console.log(`[ReaderPage] 状态切换: showAllIdeas 现在是 ${showAllIdeas.value}`);
  // 核心：状态改变后，需要手动触发 ReaderContent 重新加载数据
  // 我们通过调用 ReaderContent 内部的 loadAndRenderIdeas 方法来实现
  // if (readerContentRef.value) {
  //   readerContentRef.value.loadAndRenderIdeas();
  // }
}
const updateToolbarPanelRect = () => {
  // ✅ scroll 模式：弹窗高度 = 视窗高度 - 顶部导航栏高度
  if (readingMode.value === 'scroll') {
    toolbarPanelTop.value = headerHeight
    toolbarPanelHeight.value = Math.max(200, window.innerHeight - headerHeight)

    // ✅ 右侧对齐：仍按阅读区域的 right 计算
    const el = renderBoxRef.value
    if (el) {
      const rect = el.getBoundingClientRect()
      toolbarRightOffset.value = Math.max(0, Math.round(window.innerWidth - rect.right))
    } else {
      toolbarRightOffset.value = 0
    }
    return
  }

  // ✅ paged 模式：保持你原来的计算方式
  const el = renderBoxRef.value
  if (!el) return
  const rect = el.getBoundingClientRect()

  toolbarPanelTop.value = rect.top
  toolbarPanelHeight.value = rect.height
  toolbarRightOffset.value = Math.max(0, Math.round(window.innerWidth - rect.right))
}
watch(readingMode, async (mode) => {
  await nextTick()

  // 切换到 scroll：不分页
  if (mode === 'scroll') {
    htmlMetrics.value = null
    currentPageIndex.value = 0
  } else {
    // 切回 paged：重新分页
    runPagination()
    applyHtmlPageOffset()
  }

  updateToolbarPanelRect()
})

const handleNoteJump = ({ chapterId, startPos, length }) => {
  // 正确：直接调用本地定义的 goToPosition 函数
  goToPosition(chapterId, startPos, length)
}
// 初始化：加载书籍列表、目录，并默认加载第一章
const initData = async () => {
  try {
    const books = await fetchBookList()
    if (!books || books.length === 0) return

    const routeBookId = route.query.bookId || route.params.bookId
    const targetBook =
      (routeBookId && books.find((b) => String(b.bookId) === String(routeBookId))) ||
      books[0]

    bookId.value = targetBook.bookId
    bookInfo.value = {
      bookId: targetBook.bookId,
      title: (targetBook.title || '无标题').replace(/\.epub$/i, ''),
      author: targetBook.author,
      coverUrl: targetBook.coverUrl || targetBook.cover || 
        'https://ts1.tc.mm.bing.net/th/id/OIP-C.BzFs4yTXl70W6LZVacM7QAAAAA?cb=ucfimg2&ucfimg=1&rs=1&pid=ImgDetMain&o=7&rm=3'
    }

    const catalog = await fetchCatalog(bookId.value)
    catalogList.value = catalog

    if (catalog.length > 0 && !currentChapterId.value) {
      handleChapterChange(catalog[0].chapterId)
    }
  } catch (error) {
    console.error('初始化失败:', error)
    alert(`加载失败: ${error.message}`)
  }
}

// 核心：加载章节并测量 HTML 分页
// src/views/ReaderPage.vue

// 核心：加载章节并测量 HTML 分页
// src/views/ReaderPage.vue
// src/views/ReaderPage.vue

const loadChapter = async (cId) => {
  try {
    loading.value = true
    console.log(`%c[LoadChapter] 开始加载: ${cId}`, 'color: blue; font-weight: bold');
    
    const result = await loadChapterRaw(cId)
    if (result.meta?.title) chapterTitle.value = result.meta.title
    rawHtml.value = result.html || ''

    // 1. 等待 Vue 渲染新内容
    await nextTick()

    if (readingMode.value === 'scroll') {
      console.log('[LoadChapter] 检测到 Scroll 模式，准备重置滚动条...');
      
      htmlMetrics.value = null
      currentPageIndex.value = 0
      
      // ✅ 修复核心：使用 setTimeout 确保在浏览器渲染完成后执行滚动
      setTimeout(() => {
        const container = document.querySelector('.wr_scrollReader')
        console.log('[LoadChapter] 容器元素:', container);
        
        if (container) {
          // 2. 强制滚动容器
          container.scrollTop = 0
          container.scrollTo({ top: 0, behavior: 'auto' }) // auto 避免动画冲突
          console.log('[LoadChapter] 已执行容器置顶');
        } else {
          console.warn('[LoadChapter] ⚠️ 未找到容器 .wr_scrollReader');
        }

        // 3. 双重保险：重置全局滚动条
        window.scrollTo(0, 0)
        document.documentElement.scrollTop = 0
        document.body.scrollTop = 0
        
      }, 50) 
      
    } else {
      // ✅ 分页模式逻辑（重写）
      console.log('[LoadChapter] 进入分页模式计算...')

      // 🔥 新增：准备章节（检测奇偶列 + 必要时补列）
      await preparePagedChapterIfNeeded()

      // 此时 htmlMetrics 一定是“最终稳定版本”
      const pageCount = htmlMetrics.value?.pageCount || 1

      if (jumpToLastPage.value) {
        currentPageIndex.value = Math.max(0, pageCount - 1)
        jumpToLastPage.value = false
      } else {
        currentPageIndex.value = 0
      }

      applyHtmlPageOffset()
      initResizeObserver()
    }

    await nextTick()
    updateToolbarPanelRect()

  } catch (e) { 
    // ✅ 必须要有这个 catch 块，否则会报错
    console.error('[LoadChapter] ❌ 发生错误:', e)
  } finally {
    loading.value = false
  }
}

// 切换章节：更新标题并加载内容
const handleChapterChange = async (newChapterId, options = {}) => {
  if (!newChapterId) return

  currentChapterId.value = newChapterId

  const targetChapter = catalogList.value.find(
    c => String(c.chapterId) === String(newChapterId)
  )
  if (targetChapter) {
    chapterTitle.value = targetChapter.chapterTitle
  }

  await loadChapter(newChapterId)
  // ✅ 只在第一次章节加载完成后恢复阅读进度
  if (!hasRestoredProgress.value) {
    hasRestoredProgress.value = true
    await nextTick()        // 等 DOM 稳定
    await restoreReadingProgress()
  }
  // ✅ 现在 options 才是真的存在
  if (readingMode.value === 'scroll' && options.scrollToStart) {
    await nextTick()
    await locateByIndex({
      chapterId: newChapterId,
      startPos: 0,
      mode: 'scroll'
    })
  }
}


// 上一页：章内翻页，否则跨章到上一章末页
// src/views/ReaderPage.vue

// 上一页：章内翻页，否则跨章到上一章末页
const handlePrevPage = async () => {
  // 1. 章内翻页：如果不是第一页，就减一页
  if (currentPageIndex.value > 0) {
    currentPageIndex.value -= 1
    applyHtmlPageOffset()
    return
  }

  // 2. 跨章：如果是第一页，则跳到上一章
  const currentIndex = catalogList.value.findIndex(
    c => String(c.chapterId) === String(currentChapterId.value)
  )

  if (currentIndex > 0) {
    const prevChapter = catalogList.value[currentIndex - 1]

    // --- ✅ 修复点开始 ---
    // 如果是分页模式，跨章回退时，应该跳到上一章的【最后一页】
    if (readingMode.value === 'paged') {
      jumpToLastPage.value = true 
    }
    // --- ✅ 修复点结束 ---

    await handleChapterChange(
      prevChapter.chapterId,
      {
        // 滚动模式下，通常跳到上一章开头
        scrollToStart: readingMode.value === 'scroll'
      }
    )
  } else {
    alert('已经是第一页了')
  }
}
// 下一页：章内翻页，否则跨章到下一章首页
const handleNextPage = async () => {
  // 章内翻页
  if (currentPageIndex.value < totalPages.value - 1) {
    currentPageIndex.value += 1
    applyHtmlPageOffset()
    return
  }

  // 跨章（这是“翻页”的语义）
  const currentIndex = catalogList.value.findIndex(
    c => String(c.chapterId) === String(currentChapterId.value)
  )

  if (currentIndex !== -1 && currentIndex < catalogList.value.length - 1) {
    const nextChapter = catalogList.value[currentIndex + 1]

    await handleChapterChange(
      nextChapter.chapterId,
      {
        // ✅ 在这里“显式声明意图”
        scrollToStart: readingMode.value === 'scroll'
      }
    )
  } else {
    alert('恭喜，已读完本书！')
  }
}
// 空白列
const BLANK_COLUMN_HTML = `
  <div
    aria-hidden="true"
    class="blank-column-spacer"
    style="
      break-before: column;
      -webkit-column-break-before: always;
      width: 1px;
      height: 1px;
      visibility: hidden;
      pointer-events: none;
    "
  ></div>
`

// 测量真实 HTML 分页（依赖多栏样式）
const runPagination = () => {
  if (readingMode.value === 'scroll') return
  if (!htmlMetrics.value) return

  const { pageCount } = htmlMetrics.value

  if (currentPageIndex.value >= pageCount) {
    currentPageIndex.value = Math.max(0, pageCount - 1)
  }

  applyHtmlPageOffset()
  updateToolbarPanelRect()
}



// 根据 currentPageIndex 调整真实 HTML 容器的 scrollLeft
const applyHtmlPageOffset = () => {
  if (readingMode.value === 'scroll') return
  const m = htmlMetrics.value
  if (!m) return
  const { layoutEl, pageWidth, pageCount } = m
  if (!layoutEl || !pageWidth || !pageCount) return

  const clamped = Math.max(0, Math.min(currentPageIndex.value, pageCount - 1))
  layoutEl.scrollLeft = clamped * pageWidth
}

// ResizeObserver：容器尺寸变化时重新分页（防抖）
const debounce = (fn, delay = 120) => {
  return (...args) => {
    clearTimeout(debounceTimer)
    debounceTimer = setTimeout(() => fn(...args), delay)
  }
}
const initResizeObserver = () => {
  if (readingMode.value === 'scroll') return
  if (resizeObserver || typeof ResizeObserver === 'undefined') return
  const el = readerContentRef.value?.contentEl?.parentElement
  if (!el) return
  const handler = debounce(async () => {
    await preparePagedChapterIfNeeded()
    runPagination()
  })
  resizeObserver = new ResizeObserver(handler)
  resizeObserver.observe(el)
}

// 主题切换
const isDark = ref(false)
const handleThemeToggle = () => {
  isDark.value = !isDark.value
}

// 键盘翻页：左右箭头控制上一页/下一页（避开输入区域）
const handleKeydown = (event) => {
  if (!event || event.defaultPrevented) return

  const active = document.activeElement
  const tag = active?.tagName?.toLowerCase?.() || ''
  const isFormField = ['input', 'textarea', 'select'].includes(tag) || active?.isContentEditable
  if (isFormField) return

  if (readingMode.value === 'scroll') return

  if (event.key === 'ArrowLeft') {
    event.preventDefault()
    handlePrevPage()
  } else if (event.key === 'ArrowRight') {
    event.preventDefault()
    handleNextPage()
  }
}

// 搜索入口：处理空关键词清空与首屏搜索
const handleSearch = async (keyword) => {
  const trimmed = (keyword || '').trim()
  if (!bookId.value) return

  if (!trimmed) {
    activeSearchKeyword.value = ''
    searchResults.value = []
    searchTotal.value = 0
    searchPageNum.value = 1
    searchLoading.value = false
    return
  }

  activeSearchKeyword.value = trimmed
  searchPageNum.value = 1
  await fetchSearchPage(1, { append: false })
}

// 拉取搜索结果：支持 append 追加模式
const fetchSearchPage = async (pageNum, { append = false } = {}) => {
  if (searchLoading.value) return
  if (!bookId.value || !activeSearchKeyword.value) return
  searchLoading.value = true
  try {
    const data = await searchInBook({
      bookId: bookId.value,
      keyword: activeSearchKeyword.value,
      pageNum,
      pageSize: searchPageSize
    })
    const list = Array.isArray(data?.list) ? data.list : Array.isArray(data) ? data : []
    const total = Number(data?.total ?? list.length ?? 0)

    searchResults.value = append ? [...searchResults.value, ...list] : list
    searchTotal.value = Number.isFinite(total) ? total : list.length
    searchPageNum.value = pageNum
  } catch (e) {
    console.error('searchInBook failed:', e)
  } finally {
    searchLoading.value = false
  }
}

// 下拉加载更多搜索结果
const handleSearchLoadMore = async () => {
  if (!searchHasMore.value || searchLoading.value) return
  await fetchSearchPage(searchPageNum.value + 1, { append: true })
}

// 返回字体以及字体大小信息
const readerStyle = ref({
  fontSize: (Number(localStorage.getItem('wr_font_size')) || 16) + 'px',
  fontFamily: localStorage.getItem('wr_font_family') || 'system-ui',
})

const onFontUpdate = ({ fontSize, fontFamily }) => {
  readerStyle.value = {
    fontSize: fontSize + 'px',
    fontFamily,
  }
}

// 保存后端 Text + mapper（只在需要时构建）
const backendText = ref('')
const indexMapper = ref(null)

// 尝试从 fetchChapterContent 的返回里提取后端 Text（字段不确定，做容错）
function extractBackendText(data) {
  if (!data) return ''
  if (typeof data === 'string') return data

  // 你按真实后端字段补充这里（下面是常见命名）
  return (
    data.text ||
    data.contentText ||
    data.plainText ||
    data.txt ||
    ''
  )
}

// 确保 backendText / mapper 就绪
async function ensureMapperReady(chapterId) {
  // 1) 拉后端 Text
  const data = await fetchChapterContent(chapterId)
  const txt = extractBackendText(data)
  if (!txt) {
    throw new Error(
      'fetchChapterContent 未返回可用的 Text 字段（需要后端返回 text/contentText/plainText 之一，且 offset 以它为准）'
    )
  }
  backendText.value = txt

  // 2) 等 DOM 渲染完
  await nextTick()

  // 3) 取正文根节点（尽量用 ReaderContent 暴露的 contentEl）
  const rootEl =
    readerContentRef.value?.getArticleEl?.() ||
    null

  if (!rootEl) throw new Error('找不到正文根节点 rootEl（readerContentRef.contentEl 或 renderBoxRef）')

  // 4) 构建 mapper
  indexMapper.value = buildIndexToDomMapper(rootEl, backendText.value)
}

/**
 * 对外统一定位接口
 */
async function goToPosition(chapterId, pos, length = 0) {
  if (!chapterId || typeof pos !== 'number') return
  await locateByIndex({ chapterId, startPos: pos, length })
}

provide('readerNavigator', {
  goToPosition
})
/* src/views/ReaderPage.vue */

// 处理页面点击
const handlePageClick = (event) => {
  // 如果标记为 true，说明这是跳转后的第一次点击（通常是为了关闭弹窗）
  // if (skipNextClickClear.value) {
  //   // 消耗掉这个标记，但【不清除高亮】
  //   skipNextClickClear.value = false
  //   return
  // }

  // 只有当标记为 false 时（第二次点击），才真正清除高亮
  clearHighlight()
}
// 另外，建议在切换章节时也自动清除，防止高亮残留到下一章
watch(currentChapterId, () => {
  clearHighlight()
})


/**
 * 统一的 index 定位入口
 * @param {Object} options
 * @param {string|number} options.chapterId
 * @param {number} options.startPos
 * @param {'auto'|'scroll'|'paged'} [options.mode='auto']
 */
async function locateByIndex({ chapterId, startPos, length = 0, mode = 'auto' }) {
  if (!chapterId) throw new Error('chapterId 不能为空')
  if (typeof startPos !== 'number') throw new Error('startPos 必须是 number')

  // auto：优先使用当前阅读模式
  let targetMode = mode === 'auto' ? readingMode.value : mode

  if (targetMode === 'scroll') {
    await locateByIndexScroll(chapterId, startPos, length) // 传下去
  } else {
    await locateByIndexPaged(chapterId, startPos, length) // 传下去
  }
}
/**
 * 创建短暂高亮（使用 CSS Custom Highlight API）
 */
function flashHighlight(range) {
  if (!range || !CSS.highlights) return

  // 创建高亮对象
  const highlight = new Highlight(range)
  // 注册到 CSS 命名空间 'search-flash'
  CSS.highlights.set('search-flash', highlight)

  // 2秒后自动移除
  setTimeout(() => {
    CSS.highlights.delete('search-flash')
  }, 2000)
}
// Scroll模式下定位
async function locateByIndexScroll(chapterId, offset, length = 0) {
  // 切到 scroll
  if (readingMode.value !== 'scroll') {
    readingMode.value = 'scroll'
    await nextTick()
  }

  // 切章
  if (String(chapterId) !== String(currentChapterId.value)) {
    await handleChapterChange(chapterId)
  }

  // 0 位置：直接跳到章节顶部
  if (offset === 0) {
   // 同样加上延时，确保万无一失
    setTimeout(() => {
      const reader = document.querySelector('.wr_scrollReader')
      if (reader) {
        reader.scrollTop = 0
        reader.scrollTo({ top: 0, behavior: 'instant' })
      }
    }, 10)
    return
  }

   // 构建 mapper
  await ensureMapperReady(chapterId)
  const mapper = indexMapper.value

  // --- 修改开始 ---
  
  // 1. 如果有长度，尝试获取整个范围；否则只获取单个点
  let range = null
  if (length > 0) {
    range = mapper.indexRangeToDomRange(offset, offset + length)
  }

  // 2. 滚动逻辑
  const el = mapper.indexToElement(offset)
  if (el) {
    el.scrollIntoView({ block: 'center', behavior: 'smooth' })
  }

  // 3. 高亮逻辑
  const sel = window.getSelection()
  sel.removeAllRanges()

  if (range) {
    // 选中文字（蓝色背景）
    // sel.addRange(range)
    // 叠加短暂高亮（黄色背景）
    setHighlight(range) 
  } else {
    // 兜底：如果没有 length，还是用原来的光标定位
    const p = mapper.indexToDomPoint(offset)
    if (p) {
      const r = document.createRange()
      r.setStart(p.node, p.offset)
      r.setEnd(p.node, p.offset)
      sel.addRange(r)
    }
  }
}

// 分页模式下定位
async function locateByIndexPaged(chapterId, offset, length = 0) {
  // 切到 paged
  if (readingMode.value !== 'paged') {
    readingMode.value = 'paged'
    await nextTick()
  }

  // 切章
  if (String(chapterId) !== String(currentChapterId.value)) {
    await handleChapterChange(chapterId)
  }

  // 确保分页完成
  await nextTick()
  runPagination()
  await nextTick()

  const metrics = htmlMetrics.value
  if (!metrics) throw new Error('分页尚未完成')

  const { layoutEl, pageWidth, pageCount } = metrics

  await ensureMapperReady(chapterId)
  const mapper = indexMapper.value

  // 1. 获取范围
  let range = null
  if (length > 0) {
    range = mapper.indexRangeToDomRange(offset, offset + length)
  }
  
  // 2. 如果获取不到范围（比如没传 length），退化为获取单点用于计算页码
  let targetNode, targetOffset
  if (range) {
    targetNode = range.startContainer
    targetOffset = range.startOffset
  } else {
    const point = mapper.indexToDomPoint(offset)
    if (!point) return
    targetNode = point.node
    targetOffset = point.offset
  }

  // 3. 计算页码的临时 Range (用于 getBoundingClientRect)
  const calcRange = document.createRange()
  calcRange.setStart(targetNode, targetOffset)
  calcRange.setEnd(targetNode, targetOffset)

  const rect = calcRange.getBoundingClientRect()
  const containerRect = layoutEl.getBoundingClientRect()
  const relativeLeft = rect.left - containerRect.left + layoutEl.scrollLeft
  const pageIndex = Math.max(0, Math.min(Math.floor(relativeLeft / pageWidth), pageCount - 1))

  currentPageIndex.value = pageIndex
  applyHtmlPageOffset()

  // 4. 应用高亮
  const sel = window.getSelection()
  sel.removeAllRanges()
  
  if (range) {
    //sel.addRange(range)
     setHighlight(range)  // <--- 触发高亮
  } else {
    sel.addRange(calcRange)
  }
}

// 新增：ReaderContent中获得了当前阅读的定位信息，这里需要恢复阅读进度
// C：恢复阅读进度，调用父节点的函数去处理
async function restoreReadingProgress() {
  try {
    const overview = await getReadingOverview(bookId.value)
    if (!overview) return

    const { lastChapterId, lastFirstWordPos } = overview

    // 基本校验
    if (!lastChapterId || typeof lastFirstWordPos !== 'number' || lastFirstWordPos < 0) {
      return
    }

    // 统一走 ReaderPage 的定位能力
    await goToPosition(lastChapterId, lastFirstWordPos, 0)
  } catch (e) {
    console.error('Failed to restore reading progress:', e)
  }
}

onMounted(async () => {
  await initData()
  window.addEventListener('keydown', handleKeydown)

  await nextTick()

  updateToolbarPanelRect()
  window.addEventListener('resize', updateToolbarPanelRect)
})

onBeforeUnmount(() => {
  if (resizeObserver) resizeObserver.disconnect()
  window.removeEventListener('keydown', handleKeydown)
  window.removeEventListener('resize', updateToolbarPanelRect)
})
</script>

<style scoped>
.reader-page {
  --bg-body: #f5f5f7;
  --bg-card: #ffffff;
  --bg-hover: #f7f8fb;
  --bg-header: #f7f7f8;
  --bg-tag: #eef1f6;
  --text-main: #1f1f1f;
  --text-sub: #8a8a8a;
  --text-link: #2c3e50;
  --accent-color: #b8894b;
  --shadow-color: rgba(15, 18, 34, 0.08);
  --border-color: #e0e0e0;
  min-height: 100vh;

  background: var(--bg-body);
  display: flex;
  flex-direction: column;
  transition: background 0.3s ease;
}

.reader-page.dark-mode {
  --bg-body: #121212;
  --bg-card: #1e1e1e;
  --bg-hover: #2c2c2c;
  --bg-header: #1e1e1e;
  --bg-tag: #2c2c2c;
  --text-main: #d4d4d4;
  --text-sub: #888888;
  --text-link: #a0a0a0;
  --accent-color: #d4a366;
  --shadow-color: rgba(0, 0, 0, 0.6);
  --border-color: #333333;
}

.wr_various_font_provider_wrapper {
  width: 100%;
  height: 100%;
}

.wr_horizontalReader {
  height: 100vh;
  width: 100vw;
  overflow: hidden;
  box-sizing: border-box;
}

/* ✅ 新增：滚动阅读模式（图二） */
.wr_scrollReader {
  min-height: 100vh;
  width: 100vw;
  overflow-y: auto;   /* ✅允许滚动 */
  overflow-x: hidden;
  box-sizing: border-box;
}

/* scroll 模式下：内容区域不要强制 100% 高度 */
.wr_scrollReader .wr_various_font_provider_wrapper {
  height: auto;
}

.wr_scrollReader .readerChapterContent_container {
  height: auto;
}

/* scroll 模式下：不要固定高度 calc(100% - 132px)，否则撑不开 */
.wr_scrollReader .readerChapterContent {
  height: auto;
  /* 你原来有 margin-top:72px，用于让出 header，这个可以保留 */
  /* 但 padding:1px 会造成你之前看到的“缝”，建议顶边为0 */
  padding: 0 1px 1px 1px; /* ✅顶边0，避免 header 和 content 之间出现缝 */
}

/* scroll 模式下：正文卡片不需要强制 height:100% */
.wr_scrollReader .renderTargetContainer {
  height: auto;
  min-height: calc(100vh - 72px);
  border-radius: 0px;
}

/* ✅ scroll 模式：工具栏固定在视窗垂直居中，不随滚动移动 */
.wr_scrollReader .readerControls {
  position: fixed;
  top: 50%;
  transform: translateY(-50%);
  /* 贴阅读区域右边：= (窗口右边 - 阅读区域右边) - 80px */
  right: max(8px, calc(var(--toolbar-right-offset) - 80px));
}


.readerChapterContent_container {
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 100%;
  align-items: center;
  transition: background-color 0.2s ease-in-out;
  background: var(--bg-body);
  color: var(--text-main);
}

.readerChapterContent {
  position: relative;
  box-sizing: content-box;
  min-width: 0;
  min-height: 0;
  width: 80%;
  max-width: calc(100vw - 224px);
  height: calc(100% - 132px);
  margin-top: 72px;
  margin-left: 100px;
  margin-right: 100px;
  padding: 1px;
  text-align: justify;
  transition: background-color 0.2s ease-in-out;
  color: var(--text-main);
}

.renderTargetContainer {
  width: 100%;
  height: 100%;
  /* border: 1px solid var(--border-color); */
  box-sizing: border-box;
  position: relative;
  background-color: var(--bg-card);
  border-radius: 20px;
  color: var(--text-main);
}

.readerControls {
  position: absolute;
  z-index: 2100;
  width: 48px;
  top: 50%;
  right: -80px;
  transform: translateY(-50%);
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  overflow: visible;
}
/* 定义高亮伪类样式 */
::highlight(search-persist) {
  background-color: #FFD166; /* 暖金色/柔和黄 */
  color: #000000;            /* 文字黑色 */
  border-radius: 4px;        /* 文字边缘稍微圆润一点（部分浏览器支持） */
}
@keyframes fadeOut {
  0% { background-color: #ffc107; } /* 开始时深黄 */
  70% { background-color: #ffeeba; } 
  100% { background-color: transparent; }
}
</style>