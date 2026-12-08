import { useEffect, useState } from 'react'
import styles from './IntroBowl.module.css'

// 담기는 장면은 처음 한 번만 보여 준다(상세에서 돌아올 때는 이미 담겨 있다).
let played = false

// 로고 마크(고치지 않고 그대로)의 흰 그릇 위에 카테고리 6색 조각을 겹쳐 그린다.
// 좌표는 damda-mark.svg의 viewBox(100×100) 기준. 담기는 순서대로: 아래 줄 → 위 줄.
const PIECES = [
  { category: 'STUDY', x: 34, y: 55 },
  { category: 'CAREER', x: 45, y: 57 },
  { category: 'WORK', x: 56, y: 55 },
  { category: 'PLANNER', x: 34, y: 44 },
  { category: 'LIFE', x: 45, y: 46 },
  { category: 'PRESENTATION', x: 56, y: 44 },
]

export default function IntroBowl() {
  const [animate] = useState(() => !played)
  useEffect(() => {
    played = true
  }, [])

  return (
    <div className={animate ? `${styles.bowl} ${styles.animate}` : styles.bowl} aria-hidden="true">
      <img src="/brand/damda-mark.svg" alt="" />
      <svg viewBox="0 0 100 100">
        {PIECES.map(({ category, x, y }) => (
          <rect key={category} className={`${styles.piece} cat-${category}`} x={x} y={y} width="10" height="10" rx="2.5" />
        ))}
      </svg>
    </div>
  )
}
