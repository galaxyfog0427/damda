import styles from './ChangeTable.module.css'

export type Change = {
  beforeTitle: string
  afterTitle: string
  // 칸의 글이 배열이면 하나씩 줄을 나눠 보여 준다.
  rows: { label: string; before: string | string[]; after: string | string[] }[]
}

// 바뀌기 전과 후 표("바뀔 예정" 상자와 "바뀐 기록"이 함께 쓴다. 자료는 판마다 change<날짜>.ts에 둔다.
// 처리방침 11번이 "바뀌는 곳을 바뀌기 전과 후로 나란히" 보여 준다고 약속해서, 좁은 화면(1039px 이하)에서도
// LegalTable처럼 열마다 카드를 만들지 않고 "바뀐 곳" 한 줄마다 카드 한 장(그 안에 전·후를 위아래로)으로 바꾼다.
// 안 보이는 쪽은 display: none이라 화면 낭독기가 같은 내용을 두 번 읽지 않는다.
function Lines({ text }: { text: string | string[] }) {
  if (typeof text === 'string') return text
  return text.map((line) => (
    <span key={line} className={styles.line}>
      {line}
    </span>
  ))
}

export default function ChangeTable({ beforeTitle, afterTitle, rows }: Change) {
  return (
    <>
      <table className={styles.table}>
        <thead>
          <tr>
            <th scope="col">바뀐 곳</th>
            <th scope="col">{beforeTitle}</th>
            <th scope="col">{afterTitle}</th>
          </tr>
        </thead>
        <tbody>
          {rows.map((row) => (
            <tr key={row.label}>
              <th scope="row">{row.label}</th>
              <td><Lines text={row.before} /></td>
              <td><Lines text={row.after} /></td>
            </tr>
          ))}
        </tbody>
      </table>

      <div className={styles.cards}>
        {rows.map((row) => (
          <div key={row.label} className={styles.card}>
            <h3>{row.label}</h3>
            <dl>
              <div>
                <dt>{beforeTitle}</dt>
                <dd><Lines text={row.before} /></dd>
              </div>
              <div>
                <dt>{afterTitle}</dt>
                <dd><Lines text={row.after} /></dd>
              </div>
            </dl>
          </div>
        ))}
      </div>
    </>
  )
}
