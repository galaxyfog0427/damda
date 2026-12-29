# 받기·고르기 화면 브리프

멘토가 쓴 브리프다. 12/29 정현이 시안을 확정했다. 할 일과 완료 조건은 이슈가 기준이고, 이 파일은 모양·값·문구의 기준이다. 서로 다르면 이슈를 따른다.

| 파일 | 내용 |
| --- | --- |
| `receive-pdf.png` | PDF 상세, 1280px. 색을 고르고 받은 뒤 |
| `receive-pdf-mobile.png` | 같은 화면, 360px |
| `receive-ppt-no-color-picture.png` | 색 그림이 아직 없는 PPT(`thumbnailUrl`이 null) |
| `receive-notion-blocked.png` | 노션, 새 창이 막혔을 때 |

그림 속 썸네일은 멘토가 그린 자리 표시다.

## 0. 원칙

- 시안을 그대로 옮긴다. 새 미적 방향을 고르지 않는다.
- 아래 코드는 저장소의 프론트 복사본에서 타입 검사와 화면 확인을 마친 시안 코드다. 값과 동작의 기준으로 쓰고, 파일을 나누는 법과 이름은 계획에서 정한다.
- 운영 CSP가 `style-src 'self'`라서 인라인 `style`은 막힌다. 색은 SVG의 `fill`·`stroke` 속성이나 CSS 클래스로 넣는다.
- 라이브러리는 더하지 않는다.

## 1. 고르기

- 처음 고를 파일은 `files[0]`이다. 순서는 서버가 준 그대로 쓰고 다시 정렬하지 않는다. 색 버튼의 자리만 정해진 순서로 둔다.
- 방향·크기·색 가운데 값이 둘 이상인 것만 보인다. 방향이 하나뿐인 PDF는 방향 고르기가 없다.
- 이름은 `colorName`을 쓴다. 톤마다 다르다(같은 `BLUE`라도 파랑 / 청회색 / 하늘).
- 고른 조합의 파일이 없으면 방금 누른 값은 지키고, 나머지는 색 → 크기 → 방향 순서로 양보한다. 정상이면 나오지 않는 안전장치다.
- `fieldset` + `legend` + `input type="radio"`. 화살표 키로 옮겨지고 초점 테두리가 보인다.

## 2. 그림

- 고른 파일의 `thumbnailUrl`이 있으면 큰 그림을 그것으로 바꾼다. 새 그림을 다 받은 뒤 0.2초 동안 겹쳐 바꿔서 빈칸이 보이지 않게 한다.
- `thumbnailUrl`이 null이면 템플릿의 썸네일을 그대로 두고, 색 아래에 "그림은 (files[0]의 colorName) 파일이에요. 받는 파일은 고른 색으로 나와요."를 보인다.
- 900px 미만에서는 색을 고를 때 큰 그림이 화면 위로 벗어난다. "받을 파일" 옆에 84x44 작은 그림을 둔다. `thumbnailUrl`이 null이면 두지 않는다.
- 목록 → 상세의 화면 전환(`ViewTransition`)은 지금 그대로 되어야 한다.

## 3. 받기 버튼

- 누르면 버튼 글자 "무료로 받기"는 그대로 두고, 0.2초가 지나도 답이 없을 때만 왼쪽에 도는 표시를 보인다. 한 번 보이면 0.4초는 보인다. 받는 중에 또 눌러도 요청은 하나다.
- 고르는 값을 바꾸면 안내를 지운다. 같은 파일을 다시 받으면 안내는 그대로 두고 체크만 다시 그린다.
- 안내는 버튼 바로 아래 한 칸이다. 0.22초 동안 자리가 열리며 나타나고 저절로 사라지지 않는다. `role="status"`인 칸은 늘 두고 내용만 넣는다(그래야 화면 낭독기가 읽는다).
- 안내가 화면 밖이면 보일 만큼만 스크롤한다(`scrollIntoView`의 `block: 'nearest'`).
- `prefers-reduced-motion`이면 움직임을 모두 끈다.

파일을 받을 때와 노션을 열 때의 순서. 크롬에서 확인한 모양이다.

```ts
// 노션(LINK): 누른 그 순간에 빈 창을 먼저 연다. 응답을 기다린 뒤에 열면 브라우저가 팝업으로 막는다.
const popup = link ? window.open('', '_blank') : null
if (popup) popup.opener = null
try {
  const { url } = await requestDownload(id, file?.id)
  if (!link) window.location.assign(url)          // 파일: 같은 창. 응답 머리글 때문에 화면은 그대로고 내려받기만 된다
  else if (popup) popup.location.replace(url)
  // link인데 popup이 null이면 "새 창이 막혔어요" 안내에 url로 가는 링크를 넣는다
} catch {
  popup?.close()
  // 아래 4번의 실패 안내
}
```

## 4. 안내 문구

| 때 | 굵은 글 | 그 아래 |
| --- | --- | --- |
| 파일, 성공 | 내려받기를 시작했어요. | 시작되지 않으면 버튼을 한 번 더 누르면 돼요. |
| 노션, 성공 | 새 창에 노션 페이지를 열었어요. | 오른쪽 위 "복제"를 누르면 내 노션에 담겨요. 창이 안 보이면 [노션 페이지 열기] |
| 노션, 새 창이 막힘 | 새 창이 막혔어요. | 여기서 바로 열 수 있어요. [노션 페이지 열기] |
| 실패 | `ApiProblem`의 message 그대로 | 5xx면 작은 글씨의 traceId |

- 실패 안내는 체크 대신 느낌표, 바탕은 `--paper`.
- [노션 페이지 열기]는 `target="_blank" rel="noreferrer"`인 링크다.

버튼을 누를 수 없는 때. 버튼은 회색 `disabled`, 문구는 버튼 아래에 둔다.

| 때 | 문구 |
| --- | --- |
| 받기를 아직 열지 않음(운영에서 `RECEIVE_OPEN`이 false) | 받기는 곧 열려요 |
| `accessType`이 `DROP_ONLY` | 드롭으로만 받을 수 있는 템플릿이에요. |
| 파일로 받는데 `files`가 비어 있음 | 아직 받을 수 없는 템플릿이에요. |

뒤의 두 문구는 서버가 409로 주는 `detail`과 같다.

## 5. 표와 "받는 방법"

- 표의 "필요한 것"을 **"쓸 수 있는 앱"**으로 바꾼다. 조건을 내미는 말 대신 무엇으로 쓸 수 있는지를 말한다.
- "받는 방법"은 받는 방식(`deliveryType`) 대신 **형식(`format`)**으로 나눈다. PPT와 PDF는 둘 다 `FILE`이지만 여는 앱과 할 일이 다르다.

```ts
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
```

## 6. 시안 코드

### 고른 파일과 색 값

```ts
import type { TemplateDetail } from '../api/templates'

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
```

### 고르기

```tsx
import type { TemplateDetail } from '../api/templates'
import { choices, choose, ORIENTATION_NAMES, PAINTS, SIZE_HINTS, SIZE_NAMES, type TemplateFile } from './files'
import styles from './Receive.module.css'

function Shape({ w, h, paper }: { w: number; h: number; paper?: boolean }) {
  const x = (36 - w) / 2
  const y = (32 - h) / 2
  const f = 6
  return (
    <svg width="36" height="32" viewBox="0 0 36 32" fill="#fff" stroke="currentColor" strokeWidth="1.6" strokeLinejoin="round" aria-hidden="true">
      {paper ? (
        <path d={`M${x} ${y}h${w - f}l${f} ${f}v${h - f}h${-w}zM${x + w - f} ${y}v${f}h${f}`} />
      ) : (
        <rect x={x} y={y} width={w} height={h} rx="2.6" />
      )}
    </svg>
  )
}

const SHAPES = { RATIO_16_10: [32, 20], RATIO_4_3: [28, 21], A4: [29.7, 21], NONE: [0, 0] } as const

interface Props {
  files: TemplateFile[]
  tone: TemplateDetail['tone']
  /** 색마다 그림이 없어 큰 그림이 바뀌지 않는다 */
  onePicture: boolean
  selected: TemplateFile
  onSelect: (file: TemplateFile) => void
}

export default function FileOptions({ files, tone, onePicture, selected, onSelect }: Props) {
  const { orientations, sizes, colors } = choices(files)
  const first = files[0]
  const upright = selected.orientation === 'PORTRAIT'
  const set = (change: Parameters<typeof choose>[2]) => onSelect(choose(files, selected, change))
  if (orientations.length < 2 && sizes.length < 2 && colors.length < 2) return null

  return (
    <div className={styles.options}>
      {orientations.length > 1 && (
        <fieldset>
          <legend>
            방향 <b>{ORIENTATION_NAMES[selected.orientation]}</b>
          </legend>
          <div className={styles.two}>
            {orientations.map((value) => (
              <label key={value}>
                <input type="radio" name="orientation" checked={value === selected.orientation} onChange={() => set({ orientation: value })} />
                <span className={styles.opt}>
                  <Shape w={value === 'PORTRAIT' ? 20 : 30} h={value === 'PORTRAIT' ? 30 : 20} />
                  {ORIENTATION_NAMES[value]}
                </span>
              </label>
            ))}
          </div>
        </fieldset>
      )}
      {sizes.length > 1 && (
        <fieldset>
          <legend>
            크기 <b>{SIZE_NAMES[selected.pageSize]}</b>
          </legend>
          <div className={styles.three}>
            {sizes.map((value) => {
              const [a, b] = SHAPES[value]
              return (
                <label key={value}>
                  <input type="radio" name="pageSize" checked={value === selected.pageSize} onChange={() => set({ pageSize: value })} />
                  <span className={styles.opt}>
                    <Shape w={upright ? b : a} h={upright ? a : b} paper={value === 'A4'} />
                    {SIZE_NAMES[value]}
                  </span>
                </label>
              )
            })}
          </div>
          <p className={styles.hint} aria-live="polite">
            {SIZE_HINTS[selected.pageSize]}
          </p>
        </fieldset>
      )}
      {colors.length > 1 && (
        <fieldset>
          <legend>
            색 <b>{selected.colorName}</b>
          </legend>
          <div className={styles.swatches}>
            {colors.map((value) => {
              const paint = PAINTS[tone ?? 'DEEP'][value]
              return (
                <label key={value}>
                  <input type="radio" name="color" checked={value === selected.color} onChange={() => set({ color: value })} />
                  <span className={styles.swatch}>
                    <svg width="44" height="44" viewBox="0 0 44 44" fill="none" aria-hidden="true">
                      <circle cx="22" cy="22" r="21.5" fill={paint?.main} stroke="#000" strokeOpacity="0.1" />
                      <path className={styles.check} d="M15 22.5l5 5 9-11" stroke={paint?.on} strokeWidth="3" strokeLinecap="round" strokeLinejoin="round" />
                    </svg>
                    {files.find((f) => f.color === value)?.colorName}
                  </span>
                </label>
              )
            })}
          </div>
          {onePicture && <p className={styles.hint}>그림은 {first.colorName} 파일이에요. 받는 파일은 고른 색으로 나와요.</p>}
        </fieldset>
      )}
    </div>
  )
}
```

### 색 그림

```tsx
import { useEffect, useState } from 'react'
import styles from './Receive.module.css'

/** 썸네일 위에 고른 색의 그림을 겹친다. 새 그림을 다 받은 뒤에 바꿔서 빈 칸이 보이지 않는다. */
export default function ColorPicture({ url }: { url: string | null }) {
  const [shown, setShown] = useState<{ now: string | null; before: string | null }>({ now: null, before: null })

  useEffect(() => {
    if (url === null) return
    let stale = false
    const image = new Image()
    image.src = url
    image.decode().then(
      () => !stale && setShown((s) => (s.now === url ? s : { now: url, before: s.now })),
      () => {}, // 못 받으면 보던 그림을 그대로 둔다.
    )
    return () => {
      stale = true
    }
  }, [url])

  if (url === null) return null
  return (
    <>
      {shown.before && <img className={styles.layer} src={shown.before} alt="" />}
      {shown.now && <img key={shown.now} className={`${styles.layer} ${styles.fade}`} src={shown.now} alt="" />}
    </>
  )
}
```

### CSS

```css
.options { display: flex; flex-direction: column; gap: 22px; }
.options fieldset { min-width: 0; margin: 0; border: 0; padding: 0; }
.options legend { margin-bottom: 10px; padding: 0; color: var(--ink-soft); font-size: 15px; }
.options legend b { margin-left: 6px; color: var(--ink); }
.options label { position: relative; display: grid; min-width: 0; cursor: pointer; }
.options input { position: absolute; inset: 0; width: 100%; height: 100%; margin: 0; opacity: 0; cursor: inherit; }
.options input:focus-visible + span { outline: 3px solid var(--vermilion); outline-offset: 2px; border-radius: 12px; }
.two { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 8px; }
.three { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 8px; }
.opt { display: flex; flex-wrap: wrap; align-items: center; justify-content: center; gap: 2px 8px; min-height: 52px; border: 1px solid var(--line); border-radius: 12px; padding: 6px; color: var(--ink-mid); font-size: 15px; font-weight: 700; }
.options input:checked + .opt { border-color: var(--ink); box-shadow: inset 0 0 0 1px var(--ink); color: var(--ink); }
.hint { margin: 10px 0 0; color: var(--ink-soft); font-size: 13px; }
.swatches { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 12px 4px; }
.swatch { display: flex; flex-direction: column; align-items: center; gap: 7px; color: var(--ink-mid); font-size: 13px; }
.swatch svg { border-radius: 50%; }
.check { opacity: 0; }
.options input:checked + .swatch { color: var(--ink); font-weight: 700; }
.options input:checked + .swatch svg { box-shadow: 0 0 0 3px #fff, 0 0 0 5px var(--ink); }
.options input:checked + .swatch .check { opacity: 1; }

.action { display: flex; flex-direction: column; gap: 12px; }
.picked { display: flex; align-items: center; justify-content: center; gap: 12px; }
.picked img { display: none; border: 1px solid var(--line-soft); border-radius: 6px; object-fit: cover; }
.picked p { margin: 0; color: var(--ink-mid); font-size: 14px; text-align: center; }
.picked b { margin-left: 4px; color: var(--ink); }
.picked span { display: block; margin-top: 2px; color: var(--ink-soft); font-size: 13px; }
/* 좁은 화면에서는 색을 고를 때 큰 그림이 위로 벗어난다. 작은 그림으로 바뀐 색을 보여 준다. */
@media (max-width: 899px) { .picked img { display: block; } .picked:has(img) { justify-content: flex-start; } .picked:has(img) p { text-align: left; } }
.button { display: flex; align-items: center; justify-content: center; gap: 8px; width: 100%; height: 56px; border: 0; border-radius: 14px; background: var(--vermilion); color: #fff; font-size: 17px; font-weight: 700; cursor: pointer; }
.button:disabled { background: #eeeae5; color: #7d7670; cursor: not-allowed; }
.closed { margin: 0; color: var(--ink-soft); font-size: 14px; text-align: center; }
.button[aria-disabled='true'] { cursor: progress; }

.result { display: grid; grid-template-columns: auto minmax(0, 1fr); gap: 2px 10px; border-radius: 14px; padding: 14px 16px; background: var(--peach); font-size: 14px; line-height: 1.55; }
.result svg { margin-top: 1px; color: var(--vermilion-deep); }
.result strong { font-size: 15px; }
.result p { grid-column: 2; margin: 0; color: var(--ink-mid); }
.result a { text-decoration: underline; font-weight: 700; }
.fail { background: var(--paper); box-shadow: inset 0 0 0 1px var(--line); }
.fail svg { color: var(--ink); }
.trace { color: var(--ink-soft); font-size: 12px; }

@media (max-width: 599px) { .opt { flex-direction: column; min-height: 68px; } }

.spinner { animation: spin 800ms linear infinite; }
@keyframes spin { to { transform: rotate(1turn); } }

/* 안내: 자리가 열리면서 서서히 나타난다. */
.slot { display: grid; grid-template-rows: 0fr; margin-top: -12px; scroll-margin-bottom: 24px; }
.slot > div { min-height: 0; overflow: hidden; }
.open { grid-template-rows: 1fr; transition: grid-template-rows 220ms ease-out; }
.open .result { margin-top: 12px; animation: appear 220ms ease-out; }
@keyframes appear { from { opacity: 0; } }
.draw { stroke-dasharray: 1; animation: draw 240ms 100ms ease-out backwards; }
@keyframes draw { from { stroke-dashoffset: 1; } to { stroke-dashoffset: 0; } }

/* 색 그림 */
.layer { position: absolute; inset: 0; width: 100%; height: 100%; border: 1px solid var(--line-soft); border-radius: 16px; object-fit: cover; }
.fade { animation: appear 200ms ease-out; }

@media (prefers-reduced-motion: reduce) {
  .open { transition: none; }
  .open .result, .draw, .fade { animation: none; }
}
```
