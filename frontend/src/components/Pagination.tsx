import { Link } from 'react-router'
import { FIND_ID, listPath, type ListParams } from '../listParams'
import styles from './Pagination.module.css'

const WINDOW = 5

/** current와 total은 화면 기준(1부터)이다. 고른 조건은 유지한 채 쪽만 바꾼다. */
export default function Pagination({ params, current, total }: { params: ListParams; current: number; total: number }) {
  if (total <= 1) return null

  const toPage = (page: number) => `${listPath({ ...params, page })}#${FIND_ID}`
  const first = Math.max(1, Math.min(current - Math.floor(WINDOW / 2), total - WINDOW + 1))
  const numbers = Array.from({ length: Math.min(WINDOW, total) }, (_, index) => first + index)

  return (
    <nav className={styles.nav} aria-label="쪽 번호">
      {current > 1 ? (
        <Link className={styles.item} to={toPage(current - 1)}>
          이전 쪽
        </Link>
      ) : (
        <span className={`${styles.item} ${styles.off}`}>이전 쪽</span>
      )}
      {numbers.map((page) => (
        <Link
          key={page}
          className={`${styles.item} ${styles.number}`}
          to={toPage(page)}
          aria-current={page === current ? 'page' : undefined}
        >
          {page}
        </Link>
      ))}
      {/* 좁은 화면에서는 번호 대신 이 글을 보인다. */}
      <span className={styles.summary}>
        {current} / {total}쪽
      </span>
      {current < total ? (
        <Link className={styles.item} to={toPage(current + 1)}>
          다음 쪽
        </Link>
      ) : (
        <span className={`${styles.item} ${styles.off}`}>다음 쪽</span>
      )}
    </nav>
  )
}
