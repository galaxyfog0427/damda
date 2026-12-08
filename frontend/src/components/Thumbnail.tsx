import { useState, ViewTransition } from 'react'
import type { TemplateSummary } from '../api/templates'
import styles from './Thumbnail.module.css'

interface Props {
  id: number
  url: string | null
  category: TemplateSummary['category']
}

// 1.91:1 썸네일. 주소가 없거나 불러오지 못하면 대체 모양을 그린다.
// 같은 id의 목록 썸네일과 상세 썸네일은 화면 전환 때 서로 이어진다.
export default function Thumbnail({ id, url, category }: Props) {
  const [failedUrl, setFailedUrl] = useState<string | null>(null)

  return (
    <ViewTransition name={`thumb-${id}`} default="none" share="thumb-morph">
      <div className={`${styles.frame} cat-${category}`}>
        {url !== null && url !== failedUrl ? (
          // 제목이 바로 옆에 있어서 alt는 비운다.
          <img className={styles.image} src={url} alt="" onError={() => setFailedUrl(url)} />
        ) : (
          <div className={styles.fallback}>
            <img src="/brand/damda-mark.svg" alt="" />
          </div>
        )}
      </div>
    </ViewTransition>
  )
}
