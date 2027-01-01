import { useQuery } from '@tanstack/react-query'
import { Link, useNavigate, useSearchParams } from 'react-router'
import { templateListQuery } from '../api/templates'
import CategoryTiles from '../components/CategoryTiles'
import FormatSwitch from '../components/FormatSwitch'
import Hero from '../components/Hero'
import Pagination from '../components/Pagination'
import ProblemView from '../components/ProblemView'
import TemplateCard from '../components/TemplateCard'
import ToneFilter from '../components/ToneFilter'
import { CATEGORY_NAMES } from '../labels'
import { FIND_ID, listPath, readListParams, type ListParams } from '../listParams'
import { useNewTemplateIds } from '../newBadge'
import styles from './TemplateListPage.module.css'

// 앞의 이만큼은 썸네일을 바로 받고 나머지는 가까이 내려올 때 받는다.
const EAGER_THUMBNAILS = 3

export default function TemplateListPage() {
  const [searchParams] = useSearchParams()
  const navigate = useNavigate()
  const params = readListParams(searchParams)
  const { category, format, tone, q, page } = params
  const { data, error, isPending, refetch } = useQuery(
    templateListQuery({ category, format, tone, q, page: page - 1 }),
  )

  const newIds = useNewTemplateIds()

  // 조건을 바꾸면 1쪽부터. 보던 위치는 그대로 둔다.
  const choose = (changed: Partial<ListParams>) =>
    void navigate(listPath({ ...params, ...changed, page: 1 }), { preventScrollReset: true })

  return (
    <>
      <Hero />
      <section id={FIND_ID} className={`container ${styles.find}`}>
        <h2 className={`${styles.heading} ${styles.findHeading}`}>무엇에 쓸 템플릿을 찾으세요?</h2>
        <CategoryTiles selected={category} onSelect={(next) => choose({ category: next })} />
      </section>
      <section className={`container ${styles.list}`}>
        <div className={styles.toolbar}>
          <h2 className={styles.heading}>
            {category ? `${CATEGORY_NAMES[category]} 템플릿` : '새로 담은 템플릿'}{' '}
            {data && !error && <span className={styles.count}>{data.page.totalElements}개</span>}
          </h2>
          <FormatSwitch selected={format} onSelect={(next) => choose({ format: next })} />
        </div>
        {format === 'PDF' && <ToneFilter selected={tone} onSelect={(next) => choose({ tone: next })} />}
        {error ? (
          <ProblemView error={error} onRetry={() => void refetch()} />
        ) : isPending ? (
          <div className={styles.grid} role="status" aria-label="불러오는 중">
            {Array.from({ length: 6 }, (_, index) => (
              <div key={index} className={styles.skeleton}>
                <div className={styles.skeletonMedia} />
                <div className={styles.skeletonLine} />
                <div className={styles.skeletonLine} />
              </div>
            ))}
          </div>
        ) : data.content.length > 0 ? (
          <>
            <ul className={styles.grid}>
              {data.content.map((template, index) => (
                <li key={template.id}>
                  <TemplateCard
                    template={template}
                    isNew={newIds.has(template.id)}
                    lazy={index >= EAGER_THUMBNAILS}
                  />
                </li>
              ))}
            </ul>
            <Pagination params={params} current={data.page.number + 1} total={data.page.totalPages} />
          </>
        ) : data.page.totalElements > 0 ? (
          <p className={styles.empty}>
            이 쪽에는 템플릿이 없어요. <Link to={listPath({ ...params, page: 1 })}>1쪽으로 가기</Link>
          </p>
        ) : tone ? (
          <div className={styles.empty}>
            <p>고른 색에서는 맞는 템플릿을 찾지 못했어요.</p>
            <button type="button" className={styles.reset} onClick={() => choose({ tone: undefined })}>
              모든 색 보기
            </button>
          </div>
        ) : category || format || q ? (
          <div className={styles.empty}>
            <p>이 조건에 맞는 템플릿은 아직 없어요. 형식이나 카테고리를 바꿔 보세요.</p>
            <button
              type="button"
              className={styles.reset}
              onClick={() => choose({ category: undefined, format: undefined, tone: undefined, q: undefined })}
            >
              필터 풀기
            </button>
          </div>
        ) : (
          <p className={styles.empty}>아직 공개된 템플릿이 없어요.</p>
        )}
      </section>
    </>
  )
}
