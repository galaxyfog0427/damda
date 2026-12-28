import type { TemplateDetail, TemplateSummary } from './api/templates'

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

// 화면에 보이는 순서는 위 표의 순서다.
export const CATEGORIES = Object.keys(CATEGORY_NAMES).filter(isCategory)
export const FORMATS = Object.keys(FORMAT_NAMES).filter(isFormat)

export function isCategory(value: unknown): value is Category {
  return typeof value === 'string' && Object.hasOwn(CATEGORY_NAMES, value)
}

export function isFormat(value: unknown): value is Format {
  return typeof value === 'string' && Object.hasOwn(FORMAT_NAMES, value)
}

export type DeliveryType = TemplateDetail['deliveryType']

/** 상세의 표 "필요한 것": 형식별 */
export const FORMAT_NEEDS: Record<Format, string> = {
  NOTION: '노션 계정(무료 요금제로 충분해요)',
  PPT: 'PPT 파일을 여는 프로그램',
  PDF: 'PDF에 필기할 수 있는 앱',
}

/** 상세의 표 "받는 방식": 받는 방식(deliveryType)별 */
export const DELIVERY_TEXTS: Record<DeliveryType, string> = {
  LINK: '노션 링크로 복제해요',
  FILE: '파일로 내려받아요',
}

/** 상세의 "받는 방법": 받는 방식(deliveryType)별 */
export const HOW_TO: Record<DeliveryType, { lead: string; steps: { title: string; body: string }[] }> = {
  LINK: {
    lead: '1분이면 내 노션에 담겨요.',
    steps: [
      { title: '버튼 누르기', body: '"무료로 받기"를 누르면 템플릿 노션 페이지가 열려요.' },
      { title: '내 노션에 복제', body: '페이지 오른쪽 위 "복제"를 누르고 담을 워크스페이스를 골라요.' },
    ],
  },
  FILE: {
    lead: '내려받아 바로 열어요.',
    steps: [
      { title: '버튼 누르기', body: '"무료로 받기"를 누르면 파일이 내려받아져요.' },
      { title: '파일 열기', body: 'PowerPoint, Keynote, Google Slides에서 열어요.' },
    ],
  },
}
