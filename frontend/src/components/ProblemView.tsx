import { ApiProblem } from '../api/problem'
import styles from './ProblemView.module.css'

// 오류 화면. 문장은 ApiProblem이 정한 것을 그대로 보여 준다.
export default function ProblemView({ error, onRetry }: { error: Error; onRetry: () => void }) {
  const traceId = error instanceof ApiProblem ? error.traceId : undefined

  return (
    <div className={styles.box} role="alert">
      <p className={styles.message}>{error.message}</p>
      {traceId && <p className={styles.trace}>traceId: {traceId}</p>}
      <button type="button" className={styles.retry} onClick={onRetry}>
        다시 불러오기
      </button>
    </div>
  )
}
