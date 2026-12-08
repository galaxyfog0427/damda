import { Link } from 'react-router'
import styles from './NotFound.module.css'

export default function NotFound({ message }: { message: string }) {
  return (
    <div className={`container ${styles.box}`}>
      <h1 className={styles.message}>{message}</h1>
      <Link to="/" className={styles.button}>
        목록으로
      </Link>
    </div>
  )
}
