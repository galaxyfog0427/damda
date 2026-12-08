import { Link, useLocation } from 'react-router'
import type { TemplateSummary } from '../api/templates'
import { scrollKeyOf, type DetailState } from '../navigation'
import styles from './TemplateCard.module.css'
import { Creator, Kind } from './TemplateMeta'
import Thumbnail from './Thumbnail'

// 카드 전체가 링크 하나다.
export default function TemplateCard({ template }: { template: TemplateSummary }) {
  const location = useLocation()
  const { id, title, thumbnailUrl, category, format, accessType, creator } = template
  const state: DetailState = {
    from: { search: location.search, scrollKey: scrollKeyOf(location) },
    preview: { thumbnailUrl, category },
  }

  return (
    <Link to={`/templates/${id}`} state={state} className={styles.card}>
      <div className={styles.media}>
        <Thumbnail id={id} url={thumbnailUrl} category={category} />
        {accessType === 'DROP_ONLY' && <span className={styles.drop}>드롭</span>}
      </div>
      <Kind category={category} format={format} />
      <h2 className={styles.title}>{title}</h2>
      <Creator creator={creator} />
    </Link>
  )
}
