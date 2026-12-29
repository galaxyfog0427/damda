import styles from './Gallery.module.css'

export interface Picture {
  /** 썸네일이 없는 템플릿의 표지만 null이다. */
  url: string | null
  caption: string
}

interface Props {
  /** 첫째는 표지, 그다음이 안쪽 그림 */
  pictures: Picture[]
  current: number
  onSelect: (index: number) => void
}

/** 큰 그림 아래의 작은 그림 한 줄 */
export default function Gallery({ pictures, current, onSelect }: Props) {
  return (
    <div className={styles.gallery}>
      <ul>
        {/* key는 자리 번호다. 색을 바꾸면 버튼은 그대로 있고 그림만 바뀌어 초점이 남는다. */}
        {pictures.map(({ url, caption }, index) => (
          <li key={index}>
            <button type="button" aria-pressed={index === current} aria-label={`${caption} 보기`} onClick={() => onSelect(index)}>
              {url ? <img src={url} alt="" width="120" height="63" /> : <span className={styles.empty} />}
            </button>
          </li>
        ))}
      </ul>
      <p aria-live="polite">{pictures[current].caption}</p>
    </div>
  )
}
