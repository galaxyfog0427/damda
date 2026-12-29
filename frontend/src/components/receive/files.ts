import type { TemplateDetail } from '../../api/templates'

export type TemplateFile = TemplateDetail['files'][number]
export type Tone = NonNullable<TemplateDetail['tone']>
type Orientation = TemplateFile['orientation']
type PageSize = TemplateFile['pageSize']
export type Color = TemplateFile['color']

// 화면에 보이는 순서는 표의 순서다(labels.ts와 같은 규칙).
export const ORIENTATION_NAMES: Record<Orientation, string> = { LANDSCAPE: '가로', PORTRAIT: '세로', NONE: '' }
export const SIZE_NAMES: Record<PageSize, string> = { RATIO_16_10: '16:10', RATIO_4_3: '4:3', A4: 'A4', NONE: '' }
export const SIZE_HINTS: Record<PageSize, string> = {
  RATIO_16_10: '갤럭시탭처럼 긴 화면에 꽉 차요.',
  RATIO_4_3: '아이패드처럼 네모에 가까운 화면에 잘 맞아요.',
  A4: '종이와 같은 비율이에요. 화면에서 써도 되고, 뽑아 써도 좋아요.',
  NONE: '',
}

type Paint = { main: string; on: string }
const W = '#FFFFFF'
// 값은 templates/pdf/kit.py의 COLORS(바탕색, 색 위의 글자)
export const PAINTS: Record<Tone, Partial<Record<Color, Paint>>> = {
  DEEP: {
    BLUE: { main: '#337EA9', on: W }, NAVY: { main: '#26406B', on: W }, GREEN: { main: '#41795C', on: W }, YELLOW: { main: '#F2C14E', on: '#2B3338' },
    BRICK: { main: '#B2553C', on: W }, RED: { main: '#BF4A4C', on: W }, ROSE: { main: '#B4526B', on: W }, CHARCOAL: { main: '#46535C', on: W },
  },
  MUTED: {
    BLUE: { main: '#78909E', on: '#14191C' }, NAVY: { main: '#7F8697', on: '#14191C' }, GREEN: { main: '#829282', on: '#14191C' }, YELLOW: { main: '#CEB885', on: '#14191C' },
    BRICK: { main: '#A88676', on: '#14191C' }, RED: { main: '#AA7C7A', on: '#14191C' }, ROSE: { main: '#A08292', on: '#14191C' }, CHARCOAL: { main: '#84888C', on: '#14191C' },
  },
  PASTEL: {
    BLUE: { main: '#A8CCE2', on: '#2B3338' }, NAVY: { main: '#AABBDD', on: '#2B3338' }, GREEN: { main: '#B2D2BA', on: '#2B3338' }, YELLOW: { main: '#F7DF98', on: '#2B3338' },
    BRICK: { main: '#EFC2A8', on: '#2B3338' }, RED: { main: '#F2B0AD', on: '#2B3338' }, ROSE: { main: '#ECC0D1', on: '#2B3338' }, CHARCOAL: { main: '#CAD1D5', on: '#2B3338' },
    BEIGE: { main: '#E2D3BD', on: '#2B3338' },
  },
}
const COLOR_ORDER: Color[] = ['BLUE', 'NAVY', 'GREEN', 'YELLOW', 'BRICK', 'RED', 'ROSE', 'CHARCOAL', 'BEIGE', 'NONE']

const sorted = <T extends string>(order: T[], has: Set<T>) => order.filter((value) => has.has(value))
export const choices = (files: TemplateFile[]) => ({
  orientations: sorted(Object.keys(ORIENTATION_NAMES) as Orientation[], new Set(files.map((f) => f.orientation))),
  sizes: sorted(Object.keys(SIZE_NAMES) as PageSize[], new Set(files.map((f) => f.pageSize))),
  colors: sorted(COLOR_ORDER, new Set(files.map((f) => f.color))),
})

type Change = Partial<Pick<TemplateFile, 'orientation' | 'pageSize' | 'color'>>
/** 방금 누른 값은 지키고, 그 조합의 파일이 없으면 색 → 크기 → 방향 순서로 양보한다. */
export function choose(files: TemplateFile[], current: TemplateFile, change: Change): TemplateFile {
  const wanted = { ...current, ...change }
  const pool = files.filter((f) => Object.entries(change).every(([key, value]) => f[key as keyof Change] === value))
  return (
    pool.find((f) => f.orientation === wanted.orientation && f.pageSize === wanted.pageSize && f.color === wanted.color) ??
    pool.find((f) => f.orientation === wanted.orientation && f.pageSize === wanted.pageSize) ??
    pool.find((f) => f.orientation === wanted.orientation) ??
    pool[0] ??
    current
  )
}

export const nameOf = (file: TemplateFile) =>
  [ORIENTATION_NAMES[file.orientation], SIZE_NAMES[file.pageSize], file.colorName].filter(Boolean).join(' · ')

export function sizeText(bytes: number) {
  return bytes < 1_000_000 ? `약 ${Math.max(1, Math.round(bytes / 1000))}KB` : `약 ${(bytes / 1_000_000).toFixed(1)}MB`
}
