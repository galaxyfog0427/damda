import type { ReactNode } from 'react'
import styles from './LegalNotice.module.css'

type Props = {
  // 상자 제목
  // 안 주면 제목 없이 안내 문장만 있는 상자(이전 판 안내)
  title?: string
  // "바뀌는 곳", "까닭" 같은 줄. 줄 제목(label)과 내용
  items?: { label: string; body: ReactNode }[]
  // 전후 표 같은 큰 내용
  children?: ReactNode
  // 맨 끝 줄
  footer?: ReactNode
}

// 처리방침·이용약관이 함께 쓰는 "바뀔 예정" 상자. 머리 바로 뒤에 놓는다. 목차에는 들어가지 않는다.
export default function LegalNotice({ title, items = [], children, footer }: Props) {
  return (
    <section className={styles.notice} aria-labelledby={title ? 'legal-notice-title' : undefined}>
      {title && <h2 id="legal-notice-title">{title}</h2>}
      {items.length > 0 && (
        <dl>
          {items.map((item) => (
            <div key={item.label}>
              <dt>{item.label}</dt>
              <dd>{item.body}</dd>
            </div>
          ))}
        </dl>
      )}
      {children}
      {footer && <p className={styles.footer}>{footer}</p>}
    </section>
  )
}
