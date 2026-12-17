import { Link } from 'react-router'
import type { TemplateSummary } from '../api/templates'
import { FORMAT_ICONS } from '../icons'
import { FORMAT_NAMES } from '../labels'
import { previewState } from '../navigation'
import CategoryName from './CategoryName'
import Icon from './Icon'
import styles from './TemplateCard.module.css'
import Thumbnail from './Thumbnail'

// 카드 전체가 링크 하나다.
interface Props {
  template: TemplateSummary
  isNew: boolean
  lazy: boolean
}

export default function TemplateCard({ template, isNew, lazy }: Props) {
  const { id, title, thumbnailUrl, category, format, accessType } = template

  return (
    <Link to={`/templates/${id}`} state={previewState(template)} className={styles.card}>
      <div className={styles.media}>
        <Thumbnail
          variant="card"
          lazy={lazy}
          transitionId={id}
          thumbnailUrl={thumbnailUrl}
          category={category}
          title={title}
        />
        <span className={`${styles.badge} ${styles.format}`}>
          <Icon d={FORMAT_ICONS[format]} size={14} />
          {FORMAT_NAMES[format]}
        </span>
        {accessType === 'DROP_ONLY' && <span className={`${styles.badge} ${styles.drop}`}>드롭</span>}
        {isNew && (
          // 오른쪽 위는 "드롭"이 있으면 비켜 준다.
          <span className={`${styles.new} ${accessType === 'DROP_ONLY' ? styles.newLeft : styles.newRight}`}>NEW</span>
        )}
      </div>
      <span className={styles.category}>
        <CategoryName category={category} />
      </span>
      <h3 className={styles.title}>{title}</h3>
    </Link>
  )
}
