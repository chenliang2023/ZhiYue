<template>
  <section
    class="reader-root"
    :class="{ 'is-scroll': isScroll }"
    :style="{ '--current-selected-color': selectedColor }"
  >
    <div class="wr_canvasContainer" v-show="!isScroll">
      <canvas class="render-canvas render-canvas-left"></canvas>
      <canvas class="render-canvas render-canvas-right"></canvas>
    </div>

    <!-- 2. 页眉 -->
    <div class="renderTargetPageInfo_header renderTargetPageInfo_header_left" v-show="!isScroll">
      


      <div class="chapter-meta">
        <div class="reader-section-title small">{{ chapterTitle }}</div>
      </div>
    </div>
    <div class="renderTargetPageInfo_header renderTargetPageInfo_header_right" v-show="!isScroll">
      
    </div>

    <!-- 3. 页脚 -->
    <div class="renderTargetPageInfo renderTargetPageInfo_left" v-show="!isScroll"></div>
    <div class="renderTargetPageInfo renderTargetPageInfo_right" v-show="!isScroll"></div>

    <!-- 4. 正文区域 -->
    <div id="renderTargetContent" class="renderTargetContent" ref="contentEl" @mouseup="handleTextSelect"
      @click="handleContentClick">
      <div class="reader-content-wrapper">
        <!-- ✅ scroll 模式：章节翻页（上一章/下一章） -->
        <div
          v-if="isScroll && hasPrevChapter"
          class="scroll-chapter-nav scroll-chapter-nav-top"
        >
          <button class="scroll-chapter-link" type="button" @click="emitPrev">
            上一章
          </button>
        </div>

        <div class="reader-content" ref="articleRef" :style="{
          '--reader-font-size': props.readerStyle.fontSize,
          '--reader-font-family': props.readerStyle.fontFamily
        }" v-html="chapterHtml">
        </div>

        <div
          v-if="isScroll && hasNextChapter"
          class="scroll-chapter-nav scroll-chapter-nav-bottom"
        >
          <button class="scroll-chapter-btn" type="button" @click="emitNext">
            下一章
          </button>
        </div>
      </div>

      <!-- A. 选中文本后的菜单 (新建) -->
      <div v-if="menuVisible" class="selection-menu selection-menu-stacked" :style="menuStyle" @mousedown.stop
        @mouseup.stop @click.stop>
        <!-- 🌈 顶部颜色选择区 -->
        <div class="color-bar">
          <div v-for="c in presetColors" :key="c" class="color-dot" :style="{ backgroundColor: c }"
            :class="{ active: selectedColor === c }" @mousedown.stop.prevent="handleUpdateColor(c)">
          </div>
        </div>
        <div class="menu-horizontal">
          <div class="menu-item" @click="handleCopy"><span>复制</span></div>
          <div class="divider"></div>
          <div class="menu-item" @click="applyMark('UNDERLINE')"><span>划线</span></div>
          <div class="menu-item" @click="applyMark('HIGHLIGHT')"><span>高亮</span></div>
          <div class="menu-item" @click="applyMark('IDEA')"><span>写想法</span></div>
        </div>
      </div>

      <!-- B. 点击已存在标记后的菜单 (编辑/删除) -->
      <!-- B. 点击已存在标记后的菜单 (编辑/删除) -->
      <!-- B. 点击已存在标记后的菜单 (修改/切换样式/删除) -->
    <!-- A. 选中文本后的菜单 (新建) -->
    <Teleport to="body">
      <div v-if="menuVisible" class="selection-menu selection-menu-stacked" :style="menuStyle" 
          @mousedown.stop @mouseup.stop @click.stop>
        <!-- 🌈 顶部颜色选择区 -->
        <div class="color-bar">
          <div v-for="c in presetColors" :key="c" class="color-dot" 
              :style="{ backgroundColor: c }" 
              :class="{ active: selectedColor === c }"
              @mousedown.stop.prevent="selectedColor = c"> 
          </div>
        </div>
        <div class="menu-horizontal">
          <div class="menu-item" @mousedown.stop.prevent="handleCopy">
            <span>复制</span>
          </div>
          <div class="divider"></div>
          <div class="menu-item" @mousedown.stop.prevent="applyMark('UNDERLINE')">
            <span>划线</span>
          </div>
          <div class="menu-item" @mousedown.stop.prevent="applyMark('HIGHLIGHT')">
            <span>高亮</span>
          </div>
          <div class="menu-item" @mousedown.stop.prevent="applyMark('IDEA')">
            <span>写想法</span>
          </div>
        </div>
      </div>

      <!-- B. 点击已存在标记后的菜单 (修改/切换样式/删除) -->
      <div v-if="editMenuVisible" class="selection-menu selection-menu-stacked" :style="editMenuStyle" 
          @mousedown.stop @mouseup.stop @click.stop>
        
        <!-- 🌈 顶部颜色选择区 -->
        <div class="color-bar">
          <div v-for="c in presetColors" :key="c" class="color-dot" 
              :style="{ backgroundColor: c }" 
              :class="{ active: selectedColor === c }"
              @mousedown.stop.prevent="handleUpdateColor(c)">
          </div>
        </div>

        <!-- 🛠 操作区域 -->
        <div class="menu-horizontal">
          <div class="menu-item" @mousedown.stop.prevent="handleCopy">
            <span>复制</span>
          </div>
          
          <div class="divider"></div>

          <!-- 切换为划线 -->
          <div class="menu-item" @mousedown.stop.prevent="applyMark('UNDERLINE')" 
              :class="{ active: currentActiveIdea?.markStyle === 'UNDERLINE' }">
            <span>划线</span>
          </div>

          <!-- 切换为高亮 -->
          <div class="menu-item" @mousedown.stop.prevent="applyMark('HIGHLIGHT')" 
              :class="{ active: currentActiveIdea?.markStyle === 'HIGHLIGHT' }">
            <span>高亮</span>
          </div>

          <!-- 写/改想法 -->
          <div class="menu-item" @mousedown.stop.prevent="openIdeaDialog">
            <span>{{ currentActiveIdea?.idea ? '修改' : '想法' }}</span>
          </div>

          <div class="divider"></div>

          <!-- 🌟 删除按钮 (直接删除) -->
          <div class="menu-item delete" @mousedown.stop.prevent="handleDeleteIdea">
            <span>删除</span>
          </div>
        </div>
      </div>
    </Teleport>

    </div>

    <!-- 5. 翻页按钮 -->
    <div class="reader-pagination" v-show="!isScroll">
      <button class="reader-page-btn prev" @click="$emit('prev-page')">上一页</button>
      <button class="reader-page-btn next" @click="$emit('next-page')">下一页</button>
    </div>

    <!-- 🌟 Teleport 全局弹窗 -->
<Teleport to="body">
  <!-- 1. 提示 Toast -->
  <Transition name="toast-fade">
    <div v-if="toastVisible" class="toast-container">
      <svg class="toast-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3">
        <polyline points="20 6 9 17 4 12"></polyline>
      </svg>
      <span>{{ toastMessage }}</span>
    </div>
  </Transition>

  <!-- 2. 编辑/写想法窗口 (450x350) -->
  <Transition name="fade-slide">
    <div v-if="showIdeaDialog" class="idea-overlay" style="z-index: 3010;" @click.self="closeIdeaDialog">
      <div class="idea-dialog enhanced-dialog">
        <div class="idea-header">
          <span class="btn-cancel" @click="closeIdeaDialog">取消</span>
          <span class="idea-title">{{ isEditing ? '编辑笔记' : '记录想法' }}</span>
          <div class="header-right">
             <span v-if="isEditing" class="btn-delete-link" @mousedown.stop.prevent="handleDeleteIdea">删除</span>
             <button class="btn-publish" :disabled="!ideaInput.trim()" @click="submitIdea">{{ isEditing ? '保存' : '发布' }}</button>
          </div>
        </div>
        <div class="textarea-wrapper">
          <textarea class="idea-textarea" v-model="ideaInput" placeholder="这一刻的想法..." maxlength="500"></textarea>
          <div class="idea-footer-info"><span>{{ ideaInput.length }} / 500</span></div>
        </div>
      </div>
    </div>
  </Transition>

  <!-- 3. 想法列表展示窗口 (450x600) - 🌟 仅保留这一个块 -->
  <Transition name="fade-slide">
    <div v-if="showMultiIdeaDialog" class="idea-overlay" style="z-index: 3000;" @click.self="showMultiIdeaDialog = false">
      <div class="idea-list-dialog enhanced-list">
        <div class="list-header">
          <div class="header-left">
            <span class="title">本句想法</span>
            <span class="count-badge">{{ activeIdeas.length }}</span>
          </div>
          <span class="close-btn-round" @click="showMultiIdeaDialog = false">✕</span>
        </div>

        <!-- 🌟 窗口内颜色条 -->
        <div class="list-toolbar">
          <span class="toolbar-label">修改颜色</span>
          <div class="color-options">
            <div v-for="c in presetColors" :key="c" class="color-dot-small" 
                 :style="{ backgroundColor: c }" :class="{ active: selectedColor === c }"
                 @mousedown.stop.prevent="handleUpdateColor(c)">
            </div>
          </div>
        </div>

    <div class="list-content custom-scrollbar">
          <div v-for="item in activeIdeas" :key="item.ideaId" class="idea-card-premium">
            <div class="card-top">
              <div class="user-meta">
                <!-- 头像：如果是自己，显示'我'的标记 -->
                <img :src="item.avatarUrl || defaultAvatar" class="avatar-round" />
                <div class="user-text">
                  <span class="username">
                    {{ item.userName || '书友' }}
                    <span v-if="item.userId === currentUserId" class="me-badge">我</span>
                  </span>
                  <span class="date">{{ formatTime(item.createTime) }}</span>
                </div>
              </div>
            </div>
            
            <div class="card-content">
              <div class="quote-line" :style="{ backgroundColor: item.color || selectedColor }"></div>
              <p class="idea-text">{{ item.idea }}</p>
            </div>

            <!-- 🌟 底部操作栏：修改为“组合显示”逻辑 -->
            <div class="card-actions">
              
              <!-- 第一部分：编辑和删除按钮 (只在自己的想法上显示) -->
              <!-- v-if 条件保持不变 -->
              <template v-if="String(item.userId) === String(currentUserId)">
                <button class="action-btn edit" @mousedown.stop.prevent="handleEditMyIdea(item)">
                  <svg class="s-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" /></svg>
                  编辑
                </button>
                <button class="action-btn delete" @mousedown.stop.prevent="handleDeleteMyIdea(item.ideaId)">
                  <svg class="s-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" /></svg>
                  删除
                </button>
              </template>

              <!-- 第二部分：点赞和评论按钮 (在所有想法上都显示) -->
              <!-- 🔴 不再使用 v-else，直接渲染 -->
              <button 
                class="action-btn like" 
                :class="{ 'is-liked': item.liked }"
                @mousedown.stop.prevent="handleLike(item)"
              >
                <svg class="s-icon" viewBox="0 0 24 24" :fill="item.liked ? 'currentColor' : 'none'" stroke="currentColor">
                  <path stroke-linecap="round" stroke-linejoin="round" d="M14 10h4.764a2 2 0 011.789 2.894l-3.5 7A2 2 0 0115.263 21h-4.017c-.163 0-.326-.02-.485-.06L7 20m7-10V5a2 2 0 00-2-2h-.095c-.5 0-.905.405-.905.905 0 .714-.211 1.412-.608 2.006L7 11v9m7-10h-2M7 20H5a2 2 0 01-2-2v-6a2 2 0 012-2h2.5" />
                </svg>
                {{ item.likeCount > 0 ? item.likeCount : '点赞' }}
              </button>

              <button class="action-btn comment" @mousedown.stop.prevent="toggleCommentSection(item)">
                <svg class="s-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                  <path stroke-linecap="round" stroke-linejoin="round" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
                </svg>
                {{ item.commentCount > 0 ? item.commentCount : '评论' }}
              </button>

            </div>

            <!-- 🌟 评论展开区域 -->
            <div v-if="expandedIdeaId === item.ideaId" class="comment-section">
              <!-- 评论列表 -->
              <div class="comment-list" v-if="item.comments && item.comments.length > 0">
                <div v-for="cmt in item.comments" :key="cmt.commentId" class="comment-item">
                   <div class="cmt-header">
                     <span class="cmt-user">{{ cmt.userName || '书友' }}</span>
                     <span class="cmt-time">{{ formatTime(cmt.createTime) }}</span>
                     <span 
                       v-if="cmt.userId === currentUserId || item.userId === currentUserId" 
                       class="cmt-delete"
                       @click="handleDeleteComment(item, cmt.commentId)"
                     >删除</span>
                   </div>
                   <div class="cmt-body">{{ cmt.content }}</div>
                </div>
              </div>
              <div v-else class="comment-empty">暂无评论，快来抢沙发~</div>

              <!-- 输入框 -->
              <div class="comment-input-box">
                <input 
                  type="text" 
                  v-model="commentInput" 
                  placeholder="回复..." 
                  @keyup.enter="handleSubmitComment(item)"
                />
                <button 
                  class="send-btn" 
                  :disabled="!commentInput.trim()"
                  @click="handleSubmitComment(item)"
                >发送</button>
              </div>
            </div>

          </div>
        </div>
      </div>
    </div>
  </Transition>
</Teleport>
  </section>
</template>
<script setup>
import { computed, ref, onMounted, onBeforeUnmount, watch, nextTick } from 'vue'
import { 
  addIdea, getChapterIdeas, deleteIdea, updateIdea, getPublicIdeas,
  toggleLike, addComment, getCommentList, deleteComment ,getLikeStatus
} from '@/api/idea'
import { addBookmark, deleteBookmark, getBookmarkList } from '@/api/bookmark'
import { saveReadingProgress as apiSaveReadingProgress } from '@/api/chapter'
import defaultAvatar from '@/assets/ava.jpg'; 
const props = defineProps({
  bookId: { type: String, required: true },
  chapterId: { type: String, required: true },
  chapterTitle: { type: String, default: '前言' },
  pageIndex: { type: Number, default: 0 },
  pageTotal: { type: Number, default: 1 },
  chapterHtml: { type: String, required: true },
  showAllIdeas: { type: Boolean, default: true },
  readerStyle: { type: Object, default: () => ({ fontSize: '16px', fontFamily: 'system-ui' }) },
  // 新增滚动or分页逻辑
  readingMode: { type: String, default: 'paged' },
  // ✅ scroll 模式用：是否存在上一章/下一章
  hasPrevChapter: { type: Boolean, default: true },
  hasNextChapter: { type: Boolean, default: true }
})

const emit = defineEmits(['prev-page', 'next-page'])

const emitPrev = () => emit('prev-page')
const emitNext = () => emit('next-page')

const contentEl = ref(null)
const articleRef = ref(null)
// 暴露“正文根节点”(只包含 v-html 的正文)，用于 Index -> DOM 映射
defineExpose({
  getArticleEl: () => articleRef.value,
  getContentEl: () => contentEl.value,
  loadAndRenderIdeas
})
// 🌟 2. 新增书签状态
const isCurrentPageBookmarked = ref(false)
const currentBookmarkId = ref(null)
const bookBookmarks = ref([])

const pageIndexDisplay = computed(() => (props.pageIndex || 0) + 1)
const pageTotalDisplay = computed(() => props.pageTotal || 1)

// --- 状态管理 ---
const menuVisible = ref(false)      // 基础菜单 (复制/划线/高亮/写想法)
const editMenuVisible = ref(false)  // 编辑菜单 (修改/删除)
const menuStyle = ref({ top: '0px', left: '0px' })
const editMenuStyle = ref({ top: '0px', left: '0px' })
// --- 1. 状态新增 ---
const presetColors = ['#F5E12F', '#92FF92', '#92D2FF', '#FF9292', '#D292FF']; // 预设颜色
const selectedColor = ref('#F5E12F'); // 默认选中颜色
const MENU_OFFSET = 115; // 菜单偏移量 (因为加了颜色条，高度从75增加到115)

const currentSelection = ref(null)   // 状态A: 当前选中的新文本
const currentActiveIdea = ref(null)  // 状态B: 当前点击的已有标记

const showIdeaDialog = ref(false)
const ideaInput = ref('')
const isEditing = ref(false)
const pendingIdeaMark = ref(null)    // 新增时暂存选区

const toastVisible = ref(false)
const toastMessage = ref('')
let toastTimer = null
const showMultiIdeaDialog = ref(false);
const activeIdeas = ref([]);
// 🟢 改为动态获取 (假设你的用户信息存在 localStorage 的 'userInfo' 或解析 token)
const currentUserId = ref('');
// 新增isScroll 计算属性
const isScroll = computed(() => props.readingMode === 'scroll')



const expandedIdeaId = ref(null);   // 当前展开评论的 Idea ID
const commentInput = ref('');       // 评论输入框内容
const formatTime = (timeStr) => {
  if (!timeStr) return ''
  return timeStr.replace('T', ' ').split('.')[0].substring(0, 16)
}


// --- 工具函数 ---
const showToast = (msg) => {
  if (toastTimer) clearTimeout(toastTimer);
  toastMessage.value = msg;
  toastVisible.value = true;
  toastTimer = setTimeout(() => { toastVisible.value = false }, 1500);
}
// 1. 获取后端书签列表
const fetchBookmarks = async () => {
  if (!props.bookId) return
  try {
    const res = await getBookmarkList(props.bookId)
    if (res.code === '200' || res.code === 200) {
      bookBookmarks.value = res.data || []
      
      // 🌟 数据拿到后，先渲染锚点，再检查状态
      await nextTick()
      renderBookmarkMarkers()
      checkBookmarkStatus()
    }
  } catch (e) { console.error(e) }
}
// src/components/ReaderPage/ReaderContent.vue

// 3. 检查当前屏幕是否有可见的书签锚点
// src/components/ReaderPage/ReaderContent.vue

// src/components/ReaderPage/ReaderContent.vue
// src/components/ReaderPage/ReaderContent.vue

const checkBookmarkStatus = () => {
  const markers = document.querySelectorAll('.bookmark-anchor')
  if (markers.length === 0) {
    isCurrentPageBookmarked.value = false
    currentBookmarkId.value = null
    return
  }

  const viewportWidth = window.innerWidth
  const viewportHeight = window.innerHeight
  
  // 🌟 容差设为 2px，处理浏览器计算精度的微小误差
  const tolerance = 2

  let foundId = null

  for (const marker of markers) {
    const rect = marker.getBoundingClientRect()
    
    // 如果锚点是 0 宽度的，使用 left 判断
    // 如果锚点有宽度，使用中心点判断更稳
    const markerX = rect.left
    const markerY = rect.top

    let isVisible = false
    
    if (props.readingMode === 'scroll') {
      // 滚动模式：只要 Y 轴在屏幕内
      isVisible = (markerY >= 0 && markerY < viewportHeight)
    } else {
      // 分页模式：只要 X 轴在屏幕内
      // 这里的逻辑是：(锚点位置 > 左边缘) && (锚点位置 < 右边缘)
      isVisible = (markerX >= -tolerance && markerX < viewportWidth + tolerance)
    }

    if (isVisible) {
      foundId = marker.getAttribute('data-bm-id')
      break
    }
  }

  if (foundId) {
    isCurrentPageBookmarked.value = true
    currentBookmarkId.value = foundId
  } else {
    isCurrentPageBookmarked.value = false
    currentBookmarkId.value = null
  }
}
// 3. 点击书签按钮（修改版：添加成功后手动更新本地列表，避免刷新页面才显示）
const handleToggleBookmark = async () => {
  // A. 删除逻辑
    checkBookmarkStatus()
  if (isCurrentPageBookmarked.value && currentBookmarkId.value) {
    try {
      const res = await deleteBookmark({ bookmarkId: currentBookmarkId.value })
      if (res.code === '200' || res.code === 200) {
        showToast('已移除书签')
        
        // 1. 更新数据：从本地数组中剔除
        bookBookmarks.value = bookBookmarks.value.filter(b => b.bookmarkId !== currentBookmarkId.value)
        
        // 🚨【关键修复点】🚨
        // 数据删了，但 DOM 里的 <span class="bookmark-anchor"> 还在！
        // 必须调用 renderBookmarkMarkers()，它会先清除页面所有旧锚点，再根据新数组重新画。
        await nextTick()
        renderBookmarkMarkers()
        
        // 3. 重新检查状态（这时候 DOM 里没锚点了，图标就会变灰）
        checkBookmarkStatus()
        
      } else {
        showToast(res.msg || '移除失败')
      }
    } catch (e) {
      showToast('移除失败')
    }
    return
  }
  // B. 添加逻辑
  const offset = getCurrentReadingOffset()
  if (offset == null) {
    showToast('无法定位当前位置')
    return
  }

  let snippet = '书签'
  if (articleRef.value) {
    const fullText = articleRef.value.innerText || ''
    snippet = fullText.slice(offset, offset + 10).replace(/[\r\n\s]+/g, '') || '书签'
  }

  const payload = {
    bookId: props.bookId,
    chapterId: props.chapterId,
    firstWordPos: offset,
    title: snippet,
    note: ''
  }

  try {
    const res = await addBookmark(payload)
    if (res.code === '200' || res.code === 200) {
      showToast('书签添加成功')
      const newBookmarkId = res.data?.bookmarkId
      
      // 🌟 手动将新书签 push 到本地列表，保证即时高亮
      bookBookmarks.value.push({
        bookmarkId: newBookmarkId,
        chapterId: props.chapterId,
        firstWordPos: offset,
        title: snippet
      })
      
      // 🌟 立即渲染这个新锚点
      await nextTick()
      renderBookmarkMarkers()
      checkBookmarkStatus()
    } else {
      showToast(res.msg || '添加失败')
    }
  } catch (e) {
    console.error(e)
    showToast('添加失败')
  }
}
// 🌟 监听滚动，实时更新书签图标状态
// (防抖处理，防止滚动时计算过于频繁)
let scrollTimer = null
const handleScrollCheck = () => {
  if (scrollTimer) clearTimeout(scrollTimer)
  scrollTimer = setTimeout(() => {
    checkBookmarkStatus()
  }, 300)
}

// --- 1. 交互：文本选中 (MouseUp) ---
const handleTextSelect = () => {
  const selection = window.getSelection();
  if (selection.isCollapsed) return;

  currentActiveIdea.value = null;
  editMenuVisible.value = false;

  if (!articleRef.value || !articleRef.value.contains(selection.anchorNode)) {
    menuVisible.value = false;
    return;
  }

  const range = selection.getRangeAt(0);
  const rect = range.getBoundingClientRect();
  const containerRect = contentEl.value.getBoundingClientRect();

  const globalStart = calculateGlobalOffset(articleRef.value, range.startContainer, range.startOffset);
  const globalEnd = calculateGlobalOffset(articleRef.value, range.endContainer, range.endOffset);

  if (globalStart === -1 || globalEnd === -1) {
    menuVisible.value = false;
    return;
  }

  currentSelection.value = { range: range.cloneRange(), selectedText: selection.toString(), startPos: globalStart, endPos: globalEnd };

  // 更新位置 (改成 fixed 定位，相对于视口，防止被父容器遮挡)
  menuStyle.value = {
    position: 'fixed', 
    top: `${rect.top - MENU_OFFSET + 30}px`, // 稍微往下调一点，原 MENU_OFFSET=115 可能太大
    left: `${rect.left + (rect.width / 2)}px`,
    transform: 'translateX(-50%)' 
  };
  menuVisible.value = true;
}
// src/components/ReaderPage/ReaderContent.vue -> <script setup>

// 👇👇👇 新增一个核心删除函数
const executeDeleteIdea = async (ideaIdToDelete) => {
  if (!ideaIdToDelete) {
    showToast('无法确定要删除的想法');
    return;
  }
  
  try {
    await deleteIdea(ideaIdToDelete);
    showToast('已删除想法');
    
    // --- UI 更新逻辑 ---
    // 1. 关闭所有相关弹窗/菜单
    editMenuVisible.value = false;
    showIdeaDialog.value = false;
    
    // 2. 如果想法列表弹窗是打开的，从中移除被删除的项
    activeIdeas.value = activeIdeas.value.filter(i => i.ideaId !== ideaIdToDelete);
    if (activeIdeas.value.length === 0) {
      showMultiIdeaDialog.value = false;
    }
    
    // 3. 核心：重绘整个阅读区域，彻底清除划线/高亮
    await loadAndRenderIdeas(); 

  } catch (e) {
    console.error('删除失败:', e);
    showToast('删除失败');
  }
}
const handleDeleteIdea = async () => {
  const ideaId = currentActiveIdea.value?.id || currentActiveIdea.value?.ideaId;
  executeDeleteIdea(ideaId);
}

// --- 2. 交互：点击已存在的高亮 (Click) ---
const handleContentClick = (e) => {
  const target = e.target.closest('[data-idea-id]');
  if (target) {
    e.stopPropagation();
    const ideaId = target.getAttribute('data-idea-id');
    const ideaContent = target.title || ''; 
    
    // 如果有想法文字，弹出“想法展示列表”
    if (ideaContent.trim() !== '') {
      openMultiIdeaDialog(ideaId);
    } else {
      // 如果只有划线，弹出工具栏
      const style = target.classList.contains('temp-mark-highlight') ? 'HIGHLIGHT' : 'UNDERLINE';
      const existingColor = target.getAttribute('data-color') || '#F5E12F';
      selectedColor.value = existingColor;
      currentActiveIdea.value = { ideaId: ideaId, idea: '', markStyle: style, text: target.textContent };
      const rect = target.getBoundingClientRect();
      // const containerRect = contentEl.value.getBoundingClientRect(); // 不需要了
      editMenuStyle.value = {
        position: 'fixed',
        top: `${rect.top - MENU_OFFSET + 30}px`, 
        left: `${rect.left + (rect.width / 2)}px`,
        transform: 'translateX(-50%)'
      };
      editMenuVisible.value = true;
      menuVisible.value = false;
    }
    window.getSelection().removeAllRanges();
  }
}
// src/components/ReaderPage/ReaderContent.vue


// src/components/ReaderPage/ReaderContent.vue
// src/components/ReaderPage/ReaderContent.vue

const openMultiIdeaDialog = async (clickedId) => {
  try {
    // 1. 获取基础的想法列表 (不包含点赞信息)
    const [myIdeasRes, publicIdeasRes] = await Promise.all([
      getChapterIdeas({ bookId: props.bookId, chapterId: props.chapterId }).catch(() => []),
      getPublicIdeas({ bookId: props.bookId, chapterId: props.chapterId }).catch(() => [])
    ]);

    // 合并去重逻辑
    const ideaMap = new Map();
    if (Array.isArray(publicIdeasRes)) publicIdeasRes.forEach(i => ideaMap.set(i.ideaId, i));
    if (Array.isArray(myIdeasRes)) myIdeasRes.forEach(i => ideaMap.set(i.ideaId, i));
    const allIdeas = Array.from(ideaMap.values());

    // 找到当前点击的想法，并筛选出位置相同的想法
    const clickedIdea = allIdeas.find(i => i.ideaId === clickedId);
    
    if (clickedIdea) {
      // 同步颜色选择器
      if (clickedIdea.color) {
        selectedColor.value = clickedIdea.color;
      }
      
      const filteredIdeas = allIdeas.filter(i => 
        i.startPos === clickedIdea.startPos && 
        i.endPos === clickedIdea.endPos && 
        i.idea && i.idea.trim() !== ''
      );

      // 2. 核心：N+1 查询，为每个想法单独请求点赞状态
      const ideasWithLikeStatusPromises = filteredIdeas.map(async (idea) => {
        try {
          const likeStatus = await getLikeStatus(idea.ideaId);
          return {
            ...idea,
            liked: likeStatus.liked,
            likeCount: likeStatus.likeCount
          };
        } catch (e) {
          console.error(`获取想法 ${idea.ideaId} 的点赞状态失败:`, e);
          return { ...idea, liked: false, likeCount: 0 };
        }
      });

      const finalIdeas = await Promise.all(ideasWithLikeStatusPromises);

      // 🔍 【最终调试日志】 检查 userId 的类型
      if (finalIdeas.length > 0 && currentUserId.value) {
        const firstIdeaUserId = finalIdeas[0].userId;
        console.log(`[类型检查] 后端返回的 userId: ${firstIdeaUserId} (类型: ${typeof firstIdeaUserId})`);
        console.log(`[类型检查] Token解析的 userId: ${currentUserId.value} (类型: ${typeof currentUserId.value})`);
        // 你会在这里看到 number 和 string 的区别
      }

      // 3. 使用包含了点赞信息的完整数据来更新 activeIdeas
      activeIdeas.value = finalIdeas.map(i => ({
        ...i,
        commentCount: (typeof i.commentCount === 'number') ? i.commentCount : 0,
        comments: [] 
      }));

        console.log("【弹窗数据源】activeIdeas:", JSON.parse(JSON.stringify(activeIdeas.value)));
  console.log("【当前用户ID】currentUserId:", currentUserId.value);
      // 4. 设置当前活动 idea 并显示弹窗
      currentActiveIdea.value = { ...clickedIdea, id: clickedId }; 
      showMultiIdeaDialog.value = true;
      expandedIdeaId.value = null; 
    }
  } catch(e) { 
    console.error('打开想法弹窗失败:', e);
    showToast('加载想法失败');
  }
}
const handleLike = async (item) => {
  const oldState = item.liked;
  const oldCount = item.likeCount;
  
  item.liked = !item.liked;
  item.likeCount = item.liked ? (oldCount + 1) : (oldCount - 1);
  
  try {
    const res = await toggleLike(item.ideaId);

    // 🌟 核心修复：后端接口返回的 data 里通常有最新的状态，用它来覆盖！
    // 假设 res.data 的结构是 { liked: true, likeCount: 12 }
    if (res && typeof res.liked !== 'undefined' && typeof res.likeCount !== 'undefined') {
       item.liked = res.liked;
       item.likeCount = res.likeCount;
    }
  } catch (e) {
    item.liked = oldState;
    item.likeCount = oldCount;
    showToast('操作失败');
  }
}
// src/components/ReaderPage/ReaderContent.vue
// src/components/ReaderPage/ReaderContent.vue
const toggleCommentSection = async (item) => {
  if (expandedIdeaId.value === item.ideaId) {
    expandedIdeaId.value = null;
    return;
  }
  
  expandedIdeaId.value = item.ideaId;
  commentInput.value = '';
  
  try {
    const res = await getCommentList(item.ideaId);
    if (res && res.list) {
      // 🔴 删除之前的 .map() 逻辑
      
      // 🟢 简化后：直接赋值！
      // 因为后端返回的 list 里的每个对象现在已经包含了 userName
      item.comments = res.list.map(comment => ({
        ...comment,
        // 增加一个兜底，防止后端偶尔还是返回 null
        userName: comment.userName || '书友', 
      }));
      
      item.commentCount = res.total || res.list.length;
    }
  } catch (e) {
    console.error('加载评论失败', e);
  }
}
// src/components/ReaderPage/ReaderContent.vue
const handleSubmitComment = async (item) => {
  if (!commentInput.value.trim()) return;
  
  const content = commentInput.value;
  try {
    await addComment(item.ideaId, content);
    showToast('评论成功');
    commentInput.value = '';
    
    // 重新拉取并处理评论列表
    const res = await getCommentList(item.ideaId);
    if (res && res.list) {
      
      // 🟢 简化后：逻辑同上
      item.comments = res.list.map(comment => ({
        ...comment,
        userName: comment.userName || '书友',
      }));

      item.commentCount = res.total || res.list.length;
    }
    
  } catch (e) {
    showToast('评论失败');
  }
}
// 4. 删除评论
const handleDeleteComment = async (item, commentId) => {
  try {
    await deleteComment(commentId);
    showToast('已删除');
    // 过滤掉已删除的
    item.comments = item.comments.filter(c => c.commentId !== commentId);
    item.commentCount = Math.max(0, item.commentCount - 1);
  } catch (e) {
    showToast('删除失败');
  }
}

const handleEditMyIdea = (item) => {
  console.log(">>> 进入编辑逻辑，原始数据:", item);
  
  // 🌟 修复点：将当前想法的颜色同步到全局选择器，防止保存时变色
  if (item.color) {
    selectedColor.value = item.color;
  }

  const editData = {
    ...item,
    id: item.ideaId, // 映射 ID
    markStyle: item.markStyle || 'UNDERLINE'
  };
  
  currentActiveIdea.value = editData;
  ideaInput.value = item.idea || '';
  isEditing.value = true;
  
  // 切换弹窗
  showMultiIdeaDialog.value = false;
  showIdeaDialog.value = true;

  nextTick(() => {
    const textarea = document.querySelector('.idea-textarea');
    if (textarea) textarea.focus();
  });
}

// --- 3. 增强列表弹窗内的删除逻辑 ---
const handleDeleteMyIdea = async (ideaId) => {
   executeDeleteIdea(ideaId);
}
// 1. 渲染书签锚点
// 渲染书签锚点 (确保这个函数在你的代码中)
const renderBookmarkMarkers = () => {
  if (!articleRef.value || !bookBookmarks.value || !bookBookmarks.value.length) return
  
  // 1. 🌟 先清除旧锚点 (防止重复变多)
  const oldMarkers = articleRef.value.querySelectorAll('.bookmark-anchor')
  oldMarkers.forEach(el => el.remove())

  // 2. 筛选本章书签
  const chapterBookmarks = bookBookmarks.value.filter(b => b.chapterId === props.chapterId)
  
  // 3. 插入新锚点
  chapterBookmarks.forEach(bm => {
    insertAnchorAt(bm.firstWordPos, bm.bookmarkId)
  })
}

// src/components/ReaderPage/ReaderContent.vue

const insertAnchorAt = (pos, id) => {
  if (!articleRef.value) return
  
  const walker = document.createTreeWalker(articleRef.value, NodeFilter.SHOW_TEXT, null)
  let currentOffset = 0
  
  while (walker.nextNode()) {
    const node = walker.currentNode
    const nodeLength = node.textContent.length
    
    if (pos >= currentOffset && pos <= currentOffset + nodeLength) {
      const offsetInNode = pos - currentOffset
      
      const range = document.createRange()
      try {
        range.setStart(node, offsetInNode)
        range.collapse(true)
        
        const span = document.createElement('span')
        span.className = 'bookmark-anchor'
        span.setAttribute('data-bm-id', id)
        
        // 🚨【关键】：必须填入零宽空格，让浏览器认为这是一个“字”
        // 这样它就会遵循文字换行规则，乖乖待在当前页
        span.innerHTML = '&#8203;' 
        
        range.insertNode(span)
      } catch (e) {
        // 忽略越界错误
      }
      return
    }
    currentOffset += calcNodeOffset(node)
  }
}
// --- 3. 逻辑：应用标记 (分发器) ---
const applyMark = async (type) => {
  if (type === 'IDEA') {
    openIdeaDialog();
    return;
  }

  // 🌟 情况 A: 点击已有标注，执行“样式切换”逻辑
  if (currentActiveIdea.value) {
    // 如果点击的样式和当前样式一样，则不操作（或者你可以设计成再次点击取消）
    if (currentActiveIdea.value.markStyle === type) return;

    try {
      await updateIdea(currentActiveIdea.value.id, {
        idea: currentActiveIdea.value.idea || '',
        visibility: 'PUBLIC',
        markStyle: type, // 切换为新类型 (UNDERLINE 或 HIGHLIGHT)
        color: selectedColor.value // 保持当前选中的颜色
      });

      showToast(type === 'HIGHLIGHT' ? '已转为高亮' : '已转为划线');
      editMenuVisible.value = false; // 切换后关闭菜单
      await loadAndRenderIdeas(); // 刷新 DOM
    } catch (e) {
      showToast('切换失败');
    }
    return;
  }

  // 情况 B: 新建标记逻辑 (保持不变)
  if (currentSelection.value) {
    const { range, startPos, endPos, selectedText } = currentSelection.value;
    const payload = {
      bookId: props.bookId,
      chapterId: props.chapterId,
      selectedText,
      startPos,
      endPos,
      markStyle: type,
      idea: '',
      color: selectedColor.value
    };
    await executeSave(payload, range, type, '');
  }
}
// --- 4. 弹窗逻辑 (通用：新建 & 编辑) ---
const openIdeaDialog = () => {
  ideaInput.value = ''; // 先清空输入框

  // 情况 A: 编辑已有标记 (点击了旧高亮 -> 点击修改/写想法)
  if (currentActiveIdea.value) {
    // 回填旧内容 (如果有的话)
    ideaInput.value = currentActiveIdea.value.idea || '';
    isEditing.value = true; // 设为编辑模式 (按钮显示"保存")
  }
  // 情况 B: 新建标记 (选中了新文字 -> 点击写想法)
  else if (currentSelection.value) {
    isEditing.value = false; // 设为新建模式 (按钮显示"发布")
    // 暂存选区数据，因为点击弹窗后浏览器选区会丢失
    const { range, startPos, endPos, selectedText } = currentSelection.value;
    pendingIdeaMark.value = { range, startPos, endPos, selectedText };
  }

  // 关闭所有悬浮菜单
  menuVisible.value = false;
  editMenuVisible.value = false;

  // 打开弹窗
  showIdeaDialog.value = true;

  // 自动聚焦输入框
  nextTick(() => {
    const textarea = document.querySelector('.idea-textarea');
    if (textarea) textarea.focus();
  });
}

// --- 5. 提交想法 ---
const submitIdea = async () => {
  if (!ideaInput.value.trim()) { showToast('请输入内容'); return; }

  const targetId = currentActiveIdea.value?.id || currentActiveIdea.value?.ideaId;
  const newIdeaText = ideaInput.value;
  const currentColor = selectedColor.value; // 获取当前选中的颜色

  // --- 1. 编辑已有想法的逻辑 ---
  if (isEditing.value && targetId) {
    // 乐观更新 UI ... (省略)
    try {
      await updateIdea(targetId, {
        idea: newIdeaText,
        visibility: 'PUBLIC',
        markStyle: currentActiveIdea.value.markStyle || 'UNDERLINE', 
        color: currentColor // 🌟 确保这里有 color
      });
      showToast('想法已保存');
      showIdeaDialog.value = false;
      loadAndRenderIdeas(); 
    } catch (e) { /* 错误处理 */ }
    return;
  }

  // --- 2. 新建想法的逻辑 (这就是你请求 payload 来源的地方) ---
  if (pendingIdeaMark.value) {
    const { range, startPos, endPos, selectedText } = pendingIdeaMark.value;
    const ideaText = ideaInput.value;

    try {
      // 这里的参数必须和后端接口文档完全对应
      const requestPayload = {
        bookId: props.bookId,
        chapterId: props.chapterId,
        selectedText,
        startPos,
        endPos,
       markStyle: currentActiveIdea.value?.markStyle || 'HIGHLIGHT',
        idea: ideaText,
        visibility: 'PUBLIC', // 你 payload 里有的
        color: currentColor    // 🌟 核心修复：一定要加上这一行！
      };

      console.log(">>> 准备发送给后端的最终数据:", requestPayload); // 调试用

      const res = await addIdea(requestPayload);

      showToast('想法已发布');
      showIdeaDialog.value = false;
      pendingIdeaMark.value = null;
      window.getSelection().removeAllRanges(); 
      loadAndRenderIdeas(); 

    } catch (e) {
      showToast('发布失败');
      console.error(e);
      loadAndRenderIdeas(); 
    }
  }
}

// --- 4. 修改保存和更新逻辑 ---
const handleUpdateColor = async (color) => {
  // 🌟 修正：多处取值确保能拿到后端给的 ideaId
  const targetId = currentActiveIdea.value?.ideaId || currentActiveIdea.value?.id;
  
  console.log(">>> 变色调试:", color, "目标ID:", targetId);

  if (!targetId) return;

  selectedColor.value = color;

  // 1. 乐观更新（立即变色）
  const elements = document.querySelectorAll(`[data-idea-id="${targetId}"]`);
  elements.forEach(el => {
    // 判定是否有想法文字，决定是否显示虚线
    const hasIdea = el.title && el.title.trim() !== '';
    if (hasIdea) {
      el.style.setProperty('background-color', `${color}44`, 'important');
      el.style.setProperty('border-bottom', `2px dashed ${color}`, 'important');
    } else if (el.classList.contains('temp-mark-highlight')) {
      el.style.setProperty('background-color', `${color}66`, 'important');
    } else {
      el.style.setProperty('border-bottom-color', color, 'important');
    }
    el.setAttribute('data-color', color);
  });

  try {
    // 2. 发送请求
    await updateIdea(targetId, {
      idea: currentActiveIdea.value.idea || '',
      visibility: 'PUBLIC',
      markStyle: currentActiveIdea.value.markStyle || 'UNDERLINE', 
      color: color
    });
    
    // 3. 静默同步（不关窗）
    await loadAndRenderIdeas(); 
    editMenuVisible.value = false; 
    showToast('颜色已同步');
  } catch (e) {
    showToast('保存失败');
  }
};
// 辅助：执行保存新标记
const executeSave = async (payload, range, type, ideaText) => {
  try {
    payload.color = selectedColor.value;
    const res = await addIdea(payload);

    // 🔴 删除旧逻辑：
    // renderHighlightRange(range, type, ideaText, res.ideaId, selectedColor.value);
    
    // 🟢 新逻辑：直接重载！
    // 这样能确保“刚创建”和“以后编辑”看到的位置是完全一样的
    menuVisible.value = false;
    currentSelection.value = null;
    
    // 清除浏览器原生的蓝色选区，体验更好
    window.getSelection().removeAllRanges();
    
    showToast(type === 'HIGHLIGHT' ? '已高亮' : '已划线');
    
    // 核心：调用重绘
    await loadAndRenderIdeas();
    
  } catch (error) { 
    console.error(error);
    showToast('保存失败'); 
  }
}
const closeIdeaDialog = () => {
  showIdeaDialog.value = false;
  pendingIdeaMark.value = null;
  // currentActiveIdea.value = null; // 这里不要清空，防止动画没结束就报错
}



// --- 逻辑：复制 ---
const handleCopy = async () => {
  let text = '';
  if (currentSelection.value) text = currentSelection.value.selectedText;
  else if (currentActiveIdea.value) text = currentActiveIdea.value.text;

  if (text) {
    try {
      await navigator.clipboard.writeText(text);
      menuVisible.value = false;
      editMenuVisible.value = false;
      window.getSelection().removeAllRanges();
      showToast('已复制');
    } catch (err) { showToast('复制失败'); }
  }
}
watch(() => props.chapterId, () => {
  isCurrentPageBookmarked.value = false
  currentBookmarkId.value = null
})
watch(() => props.showAllIdeas, (newValue) => {
  console.log(`[ReaderContent] watch 触发: prop 'showAllIdeas' 变为 ${newValue}，准备重新加载...`);
  
  // 核心：当 prop 变化时，自己调用加载函数
  loadAndRenderIdeas(); 
});
// --- 逻辑：加载与渲染 ---
// 找到 watch props.chapterId
watch(() => props.chapterId, async (newVal) => {
  if (newVal) { 
    await nextTick()
    // 先渲染想法
    loadAndRenderIdeas()
    // 再渲染书签锚点
    renderBookmarkMarkers()
    // 最后检查
    checkBookmarkStatus()
  }
})
// 监听阅读模式变化 (从滚动切到分页，坐标系会变)
watch(() => props.readingMode, () => {
  setTimeout(() => {
    checkBookmarkStatus()
  }, 300)
})
// 监听页码变化 (分页模式下翻页)
watch(() => props.pageIndex, () => {
  // 翻页通常有 CSS 渲染延迟，稍微等一下再检查
  setTimeout(() => {
    checkBookmarkStatus()
  }, 200)
})
// src/components/ReaderPage/ReaderContent.vue

// src/components/ReaderPage/ReaderContent.vue

async function loadAndRenderIdeas() {
  console.log(`[ReaderContent] loadAndRenderIdeas 执行，当前 showAllIdeas prop 的值是: ${props.showAllIdeas}`);

  if (!props.bookId || !props.chapterId) return;
  
  try {
    // 🌟 1. 创建一个只包含“我的笔记”请求的数组
    const promises = [
      getChapterIdeas({ bookId: props.bookId, chapterId: props.chapterId }).catch(() => [])
    ];

    // 🌟 2. 条件性地添加“公共笔记”的请求
    if (props.showAllIdeas) {
      console.log('[ReaderContent] showAllIdeas 为 true，添加获取公共笔记的请求。');
      promises.push(
        getPublicIdeas({ bookId: props.bookId, chapterId: props.chapterId }).catch(() => [])
      );
    } else {
      console.log('[ReaderContent] showAllIdeas 为 false，跳过获取公共笔记。');
    }

    // 🌟 3. 执行 Promise.all
    const results = await Promise.all(promises);

    // 🌟 4. 根据 results 数组的长度来解构赋值
    const myIdeasRes = results[0];
    const publicIdeasRes = results.length > 1 ? results[1] : undefined;


    // 🔍 调试日志
    console.log('👀 我的笔记:', myIdeasRes);
    if (publicIdeasRes) {
      console.log('🌍 广场笔记:', publicIdeasRes);
    } else {
      console.log('🌍 广场笔记: (未请求)');
    }


    // --- 后续的合并与渲染逻辑 (完全保持不变) ---
    const ideaMap = new Map();
    if (Array.isArray(publicIdeasRes)) {
      publicIdeasRes.forEach(idea => ideaMap.set(idea.ideaId, idea));
    }
    if (Array.isArray(myIdeasRes)) {
      myIdeasRes.forEach(idea => ideaMap.set(idea.ideaId, idea));
    }
    const allIdeas = Array.from(ideaMap.values()).sort((a, b) => a.startPos - b.startPos);

    if (articleRef.value) {
      articleRef.value.innerHTML = props.chapterHtml;
    }

    allIdeas.forEach((idea) => {
      restoreHighlight(
        idea.startPos, 
        idea.endPos, 
        idea.markStyle, 
        idea.idea, 
        idea.ideaId, 
        idea.color
      );
    });
    
    renderBookmarkMarkers();
    checkBookmarkStatus();

  } catch (e) { 
    console.error('加载笔记失败:', e);
  }
}
const restoreHighlight = (start, end, serverStyle, ideaText, ideaId, color) => {
  if (!articleRef.value) return;
 let frontendType = serverStyle;
  if (ideaText && ideaText.trim() !== '') {
    frontendType = 'IDEA';
  }

  const walker = document.createTreeWalker(articleRef.value, NodeFilter.SHOW_TEXT, null);
  let currentOffset = 0, startNode = null, startOffset = 0, endNode = null, endOffset = 0, foundStart = false, foundEnd = false;

  while (walker.nextNode()) {
    const node = walker.currentNode;
    if (!node.textContent.trim()) continue;
    const nodeLength = node.textContent.length;

    if (!foundStart && start >= currentOffset && start < currentOffset + nodeLength) {
      startNode = node;
      startOffset = start - currentOffset;
      foundStart = true;
    }
    if (!foundEnd && end > currentOffset && end <= currentOffset + nodeLength) {
      endNode = node;
      endOffset = end - currentOffset;
      foundEnd = true;
    }
    currentOffset += nodeLength;
    const parent = node.parentNode;
   const isBlockTag = ['P', 'DIV', 'H1', 'H2', 'H3', 'H4', 'H5', 'H6', 'LI', 'BR', 'HR'].includes(parent.tagName);
    if (isBlockTag && parent.lastChild === node) currentOffset += 1;
    if (foundStart && foundEnd) break;
  }

  if (foundStart && foundEnd) {
    try {
      const range = document.createRange();
      range.setStart(startNode, startOffset);
      range.setEnd(endNode, endOffset);
      // 🌟 调用上面那个加强版的渲染函数
      renderHighlightRange(range, frontendType, ideaText, ideaId, color);
    } catch (e) { }
  }
};
const renderHighlightRange = (range, type, ideaContent, ideaId, color ) => {
  const classMap = {
    'UNDERLINE': 'temp-mark-underline',
    'HIGHLIGHT': 'temp-mark-highlight',
    'IDEA': 'temp-mark-idea'
  };
  
  // 🌟 核心修改 1：只要有内容，类型强制转为 IDEA
  let finalType = type;
  if (ideaContent && ideaContent.trim() !== '') {
    finalType = 'IDEA';
  }
  
  const className = classMap[finalType] || 'temp-mark-highlight';
  const textNodes = [];
  const root = range.commonAncestorContainer;
  const walkerRoot = root.nodeType === Node.TEXT_NODE ? root.parentNode : root;
  const walker = document.createTreeWalker(walkerRoot, NodeFilter.SHOW_TEXT, {
    acceptNode: (node) => range.intersectsNode(node) ? NodeFilter.FILTER_ACCEPT : NodeFilter.FILTER_REJECT
  });

  while (walker.nextNode()) textNodes.push(walker.currentNode);

  textNodes.forEach(node => {
    let wrapper = document.createElement('span');
    wrapper.className = className;
    wrapper.setAttribute('data-idea-id', ideaId);
    wrapper.setAttribute('data-color', color);
    if (ideaContent) wrapper.title = ideaContent;

    // 🌟 核心修改 2：使用 setProperty 强制覆盖一切 CSS
    if (finalType === 'IDEA') {
      // 想法样式：高亮背景(0.3透明) + 虚线下划线(不透明)
      wrapper.style.setProperty('background-color', `${color}44`, 'important');
      wrapper.style.setProperty('border-bottom', `2px dashed ${color}`, 'important');
    } else if (finalType === 'HIGHLIGHT') {
      wrapper.style.setProperty('background-color', `${color}66`, 'important');
      wrapper.style.setProperty('border-bottom', `2px solid transparent`, 'important');
    } else if (finalType === 'UNDERLINE') {
      wrapper.style.setProperty('background-color', 'transparent', 'important');
      wrapper.style.setProperty('border-bottom', `2px solid ${color}`, 'important');
    }

    const nodeRange = document.createRange();
    nodeRange.selectNodeContents(node);
    const start = range.compareBoundaryPoints(Range.START_TO_START, nodeRange) > 0 ? range.startOffset : 0;
    const end = range.compareBoundaryPoints(Range.END_TO_END, nodeRange) < 0 ? range.endOffset : node.length;

    if (start < end) {
      const text = node.textContent;
      const fragment = document.createDocumentFragment();
      if (text.substring(0, start)) fragment.appendChild(document.createTextNode(text.substring(0, start)));
      wrapper.textContent = text.substring(start, end);
      fragment.appendChild(wrapper);
      if (text.substring(end)) fragment.appendChild(document.createTextNode(text.substring(end)));
      node.parentNode.replaceChild(fragment, node);
    }
  });
};
const handleGlobalClick = (e) => {
  // 🌟 特殊处理：如果是滚动事件，直接关闭（因为菜单现在是 fixed 定位，不跟手）
  if (e.type === 'scroll') {
    // 只有当菜单显示时才执行关闭，避免频繁触发副作用
    if (menuVisible.value || editMenuVisible.value) {
      menuVisible.value = false;
      editMenuVisible.value = false;
    }
    return;
  }

  // 正常的点击处理
  if (e.target && e.target.closest && e.target.closest('.selection-menu')) {
    return;
  }
  // 否则关闭菜单
  menuVisible.value = false;
  editMenuVisible.value = false;
}

// --- 这里获得当前可视屏幕中的第一个可见的文本节点 ---
// A：工具函数：用于获得当前阅读的下标：即DOM->下标
// --- 🌟 核心修复：更智能的获取当前页阅读位置 ---
// 不再依赖鼠标点击坐标，而是扫描谁是第一个“闯入”视口的文字
// src/components/ReaderPage/ReaderContent.vue

// src/components/ReaderPage/ReaderContent.vue
// src/components/ReaderPage/ReaderContent.vue

// 🌟 终极方案：中线扫描 + 安全偏移
const getCurrentReadingOffset = () => {
  if (!articleRef.value) return 0

  const viewportWidth = window.innerWidth
  const viewportHeight = window.innerHeight
  
  // 1. 策略改变：不要检测左上角 (50, 50)，那是高危区域。
  // 我们检测【屏幕水平中线】的文字。这里绝对是当前页的安全区。
  const centerX = viewportWidth / 2
  
  // 2. 在中线上，从上往下打点探测 (Y轴从 15% 处开始，每隔 50px 打一个点)
  // 避免探测到页眉，所以从 height * 0.15 开始
  let startY = viewportHeight * 0.15
  const endY = viewportHeight * 0.8
  const step = 50

  let range = null

  for (let y = startY; y < endY; y += step) {
    // 兼容性写法
    if (document.caretRangeFromPoint) {
      range = document.caretRangeFromPoint(centerX, y)
    } else if (document.caretPositionFromPoint) {
      const pos = document.caretPositionFromPoint(centerX, y)
      if (pos) {
        range = document.createRange()
        range.setStart(pos.offsetNode, pos.offset)
        range.collapse(true)
      }
    }

    // 3. 校验命中的节点
    if (range && range.startContainer.nodeType === Node.TEXT_NODE) {
      const targetNode = range.startContainer
      
      // 双重检查：确保这个节点真的在屏幕内（防止浏览器乱飘）
      const rect = range.getBoundingClientRect()
      // 如果探测到的点竟然在屏幕左边（上一页），说明还是吸附错了，跳过继续找
      if (rect.left < 0) continue 
      
      // 4. 🌟 找到目标！计算全局偏移
      const offsetInNode = range.startOffset
      const globalOffset = calculateGlobalOffset(articleRef.value, targetNode, offsetInNode)
      
      // 5. 【核心】：不需要偏移了，因为我们取的是屏幕中间的字。
      // 这个位置绝对安全。哪怕是本页第 100 个字，
      // 下次跳转到这里，这一页依然会显示出来（因为这 100 个字都在这一页）。
      return globalOffset
    }
  }

  // 6. 兜底：如果中线没扫到字（比如中间是大图片），退化到扫描法
  return scanForFirstVisibleText()
}

// (scanForFirstVisibleText 和 calculateGlobalOffset 保持你之前的代码不动)

// 辅助：之前的扫描逻辑改名为 scanForFirstVisibleText 作为兜底
const scanForFirstVisibleText = () => {
   const root = articleRef.value
   const viewportWidth = window.innerWidth
   const viewportTop = 80
   
   const walker = document.createTreeWalker(root, NodeFilter.SHOW_TEXT, null)
   let currentGlobalOffset = 0
   
   while (walker.nextNode()) {
     const node = walker.currentNode
     const parentRect = node.parentElement.getBoundingClientRect()
     
     // 性能优化：跳过完全不可见区域
     if (parentRect.right < 0 || parentRect.bottom < 0) {
       currentGlobalOffset += calcNodeOffset(node)
       continue
     }
     
     const range = document.createRange()
     range.selectNodeContents(node)
     const rects = range.getClientRects()
     
     for (const rect of rects) {
       // 宽松判断：只要一部分进入了屏幕
       const isVisible = props.readingMode === 'scroll' 
          ? (rect.bottom > viewportTop)
          : (rect.right > 0 && rect.left < viewportWidth)
          
       if (isVisible) {
         // 🌟 核心策略：只要找到了，就往后挪 5 个字，确保不卡缝隙
         // 宁愿定位在第 5 个字，也不要定位在第 0 个字（容易飘到上一页）
         const safePadding = Math.min(5, node.textContent.length)
         return currentGlobalOffset + safePadding
       }
     }
     currentGlobalOffset += calcNodeOffset(node)
   }
   return 0
}
// src/components/ReaderPage/ReaderContent.vue

// 辅助：计算全局偏移量
const calculateGlobalOffset = (root, targetNode, targetOffset) => {
  const walker = document.createTreeWalker(root, NodeFilter.SHOW_TEXT, null)
  let totalOffset = 0
  
  while (walker.nextNode()) {
    const node = walker.currentNode
    
    // 🌟 核心修复 1：如果不处理空文本节点，必须跳过！
    // 必须和 restoreHighlight 中的逻辑完全一致
    if (!node.textContent.trim()) {
      // 注意：如果用户选中的竟然刚好是这个空节点（极少见），需要特殊处理
      if (node === targetNode) {
        return totalOffset // 或者 totalOffset + targetOffset
      }
      continue
    }

    // 如果遍历到了目标节点，直接返回
    if (node === targetNode) {
      return totalOffset + targetOffset
    }

    // 🌟 核心修复 2：累加逻辑要和渲染逻辑一模一样
    // 不要直接调 calcNodeOffset，而是把逻辑写在这里，保证透明
    totalOffset += node.textContent.length
    
    const parent = node.parentNode
    // 必须和 restoreHighlight 里的列表完全一致
    const isBlockTag = ['P', 'DIV', 'H1', 'H2', 'H3', 'H4', 'H5', 'H6', 'LI', 'BR', 'HR'].includes(parent.tagName)
    
    if (isBlockTag && parent.lastChild === node) {
      totalOffset += 1
    }
  }
  return -1
}
// 辅助：计算节点长度（含块级换行补偿）
const calcNodeOffset = (node) => {
  let len = node.textContent.length
  const parent = node.parentNode
  // 这里的标签列表要尽量全
  const isBlockTag = ['P', 'DIV', 'H1', 'H2', 'H3', 'H4', 'H5', 'H6', 'LI', 'BR', 'HR'].includes(parent.tagName)
  if (isBlockTag && parent.lastChild === node) len += 1
  return len
}

// B：保存阅读进度，调用A函数去获得
const saveReadingProgress = async () => {
  const offset = getCurrentReadingOffset()
  
  console.log(
    '📍 offset =',
    offset
  )
  if (offset == null) return

  const payload = {
    lastChapterId: props.chapterId,
    lastFirstWordPos: offset
    // readingProgressPercent: 0.0 // Optional, calculate if possible
  }

  try {
    await apiSaveReadingProgress(props.bookId, payload)
    console.log('✅ Reading progress saved to backend')
  } catch (e) {
    console.error('❌ Failed to save reading progress:', e)
  }
}

// src/components/ReaderPage/ReaderContent.vue -> <script setup>
// src/components/ReaderPage/ReaderContent.vue -> <script setup>

onMounted(() => {
  // 1. 尝试从 Session Storage 中获取用户信息
  try {
    // ✅ 从 sessionStorage 中获取 'userInfo' 字符串
    const userStr = sessionStorage.getItem('userInfo'); 
    
    if (userStr) {
      // 将 JSON 字符串解析为对象
      const userObj = JSON.parse(userStr);
      
      // ✅ 从对象中提取正确的 userId (UUID 格式)
      currentUserId.value = userObj.userId; 
      
      // 增加日志来确认成功
      if (currentUserId.value) {
        console.log("✅ 成功从 Session Storage 获取到用户 ID:", currentUserId.value);
      } else {
        console.warn("⚠️ userInfo 对象中没有找到 'userId' 字段。");
      }
      
    } else {
      console.warn("⚠️ Session Storage 中未找到 'userInfo' 对象。");
    }
  } catch (e) {
    console.error('从 Session Storage 获取用户ID失败:', e);
  }

  // 2. 执行后续的页面加载逻辑 (这部分代码保持不变)
  document.addEventListener('mousedown', handleGlobalClick);
  // 🌟 监听滚动，关闭菜单
  window.addEventListener('scroll', handleGlobalClick, true);

  if (props.chapterId) {
    loadAndRenderIdeas();
    fetchBookmarks();
  }
  window.addEventListener('scroll', handleScrollCheck);
});
onBeforeUnmount(() => { 
  document.removeEventListener('mousedown', handleGlobalClick); 
  window.removeEventListener('scroll', handleGlobalClick, true);
  window.removeEventListener('scroll', handleScrollCheck)
  saveReadingProgress();
})
</script>
<style scoped>
/* (样式部分和之前基本一致，新增了 editMenuVisible 对应的删除按钮样式) */
.reader-root {
  position: relative;
  width: 100%;
  height: 100%;
  overflow: hidden;
}

/* 1) 根容器：允许内容撑开、不要裁剪 */
.reader-root.is-scroll {
  height: auto;
  min-height: 100%;
  overflow: visible;
}

/* 2) scroll 模式下：正文区域改为正常文档流（不要 absolute） */
.reader-root.is-scroll .renderTargetContent {
  position: relative;
  top: auto;
  bottom: auto;
  left: auto;
  right: auto;

  /* 你原来分页左右是 70px，这里改成更像文档阅读的内边距 */
  padding: 36px 0 48px;
  z-index: 1;
}

/* 3) wrapper 不要强制 100% 高度 */
.reader-root.is-scroll .reader-content-wrapper {
  height: auto;
  min-height: 0;
}

/* 4) 正文：单栏 + 更大行宽 + 允许自然纵向增长 */
.reader-root.is-scroll .reader-content {
  column-count: 1;
  column-gap: 0;

  height: auto;
  min-height: 0;
  overflow: visible;

  /* 单栏阅读的行宽：你可以按需要调大一点 */
  width: min(980px, 100%);
  margin: 0 auto;

  /* 让段落不要贴边 */
  padding: 0 56px;
  box-sizing: border-box;
}



/* 5) scroll 模式下：段落间距稍微舒服一点（可选，不改文字内容） */
.reader-root.is-scroll .reader-content :deep(p) {
  margin: 0 0 18px;
}

.wr_canvasContainer {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.render-canvas {
  position: absolute;
  top: 0;
  width: 496px;
  height: 646px;
  pointer-events: none;
}

.render-canvas-left {
  left: 70px;
}

.render-canvas-right {
  right: 70px;
}

.renderTargetPageInfo_header {
  position: absolute;
  top: 16px;
  width: 496px;
  display: flex;
  align-items: center;
  z-index: 2;
}

.renderTargetPageInfo_header_left {
  left: 70px;
  justify-content: flex-start;
}

.renderTargetPageInfo_header_right {
  right: 70px;
  justify-content: flex-end;
}

.chapter-meta {
  display: flex;
  flex-direction: column;
}

.reader-section-title {
  font-size: 10px;
  font-weight: 600;
  color: var(--accent-color);
  font-family: "Source Han Serif CN", serif;
  margin: 16px 0 12px;
}

.reader-section-title.small {
  font-size: 18px;
  margin: 0;
}

.renderTargetPageInfo {
  position: absolute;
  bottom: 32px;
  width: 496px;
  display: flex;
  align-items: center;
  z-index: 2;
  font-size: 12px;
  color: var(--text-sub);
}

.renderTargetPageInfo_left {
  left: 70px;
  justify-content: flex-start;
}

.renderTargetPageInfo_right {
  right: 70px;
  justify-content: flex-end;
}

.renderTargetContent {
  position: absolute;
  top: 72px;
  bottom: 72px;
  left: 70px;
  right: 70px;
  z-index: 1;
  user-select: text;
}

.reader-content-wrapper {
  display: flex;
  flex-direction: column;
  gap: 12px;
  width: 100%;
  height: 100%;
}

.reader-content {
  column-gap: 48px;
  flex: 1 1 auto;
  min-height: 0;
  height: 100%;
  overflow: hidden;
  column-count: 2;
}

/* --- 正文标记样式修复 --- */
.reader-content :deep(.temp-mark-highlight) {
  border-bottom: 2px solid transparent; /* 占位，防止切换时抖动 */
  cursor: pointer;
}
.reader-content :deep(.temp-mark-underline) {
  background-color: transparent !important;
  border-bottom-width: 2px;
  border-bottom-style: solid; /* 🌟 实线 */
  cursor: pointer;
}
.reader-content :deep(.temp-mark-idea) {
  background-color: transparent; /* 颜色由 JS 动态注入 */
  border-bottom-width: 2px;
  border-bottom-style: dashed; /* 🌟 虚线 */
  cursor: help;
  transition: background-color 0.2s, border-color 0.2s;
}





.reader-content :deep(h1),
.reader-content :deep(h2),
.reader-content :deep(h3) {
  margin: 12px 0 8px;
  font-weight: 700;
  line-height: 1.4;
  font-family: var(--reader-font-family);
  /* 标题字号跟随阅读字号，按层级放大 */
  font-size: calc(var(--reader-font-size, 17px) * 1.2);
}

.reader-content :deep(p) {
  line-height: 1.8;
  font-size: var(--reader-font-size, 17px);
  color: var(--text-main);
  text-align: justify;
  text-indent: 2em;
  margin: 0 0 16px;
  font-family: var(--reader-font-family);
}

.reader-pagination {
  position: absolute;
  bottom: 24px;
  left: 0;
  right: 0;
  display: flex;
  justify-content: space-between;
  padding: 0 48px;
  z-index: 3;
}

.reader-page-btn {
  min-width: 180px;
  max-width: 280px;
  height: 42px;
  padding: 0 16px;
  border-radius: 12px;
  border: 1px solid var(--border-color);
  background-color: var(--bg-card);
  color: var(--text-main);
  font-size: 14px;
  font-weight: 700;
  cursor: pointer;
  transition: transform 0.15s ease, box-shadow 0.2s ease, background-color 0.2s ease, border-color 0.2s ease;
  box-shadow: 0 6px 18px var(--shadow-color);
}

.reader-page-btn:hover {
  transform: translateY(-1px);
  background-color: var(--bg-hover);
  border-color: var(--border-color);
  box-shadow: 0 10px 26px var(--shadow-color);
}
@media (max-width: 1280px) {
  .renderTargetContent {
    left: 32px;
    right: 32px;
  }
}

/* 适配移动端或窄屏幕 */
@media (max-width: 600px) {
  .selection-menu-stacked {
    min-width: 240px;
  }

  .menu-item span {
    font-size: 10px;
  }
}

@media (max-width: 1024px) {

  .render-canvas-left,
  .render-canvas-right,
  .renderTargetPageInfo_header_left,
  .renderTargetPageInfo_header_right,
  .renderTargetPageInfo_left,
  .renderTargetPageInfo_right {
    left: 16px;
    right: 16px;
    width: auto;
  }

  .renderTargetContent {
    left: 16px;
    right: 16px;
  }

  .reader-content {
    column-count: 1;
  }
}

/* 交互样式 */
.selection-menu {
  position: absolute;
  display: flex;
  align-items: center;
  background-color: #2b2b2b;
  border-radius: 8px;
  padding: 6px 8px;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.3);
  z-index: 1000;
  white-space: nowrap;
  animation: fadeIn 0.2s ease-out;
}

.selection-menu::after {
  content: '';
  position: absolute;
  bottom: -6px;
  left: 50%;
  transform: translateX(-50%);
  border-width: 6px 6px 0;
  border-style: solid;
  border-color: #2b2b2b transparent transparent;
}

.selection-menu-stacked {
  flex-direction: column !important;
  padding: 0 !important;
  min-width: 320px;
  /* 从 220 增加到 320 */
  background-color: #2b2b2b;
  /* 保持深色 */
  border-radius: 10px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.4);
  z-index: 2000;
}

/* 颜色工具栏 */
.color-bar {
  display: flex;
  justify-content: space-between;
  width: 100%;
  padding: 12px 16px;
  background-color: #383838;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  box-sizing: border-box;
}

.color-dot {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  cursor: pointer;
  border: 2px solid transparent;
  transition: all 0.2s;
}

.color-dot:hover {
  transform: scale(1.15);
}

.color-dot.active {
  border-color: #fff;
  box-shadow: 0 0 8px rgba(255, 255, 255, 0.5);
}

/* 水平操作按钮区 */
.menu-horizontal {
  display: flex;
  align-items: center;
  justify-content: space-around;
  padding: 6px 10px;
  /* 减小上下 padding 让菜单更紧凑 */
  width: 100%;
  box-sizing: border-box;
}


.menu-item {
  flex: 1;
  /* 🌟 核心：让所有按钮平分总宽度 */
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 8px 0;
  /* 统一上下内边距 */
  cursor: pointer;
  color: #ffffff !important;
  transition: all 0.2s;
  min-width: 0;
  /* 🌟 防止内容撑开容器 */
}

/* 🌟 高亮当前选中的样式按钮 */


.menu-item:hover {
  background-color: rgba(255, 255, 255, 0.1);
}




.menu-item .icon {
  width: 18px;
  height: 18px;
  margin-bottom: 2px;
}

/* 确保文字足够清晰 */
.menu-item span {
  font-size: 11px;
  color: #ffffff !important;
  /* 🌟 核心：强制白色 */
  white-space: nowrap;
}

/* 激活状态 (例如当前是划线，划线按钮变金黄色) */
.menu-item.active span {
  color: var(--current-selected-color) !important;
  font-weight: bold;
}

/* 删除按钮样式 */


.menu-item.delete:hover {
  color: #ff5252 !important;
}

/* 删除按钮悬停变红 */
.menu-item.delete:hover span {
  color: #ff5252 !important;
}

.menu-item.delete:hover .icon {
  stroke: #ff5252;
}

/* 删除按钮悬停变红 */
.divider {
  width: 1px;
  height: 20px;
  background-color: rgba(255, 255, 255, 0.15);
  margin: 0 4px;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(5px) translateX(-50%);
  }

  to {
    opacity: 1;
    transform: translateY(0) translateX(-50%);
  }
}




/* Toast */
.toast-container {
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  flex-direction: row;
  align-items: center;
  gap: 8px;
  background-color: rgba(50, 50, 50, 0.85);
  backdrop-filter: blur(4px);
  padding: 10px 20px;
  border-radius: 50px;
  color: #fff;
  z-index: 9999;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  min-width: auto;
}

.toast-icon {
  width: 18px;
  height: 18px;
  color: #ffffff;
}

.toast-container span {
  font-size: 14px;
  font-weight: 400;
  white-space: nowrap;
}

.toast-fade-enter-active,
.toast-fade-leave-active {
  transition: all 0.2s ease-out;
}

.toast-fade-enter-from,
.toast-fade-leave-to {
  opacity: 0;
  transform: translate(-50%, -40%);
}

.toast-fade-enter-to,
.toast-fade-leave-from {
  opacity: 1;
  transform: translate(-50%, -50%);
}

/* 弹窗 */
.idea-overlay {
  position: fixed; inset: 0;
  /* 🌟 修改：移除 rgba(0,0,0,0.45)，设为透明，背景不再变黑 */
  background-color: transparent; 
  /* 🌟 修改：移除模糊，保持页面清晰 */
  backdrop-filter: none; 
  z-index: 3000;
  display: flex; align-items: center; justify-content: center;
  /* 🌟 新加：点击穿透背景，但弹窗本身拦截，防止误点背景导致关闭（按需决定是否保留） */
  pointer-events: auto; 
}
.idea-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #f5f5f5;
}

.idea-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.btn-cancel {
  font-size: 15px;
  color: #999;
  cursor: pointer;
  transition: color 0.2s;
}

.btn-cancel:hover {
  color: #666;
}

.btn-publish {
  background: #2b2b2b;
  color: #fff;
  border: none;
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-publish:disabled {
  background: #e0e0e0;
  color: #aaa;
  cursor: not-allowed;
}

.btn-publish:not(:disabled):hover {
  background: #444;
  transform: translateY(-1px);
}


.idea-textarea {
  flex: 1;
  width: 100%;
  border: none;
  resize: none;
  padding: 20px;
  font-size: 16px;
  line-height: 1.6;
  color: #333;
  outline: none;
}


.idea-textarea::placeholder {
  color: #ccc;
}

.idea-footer {
  padding: 10px 20px;
  text-align: right;
  font-size: 12px;
  color: #ccc;
  background: #fff;
}

.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.3s ease;
}

.fade-slide-enter-from,
.fade-slide-leave-to {
  opacity: 0;
}

.fade-slide-enter-from .idea-dialog,
.fade-slide-leave-to .idea-dialog {
  transform: translateY(20px) scale(0.98);
}

:global(.dark-mode) .idea-dialog {
  background-color: #2c2c2c;
}

:global(.dark-mode) .idea-header {
  border-bottom-color: #3d3d3d;
}

:global(.dark-mode) .idea-title {
  color: #ddd;
}

:global(.dark-mode) .idea-textarea {
  background-color: #2c2c2c;
  color: #ddd;
}

:global(.dark-mode) .idea-footer {
  background-color: #2c2c2c;
}

:global(.dark-mode) .btn-publish {
  background: #d4a366;
  color: #1a1a1a;
}


.list-header .title {
  font-weight: 600;
  font-size: 16px;
  color: #333;
}

.list-header .close-btn {
  cursor: pointer;
  color: #999;
  padding: 4px;
}



.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  object-fit: cover; /* 🌟 保证图片不拉伸 */
  border: 1px solid #eee;
}

.username {
  font-size: 13px;
  font-weight: 500;
  color: #666;
}

.me-tag {
  font-size: 10px;
  background: #fff8e6;
  color: #ffa000;
  padding: 1px 5px;
  border-radius: 4px;
  border: 1px solid #ffe082;
}

.time {
  font-size: 11px;
  color: #bbb;
}



.card-footer span {
  font-size: 12px;
  color: #666;
  cursor: pointer;
}

.card-footer span:hover {
  color:  var(--current-selected-color);
}

.card-footer span.delete:hover {
  color: #ff5252;
}

:global(.dark-mode) .list-header {
  border-bottom-color: #333;
  color: #eee;
}

:global(.dark-mode) .list-content {
  background-color: #121212;
}

:global(.dark-mode) .idea-card {
  background-color: #1e1e1e;
  border-color: #333;
}

:global(.dark-mode) .card-body {
  color: #ddd;
}
/* [新加] 想法窗口内的删除链接样式 */
.header-right {
  display: flex;
  align-items: center;
  gap: 15px;
}

.btn-delete-link {
  font-size: 14px;
  color: #ff5252;
  cursor: pointer;
  transition: opacity 0.2s;
}

.btn-delete-link:hover {
  opacity: 0.7;
  text-decoration: underline;
}
/* 固定想法展示窗口大小 */
.idea-list-dialog {
  width: 450px;
  height: 600px;
  background-color: #ffffff;
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  box-shadow: 0 15px 50px rgba(0,0,0,0.2);
}

.list-header {
  padding: 18px 24px;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #fff;
}

.list-header .title { font-weight: 600; font-size: 16px; color: #1a1a1a; }
.list-header .close-btn { cursor: pointer; color: #ccc; font-size: 20px; }

.list-content {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background-color: #f7f7f9; /* 浅灰色背景衬托白色卡片 */
}

.idea-card {
  background: #ffffff;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.card-body {
  font-size: 15px;
  color: #333; /* 🌟 确保正文是深灰色/黑色 */
  line-height: 1.6;
  margin: 12px 0;
  white-space: pre-wrap;
}

.card-footer {
  display: flex;
  gap: 20px;
  border-top: 1px solid #f0f0f0;
  padding-top: 12px;
}


.avatar { width: 32px; height: 32px; border-radius: 50%; }
.username { font-size: 14px; font-weight: 600; color: #444; }
.enhanced-dialog {
  width: 450px; height: 350px;
  background: #ffffff;
  border-radius: 20px;
  /* 🌟 修改：强化阴影，因为没有了黑背景，需要阴影来撑开立体感 */
  box-shadow: 0 10px 50px rgba(0,0,0,0.15), 0 5px 20px rgba(0,0,0,0.1);
  display: flex; flex-direction: column;
  overflow: hidden;
   z-index: 3010;
  border: 1px solid #eee; /* 新加描边 */

  border: 1px solid #ddd; /* 增加浅灰色边框，在透明背景下更明显 */
  box-shadow: 0 30px 90px rgba(0,0,0,0.3); /* 加深投影 */
}

.idea-header {
  padding: 20px 24px;
  display: flex; justify-content: space-between; align-items: center;
  border-bottom: 1px solid #f2f2f2;
}

.idea-title { 
  font-size: 17px; font-weight: 600; color: #222; 
  font-family: "Source Han Serif CN", serif; /* [新加] 衬线体标题更有书卷气 */
}

.btn-publish {
  background: #333; color: #fff;
  border: none; padding: 8px 22px;
  border-radius: 40px; font-size: 14px; font-weight: 500;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
}
.btn-publish:hover:not(:disabled) { background: #000; transform: translateY(-1px); }
.btn-publish:disabled { background: #eee; color: #bbb; cursor: not-allowed; }

.textarea-wrapper { flex: 1; display: flex; flex-direction: column; position: relative; }

.idea-textarea {
  flex: 1; padding: 24px; border: none; resize: none;
  font-size: 16px; line-height: 1.7; color: #333; outline: none;
  background: transparent;
}

.idea-footer-info {
  padding: 12px 24px; text-align: right;
  font-size: 12px; color: #bbb; font-family: monospace;
}

/* ==========================================================================
   3. 想法展示列表 (enhanced-list) [修改/新加]
   ========================================================================== */
.enhanced-list {
  width: 450px; height: 600px;
  background: #ffffff; 
  border-radius: 24px;
  /* 🌟 修改：强化阴影 */
  box-shadow: 0 15px 60px rgba(0,0,0,0.2); 
  display: flex; flex-direction: column;
  border: 1px solid #eee;
}
.list-header {
  padding: 24px; background: #fff;
  display: flex; justify-content: space-between; align-items: center;
  border-bottom: 1px solid #eee;
}

.header-left { display: flex; align-items: center; gap: 12px; }
.header-left .title { font-size: 18px; font-weight: 700; color: #1a1a1a; }

/* [新加] 数量徽章 */
.count-badge {
  background: #f1f1f1; color: #666;
  padding: 2px 10px; border-radius: 12px; font-size: 12px; font-weight: 600;
}

/* [新加] 圆形关闭按钮 */
.close-btn-round {
  width: 32px; height: 32px; border-radius: 50%;
  background: #f5f5f5; color: #999;
  display: flex; align-items: center; justify-content: center;
  cursor: pointer; transition: all 0.2s; font-size: 14px;
}
.close-btn-round:hover { background: #eee; color: #333; }

/* ==========================================================================
   4. 想法卡片 (idea-card-premium) [新加]
   ========================================================================== */
.list-content { padding: 20px; overflow-y: auto; }

.idea-card-premium {
  background: #fff; border-radius: 18px;
  padding: 20px; margin-bottom: 20px;
  border: 1px solid rgba(0,0,0,0.03);
  transition: transform 0.2s;
}
.idea-card-premium:hover { transform: translateY(-3px); box-shadow: 0 8px 20px rgba(0,0,0,0.05); }

.user-meta { display: flex; align-items: center; gap: 12px; }
.avatar-round { 
  width: 38px; height: 38px; border-radius: 50%; 
  object-fit: cover; border: 2px solid #fff; box-shadow: 0 2px 8px rgba(0,0,0,0.1); 
}

.user-text { display: flex; flex-direction: column; }
.username { font-size: 14px; font-weight: 600; color: #333; }
.date { font-size: 11px; color: #aaa; margin-top: 2px; }

.card-content { margin: 16px 0; display: flex; gap: 14px; }

/* [新加] 侧边引用线条，增加阅读器的感觉 */
.quote-line { width: 4px; border-radius: 4px; background:  var(--current-selected-color); opacity: 0.7; }

.idea-text { 
  flex: 1; font-size: 15px; color: #444; line-height: 1.7; 
  white-space: pre-wrap; margin: 0; 
}

.card-actions {
  display: flex; justify-content: flex-end; gap: 10px;
  border-top: 1px solid #f8f8f8; padding-top: 15px;
}

/* [新加] 图标按钮样式 */
.action-btn {
  display: flex; align-items: center; gap: 6px;
  background: none; border: none; cursor: pointer;
  font-size: 13px; font-weight: 500; padding: 8px 14px;
  border-radius: 10px; transition: all 0.2s; color: #666;
}
.action-btn:hover { background: #f5f5f5; }
.action-btn.edit:hover { color: #007aff; background: #f0f7ff; }
.action-btn.delete:hover { color: #ff3b30; background: #fff1f1; }
.s-icon { width: 15px; height: 15px; stroke-width: 2px; }

/* [新加] 滚动条美化 */
.list-content::-webkit-scrollbar { width: 5px; }
.list-content::-webkit-scrollbar-thumb { background: #e0e0e0; border-radius: 10px; }
/* [修改] 列表弹窗专用颜色条 */
.list-window-colors {
  background-color: #fff !important; /* 列表窗口内使用白色背景 */
  padding: 15px 24px !important;
  border-bottom: 1px solid #f0f0f0 !important;
  justify-content: flex-start !important; /* 靠左排列 */
  gap: 15px; /* 间距固定 */
}

/* [修改] 列表内的小圆点稍微调小一点，显得更精致 */
.list-window-colors .color-dot {
  width: 20px;
  height: 20px;
  box-shadow: inset 0 0 0 1px rgba(0,0,0,0.05); /* 浅色背景下增加内阴影防止白色看不见 */
}

.list-window-colors .color-dot.active {
  border-color: #333; /* 浅色背景下激活态用深色边框 */
  transform: scale(1.2);
}

/* 确保 enhanced-list 结构正确 */
.enhanced-list {
  display: flex;
  flex-direction: column;
}

.list-content {
  flex: 1; /* 确保内容区占据剩下所有空间并支持滚动 */
  overflow-y: auto;
}
/* [新加] 列表窗口专用工具条样式 */
.list-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 24px;
  background-color: #fcfcfc;
  border-bottom: 1px solid #f0f0f0;
}

.toolbar-label {
  font-size: 12px;
  color: #999;
  font-weight: 500;
}

.color-options {
  display: flex;
  gap: 12px;
}

.color-dot-small {
  width: 18px;
  height: 18px;
  border-radius: 50%;
  cursor: pointer;
  border: 2px solid transparent;
  transition: all 0.2s;
  box-shadow: inset 0 0 0 1px rgba(0,0,0,0.05); /* 增加内阴影防止浅色看不见 */
}

.color-dot-small:hover {
  transform: scale(1.2);
}

.color-dot-small.active {
  border-color: #333; /* 浅色背景下激活态用深色圈 */
  transform: scale(1.1);
}

/* [修改] 之前的一些基础样式微调 */
.enhanced-list {
  background: #ffffff !important; /* 确保背景是纯白 */
}

.list-content {
  background-color: #f7f7f7; /* 内容区浅灰，衬托出白色卡片 */
}
/* ✅ scroll 模式：章节导航（上一章 / 下一章） */
.reader-root.is-scroll .scroll-chapter-nav {
  width: min(980px, 100%);
  margin: 24px auto;
  padding: 0 16px;
  box-sizing: border-box;
  display: flex;
}

.reader-root.is-scroll .scroll-chapter-nav-top {
  margin-bottom: 12px;
  justify-content: flex-start;
}

.reader-root.is-scroll .scroll-chapter-nav-bottom {
  margin-top: 28px;
  justify-content: flex-end;
}

/* ✅ 只保留这一套：用父组件变量，暗黑自动生效，不要再写死 #fff */
.reader-root.is-scroll .scroll-chapter-link,
.reader-root.is-scroll .scroll-chapter-btn {
  min-width: 180px;
  max-width: 280px;
  height: 42px;
  padding: 0 16px;

  border-radius: 12px;
  border: 1px solid var(--border-color);
  background: var(--bg-card);
  color: var(--text-main);

  font-size: 14px;
  font-weight: 700;
  cursor: pointer;

  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;

  text-decoration: none;
  box-shadow: 0 6px 18px var(--shadow-color);
  transition: transform 0.15s ease, box-shadow 0.2s ease, background-color 0.2s ease,
    border-color 0.2s ease;
}

.reader-root.is-scroll .scroll-chapter-link:hover:not(:disabled),
.reader-root.is-scroll .scroll-chapter-btn:hover:not(:disabled) {
  transform: translateY(-1px);
  background: var(--bg-hover);
}

.reader-root.is-scroll .scroll-chapter-link:disabled,
.reader-root.is-scroll .scroll-chapter-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
  box-shadow: none;
}


/* 想法 */
.me-badge {
  background-color: var(--accent-color);
  color: #fff;
  font-size: 10px;
  padding: 1px 4px;
  border-radius: 4px;
  margin-left: 6px;
  vertical-align: middle;
}

/* [新增] 互动按钮样式 */
.action-btn.like:hover {
  background-color: #fff0f0;
  color: #ff4d4f;
}
.action-btn.like.is-liked {
  color: #ff4d4f;
}
.action-btn.like.is-liked svg {
  fill: #ff4d4f;
}

.action-btn.comment:hover {
  background-color: #f0f7ff;
  color: #007aff;
}

/* [新增] 评论区样式 */
.comment-section {
  background-color: #f9f9f9;
  border-radius: 12px;
  margin-top: 12px;
  padding: 12px;
  border: 1px solid #eee;
  animation: fadeIn 0.2s ease-out;
}

.comment-list {
  max-height: 200px;
  overflow-y: auto;
  margin-bottom: 10px;
}

.comment-item {
  padding: 8px 0;
  border-bottom: 1px solid #eee;
}
.comment-item:last-child {
  border-bottom: none;
}

.cmt-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  margin-bottom: 4px;
}

.cmt-user {
  font-weight: 600;
  color: #555;
}

.cmt-time {
  color: #aaa;
}

.cmt-delete {
  margin-left: auto;
  color: #999;
  cursor: pointer;
}
.cmt-delete:hover {
  color: #ff4d4f;
  text-decoration: underline;
}

.cmt-body {
  font-size: 13px;
  color: #333;
  line-height: 1.4;
}

.comment-empty {
  text-align: center;
  font-size: 12px;
  color: #ccc;
  padding: 10px 0;
}

/* [新增] 评论输入框 */
.comment-input-box {
  display: flex;
  gap: 8px;
  align-items: center; /* 🌟 确保垂直居中 */
  margin-top: 10px;    /* 稍微加点上间距 */
}
.comment-input-box input {
  flex: 1;
  /* 🌟 确保输入框本身有最小宽度，不会无限收缩 */
  min-width: 0; 
  border: 1px solid #ddd;
  border-radius: 18px;
  padding: 6px 12px;
  font-size: 13px;
  outline: none;
  transition: border-color 0.2s;
  height: 30px; /* 显式高度 */
  box-sizing: border-box; /* 确保 padding 不撑大高度 */
}
.comment-input-box input:focus {
  border-color: var(--accent-color);
}

.send-btn {
  /* 🌟 1. 加兜底颜色：如果变量失效，使用 #333 黑色 */
  background-color: var(--accent-color, #817e7e); 
  color: #fff;
  border: none;
  border-radius: 18px;
  padding: 0 14px;
  font-size: 12px;
  cursor: pointer;
  
  /* 🌟 2. 防止被输入框挤压 */
  flex-shrink: 0;
  white-space: nowrap;
  
  /* 🌟 3. 确保高度和输入框对齐 */
  height: 30px; /* 根据你的 input 高度微调 */
  display: flex;
  align-items: center;
  justify-content: center;
}
.send-btn:disabled {
  background-color: #e0e0e0;
  cursor: not-allowed;
}

/* 暗黑模式适配 */
:global(.dark-mode) .comment-section {
  background-color: #1e1e1e;
  border-color: #333;
}
:global(.dark-mode) .comment-item {
  border-bottom-color: #333;
}
:global(.dark-mode) .cmt-user {
  color: #ccc;
}
:global(.dark-mode) .cmt-body {
  color: #bbb;
}
:global(.dark-mode) .comment-input-box input {
  background-color: #2c2c2c;
  border-color: #444;
  color: #ddd;
}
/* ... 原有样式 ... */

/* 🌟 书签按钮样式 */
.bookmark-btn {
  cursor: pointer;
  padding: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: transform 0.2s;
  color: #d1d1d1; /* 未激活时的颜色（浅灰） */
  margin-left: 10px; /* 如果右侧有其他元素，保持间距 */
}

.bookmark-btn:hover {
  transform: translateY(2px);
  color: #999;
}

.icon-bookmark {
  width: 24px;
  height: 24px;
  stroke: currentColor;
  stroke-width: 1.5px;
  fill: none; /* 默认空心 */
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 激活状态（已添加） */
.icon-bookmark.is-active {
 fill: #FFD700; /* 金色 */
  stroke: #FFD700;
  color: #FFD700;
  /* filter: drop-shadow(0 2px 6px rgba(255, 215, 0, 0.4));发光效果 */
}

/* 暗黑模式适配 */
:global(.dark-mode) .bookmark-btn {
  color: #555;
}
:global(.dark-mode) .bookmark-btn:hover {
  color: #888;
}
:global(.dark-mode) .icon-bookmark.is-active {
  fill: #d4a366; /* 暗黑模式下的金色 */
  stroke: #d4a366;
  color: #d4a366;
  filter: drop-shadow(0 2px 6px rgba(212, 163, 102, 0.4));
}
/* 🌟 书签锚点样式：肉眼不可见，但占位 0px */

:deep(.bookmark-anchor) {
  display: inline-block;
  vertical-align: text-bottom;
  
  /* 🔴 调试模式：先把下面这行解开，让锚点变红 */
  width: 4px; height: 1em; background: red; z-index: 9999; opacity: 1;
  
  /* 正常模式（调试完改回这里）：*/
  /* width: 1px; height: 1em; margin-left: -1px; opacity: 0; pointer-events: none; */
}

</style>
