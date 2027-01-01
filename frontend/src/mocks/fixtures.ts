import type { TemplateDetail, TemplateSummary } from '../api/templates'

// 개발 화면용 가짜 템플릿 55개 (쪽 크기 24 → 3쪽). 24번부터는 색 필터 확인용 PDF다.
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
  ['오답 노트', 'STUDY', 'PDF'],
  ['월간 일정표', 'PLANNER', 'NOTION'],
  ['면접 복기 노트', 'CAREER', 'NOTION'],
  ['사업 제안서 PPT', 'PRESENTATION', 'PPT'],
  ['업무 인수인계 문서', 'WORK', 'NOTION'],
  ['여행 계획표', 'LIFE', 'NOTION'],
  ['강의 필기 정리', 'STUDY', 'PDF'],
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

type TemplateFile = TemplateDetail['files'][number]
type FileColor = [TemplateFile['color'], string, string] // 색, colorName, 칠할 값

const DEEP: FileColor[] = [
  ['BLUE', '파랑', '#337EA9'], ['NAVY', '남색', '#26406B'], ['GREEN', '초록', '#41795C'], ['YELLOW', '노랑', '#F2C14E'],
  ['BRICK', '벽돌', '#B2553C'], ['RED', '빨강', '#BF4A4C'], ['ROSE', '장미', '#B4526B'], ['CHARCOAL', '먹색', '#46535C'],
]
const MUTED: FileColor[] = [
  ['BLUE', '청회색', '#78909E'], ['NAVY', '남회색', '#7F8697'], ['GREEN', '풀빛', '#829282'], ['YELLOW', '모래', '#CEB885'],
  ['BRICK', '흙색', '#A88676'], ['RED', '팥색', '#AA7C7A'], ['ROSE', '자두', '#A08292'], ['CHARCOAL', '회색', '#84888C'],
]
const PASTEL: FileColor[] = [
  ['BLUE', '하늘', '#A8CCE2'], ['NAVY', '연남색', '#AABBDD'], ['GREEN', '연두', '#B2D2BA'], ['YELLOW', '레몬', '#F7DF98'],
  ['BRICK', '살구', '#EFC2A8'], ['RED', '산호', '#F2B0AD'], ['ROSE', '분홍', '#ECC0D1'], ['CHARCOAL', '연회색', '#CAD1D5'],
  ['BEIGE', '베이지', '#E2D3BD'],
]

function filePicture(paint: string, label: string): string {
  const svg =
    `<svg xmlns="http://www.w3.org/2000/svg" width="1200" height="630">` +
    `<rect width="1200" height="630" fill="${paint}"/>` +
    `<rect x="300" y="135" width="600" height="360" rx="32" fill="#fff"/>` +
    `<text x="600" y="335" font-size="64" text-anchor="middle" fill="#22201E">${label}</text></svg>`
  return `data:image/svg+xml,${encodeURIComponent(svg)}`
}

/** 방향 × 크기 × 색의 파일 목록. picture가 null을 주면 색 그림이 없는 파일이다. */
function makeFiles(
  templateId: number,
  orientations: TemplateFile['orientation'][],
  sizes: TemplateFile['pageSize'][],
  colors: FileColor[],
  picture: (color: FileColor, orientation: TemplateFile['orientation']) => string | null,
): TemplateFile[] {
  const files: TemplateFile[] = []
  for (const orientation of orientations) {
    for (const pageSize of sizes) {
      for (const color of colors) {
        files.push({
          id: templateId * 100 + files.length + 1,
          orientation,
          pageSize,
          color: color[0],
          colorName: color[1],
          fileSize: 190_000 + files.length * 12_345,
          thumbnailUrl: picture(color, orientation),
        })
      }
    }
  }
  return files
}

const SIZES: TemplateFile['pageSize'][] = ['RATIO_16_10', 'RATIO_4_3', 'A4']
const pdfPicture = ([, name, paint]: FileColor, orientation: TemplateFile['orientation']) =>
  filePicture(paint, `${orientation === 'PORTRAIT' ? '세로' : '가로'} ${name}`)

type TemplateImage = TemplateDetail['images'][number]
const INNER = ['첫째 쪽', '둘째 쪽', '셋째 쪽', '넷째 쪽']

/** 파일마다 안쪽 그림 네 장. 크기만 다른 파일은 그림을 함께 쓴다. */
function makeImages(files: TemplateFile[]): TemplateImage[] {
  return files
    .filter((file, i) => files.findIndex((f) => f.orientation === file.orientation && f.color === file.color) === i)
    .flatMap(({ orientation, color, colorName }) => {
      const paint = [...DEEP, ...MUTED, ...PASTEL].find(([c, name]) => c === color && name === colorName)?.[2] ?? '#787774'
      const side = { LANDSCAPE: '가로 ', PORTRAIT: '세로 ', NONE: '' }[orientation]
      return INNER.map((caption) => ({ orientation, color, caption, url: filePicture(paint, `${side}${colorName} ${caption}`) }))
    })
}

const NOTION_IMAGES: TemplateImage[] = INNER.map((caption) => ({
  orientation: 'NONE',
  color: 'NONE',
  caption,
  url: filePicture('#787774', caption),
}))

// 안쪽 그림이 있는 번호. 3은 썸네일이 없는 템플릿, 14는 색 그림(files의 thumbnailUrl)이 없는 템플릿이다.
const IMAGES: Record<number, TemplateImage[]> = {
  1: NOTION_IMAGES,
  3: NOTION_IMAGES,
  4: NOTION_IMAGES,
}

// 번호별 파일 목록과 톤. 없는 번호는 파일이 없다.
const FILES: Record<number, { files: TemplateFile[]; tone: TemplateDetail['tone'] }> = {
  // PPT 8색. 장미는 없는 주소: 그림을 못 받으면 보던 그림이 남는지 확인
  9: {
    tone: null,
    files: makeFiles(9, ['NONE'], ['NONE'], DEEP, ([color, name, paint]) =>
      color === 'ROSE' ? '/mock-missing-color.png' : filePicture(paint, name),
    ),
  },
  11: { tone: 'MUTED', files: makeFiles(11, ['LANDSCAPE', 'PORTRAIT'], SIZES, MUTED, pdfPicture) },
  14: { tone: null, files: makeFiles(14, ['NONE'], ['NONE'], DEEP, () => null) },
  17: { tone: 'PASTEL', files: makeFiles(17, ['LANDSCAPE'], SIZES, PASTEL, pdfPicture) },
  22: { tone: null, files: makeFiles(22, ['NONE'], ['NONE'], DEEP, () => null) },
}

for (const id of [9, 11, 14]) IMAGES[id] = makeImages(FILES[id].files)

// 최신순. 앞의 8개는 한국 날짜가 같은 12월 17일이다(NEW는 7개까지만).
// 7·8번째는 UTC로는 12월 16일이라, 시간대 변환이 틀리면 7번째의 NEW가 사라진다.
function firstPublishedAt(index: number): string {
  if (index < 6) return new Date(Date.UTC(2026, 11, 17, 3, -index)).toISOString()
  if (index < 8) return new Date(Date.UTC(2026, 11, 16, 16, -index)).toISOString()
  // 가장 오래된 하나는 지난해: 상세의 연도 표시 확인용
  if (index === TITLES.length - 1) return new Date(Date.UTC(2025, 11, 1)).toISOString()
  return new Date(Date.UTC(2026, 11, 1) - (index - 8) * 86_400_000).toISOString()
}

const numbered: TemplateDetail[] = TITLES.map(([title, category, format], index) => {
  const id = index + 1
  return {
    id,
    title,
    category,
    format,
    accessType: id === 2 ? 'DROP_ONLY' : 'GENERAL',
    deliveryType: format === 'NOTION' ? 'LINK' : 'FILE',
    description: `${title} 템플릿이에요.\n\n필요한 칸만 남기고 바로 쓸 수 있게 만들었어요.\n- 첫 쪽에 쓰는 법이 있어요\n- 색과 글은 마음대로 바꿔도 돼요`,
    downloadCount: id % 4 === 0 ? 0 : id * 7,
    thumbnailUrl: thumbnail(id, category),
    creator: id % 5 === 0 ? { name: '민트노트', official: false } : { name: 'damda', official: true },
    firstPublishedAt: firstPublishedAt(index),
    files: FILES[id]?.files ?? [],
    images: IMAGES[id] ?? [],
    tone: FILES[id]?.tone ?? null,
  }
})

// 색 필터 확인용 PDF. 앞의 번호(1~23)가 바뀌지 않게 뒤에 붙인다. 상세의 파일 목록은 없다.
// PDF 전체는 파스텔 27개(17번 포함, 2쪽), 차분한 색 4개(11번 포함), 진한 색 3개다.
// 진한 색에는 생활이 없다: 생활 + PDF + 진한 색의 빈 화면 확인용
const TONE_SETS: [NonNullable<TemplateDetail['tone']>, string, FileColor[], number, Category[]][] = [
  ['PASTEL', '파스텔', PASTEL, 26, ['LIFE', 'PLANNER', 'STUDY']],
  ['MUTED', '차분한 색', MUTED, 3, ['LIFE', 'PLANNER', 'STUDY']],
  ['DEEP', '진한 색', DEEP, 3, ['PLANNER', 'STUDY', 'WORK']],
]

const tonedPdfs = TONE_SETS.flatMap(([tone, toneName, colors, count, categories]) =>
  Array.from({ length: count }, (_, index) => ({
    tone,
    title: `${toneName} PDF ${index + 1}`,
    category: categories[index % categories.length],
    paint: colors[index % colors.length][2],
  })),
)

export const templates: TemplateDetail[] = [
  ...numbered,
  ...tonedPdfs.map(({ tone, title, category, paint }, index): TemplateDetail => {
    const id = numbered.length + index + 1
    return {
      id,
      title,
      category,
      format: 'PDF',
      accessType: 'GENERAL',
      deliveryType: 'FILE',
      description: `${title} 템플릿이에요.`,
      downloadCount: id,
      thumbnailUrl: filePicture(paint, title),
      creator: { name: 'damda', official: true },
      // 23번(2025-12-01)보다 오래되게 해서 최신순을 지킨다.
      firstPublishedAt: new Date(Date.UTC(2025, 10, 30) - index * 86_400_000).toISOString(),
      files: [],
      images: [],
      tone,
    }
  }),
]
