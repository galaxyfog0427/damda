import { useQuery } from '@tanstack/react-query'
import { useEffect } from 'react'
import { Link, useLocation, useParams } from 'react-router'
import { ApiProblem } from '../api/problem'
import { templateDetailQuery, type TemplateDetail } from '../api/templates'
import NotFound from '../components/NotFound'
import ProblemView from '../components/ProblemView'
import { Creator, Kind } from '../components/TemplateMeta'
import Thumbnail from '../components/Thumbnail'
import { DELIVERY_GUIDES } from '../labels'
import { readDetailState, type DetailState, type ListState } from '../navigation'
import styles from './TemplateDetailPage.module.css'

/** 1 이상의 자연수이고 JS 숫자로 정확히 담을 수 있어야 한다. */
function readId(value: string | undefined): number | null {
  if (value === undefined || !/^[1-9]\d*$/.test(value)) return null
  const id = Number(value)
  return Number.isSafeInteger(id) ? id : null
}

export default function TemplateDetailPage() {
  const id = readId(useParams().id)
  const state = readDetailState(useLocation().state)

  // id가 이상하면 API를 부르지 않는다.
  if (id === null) return <NotFound message="템플릿을 찾을 수 없어요." />
  return <Detail id={id} state={state} />
}

function BackToList({ from }: { from: DetailState['from'] | undefined }) {
  // 뒤로 가기(history.back) 대신 새로 이동한다. 그래야 썸네일이 작아지는 전환이 보인다.
  const state: ListState | undefined = from && { scrollKey: from.scrollKey }
  return (
    <Link className={styles.back} to={{ pathname: '/', search: from?.search }} state={state}>
      목록으로
    </Link>
  )
}

function Detail({ id, state }: { id: number; state: DetailState | null }) {
  const { data, error, isPending, refetch } = useQuery(templateDetailQuery(id))

  const title = error ? undefined : data?.title
  useEffect(() => {
    if (title === undefined) return
    document.title = `${title} - damda`
    return () => {
      document.title = 'damda'
    }
  }, [title])

  if (error) {
    if (error instanceof ApiProblem && error.status === 404) {
      return <NotFound message={error.message} />
    }
    return (
      <>
        <BackToList from={state?.from} />
        <ProblemView error={error} onRetry={() => void refetch()} />
      </>
    )
  }

  // 불러오는 중에는 카드에서 보던 썸네일을 먼저 둔다. 같은 자리라서 다 불러와도 다시 만들지 않는다.
  const picture = data ?? state?.preview

  return (
    <>
      <BackToList from={state?.from} />
      <article className={styles.layout} aria-busy={isPending}>
        <div className={styles.media}>
          {picture ? (
            <Thumbnail id={id} url={picture.thumbnailUrl} category={picture.category} />
          ) : (
            <div className={styles.skeletonMedia} />
          )}
        </div>
        {isPending ? (
          <div className={`${styles.info} ${styles.skeletonInfo}`} role="status" aria-label="불러오는 중" />
        ) : (
          <Content template={data} />
        )}
      </article>
    </>
  )
}

function Content({ template }: { template: TemplateDetail }) {
  const { title, description, category, format, deliveryType, downloadCount, creator } = template

  return (
    <>
      <div className={styles.info}>
        <Kind category={category} format={format} />
        <h1 className={styles.title}>{title}</h1>
        <Creator creator={creator} />
        <dl className={styles.facts}>
          <dt>가격</dt>
          <dd className={styles.free}>무료</dd>
          <dt>받는 방식</dt>
          <dd>{DELIVERY_GUIDES[deliveryType]}</dd>
          {downloadCount >= 1 && (
            <>
              <dt>받은 수</dt>
              <dd>{downloadCount.toLocaleString('ko-KR')}</dd>
            </>
          )}
        </dl>
        {/* 받기는 아직 연결하지 않는다(#89 범위 밖). */}
        <button type="button" className={styles.receive} disabled aria-describedby="receive-note">
          받기
        </button>
        <p id="receive-note" className={styles.note}>
          받기는 곧 열려요
        </p>
      </div>
      <p className={styles.description}>{description}</p>
    </>
  )
}
