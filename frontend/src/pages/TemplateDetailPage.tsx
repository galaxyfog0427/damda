import { useQuery } from '@tanstack/react-query'
import { useState } from 'react'
import { Link, useLocation, useParams } from 'react-router'
import { ApiProblem } from '../api/problem'
import { templateDetailQuery, type TemplateDetail } from '../api/templates'
import CategoryName from '../components/CategoryName'
import HowToReceive from '../components/HowToReceive'
import NotFound from '../components/NotFound'
import ProblemView from '../components/ProblemView'
import ColorPicture from '../components/receive/ColorPicture'
import FileOptions from '../components/receive/FileOptions'
import type { TemplateFile } from '../components/receive/files'
import Gallery, { type Picture } from '../components/receive/Gallery'
import ReceiveAction from '../components/receive/ReceiveAction'
import { useShownPicture, type ShownPicture } from '../components/receive/useShownPicture'
import RelatedTemplates from '../components/RelatedTemplates'
import Thumbnail from '../components/Thumbnail'
import { formatKoreaDate } from '../koreaDate'
import { CATEGORY_NAMES, DELIVERY_TEXTS, FORMAT_APPS, FORMAT_NAMES } from '../labels'
import { FIND_ID, listPath } from '../listParams'
import { readPreview, type Preview } from '../navigation'
import { useDocumentTitle } from '../useDocumentTitle'
import styles from './TemplateDetailPage.module.css'

/** 1 이상의 자연수이고 JS 숫자로 정확히 담을 수 있어야 한다. */
function readId(value: string | undefined): number | null {
  if (value === undefined || !/^[1-9]\d*$/.test(value)) return null
  const id = Number(value)
  return Number.isSafeInteger(id) ? id : null
}

export default function TemplateDetailPage() {
  const id = readId(useParams().id)
  const preview = readPreview(useLocation().state)

  // id가 이상하면 API를 부르지 않는다.
  if (id === null) return <NotFound message="템플릿을 찾을 수 없어요." />
  // 다른 템플릿으로 옮기면 고른 파일과 안내를 처음부터 다시 시작한다.
  return <Detail key={id} id={id} preview={preview} />
}

function Detail({ id, preview }: { id: number; preview: Preview | null }) {
  const { data, error, isPending, refetch } = useQuery(templateDetailQuery(id))

  useDocumentTitle(error ? undefined : data?.title)

  // 고르기 전에는 서버가 준 첫 파일이다.
  const [selectedId, setSelectedId] = useState<number | null>(null)
  const selected = data?.files.find((file) => file.id === selectedId) ?? data?.files[0]
  const pictureUrl = selected?.thumbnailUrl ?? null
  const shown = useShownPicture(pictureUrl)

  // 안쪽 그림: 고른 파일과 방향·색이 같은 것만. 파일이 없는 템플릿(노션)은 전부다. 순서는 서버가 준 그대로 쓴다.
  const inner = (data?.images ?? []).filter(
    (image) => !selected || (image.orientation === selected.orientation && image.color === selected.color),
  )
  // 0은 표지. 색·방향을 바꿔도 보던 자리를 지키고, 새 색에 그 자리가 없을 때만 표지로 간다.
  const [viewed, setViewed] = useState(0)
  const current = viewed <= inner.length ? viewed : 0
  const cover = pictureUrl ?? data?.thumbnailUrl ?? null
  const pictures: Picture[] = [{ url: cover, caption: '표지' }, ...inner]
  // 표지인데 색 그림이 없으면 null: 겹친 그림을 걷어 밑의 썸네일이 보인다.
  const stageUrl = current > 0 ? inner[current - 1].url : pictureUrl
  const stage = useShownPicture(stageUrl)

  if (error) {
    if (error instanceof ApiProblem && error.status === 404) {
      return <NotFound message={error.message} />
    }
    return (
      <div className={`container ${styles.page}`}>
        <Breadcrumb />
        <ProblemView error={error} onRetry={() => void refetch()} />
      </div>
    )
  }

  // 불러오는 중에는 카드에서 보던 썸네일을 먼저 둔다. 같은 자리라서 다 불러와도 다시 만들지 않는다.
  const picture = data ?? preview

  return (
    <div className={`container ${styles.page}`}>
      <Breadcrumb category={data?.category} />
      <article className={styles.layout} aria-busy={isPending}>
        <div className={styles.media}>
          <div className={styles.stage}>
            {picture ? (
              <Thumbnail
                variant="detail"
                transitionId={id}
                thumbnailUrl={picture.thumbnailUrl}
                category={picture.category}
                title={picture.title}
              />
            ) : (
              <div className={styles.skeletonMedia} />
            )}
            {stageUrl !== null && <ColorPicture shown={stage} />}
          </div>
          {inner.length > 0 && <Gallery pictures={pictures} current={current} onSelect={setViewed} />}
        </div>
        {isPending ? (
          <div className={`${styles.aside} ${styles.skeletonAside}`} role="status" aria-label="불러오는 중" />
        ) : (
          <Info
            template={data}
            selected={selected}
            onSelect={(file) => setSelectedId(file.id)}
            picture={pictureUrl === null ? null : shown.now}
          />
        )}
        {data && (
          <section className={styles.about}>
            <h2 className={styles.heading}>이런 템플릿이에요</h2>
            <p className={styles.description}>{data.description}</p>
          </section>
        )}
      </article>
      {data && (
        <>
          <HowToReceive format={data.format} />
          <RelatedTemplates id={id} category={data.category} />
        </>
      )}
    </div>
  )
}

/** 위치 표시: 전체 / 카테고리 */
function Breadcrumb({ category }: { category?: TemplateDetail['category'] }) {
  return (
    <nav aria-label="위치" className={styles.breadcrumb}>
      <Link to={`/#${FIND_ID}`}>전체</Link>
      {category && (
        <>
          <span aria-hidden="true">/</span>
          <Link to={`${listPath({ category, page: 1 })}#${FIND_ID}`}>{CATEGORY_NAMES[category]}</Link>
        </>
      )}
    </nav>
  )
}

interface InfoProps {
  template: TemplateDetail
  /** 파일 목록이 비면 없다. */
  selected: TemplateFile | undefined
  onSelect: (file: TemplateFile) => void
  /** 고른 파일의 그림. 보여 줄 것이 없으면 null */
  picture: ShownPicture['now']
}

function Info({ template, selected, onSelect, picture }: InfoProps) {
  const { title, category, format, deliveryType, downloadCount, creator, firstPublishedAt, files, tone } = template

  return (
    <aside className={styles.aside}>
      <div className={styles.kind}>
        <CategoryName category={category} />
        <span className={styles.format}>{FORMAT_NAMES[format]}</span>
      </div>
      <h1 className={styles.title}>{title}</h1>
      <div className={styles.creator}>
        {creator.official && <img src="/brand/damda-mark.svg" alt="" width="22" height="22" />}
        {creator.name}
        {creator.official && <span className={styles.official}>공식</span>}
      </div>
      <dl className={styles.facts}>
        {/* 모르는 값이면 이 줄을 뺀다. */}
        {Object.hasOwn(DELIVERY_TEXTS, deliveryType) && (
          <>
            <dt>받는 방식</dt>
            <dd>{DELIVERY_TEXTS[deliveryType]}</dd>
          </>
        )}
        <dt>쓸 수 있는 앱</dt>
        <dd>{FORMAT_APPS[format]}</dd>
        {downloadCount >= 1 && (
          <>
            <dt>받은 수</dt>
            <dd>{downloadCount.toLocaleString('ko-KR')}</dd>
          </>
        )}
        <dt>올린 날</dt>
        <dd>
          <time dateTime={firstPublishedAt}>{formatKoreaDate(firstPublishedAt)}</time>
        </dd>
      </dl>
      {selected && (
        <FileOptions
          files={files}
          tone={tone}
          onePicture={selected.thumbnailUrl === null}
          selected={selected}
          onSelect={onSelect}
        />
      )}
      <ReceiveAction template={template} selected={selected} picture={picture} />
    </aside>
  )
}
