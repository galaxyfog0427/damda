import { useQuery } from '@tanstack/react-query'
import { Link, useLocation, useParams } from 'react-router'
import { ApiProblem } from '../api/problem'
import { templateDetailQuery, type TemplateDetail } from '../api/templates'
import CategoryName from '../components/CategoryName'
import HowToReceive from '../components/HowToReceive'
import NotFound from '../components/NotFound'
import ProblemView from '../components/ProblemView'
import RelatedTemplates from '../components/RelatedTemplates'
import Thumbnail from '../components/Thumbnail'
import { RECEIVE_OPEN } from '../flags'
import { formatKoreaDate } from '../koreaDate'
import { CATEGORY_NAMES, DELIVERY_TEXTS, FORMAT_NAMES, FORMAT_NEEDS } from '../labels'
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
  return <Detail id={id} preview={preview} />
}

function Detail({ id, preview }: { id: number; preview: Preview | null }) {
  const { data, error, isPending, refetch } = useQuery(templateDetailQuery(id))

  useDocumentTitle(error ? undefined : data?.title)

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
        </div>
        {isPending ? (
          <div className={`${styles.aside} ${styles.skeletonAside}`} role="status" aria-label="불러오는 중" />
        ) : (
          <Info template={data} />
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
          <HowToReceive deliveryType={data.deliveryType} />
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

function Info({ template }: { template: TemplateDetail }) {
  const { title, category, format, deliveryType, downloadCount, creator, firstPublishedAt } = template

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
        <dt>필요한 것</dt>
        <dd>{FORMAT_NEEDS[format]}</dd>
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
      {/* 받기는 아직 연결하지 않는다(#89 범위 밖). */}
      <button type="button" className={styles.receive} disabled={!RECEIVE_OPEN}>
        무료로 받기
      </button>
      {!RECEIVE_OPEN && <p className={styles.note}>받기는 곧 열려요</p>}
    </aside>
  )
}
