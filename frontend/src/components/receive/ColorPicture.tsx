import styles from './Receive.module.css'
import type { ShownPicture } from './useShownPicture'

/** 썸네일 위에 고른 색의 그림을 겹친다. */
export default function ColorPicture({ shown }: { shown: ShownPicture }) {
  return (
    <>
      {shown.before && <img className={styles.layer} src={shown.before} alt="" />}
      {shown.now && <img key={shown.now} className={`${styles.layer} ${styles.fade}`} src={shown.now} alt="" />}
    </>
  )
}
