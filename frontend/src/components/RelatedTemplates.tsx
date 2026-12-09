import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router'
import { templateListQuery } from '../api/templates'
import type { Category } from '../labels'
import { previewState } from '../navigation'
import ProblemView from './ProblemView'
import styles from './RelatedTemplates.module.css'
import Thumbnail from './Thumbnail'

// 같은 카테고리 목록의 첫 쪽에서 지금 보는 템플릿만 빼고 3개.
// 계약에 "이 id 제외" 조건이 없어서 화면에서 뺀다(frontend/design/README.md 3).
export default function RelatedTemplates({ id, category }: { id: number; category: Category }) {
  const { data, error, refetch } = useQuery(templateListQuery({ category, page: 0 }))
  const related = data?.content.filter((template) => template.id !== id).slice(0, 3) ?? []

  if (!error && related.length === 0) return null

  return (
    <section className={styles.section}>
      <h2 className={styles.heading}>같이 보면 좋은 템플릿</h2>
      {error ? (
        <ProblemView error={error} onRetry={() => void refetch()} />
      ) : (
        <div className={styles.grid}>
          {related.map((template) => (
            <Link
              key={template.id}
              to={`/templates/${template.id}`}
              state={previewState(template)}
              className={styles.card}
            >
              <Thumbnail
                variant="related"
                transitionId={template.id}
                thumbnailUrl={template.thumbnailUrl}
                category={template.category}
                title={template.title}
              />
              <span className={styles.title}>{template.title}</span>
            </Link>
          ))}
        </div>
      )}
    </section>
  )
}
