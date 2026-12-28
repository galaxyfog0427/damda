import type { Category, Format } from './labels'

// 시안(frontend/design/home-a.html)의 아이콘 path. viewBox 0 0 24 24, 선으로 그린다.

/** 둥근 모서리 사각형의 path */
function rect(x: number, y: number, w: number, h: number, r: number): string {
  return (
    `M${x + r} ${y}h${w - 2 * r}a${r} ${r} 0 0 1 ${r} ${r}v${h - 2 * r}a${r} ${r} 0 0 1 ${-r} ${r}` +
    `h${2 * r - w}a${r} ${r} 0 0 1 ${-r} ${-r}v${2 * r - h}a${r} ${r} 0 0 1 ${r} ${-r}z`
  )
}

const GRID = rect(4, 4, 7, 7, 1.5) + rect(13, 4, 7, 7, 1.5) + rect(4, 13, 7, 7, 1.5) + rect(13, 13, 7, 7, 1.5)

export const CATEGORY_ICONS: Record<Category | 'ALL', string> = {
  ALL: GRID,
  PLANNER: rect(3, 5, 18, 16, 2.5) + 'M3 10h18M8 3v4M16 3v4M8 14.5h.01M12 14.5h.01M16 14.5h.01M8 17.5h.01',
  STUDY: 'M2.5 6.6c2.8-1.6 6-1.6 9.5.8 3.5-2.4 6.7-2.4 9.5-.8v12c-2.8-1.4-6-1.4-9.5.8-3.5-2.2-6.7-2.2-9.5-.8zM12 7.4v12',
  CAREER: rect(3, 8, 18, 12, 2.5) + 'M9 8V6a2 2 0 0 1 2-2h2a2 2 0 0 1 2 2v2M3 13.5h18',
  WORK: rect(3, 4, 5, 16, 1.5) + rect(9.5, 4, 5, 11, 1.5) + rect(16, 4, 5, 7, 1.5),
  LIFE: 'M6 9h9a1 1 0 0 1 1 1v4a5 5 0 0 1-5 5h-1a5 5 0 0 1-5-5v-4a1 1 0 0 1 1-1zM16 10.5h1.5a2.25 2.25 0 0 1 0 4.5H16M8.5 3.5c-.6.8-.6 1.7 0 2.5M12.5 3.5c-.6.8-.6 1.7 0 2.5',
  PRESENTATION: rect(3, 4, 18, 12, 2) + 'M12 16v4M8.5 21h7M7 12l3-3 2 2 4-4',
}

export const FORMAT_ICONS: Record<Format | 'ALL', string> = {
  ALL: GRID,
  NOTION: rect(4, 3, 16, 18, 2.5) + 'M9.5 16V8l5 8V8',
  PPT: rect(3, 4, 18, 12, 2) + 'M12 16v4M8.5 21h7M7 8h10M7 12h6',
  PDF: 'M14 3H7a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V8zM14 3v5h5M8.5 13h7M8.5 17h5',
}

export const MORE_ICON = 'M6 12h.01M12 12h.01M18 12h.01'
export const LESS_ICON = 'M6 15l6-6 6 6'
export const SEARCH_ICON = 'M18 11a7 7 0 1 1-14 0 7 7 0 0 1 14 0zM20 20l-4-4'
