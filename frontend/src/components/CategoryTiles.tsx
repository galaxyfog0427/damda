import { useState } from 'react'
import { CATEGORY_ICONS, LESS_ICON, MORE_ICON } from '../icons'
import { CATEGORIES, CATEGORY_SHORT_NAMES, type Category } from '../labels'
import Icon from './Icon'
import styles from './CategoryTiles.module.css'

const LIMIT = 8

interface Props {
  selected: Category | undefined
  onSelect: (category: Category | undefined) => void
}

export default function CategoryTiles({ selected, onSelect }: Props) {
  const [open, setOpen] = useState(false)
  const tiles = [undefined, ...CATEGORIES]
  // 8칸을 넘으면 7개 + "더보기/접기"
  const tooMany = tiles.length > LIMIT
  const shown = tooMany && !open ? tiles.slice(0, LIMIT - 1) : tiles

  return (
    <div role="group" aria-label="카테고리" className={`${styles.grid} ${tooMany ? styles.wrap : styles.fit}`}>
      {shown.map((category) => (
        <button
          key={category ?? 'ALL'}
          type="button"
          className={`${styles.tile} cat-${category ?? 'ALL'}`}
          aria-pressed={category === selected}
          onClick={() => onSelect(category)}
        >
          <span className={styles.face}>
            <Icon d={CATEGORY_ICONS[category ?? 'ALL']} size={34} />
          </span>
          <span>{category ? CATEGORY_SHORT_NAMES[category] : '전체'}</span>
        </button>
      ))}
      {tooMany && (
        <button type="button" className={`${styles.tile} ${styles.toggle}`} onClick={() => setOpen(!open)}>
          <span className={styles.face}>
            <Icon d={open ? LESS_ICON : MORE_ICON} size={34} />
          </span>
          <span>{open ? '접기' : '더보기'}</span>
        </button>
      )}
    </div>
  )
}
