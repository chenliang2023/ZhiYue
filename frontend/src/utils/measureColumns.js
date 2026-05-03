// reader/measureColumns.js
function findScrollLayoutEl(rootEl) {
  let el = rootEl.querySelector?.('.reader-content') || rootEl
  // 如果这个元素不滚，就往上找真正的横向滚动容器
  let cur = el
  while (cur && cur !== document.body) {
    const cs = window.getComputedStyle(cur)
    const ox = cs.overflowX
    if ((ox === 'auto' || ox === 'scroll') && cur.scrollWidth > cur.clientWidth + 1) {
      return cur
    }
    cur = cur.parentElement
  }
  return el
}

export function measureColumns(rootEl) {
  if (!rootEl) return null

  const layoutEl = findScrollLayoutEl(rootEl)
  const rect = layoutEl.getBoundingClientRect()
  const visibleWidth = layoutEl.clientWidth || rect.width
  const totalWidth = layoutEl.scrollWidth

  // 保存并归零，保证测量不受当前页影响
  const oldLeft = layoutEl.scrollLeft
  layoutEl.scrollLeft = 0

  // ✅ 关键：探针要有“非零尺寸”，并加上 -webkit-column-break-before 兼容
  const wrap = document.createElement('div')
  wrap.setAttribute('aria-hidden', 'true')
  wrap.style.cssText = `
    position: relative;
    width: 1px; height: 1px;
    margin: 0; padding: 0;
    visibility: hidden;
    pointer-events: none;
  `

  const mkProbe = (breakCol) => {
    const d = document.createElement('div')
    d.style.cssText = `
      width: 1px; height: 1px;
      margin: 0; padding: 0; border: 0;
      ${breakCol ? 'break-before: column; -webkit-column-break-before: always;' : ''}
    `
    return d
  }

  // p0 在第1列，p1 强制到第2列，p2 强制到第3列
  const p0 = mkProbe(false)
  const p1 = mkProbe(true)
  const p2 = mkProbe(true)
  wrap.appendChild(p0)
  wrap.appendChild(p1)
  wrap.appendChild(p2)

  layoutEl.insertBefore(wrap, layoutEl.firstChild)
  // 强制一次布局
  p0.getBoundingClientRect()

  const r0 = p0.getBoundingClientRect()
  const r1 = p1.getBoundingClientRect()
  const r2 = p2.getBoundingClientRect()

  layoutEl.removeChild(wrap)
  layoutEl.scrollLeft = oldLeft

  // 列步长（列1 -> 列2）
  const colStep = (r1.left - r0.left) > 0 ? (r1.left - r0.left) : 0
  // 两列一屏的“整页步长”（列1 -> 列3）
  const pageStepMeasured = (r2.left - r0.left) > 0 ? (r2.left - r0.left) : 0

  // 回退：测不到就用 visibleWidth（至少不炸）
  const pageStep = pageStepMeasured || visibleWidth

  // ceil 更稳，避免少算页导致末尾对不齐
  const maxScroll = Math.max(0, totalWidth - visibleWidth)
  const pageCount = Math.max(1, Math.ceil(maxScroll / pageStep) + 1)

  return {
    layoutEl,
    // 这里给一个估计值：一屏几列（通常=2）
    columnCount: colStep ? Math.max(1, Math.round(pageStep / colStep)) : 1,
    columnGap: 0, // 不再依赖解析 gap
    pageWidth: pageStep,
    pageHeight: rect.height,
    pageCount,
    // ✅ 额外把 colStep 带回去，后面用来“吸附到列边界”
    _colStep: colStep
  }
}
