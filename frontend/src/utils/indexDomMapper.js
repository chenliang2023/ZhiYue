// frontend/src/utils/indexDomMapper.js

function upperBoundRuns(runs, index) {
  let lo = 0, hi = runs.length
  while (lo < hi) {
    const mid = (lo + hi) >> 1
    if (runs[mid].textEnd > index) hi = mid
    else lo = mid + 1
  }
  return lo
}

function collectMeaningfulTextNodes(rootEl) {
  const walker = document.createTreeWalker(
    rootEl,
    NodeFilter.SHOW_TEXT,
    {
      acceptNode(node) {
        const text = node.nodeValue ?? ''
        if (!text || /^\s+$/.test(text)) return NodeFilter.FILTER_REJECT
        const parent = node.parentElement
        if (!parent) return NodeFilter.FILTER_REJECT
        const tag = parent.tagName
        if (tag === 'SCRIPT' || tag === 'STYLE' || tag === 'NOSCRIPT') return NodeFilter.FILTER_REJECT
        return NodeFilter.FILTER_ACCEPT
      },
    }
  )

  const nodes = []
  let cur = walker.nextNode()
  while (cur) {
    nodes.push(cur)
    cur = walker.nextNode()
  }
  return nodes
}

function findNextOccurrence(haystack, needle, from) {
  let pos = haystack.indexOf(needle, from)
  if (pos !== -1) return pos

  const needle2 = needle.replace(/\u00A0/g, ' ')
  pos = haystack.indexOf(needle2, from)
  if (pos !== -1) return pos

  const t = needle2.trim()
  if (t && t !== needle2) {
    pos = haystack.indexOf(t, from)
    if (pos !== -1) return pos
  }
  return -1
}

/**
 * @param {HTMLElement} rootEl - 章节 HTML 渲染的根节点（只包含正文）
 * @param {string} backendText - 后端 Text 格式（offset 的权威基准）
 */
export function buildIndexToDomMapper(rootEl, backendText) {
  const nodes = collectMeaningfulTextNodes(rootEl)

  const textRuns = []
  let cursor = 0

  for (const node of nodes) {
    const raw = node.nodeValue ?? ''
    const raw2 = raw.replace(/\u00A0/g, ' ')
    const trimmed = raw2.trim()
    if (!trimmed) continue

    const nodeOffsetStart = raw2.indexOf(trimmed)
    const pos = findNextOccurrence(backendText, trimmed, cursor)

    if (pos === -1) {
      const ctxStart = Math.max(0, cursor - 30)
      const ctxEnd = Math.min(backendText.length, cursor + 80)
      const ctx = backendText.slice(ctxStart, ctxEnd)

      throw new Error(
        [
          '[IndexMapper] DOM 文本片段无法在 backendText 中顺序匹配到',
          `cursor=${cursor}`,
          `needle="${trimmed.slice(0, 80)}"${trimmed.length > 80 ? '...(truncated)' : ''}`,
          `backendText context="${ctx}"`,
          '=> 通常是后端 Text 化规则 与 前端渲染文本存在字符差异（空格/换行/&nbsp;/全角空格/隐藏字符）。'
        ].join('\n')
      )
    }

    textRuns.push({
      kind: 'text',
      textStart: pos,
      textEnd: pos + trimmed.length,
      node,
      nodeOffsetStart,
    })
    cursor = pos + trimmed.length
  }

  textRuns.sort((a, b) => a.textStart - b.textStart)

  const runs = []
  if (textRuns.length === 0) {
    return {
      runs,
      indexToDomPoint: () => null,
      indexToElement: () => null,
      indexRangeToDomRange: () => null,
    }
  }

  if (textRuns[0].textStart > 0) {
    runs.push({
      kind: 'gap',
      textStart: 0,
      textEnd: textRuns[0].textStart,
      anchorNode: textRuns[0].node,
      anchorOffset: textRuns[0].nodeOffsetStart,
    })
  }

  for (let i = 0; i < textRuns.length; i++) {
    const cur = textRuns[i]
    runs.push(cur)

    const next = textRuns[i + 1]
    if (!next) break

    if (next.textStart > cur.textEnd) {
      runs.push({
        kind: 'gap',
        textStart: cur.textEnd,
        textEnd: next.textStart,
        anchorNode: next.node,
        anchorOffset: next.nodeOffsetStart, // gap 映射到下一段开头
      })
    }
  }

  const last = textRuns[textRuns.length - 1]
  if (last.textEnd < backendText.length) {
    runs.push({
      kind: 'gap',
      textStart: last.textEnd,
      textEnd: backendText.length,
      anchorNode: last.node,
      anchorOffset: last.nodeOffsetStart + (last.textEnd - last.textStart),
    })
  }

  function indexToDomPoint(index) {
    if (!runs.length) return null
    const idx = Math.max(0, Math.min(index, backendText.length))
    const k = upperBoundRuns(runs, idx)
    const run = runs[Math.min(k, runs.length - 1)]
    if (!run) return null

    if (run.kind === 'gap') {
      return { node: run.anchorNode, offset: run.anchorOffset }
    }

    const local = Math.max(0, Math.min(idx - run.textStart, run.textEnd - run.textStart))
    return { node: run.node, offset: run.nodeOffsetStart + local }
  }

  function indexToElement(index) {
    const p = indexToDomPoint(index)
    if (!p) return null
    const el = p.node.parentElement
    if (!el) return null
    return el.closest('p,h1,h2,h3,h4,h5,h6,li,blockquote,pre') || el
  }

  function indexRangeToDomRange(start, end) {
    const s = indexToDomPoint(start)
    const e = indexToDomPoint(end)
    if (!s || !e) return null
    const r = document.createRange()
    r.setStart(s.node, s.offset)
    r.setEnd(e.node, e.offset)
    return r
  }

  return { runs, indexToDomPoint, indexToElement, indexRangeToDomRange }
}
