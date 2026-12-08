import type { TemplateSummary } from '../api/templates'
import { CATEGORY_NAMES, FORMAT_NAMES } from '../labels'
import styles from './TemplateMeta.module.css'

/** 카테고리(색 점 + 이름)와 형식. */
export function Kind({ category, format }: Pick<TemplateSummary, 'category' | 'format'>) {
  return (
    <span className={styles.kind}>
      <span className={`${styles.category} cat-${category}`}>{CATEGORY_NAMES[category]}</span>
      <span className={styles.format}>{FORMAT_NAMES[format]}</span>
    </span>
  )
}

/** 제작자. 공식이면 마크와 "공식" 표시를 붙인다. */
export function Creator({ creator }: Pick<TemplateSummary, 'creator'>) {
  return (
    <span className={styles.creator}>
      {creator.official && <img src="/brand/damda-mark-16.svg" alt="" width="16" height="16" />}
      <span>{creator.name}</span>
      {creator.official && <span className={styles.official}>공식</span>}
    </span>
  )
}
