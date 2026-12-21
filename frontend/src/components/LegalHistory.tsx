import type { ReactNode } from 'react'
import styles from './LegalHistory.module.css'

export type HistoryEntry = {
  // 날짜 줄: "2026. 12. 25. (지금 판)"
  period: string
  body: ReactNode
}

type Props = {
  title: string
  // 최신 판이 맨 위
  entries: HistoryEntry[]
}

// 처리방침·이용약관이 함께 쓰는 "바뀐 기록". 본문 항목 뒤에 놓는다. `#history`로 올 수 있다.
export default function LegalHistory({ title, entries }: Props) {
  return (
    <section id="history" className={styles.history}>
      <h2>{title}</h2>
      <ol>
        {entries.map((entry) => (
          <li key={entry.period}>
            <h3>{entry.period}</h3>
            <div className={styles.body}>{entry.body}</div>
          </li>
        ))}
      </ol>
    </section>
  )
}
