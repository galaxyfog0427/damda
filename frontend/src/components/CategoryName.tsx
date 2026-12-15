import { CATEGORY_NAMES, type Category } from '../labels'
import styles from './CategoryName.module.css'

/** 색 점 + 카테고리 이름 */
export default function CategoryName({ category }: { category: Category }) {
  return <span className={`${styles.name} cat-${category}`}>{CATEGORY_NAMES[category]}</span>
}
