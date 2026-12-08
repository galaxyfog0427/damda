import type { TemplateDetail, TemplateSummary } from './api/templates'

// 계약 enum → 화면 이름. enum이 늘면 타입 검사가 빠진 줄을 알려 준다.
// 카테고리 색은 styles/global.css의 .cat-<enum>에 있다.
export const CATEGORY_NAMES: Record<TemplateSummary['category'], string> = {
  PLANNER: '플래너·일정',
  STUDY: '공부·노트',
  CAREER: '취업·커리어',
  WORK: '업무·프로젝트',
  LIFE: '생활·기록',
  PRESENTATION: '발표·문서',
}

export const FORMAT_NAMES: Record<TemplateSummary['format'], string> = {
  NOTION: '노션',
  PPT: 'PPT',
}

export const DELIVERY_GUIDES: Record<TemplateDetail['deliveryType'], string> = {
  LINK: '노션 링크로 받아요',
  FILE: '파일로 내려받아요',
}
