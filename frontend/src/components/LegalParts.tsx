import type { ReactNode } from 'react'
import styles from './LegalParts.module.css'

// 메일 주소는 mailto 링크로 만든다.
export function Mail({ address }: { address: string }) {
  return <a href={`mailto:${address}`}>{address}</a>
}

// 문구에 적힌 바깥 사이트 주소의 링크. 보이는 글자(children)는 문구 그대로 두고, 이동할 주소(href)는 부르는 쪽이 넘긴다.
// 글자가 `www.kopico.go.kr`처럼 https://가 없는 곳은 href에만 https://를 붙여 넘긴다.
export function Ext({ href, children }: { href: string; children: ReactNode }) {
  return <a href={href}>{children}</a>
}

// 처리방침 맨 앞의 "한눈에 보기" 상자. 목차에는 들어가지 않는다.
export function Summary({ title, children }: { title: string; children: ReactNode }) {
  return (
    <section className={styles.summary}>
      <h2>{title}</h2>
      {children}
    </section>
  )
}

type Row = {
  // 행 제목(`th scope="row"`). 있는 표만 좁은 화면에서 카드로 바꾼다.
  label?: ReactNode
  cells: ReactNode[]
}

type Props = {
  // 머리 칸. 행 제목이 있으면 첫 칸은 행 제목 열의 머리다.
  head: ReactNode[]
  rows: Row[]
  // 열 너비: label = 16/42/42, labelThree = 13/29/29/29, split = 36/64, half = 50/50
  widths: 'label' | 'labelThree' | 'split' | 'half'
}

// 처리방침·이용약관의 표. 행 제목이 있는 표는 좁은 화면에서 열마다 카드 한 장(h3 + dl)으로 바뀐다.
// 안 보이는 쪽은 display: none이라 화면 낭독기가 같은 내용을 두 번 읽지 않는다.
export function LegalTable({ head, rows, widths }: Props) {
  const hasLabel = rows.some((row) => row.label !== undefined)
  const widthClass = { label: styles.wLabel, labelThree: styles.wLabelThree, split: styles.wSplit, half: styles.wHalf }[widths]

  const table = (
    <table className={`${styles.table} ${widthClass} ${hasLabel ? styles.tableWide : ''}`}>
      <thead>
        <tr>
          {head.map((cell, i) => (
            <th key={i} scope="col">
              {cell}
            </th>
          ))}
        </tr>
      </thead>
      <tbody>
        {rows.map((row, i) => (
          <tr key={i}>
            {row.label !== undefined && <th scope="row">{row.label}</th>}
            {row.cells.map((cell, j) => (
              <td key={j}>{cell}</td>
            ))}
          </tr>
        ))}
      </tbody>
    </table>
  )

  if (!hasLabel) return table

  return (
    <>
      {table}
      <div className={styles.cards}>
        {head.slice(1).map((title, col) => (
          <div key={col} className={styles.card}>
            <h3>{title}</h3>
            <dl>
              {rows.map((row, i) => (
                <div key={i}>
                  <dt>{row.label}</dt>
                  <dd>{row.cells[col]}</dd>
                </div>
              ))}
            </dl>
          </div>
        ))}
      </div>
    </>
  )
}
