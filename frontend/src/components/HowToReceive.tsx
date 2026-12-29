import { HOW_TO, type Format } from '../labels'
import styles from './HowToReceive.module.css'

export default function HowToReceive({ format }: { format: Format }) {
  // 서버가 계약에 없는 값을 주면 섹션을 숨긴다.
  if (!Object.hasOwn(HOW_TO, format)) return null
  const { lead, steps } = HOW_TO[format]

  return (
    <section className={styles.section}>
      <h2 className={styles.heading}>받는 방법</h2>
      <p className={styles.lead}>{lead}</p>
      <ol className={styles.steps}>
        {steps.map(({ title, body }, index) => (
          <li key={title} className={styles.step}>
            <div className={styles.marker} aria-hidden="true">
              <span className={styles.number}>{index + 1}</span>
              {index < steps.length - 1 && <span className={styles.line} />}
            </div>
            <strong className={styles.title}>{title}</strong>
            <p className={styles.body}>{body}</p>
          </li>
        ))}
      </ol>
    </section>
  )
}
