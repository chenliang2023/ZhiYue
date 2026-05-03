<template>
  <div class="wr_tooltip_container" ref="wrapEl">
    <button
      class="readerControls_item fontSizeButton"
      :class="{ 'active-btn': open }"
      @click.stop="emit('request-open')"
    >
      <Brush class="icon" />
    </button>

    <div v-if="!open" class="wr_tooltip_item wr_tooltip_item--right">字号</div>

    <!-- ✅ Teleport：避免 fixed 被祖先 transform 影响 -->
    <Teleport to="body">
      <Transition name="pop">
        <div
          v-if="open"
          class="font-popover"
          ref="popoverEl"
          :style="[popoverStyle, themeVars]"
          @click.stop
        >
          <!-- A. 字号大小 -->
          <div class="font-block">
            <div class="font-block-title">字号大小</div>
            <div class="font-size-slider">
              <span class="font-a font-a--small">A</span>
              <input
                class="font-range"
                type="range"
                min="20"
                max="40"
                step="1"
                v-model="fontSize"
                @input="emitFontChange"
              />
              <span class="font-a font-a--big">A</span>
            </div>
          </div>

          <!-- B. 字体 -->
          <div class="font-block font-block--flex">
            <div class="font-block-title">字体</div>

            <div class="font-tabs">
              <button
                v-for="t in fontTabs"
                :key="t.key"
                class="font-tab"
                :class="{ 'is-active': selectedFontCategory === t.key }"
                @click="selectCategory(t.key)"
              >
                {{ t.label }}
              </button>
            </div>

            <div class="font-grid">
              <button
                v-for="f in filteredFonts"
                :key="f.name"
                class="font-item"
                :class="{ 'is-selected': selectedFontFamily === f.family }"
                @click="selectFont(f)"
              >
                <span class="font-item-text" :style="{ fontFamily: f.family }">
                  {{ f.name }}
                </span>
              </button>
            </div>
          </div>
        </div>
      </Transition>
    </Teleport>
  </div>
</template>

<script setup>
import { FONT_CATALOG } from '@/assets/fontCatalog'
import { computed, ref } from 'vue'
import { Brush } from '@element-plus/icons-vue'

const props = defineProps({
  open: { type: Boolean, default: false },
  isDark: Boolean,

  // ✅ 对齐参数（来自 ReaderPage -> Toolbar）
  panelTop: { type: Number, default: 72 },
  panelHeight: { type: Number, default: 600 },
  rightOffset: { type: Number, default: 110 }
})

const emit = defineEmits(['update:open', 'update-font', 'request-open'])

const wrapEl = ref(null)
const popoverEl = ref(null)

/** ✅ 给父组件“点外关闭”用（Teleport 后必须判断 popover） */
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

const fontSize = ref(Number(localStorage.getItem('wr_font_size') || 16))
const selectedFontFamily = ref(localStorage.getItem('wr_font_family') || 'system-ui')
const selectedFontCategory = ref(localStorage.getItem('wr_font_category') || '全部')

const fontList = ref(FONT_CATALOG)

const fontTabs = computed(() => {
  const counts = fontList.value.reduce((m, f) => {
    m[f.category] = (m[f.category] || 0) + 1
    return m
  }, {})
  const tabs = [{ key: '全部', label: `全部(${fontList.value.length})` }]
  Object.keys(counts).forEach((k) => tabs.push({ key: k, label: `${k}(${counts[k]})` }))
  return tabs
})

const filteredFonts = computed(() => {
  if (selectedFontCategory.value === '全部') return fontList.value
  return fontList.value.filter((f) => f.category === selectedFontCategory.value)
})

const persistFontSettings = () => {
  localStorage.setItem('wr_font_size', String(fontSize.value))
  localStorage.setItem('wr_font_family', selectedFontFamily.value)
  localStorage.setItem('wr_font_category', selectedFontCategory.value)
}

const emitFontChange = () => {
  persistFontSettings()
  emit('update-font', { fontSize: fontSize.value, fontFamily: selectedFontFamily.value })
}

const selectFont = (font) => {
  selectedFontFamily.value = font.family
  emitFontChange()
}

const selectCategory = (key) => {
  selectedFontCategory.value = key
  persistFontSettings()
}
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

/* ✅ 外观保持不变：移除 position/top/right/max-height（由 popoverStyle 控制） */
.font-popover {
  width: 450px;
  background-color: var(--bg-card);
  border-radius: 20px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.2);
  display: flex;
  flex-direction: column;
  z-index: 2100;
  transform-origin: top right;
  /* overflow: hidden; */
  overflow: visible;
  padding: 18px 18px 16px;
  gap: 16px;
}

/* .font-popover::after {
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

.font-block {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

/* 让字体区可以撑满高度并滚动 */
.font-block--flex {
  flex: 1;
  min-height: 0;
}

.font-block-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-main);
}

.font-size-slider {
  height: 40px;
  background: var(--bg-soft);
  border-radius: 999px;
  display: flex;
  align-items: center;
  padding: 0 12px;
  gap: 12px;
}

.font-a {
  color: var(--text-sub);
  user-select: none;
}
.font-a--small {
  font-size: 14px;
}
.font-a--big {
  font-size: 18px;
}

.font-range {
  flex: 1;
  accent-color: var(--accent-color);
}

.font-tabs {
  background: var(--bg-soft);
  border-radius: 999px;
  padding: 4px;
  display: inline-flex;
  gap: 6px;
  width: fit-content;
  max-width: 100%;
  overflow-x: auto;
}

.font-tab {
  border: none;
  background: transparent;
  color: var(--text-sub);
  font-size: 13px;
  padding: 7px 12px;
  border-radius: 999px;
  cursor: pointer;
  white-space: nowrap;
}

.font-tab.is-active {
  background: var(--bg-card);
  color: var(--text-main);
  font-weight: 600;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.08);
}

.font-grid {
  align-content: start;   /* ✅关键：不要把网格行拉伸填满容器 */
  flex: 1;
  min-height: 0;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px 12px; 
  overflow-y: auto;
  padding-right: 2px;
}

.font-item {
  height: 54px;
  border-radius: 12px;
  background: var(--bg-card);
  border: 1px solid transparent;
  box-shadow: 0 6px 18px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
}

.font-item:hover {
  border-color: rgba(0, 0, 0, 0.08);
}

.font-item.is-selected {
  border: 2px solid #2f80ff;
}

.font-item.is-selected .font-item-text {
  color: #2f80ff;
  font-weight: 600;
}

.font-item-text {
  font-size: 14px;
  color: var(--text-main);
}

/* 动画（保持原来一致） */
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
