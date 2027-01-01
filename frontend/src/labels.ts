import type { TemplateDetail, TemplateSummary } from './api/templates'
import type { Tone } from './components/receive/files'

export type Category = TemplateSummary['category']
export type Format = TemplateSummary['format']

// 계약 enum → 화면 이름·문구. enum이 늘면 타입 검사가 빠진 줄을 알려 준다.
// 카테고리 색은 styles/global.css의 .cat-<enum>에 있다.
export const CATEGORY_NAMES: Record<Category, string> = {
  PLANNER: '플래너·일정',
  STUDY: '공부·노트',
  CAREER: '취업·커리어',
  WORK: '업무·프로젝트',
  LIFE: '생활·기록',
  PRESENTATION: '발표·문서',
}

/** 카테고리 타일의 짧은 이름 */
export const CATEGORY_SHORT_NAMES: Record<Category, string> = {
  PLANNER: '플래너',
  STUDY: '공부',
  CAREER: '취업',
  WORK: '업무',
  LIFE: '생활',
  PRESENTATION: '발표',
}

export const FORMAT_NAMES: Record<Format, string> = {
  NOTION: '노션',
  PPT: 'PPT',
  PDF: 'PDF',
}

/** PDF 템플릿의 색 느낌 */
export const TONE_NAMES: Record<Tone, string> = {
  DEEP: '진한 색',
  MUTED: '차분한 색',
  PASTEL: '파스텔',
}

// 화면에 보이는 순서는 위 표의 순서다.
export const CATEGORIES = Object.keys(CATEGORY_NAMES).filter(isCategory)
export const FORMATS = Object.keys(FORMAT_NAMES).filter(isFormat)
export const TONES = Object.keys(TONE_NAMES).filter(isTone)

export function isCategory(value: unknown): value is Category {
  return typeof value === 'string' && Object.hasOwn(CATEGORY_NAMES, value)
}

export function isFormat(value: unknown): value is Format {
  return typeof value === 'string' && Object.hasOwn(FORMAT_NAMES, value)
}

export function isTone(value: unknown): value is Tone {
  return typeof value === 'string' && Object.hasOwn(TONE_NAMES, value)
}

export type DeliveryType = TemplateDetail['deliveryType']

/** 상세의 표 "쓸 수 있는 앱": 형식별 */
export const FORMAT_APPS: Record<Format, string> = {
  NOTION: '노션(무료 요금제도 돼요)',
  PPT: '파워포인트, 한쇼',
  PDF: '삼성 노트, 굿노트 같은 필기 앱',
}

/** 상세의 표 "받는 방식": 받는 방식(deliveryType)별 */
export const DELIVERY_TEXTS: Record<DeliveryType, string> = {
  LINK: '노션 링크로 복제해요',
  FILE: '파일로 내려받아요',
}

/** 상세의 "받는 방법": 형식별 */
export const HOW_TO: Record<Format, { lead: string; steps: { title: string; body: string }[] }> = {
  NOTION: {
    lead: '1분이면 내 노션에 담겨요.',
    steps: [
      { title: '버튼 누르기', body: '"무료로 받기"를 누르면 템플릿 노션 페이지가 새 창에 열려요.' },
      { title: '내 노션에 복제', body: '페이지 오른쪽 위 "복제"를 누르고 담을 워크스페이스를 골라요.' },
    ],
  },
  PPT: {
    lead: '내려받아 바로 고쳐 써요.',
    steps: [
      { title: '색 고르기', body: '파일마다 색만 달라요. 내용은 모두 같아요.' },
      { title: '버튼 누르기', body: '"무료로 받기"를 누르면 고른 색의 파일이 내려받아져요.' },
      { title: '내 내용으로 바꾸기', body: '파워포인트나 한쇼에서 열어요. 회색 그림은 자리 표시라 내 사진으로 바꿔 넣으면 돼요.' },
    ],
  },
  PDF: {
    lead: '내려받아 필기 앱에서 열어요.',
    steps: [
      { title: '파일 고르기', body: '내 화면에 맞는 크기와 마음에 드는 색을 골라요.' },
      { title: '버튼 누르기', body: '"무료로 받기"를 누르면 고른 파일이 내려받아져요.' },
      { title: '필기 앱에서 열기', body: '삼성 노트나 굿노트에서 열어요. 옆 탭이나 목차를 눌러도 안 넘어갈 때는 읽기 모드(읽기 전용)로 바꾸면 돼요.' },
    ],
  },
}
