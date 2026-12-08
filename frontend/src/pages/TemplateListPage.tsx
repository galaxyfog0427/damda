import { useQuery } from '@tanstack/react-query'
import { Link, useSearchParams } from 'react-router'
import { templateListQuery } from '../api/templates'
import IntroBowl from '../components/IntroBowl'
import Pagination from '../components/Pagination'
import ProblemView from '../components/ProblemView'
import TemplateCard from '../components/TemplateCard'
import styles from './TemplateListPage.module.css'

/** 주소의 page(1부터). 숫자가 아니거나 1보다 작으면 1쪽. */
function readPage(value: string | null): number {
  return value !== null && /^\d+$/.test(value) ? Math.max(1, Number(value)) : 1
}

export default function TemplateListPage() {
  const [searchParams] = useSearchParams()
  const page = readPage(searchParams.get('page'))
  const { data, error, isPending, refetch } = useQuery(templateListQuery(page - 1))

  return (
    <>
      <div className={styles.intro}>
        <h1>
          필요한 노션·PPT 템플릿을 <br className={styles.break} />
          골라 담아 가세요
        </h1>
        <IntroBowl />
      </div>
      {error ? (
        <ProblemView error={error} onRetry={() => void refetch()} />
      ) : isPending ? (
        <div className={styles.grid} role="status" aria-label="불러오는 중">
          {Array.from({ length: 6 }, (_, index) => (
            <div key={index} className={styles.skeleton} />
          ))}
        </div>
      ) : data.content.length === 0 ? (
        data.page.totalPages === 0 ? (
          <p>아직 공개된 템플릿이 없어요.</p>
        ) : (
          <p>
            이 쪽에는 템플릿이 없어요. <Link to="/">1쪽으로 가기</Link>
          </p>
        )
      ) : (
        <>
          <ul className={styles.grid}>
            {data.content.map((template) => (
              <li key={template.id}>
                <TemplateCard template={template} />
              </li>
            ))}
          </ul>
          <Pagination current={data.page.number + 1} total={data.page.totalPages} />
        </>
      )}
    </>
  )
}
