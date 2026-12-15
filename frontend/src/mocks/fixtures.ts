import type { TemplateDetail, TemplateSummary } from '../api/templates'

// 개발 화면용 가짜 템플릿 23개 (쪽 크기 20 → 2쪽).
type Category = TemplateSummary['category']

const COLORS: Record<Category, string> = {
  PLANNER: '#337EA9',
  STUDY: '#448361',
  CAREER: '#E07A7A',
  WORK: '#9F6B53',
  LIFE: '#CB912F',
  PRESENTATION: '#787774',
}

const TITLES: [string, Category, TemplateSummary['format']][] = [
  ['취업 준비 플래너', 'CAREER', 'NOTION'],
  ['발표용 깔끔한 PPT 세트', 'PRESENTATION', 'PPT'],
  ['시험 기간 공부 노트', 'STUDY', 'NOTION'],
  ['한 주를 한눈에 보는 주간 플래너', 'PLANNER', 'NOTION'],
  ['팀 프로젝트 진행 보드', 'WORK', 'NOTION'],
  ['독서 기록장', 'LIFE', 'NOTION'],
  ['처음 지원하는 사람을 위한 자기소개서·포트폴리오·면접 질문까지 한곳에서 관리하는 아주 긴 이름의 취업 준비 템플릿', 'CAREER', 'NOTION'],
  ['가계부', 'LIFE', 'NOTION'],
  ['연구 발표 PPT', 'PRESENTATION', 'PPT'],
  ['회의록 모음', 'WORK', 'NOTION'],
  ['오답 노트', 'STUDY', 'NOTION'],
  ['월간 일정표', 'PLANNER', 'NOTION'],
  ['면접 복기 노트', 'CAREER', 'NOTION'],
  ['사업 제안서 PPT', 'PRESENTATION', 'PPT'],
  ['업무 인수인계 문서', 'WORK', 'NOTION'],
  ['여행 계획표', 'LIFE', 'NOTION'],
  ['강의 필기 정리', 'STUDY', 'NOTION'],
  ['습관 체크 달력', 'PLANNER', 'NOTION'],
  ['포트폴리오 PPT', 'CAREER', 'PPT'],
  ['식단 기록', 'LIFE', 'NOTION'],
  ['스터디 모임 관리', 'STUDY', 'NOTION'],
  ['분기 보고 PPT', 'WORK', 'PPT'],
  ['하루 할 일 목록', 'PLANNER', 'NOTION'],
]

function thumbnail(id: number, category: Category): string | null {
  if (id === 3) return null
  // 개발 서버에 없는 파일: 그림을 불러오지 못할 때의 대체 모양 확인용
  if (id === 4) return '/mock-missing-thumbnail.png'
  const svg =
    `<svg xmlns="http://www.w3.org/2000/svg" width="1200" height="630">` +
    `<rect width="1200" height="630" fill="${COLORS[category]}"/>` +
    `<rect x="300" y="135" width="600" height="360" rx="32" fill="#fff"/>` +
    `<rect x="360" y="200" width="300" height="40" rx="20" fill="${COLORS[category]}"/>` +
    `<rect x="360" y="290" width="480" height="24" rx="12" fill="#E8E2DC"/>` +
    `<rect x="360" y="350" width="420" height="24" rx="12" fill="#E8E2DC"/></svg>`
  return `data:image/svg+xml,${encodeURIComponent(svg)}`
}

export const templates: TemplateDetail[] = TITLES.map(([title, category, format], index) => {
  const id = index + 1
  return {
    id,
    title,
    category,
    format,
    accessType: id === 2 ? 'DROP_ONLY' : 'GENERAL',
    deliveryType: format === 'PPT' ? 'FILE' : 'LINK',
    description: `${title} 템플릿이에요.\n\n필요한 칸만 남기고 바로 쓸 수 있게 만들었어요.\n- 첫 쪽에 쓰는 법이 있어요\n- 색과 글은 마음대로 바꿔도 돼요`,
    downloadCount: id % 4 === 0 ? 0 : id * 7,
    thumbnailUrl: thumbnail(id, category),
    creator: id % 5 === 0 ? { name: '민트노트', official: false } : { name: 'damda', official: true },
    firstPublishedAt: new Date(Date.UTC(2026, 11, 1) - index * 86_400_000).toISOString(),
  }
})
