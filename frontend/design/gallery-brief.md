# 안쪽 그림 브리프

멘토가 쓴 브리프다. 12/29 정현이 시안을 확정했다. 할 일과 완료 조건은 이슈가 기준이고, 이 파일은 모양·값·동작의 기준이다. 서로 다르면 이슈를 따른다.

| 파일 | 내용 |
| --- | --- |
| `gallery-ppt.png` | PPT, 1280px. "예산"을 보면서 장미색을 고른 모습 |
| `gallery-pdf.png` | PDF, 1280px. "하루 쪽"을 보면서 가로와 살구색을 고른 모습 |
| `gallery-notion-mobile.png` | 노션, 360px |

받기 화면의 기준은 앞선 `receive-brief.md` 그대로다. 이 브리프는 거기에 작은 그림 한 줄을 더한다.

## 0. 원칙

- 시안을 그대로 옮긴다. 새 미적 방향을 고르지 않는다. 라이브러리는 더하지 않는다.
- 아래 코드는 #163이 병합된 저장소의 복사본에서 타입 검사, lint, 빌드와 크롬 확인을 마친 것이다. 그대로 써도 되고, 고치면 계획에 까닭을 적는다.
- 운영 CSP가 `style-src 'self'`라서 인라인 `style`은 막힌다.

## 1. 무엇을 보이나

- 큰 그림 아래에 표지와 안쪽 그림을 한 줄로 늘어놓는다. 안쪽 그림은 `images`에서 온다. 지금 데이터는 넉 장이라 표지까지 다섯 칸이다.
- 고른 파일과 `orientation`, `color`가 모두 같은 그림만 보인다. 이 두 값은 화면이 고르라고 서버가 함께 주는 것이다. 크기(`pageSize`)는 그림에 없다. 크기가 달라도 같은 그림을 쓴다.
- 파일이 없는 템플릿(노션)은 `images`를 모두 보인다.
- 순서는 서버가 준 그대로 쓰고 다시 정렬하지 않는다.
- 보일 안쪽 그림이 없으면 줄을 통째로 두지 않는다. 표지 한 칸만 남기지 않는다. **데이터를 올리기 전까지 운영은 모두 이 상태라, 지금 화면과 똑같아야 한다.**

## 2. 동작

| 하는 일 | 큰 그림 |
| --- | --- |
| 작은 그림을 누름 | 그 그림으로 바뀐다. 0.2초 겹쳐 바꾸기는 색 그림과 같다 |
| 색이나 방향을 바꿈 | **보던 자리를 지키고** 새 색의 그림으로 바뀐다. 작은 그림도 함께 바뀐다. 표지로 돌아가지 않는다 |
| 크기를 바꿈 | 그대로 |
| 새 색에 그 자리가 없음 | 표지로 간다. 정상이면 나오지 않는 안전장치다 |
| 다른 템플릿으로 감 | 표지부터 (`Detail`의 `key={id}`가 이미 한다) |

- **"받을 파일" 옆의 작은 그림(84x44)은 늘 표지다.** 안쪽 그림을 보고 있어도 바뀌지 않는다. 그래서 `useShownPicture`를 둘로 나눠 부른다.
- 표지인데 색 그림(`thumbnailUrl`)이 없으면 겹친 그림을 걷고 밑의 `Thumbnail`을 보인다. 썸네일을 못 받았을 때의 대체 모양도 그대로 나온다.
- 목록 → 상세의 화면 전환(`ViewTransition`)은 지금 그대로 되어야 한다.

## 3. 접근성

- 작은 그림은 버튼이다. 고른 것은 `aria-pressed`, 이름은 "(그림 이름) 보기". 그림 이름은 줄 아래 한 곳에 글로 보이고 `aria-live="polite"`로 읽힌다.
- 색을 바꿔도 버튼은 다시 만들지 않는다(`key`는 자리 번호). 키보드 초점이 남는다.
- 휴대폰에서 작은 그림은 높이 30px쯤이라, 누르는 자리를 위아래 7px씩 넓혔다.

## 4. 코드

### `src/components/receive/Gallery.tsx` (새 파일)

```tsx
import styles from './Gallery.module.css'

export interface Picture {
  /** 썸네일이 없는 템플릿의 표지만 null이다. */
  url: string | null
  caption: string
}

interface Props {
  /** 첫째는 표지, 그다음이 안쪽 그림 */
  pictures: Picture[]
  current: number
  onSelect: (index: number) => void
}

/** 큰 그림 아래의 작은 그림 한 줄 */
export default function Gallery({ pictures, current, onSelect }: Props) {
  return (
    <div className={styles.gallery}>
      <ul>
        {/* key는 자리 번호다. 색을 바꾸면 버튼은 그대로 있고 그림만 바뀌어 초점이 남는다. */}
        {pictures.map(({ url, caption }, index) => (
          <li key={index}>
            <button type="button" aria-pressed={index === current} aria-label={`${caption} 보기`} onClick={() => onSelect(index)}>
              {url ? <img src={url} alt="" width="120" height="63" /> : <span className={styles.empty} />}
            </button>
          </li>
        ))}
      </ul>
      <p aria-live="polite">{pictures[current].caption}</p>
    </div>
  )
}
```

### `src/components/receive/Gallery.module.css` (새 파일)

```css
.gallery {
  margin-top: 12px;
}

.gallery ul {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 10px;
  margin: 0;
  padding: 0;
  list-style: none;
}

.gallery button {
  position: relative;
  display: block;
  width: 100%;
  border: 0;
  border-radius: 9px;
  padding: 0;
  background: none;
  cursor: pointer;
}

/* 누르는 자리를 위아래로 7px씩 넓힌다. */
.gallery button::after {
  position: absolute;
  inset: -7px 0;
  content: '';
}

.gallery img,
.empty {
  display: block;
  width: 100%;
  height: auto;
  aspect-ratio: 1.91;
  border-radius: 9px;
  background: var(--line-soft);
  object-fit: cover;
  opacity: 0.72;
  transition: opacity 120ms ease-out;
}

.gallery button:hover > *,
.gallery button[aria-pressed='true'] > * {
  opacity: 1;
}

.gallery button[aria-pressed='true'] {
  box-shadow:
    0 0 0 2px #fff,
    0 0 0 4px var(--ink);
}

.gallery button:focus-visible {
  outline: 3px solid var(--vermilion);
  outline-offset: 5px;
}

.gallery p {
  margin: 12px 0 0;
  color: var(--ink-mid);
  font-size: 13px;
  font-weight: 700;
}

@media (max-width: 599px) {
  .gallery ul {
    gap: 7px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .gallery img,
  .empty {
    transition: none;
  }
}
```

### 상세 화면과 `useShownPicture.ts`

`.media`가 하던 겹치기 기준을 새 `.stage`로 옮긴다. 옮기지 않으면 겹친 그림이 작은 그림 줄까지 덮는다.

```diff
diff --git a/frontend/src/components/receive/useShownPicture.ts b/frontend/src/components/receive/useShownPicture.ts
index 65eb954..a88a903 100644
--- a/frontend/src/components/receive/useShownPicture.ts
+++ b/frontend/src/components/receive/useShownPicture.ts
@@ -11,6 +11,9 @@ export interface ShownPicture {
 export function useShownPicture(url: string | null): ShownPicture {
   const [shown, setShown] = useState<ShownPicture>({ now: null, before: null })
 
+  // 보여 줄 것이 없어지면 비운다. 다음 그림이 올 때 옛 그림이 잠깐 비치지 않는다.
+  if (url === null && shown.now !== null) setShown({ now: null, before: null })
+
   useEffect(() => {
     if (url === null) return
     let stale = false
diff --git a/frontend/src/pages/TemplateDetailPage.module.css b/frontend/src/pages/TemplateDetailPage.module.css
index a0060f4..78d8b21 100644
--- a/frontend/src/pages/TemplateDetailPage.module.css
+++ b/frontend/src/pages/TemplateDetailPage.module.css
@@ -28,7 +28,10 @@
 
 .media {
   grid-area: media;
-  /* 색 그림을 썸네일 위에 겹치는 기준 */
+}
+
+/* 고른 그림을 썸네일 위에 겹치는 기준. 작은 그림 줄은 이 밖에 둔다. */
+.stage {
   position: relative;
 }
 
diff --git a/frontend/src/pages/TemplateDetailPage.tsx b/frontend/src/pages/TemplateDetailPage.tsx
index 0e95972..5c0f979 100644
--- a/frontend/src/pages/TemplateDetailPage.tsx
+++ b/frontend/src/pages/TemplateDetailPage.tsx
@@ -10,6 +10,7 @@ import ProblemView from '../components/ProblemView'
 import ColorPicture from '../components/receive/ColorPicture'
 import FileOptions from '../components/receive/FileOptions'
 import type { TemplateFile } from '../components/receive/files'
+import Gallery, { type Picture } from '../components/receive/Gallery'
 import ReceiveAction from '../components/receive/ReceiveAction'
 import { useShownPicture, type ShownPicture } from '../components/receive/useShownPicture'
 import RelatedTemplates from '../components/RelatedTemplates'
@@ -49,6 +50,19 @@ function Detail({ id, preview }: { id: number; preview: Preview | null }) {
   const pictureUrl = selected?.thumbnailUrl ?? null
   const shown = useShownPicture(pictureUrl)
 
+  // 안쪽 그림: 고른 파일과 방향·색이 같은 것만. 파일이 없는 템플릿(노션)은 전부다. 순서는 서버가 준 그대로 쓴다.
+  const inner = (data?.images ?? []).filter(
+    (image) => !selected || (image.orientation === selected.orientation && image.color === selected.color),
+  )
+  // 0은 표지. 색·방향을 바꿔도 보던 자리를 지키고, 새 색에 그 자리가 없을 때만 표지로 간다.
+  const [viewed, setViewed] = useState(0)
+  const current = viewed <= inner.length ? viewed : 0
+  const cover = pictureUrl ?? data?.thumbnailUrl ?? null
+  const pictures: Picture[] = [{ url: cover, caption: '표지' }, ...inner]
+  // 표지인데 색 그림이 없으면 null: 겹친 그림을 걷어 밑의 썸네일이 보인다.
+  const stageUrl = current > 0 ? inner[current - 1].url : pictureUrl
+  const stage = useShownPicture(stageUrl)
+
   if (error) {
     if (error instanceof ApiProblem && error.status === 404) {
       return <NotFound message={error.message} />
@@ -69,18 +83,21 @@ function Detail({ id, preview }: { id: number; preview: Preview | null }) {
       <Breadcrumb category={data?.category} />
       <article className={styles.layout} aria-busy={isPending}>
         <div className={styles.media}>
-          {picture ? (
-            <Thumbnail
-              variant="detail"
-              transitionId={id}
-              thumbnailUrl={picture.thumbnailUrl}
-              category={picture.category}
-              title={picture.title}
-            />
-          ) : (
-            <div className={styles.skeletonMedia} />
-          )}
-          {pictureUrl !== null && <ColorPicture shown={shown} />}
+          <div className={styles.stage}>
+            {picture ? (
+              <Thumbnail
+                variant="detail"
+                transitionId={id}
+                thumbnailUrl={picture.thumbnailUrl}
+                category={picture.category}
+                title={picture.title}
+              />
+            ) : (
+              <div className={styles.skeletonMedia} />
+            )}
+            {stageUrl !== null && <ColorPicture shown={stage} />}
+          </div>
+          {inner.length > 0 && <Gallery pictures={pictures} current={current} onSelect={setViewed} />}
         </div>
         {isPending ? (
           <div className={`${styles.aside} ${styles.skeletonAside}`} role="status" aria-label="불러오는 중" />
```

### 가짜 응답 `src/mocks/fixtures.ts`

```diff
diff --git a/frontend/src/mocks/fixtures.ts b/frontend/src/mocks/fixtures.ts
index f3878f3..507b203 100644
--- a/frontend/src/mocks/fixtures.ts
+++ b/frontend/src/mocks/fixtures.ts
@@ -109,6 +109,34 @@ const SIZES: TemplateFile['pageSize'][] = ['RATIO_16_10', 'RATIO_4_3', 'A4']
 const pdfPicture = ([, name, paint]: FileColor, orientation: TemplateFile['orientation']) =>
   filePicture(paint, `${orientation === 'PORTRAIT' ? '세로' : '가로'} ${name}`)
 
+type TemplateImage = TemplateDetail['images'][number]
+const INNER = ['첫째 쪽', '둘째 쪽', '셋째 쪽', '넷째 쪽']
+
+/** 파일마다 안쪽 그림 네 장. 크기만 다른 파일은 그림을 함께 쓴다. */
+function makeImages(files: TemplateFile[]): TemplateImage[] {
+  return files
+    .filter((file, i) => files.findIndex((f) => f.orientation === file.orientation && f.color === file.color) === i)
+    .flatMap(({ orientation, color, colorName }) => {
+      const paint = [...DEEP, ...MUTED, ...PASTEL].find(([c, name]) => c === color && name === colorName)?.[2] ?? '#787774'
+      const side = { LANDSCAPE: '가로 ', PORTRAIT: '세로 ', NONE: '' }[orientation]
+      return INNER.map((caption) => ({ orientation, color, caption, url: filePicture(paint, `${side}${colorName} ${caption}`) }))
+    })
+}
+
+const NOTION_IMAGES: TemplateImage[] = INNER.map((caption) => ({
+  orientation: 'NONE',
+  color: 'NONE',
+  caption,
+  url: filePicture('#787774', caption),
+}))
+
+// 안쪽 그림이 있는 번호. 3은 썸네일이 없는 템플릿, 14는 색 그림(files의 thumbnailUrl)이 없는 템플릿이다.
+const IMAGES: Record<number, TemplateImage[]> = {
+  1: NOTION_IMAGES,
+  3: NOTION_IMAGES,
+  4: NOTION_IMAGES,
+}
+
 // 번호별 파일 목록과 톤. 없는 번호는 파일이 없다.
 const FILES: Record<number, { files: TemplateFile[]; tone: TemplateDetail['tone'] }> = {
   // PPT 8색. 장미는 없는 주소: 그림을 못 받으면 보던 그림이 남는지 확인
@@ -124,6 +152,8 @@ const FILES: Record<number, { files: TemplateFile[]; tone: TemplateDetail['tone'
   22: { tone: null, files: makeFiles(22, ['NONE'], ['NONE'], DEEP, () => null) },
 }
 
+for (const id of [9, 11, 14]) IMAGES[id] = makeImages(FILES[id].files)
+
 // 최신순. 앞의 8개는 한국 날짜가 같은 12월 17일이다(NEW는 7개까지만).
 // 7·8번째는 UTC로는 12월 16일이라, 시간대 변환이 틀리면 7번째의 NEW가 사라진다.
 function firstPublishedAt(index: number): string {
@@ -149,7 +179,7 @@ export const templates: TemplateDetail[] = TITLES.map(([title, category, format]
     creator: id % 5 === 0 ? { name: '민트노트', official: false } : { name: 'damda', official: true },
     firstPublishedAt: firstPublishedAt(index),
     files: FILES[id]?.files ?? [],
-    images: [],
+    images: IMAGES[id] ?? [],
     tone: FILES[id]?.tone ?? null,
   }
 })
```

## 5. 가짜 응답으로 볼 것

| 주소 | 볼 것 |
| --- | --- |
| `/templates/9` | 셋째 쪽을 보다가 초록 → 초록의 셋째 쪽. "받을 파일" 옆 그림은 초록 표지 |
| `/templates/11` | 둘째 쪽을 보다가 세로 → 세로의 둘째 쪽. A4로 바꿔도 그대로 |
| `/templates/14` | 색 그림이 없는 PPT. 안쪽을 보다가 표지를 누르면 템플릿 썸네일로 돌아간다 |
| `/templates/1` | 노션. 파일이 없어도 네 장이 나온다 |
| `/templates/3`, `/templates/4` | 썸네일이 없거나 못 받은 템플릿. 표지를 누르면 대체 모양이 나온다 |
| `/templates/5`, `/templates/17` | 안쪽 그림이 없는 템플릿. 줄이 없다 |
