import { useState, ViewTransition } from 'react'
import type { Preview } from '../navigation'
import styles from './Thumbnail.module.css'

interface Props extends Preview {
  variant: 'card' | 'related' | 'detail' | 'hero'
  /** 주면 같은 id의 썸네일끼리 화면 전환 때 이어진다. 한 화면에 같은 id가 둘이면 안 된다. */
  transitionId?: number
  /** 화면 아래쪽 카드의 그림. "같이 보면 좋은 템플릿"(related)은 늘 lazy다. */
  lazy?: boolean
}

// 1.91:1 썸네일. 주소가 없거나 불러오지 못하면 카테고리 색 바탕에 제목을 쓴다.
export default function Thumbnail({ thumbnailUrl, category, title, variant, transitionId, lazy = false }: Props) {
  const [failedUrl, setFailedUrl] = useState<string | null>(null)

  const picture =
    thumbnailUrl !== null && thumbnailUrl !== failedUrl ? (
      // 제목이 바로 옆에 있어서 alt는 비운다.
      <img
        className={`${styles.image} ${styles[variant]} cat-${category}`}
        // src보다 먼저 있어야 브라우저가 바로 받기 시작하지 않는다.
        loading={lazy || variant === 'related' ? 'lazy' : 'eager'}
        src={thumbnailUrl}
        alt=""
        onError={() => setFailedUrl(thumbnailUrl)}
      />
    ) : (
      <div className={`${styles.fallback} ${styles[variant]} cat-${category}`} aria-hidden="true">
        <span>{title}</span>
      </div>
    )

  if (transitionId === undefined) return picture
  return (
    <ViewTransition name={`thumb-${transitionId}`} default="none" share="thumb-morph">
      {picture}
    </ViewTransition>
  )
}
