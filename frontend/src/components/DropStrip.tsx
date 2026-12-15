import styles from './DropStrip.module.css'

// 드롭 날짜·이름·수량은 아직 데이터가 없어서 넣지 않는다.
export default function DropStrip() {
  return (
    <div className={styles.strip}>
      <div className="container">
        <span className={styles.pill}>다음 드롭</span>
      </div>
    </div>
  )
}
