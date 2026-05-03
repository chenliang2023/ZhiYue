<template>
  <Teleport to="body">
    <Transition name="ai-pop">
      <section
        v-if="modelValue"
        ref="popoverEl"
        class="ai-panel"
        :class="{ 'is-dark': isDark }"
        :style="panelStyle"
        role="dialog"
        aria-label="AI问书"
        @click.stop
      >
        <!-- Header -->
        <header class="ai-panel__header">
          <div class="ai-panel__title">
            <div class="ai-panel__title-main">AI 问书</div>
            <div class="ai-panel__title-sub">
              <span class="ai-panel__book">{{ bookTitle || '当前书籍' }}</span>
              <span class="ai-panel__sep">｜</span>
              <span class="ai-panel__chapter">章节：{{ chapterTitle || chapterId }}</span>
            </div>
          </div>

          <!-- <button class="ai-panel__close" type="button" @click="close">
            <Close class="ai-icon" />
          </button> -->
        </header>

        <!-- Chat body -->
        <main ref="scrollRef" class="ai-panel__body">
          <div v-if="messages.length === 0" class="ai-empty">
            <div class="ai-empty__title">只支持“章节相关提问”</div>
            <div class="ai-empty__desc">你可以直接输入问题，或点下面的快捷问题。</div>
          </div>

          <div class="ai-chat">
            <div
              v-for="m in messages"
              :key="m.id"
              class="ai-msg"
              :class="m.role === 'user' ? 'ai-msg--user' : 'ai-msg--ai'"
            >
              <div class="ai-msg__bubble">
                <div class="ai-msg__md" v-html="renderMd(m.content)"></div>
              </div>
            </div>

            <div v-if="loading" class="ai-msg ai-msg--ai">
              <div class="ai-msg__bubble">
                <div class="ai-typing">
                  <span></span><span></span><span></span>
                </div>
              </div>
            </div>

            <div v-if="errorText" class="ai-msg ai-msg--ai">
              <div class="ai-msg__bubble ai-msg__bubble--error">
                {{ errorText }}
              </div>
            </div>
          </div>
        </main>

        <!-- Quick prompts -->
        <section class="ai-panel__quick">
          <button class="ai-chip" type="button" @click="sendPreset('请概括本章主要内容，并列出3个关键点。')">本章概括</button>
          <button class="ai-chip" type="button" @click="sendPreset('本章出现了哪些关键人物？他们分别做了什么？')">人物梳理</button>
          <button class="ai-chip" type="button" @click="sendPreset('请解释本章中最重要的一段内容，并说明其意义。')">重点解释</button>
        </section>

        <!-- Input -->
        <footer class="ai-panel__footer">
          <div class="ai-input">
            <textarea
              ref="inputRef"
              v-model="input"
              class="ai-input__box"
              rows="1"
              placeholder="提出问题，获取来自本章的解答…"
              @keydown.enter="onEnter"
            />
            <button
              class="ai-input__send"
              type="button"
              :disabled="loading || !canSend"
              @click="send"
              aria-label="发送"
            >
              <Top class="ai-icon ai-icon--send" />
            </button>
          </div>
        </footer>
      </section>
    </Transition>
  </Teleport>
</template>

<script setup>
import { computed, nextTick, ref, watch } from 'vue'
import { Top } from '@element-plus/icons-vue'
import { askChapterAI } from '@/api/ai'

import MarkdownIt from 'markdown-it'
const popoverEl = ref(null)

/** ✅ 给父组件“点外关闭”用（Teleport 后必须判断 popover） */
const containsTarget = (target) => {
  const p = popoverEl.value
  return !!(p && p.contains(target))
}
defineExpose({ containsTarget })
const md = new MarkdownIt({
  html: false,        // 禁止 HTML，安全一点
  linkify: true,
  breaks: true        // 换行当 <br>
})

function renderMd(text) {
  return md.render(String(text || ''))
}

const props = defineProps({
  modelValue: { type: Boolean, default: false }, // v-model
  isDark: { type: Boolean, default: false },

  // 展示信息（不影响功能）
  bookTitle: { type: String, default: '' },
  chapterTitle: { type: String, default: '' },

  // 章节问答必需
  chapterId: { type: [String, Number], required: true },

  // 面板位置（让它避开你右侧竖向工具栏）
  rightOffset: { type: Number, default: 92 },
  topOffset: { type: Number, default: 72 },
  bottomOffset: { type: Number, default: 36 },
  panelTop: { type: Number, default: null },
  panelHeight: { type: Number, default: null },
})
const panelStyle = computed(() => ({
  top: props.panelTop != null ? props.panelTop + 'px' : '72px',
  height: props.panelHeight != null ? props.panelHeight + 'px' : '600px',
  right: (props.rightOffset ?? 110) + 'px'
}))



const emit = defineEmits(['update:modelValue'])

const input = ref('')
const loading = ref(false)
const errorText = ref('')
const inputRef = ref(null)
const scrollRef = ref(null)


const messages = ref([]) // {id, role, content}
let mid = 1

const canSend = computed(() => String(input.value || '').trim().length > 0)

function onEnter(e) {
  // Enter 发送，Shift+Enter 换行
  if (e.shiftKey) return
  e.preventDefault()
  send()
}

function normalizeAnswer(res) {
  // 兼容不同返回字段（避免你后端 VO 字段变动导致前端空白）
  if (res == null) return ''
  if (typeof res === 'string') return res

  return (
    res.answer ??
    res.content ??
    res.result ??
    res.message ??
    res.text ??
    JSON.stringify(res, null, 2)
  )
}

async function sendPreset(q) {
  input.value = q
  await nextTick()
  send()
}

async function send() {
  if (loading.value || !canSend.value) return
  errorText.value = ''

  const question = String(input.value).trim()
  input.value = ''

  messages.value.push({ id: mid++, role: 'user', content: question })
  await nextTick()
  scrollToBottom()

  loading.value = true
  try {
    const data = await askChapterAI({ question, chapterId: props.chapterId })
    const answer = normalizeAnswer(data)
    messages.value.push({
      id: mid++,
      role: 'ai',
      content: answer || '（没有返回内容）'
    })
  } catch (err) {
    errorText.value = err?.message || '请求失败'
  } finally {
    loading.value = false
    await nextTick()
    scrollToBottom()
  }
}

function scrollToBottom() {
  const el = scrollRef.value
  if (!el) return
  el.scrollTop = el.scrollHeight
}

watch(
  () => props.modelValue,
  async (v) => {
    if (!v) return
    await nextTick()
    scrollToBottom()
    inputRef.value?.focus?.()
  }
)
</script>

<style scoped>
.ai-panel {
  position: fixed;
  width: 460px;
  max-width: calc(100vw - 120px);
  border-radius: 18px;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.18);
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(10px);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  z-index: 9999;
  border: 1px solid rgba(0,0,0,0.06);
}

.ai-panel.is-dark {
  background: rgba(38, 38, 40, 0.92);
  border: 1px solid rgba(255,255,255,0.08);
}

.ai-panel__header {
  padding: 14px 14px 10px 16px;
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 10px;
}

.ai-panel__title-main {
  font-size: 18px;
  font-weight: 700;
  line-height: 1.1;
  color: rgba(0,0,0,0.86);
}
.ai-panel.is-dark .ai-panel__title-main {
  color: rgba(255,255,255,0.88);
}

.ai-panel__title-sub {
  margin-top: 6px;
  font-size: 12px;
  color: rgba(0,0,0,0.55);
  display: flex;
  align-items: center;
  gap: 6px;
}
.ai-panel.is-dark .ai-panel__title-sub {
  color: rgba(255,255,255,0.55);
}

.ai-panel__sep { opacity: 0.7; }

.ai-panel__close {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  border: none;
  background: rgba(0,0,0,0.06);
  cursor: pointer;
  display: grid;
  place-items: center;
}
.ai-panel.is-dark .ai-panel__close {
  background: rgba(255,255,255,0.10);
}
.ai-panel__close:active { transform: scale(0.98); }

.ai-icon {
  width: 18px;
  height: 18px;
  color: rgba(0,0,0,0.70);
}
.ai-panel.is-dark .ai-icon { color: rgba(255,255,255,0.78); }

.ai-panel__body {
  flex: 1;
  padding: 6px 12px 10px 12px;
  overflow: auto;
}

.ai-empty {
  padding: 14px 12px;
  border-radius: 14px;
  background: rgba(0,0,0,0.04);
  color: rgba(0,0,0,0.70);
}
.ai-panel.is-dark .ai-empty {
  background: rgba(255,255,255,0.06);
  color: rgba(255,255,255,0.70);
}
.ai-empty__title {
  font-weight: 700;
  margin-bottom: 6px;
}
.ai-empty__desc {
  font-size: 12px;
  line-height: 1.4;
  opacity: 0.9;
}

.ai-chat {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 10px;
}

.ai-msg {
  display: flex;
}
.ai-msg--ai { justify-content: flex-start; }
.ai-msg--user { justify-content: flex-end; }

.ai-msg__bubble {
  max-width: 86%;
  border-radius: 14px;
  padding: 10px 12px;
  background: rgba(255,255,255,0.86);
  border: 1px solid rgba(0,0,0,0.06);
}
.ai-panel.is-dark .ai-msg__bubble {
  background: rgba(55, 55, 58, 0.72);
  border: 1px solid rgba(255,255,255,0.10);
}

.ai-msg--user .ai-msg__bubble {
  background: rgba(66, 157, 255, 0.16);
  border: 1px solid rgba(66,157,255,0.26);
}
.ai-panel.is-dark .ai-msg--user .ai-msg__bubble {
  background: rgba(66, 157, 255, 0.22);
  border: 1px solid rgba(66,157,255,0.32);
}

.ai-msg__bubble--error {
  background: rgba(255, 77, 79, 0.10);
  border: 1px solid rgba(255, 77, 79, 0.25);
  color: rgba(180, 0, 0, 0.9);
}
.ai-panel.is-dark .ai-msg__bubble--error {
  color: rgba(255, 190, 190, 0.95);
}

.ai-msg__text {
  margin: 0;
  white-space: pre-wrap;
  word-break: break-word;
  font-size: 13px;
  line-height: 1.6;
  color: rgba(0,0,0,0.78);
  font-family: inherit;
}
.ai-panel.is-dark .ai-msg__text {
  color: rgba(255,255,255,0.78);
}

.ai-panel__quick {
  padding: 6px 12px 10px 12px;
  display: flex;
  gap: 10px;
}

.ai-chip {
  flex: 1;
  border-radius: 14px;
  padding: 10px 10px;
  border: 1px solid rgba(0,0,0,0.08);
  background: rgba(255,255,255,0.78);
  cursor: pointer;
  font-size: 13px;
  color: rgba(0,0,0,0.78);
}
.ai-panel.is-dark .ai-chip {
  border: 1px solid rgba(255,255,255,0.10);
  background: rgba(255,255,255,0.06);
  color: rgba(255,255,255,0.76);
}
.ai-chip:active { transform: scale(0.99); }

.ai-panel__footer {
  padding: 0 12px 12px 12px;
}

.ai-input {
  display: flex;
  align-items: center;
  gap: 10px;
  border-radius: 16px;
  padding: 10px 10px;
  background: rgba(0,0,0,0.04);
}
.ai-panel.is-dark .ai-input {
  background: rgba(255,255,255,0.06);
}

.ai-input__box {
  flex: 1;
  border: none;
  outline: none;
  resize: none;
  background: transparent;
  font-family: inherit;
  font-size: 15px;
  line-height: 1.5;
  color: rgba(0,0,0,0.80);
  min-height: 22px;
  max-height: 92px;
}
.ai-panel.is-dark .ai-input__box {
  color: rgba(255,255,255,0.80);
}

.ai-input__send {
  width: 40px;
  height: 40px;
  border-radius: 999px;
  border: none;
  cursor: pointer;
  background: rgba(66, 157, 255, 0.85);
  display: grid;
  place-items: center;
}
.ai-input__send:disabled {
  cursor: not-allowed;
  opacity: 0.55;
}
.ai-icon--send {
  transform: rotate(90deg);
  color: rgba(255,255,255,0.95);
}

/* typing dots */
.ai-typing {
  display: inline-flex;
  gap: 6px;
  align-items: center;
  height: 18px;
}
.ai-typing span {
  width: 6px;
  height: 6px;
  border-radius: 999px;
  background: rgba(0,0,0,0.35);
  animation: aiDot 1.1s infinite ease-in-out;
}
.ai-panel.is-dark .ai-typing span {
  background: rgba(255,255,255,0.35);
}
.ai-typing span:nth-child(2) { animation-delay: 0.12s; }
.ai-typing span:nth-child(3) { animation-delay: 0.24s; }
@keyframes aiDot {
  0%, 80%, 100% { transform: translateY(0); opacity: 0.5; }
  40% { transform: translateY(-3px); opacity: 1; }
}

/* transition */
.ai-pop-enter-active, .ai-pop-leave-active {
  transition: all 180ms ease;
}
.ai-pop-enter-from, .ai-pop-leave-to {
  opacity: 0;
  transform: translateX(10px) scale(0.985);
}
/* 让 AI 面板不受阅读器字体/加粗影响 */
.ai-panel {
  font-family: system-ui, -apple-system, "Segoe UI", Roboto, "PingFang SC",
    "Hiragino Sans GB", "Microsoft YaHei", Arial, sans-serif;
  font-size: 14px;
  font-weight: 400;
  line-height: 1.75;
  letter-spacing: 0.2px;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

/* Markdown 渲染容器：统一正文样式 */
.ai-msg__md {
  font-size: 14px;
  font-weight: 400;
  line-height: 1.75;
  color: rgba(0, 0, 0, 0.80);
  word-break: break-word;
}
.ai-panel.is-dark .ai-msg__md {
  color: rgba(255, 255, 255, 0.80);
}

/* 段落、列表项：避免被外部样式加粗/放大 */
.ai-msg__md :deep(p),
.ai-msg__md :deep(li) {
  margin: 0 0 10px;
  font-size: 14px;
  font-weight: 400;
}
/* 去掉最后一段的下边距，保证气泡垂直居中 */
.ai-msg__md :deep(p:last-child),
.ai-msg__md :deep(li:last-child) {
  margin-bottom: 0;
}

/* 标题不要太大（聊天窗口里更舒服） */
.ai-msg__md :deep(h1) { font-size: 16px; margin: 10px 0 8px; font-weight: 700; }
.ai-msg__md :deep(h2) { font-size: 15px; margin: 10px 0 8px; font-weight: 700; }
.ai-msg__md :deep(h3) { font-size: 14px; margin: 10px 0 8px; font-weight: 700; }

/* 有序/无序列表：缩进和间距 */
.ai-msg__md :deep(ol),
.ai-msg__md :deep(ul) {
  padding-left: 20px;
  margin: 6px 0 12px;
}
.ai-msg__md :deep(li) {
  margin-bottom: 8px;
}
.ai-msg__md :deep(ol li::marker),
.ai-msg__md :deep(ul li::marker) {
  color: rgba(0,0,0,0.55);
}
.ai-panel.is-dark .ai-msg__md :deep(ol li::marker),
.ai-panel.is-dark .ai-msg__md :deep(ul li::marker) {
  color: rgba(255,255,255,0.55);
}

/* 加粗只对 strong 生效 */
.ai-msg__md :deep(strong) { font-weight: 700; }

/* 引用块：更像你截图的“解释区域” */
.ai-msg__md :deep(blockquote) {
  margin: 8px 0 12px;
  padding: 10px 12px;
  border-left: 3px solid rgba(66, 157, 255, 0.55);
  background: rgba(0, 0, 0, 0.04);
  border-radius: 12px;
}
.ai-panel.is-dark .ai-msg__md :deep(blockquote) {
  background: rgba(255, 255, 255, 0.06);
}

/* 行内代码 & 代码块（可选，但能避免样式崩） */
.ai-msg__md :deep(code) {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, "Liberation Mono",
    "Courier New", monospace;
  font-size: 12.5px;
  padding: 2px 6px;
  border-radius: 8px;
  background: rgba(0, 0, 0, 0.06);
}
.ai-panel.is-dark .ai-msg__md :deep(code) {
  background: rgba(255, 255, 255, 0.10);
}
.ai-msg__md :deep(pre) {
  margin: 8px 0 12px;
  padding: 10px 12px;
  border-radius: 12px;
  overflow: auto;
  background: rgba(0, 0, 0, 0.06);
}
.ai-panel.is-dark .ai-msg__md :deep(pre) {
  background: rgba(255, 255, 255, 0.08);
}
.ai-msg__md :deep(pre code) {
  padding: 0;
  background: transparent;
}

</style>
