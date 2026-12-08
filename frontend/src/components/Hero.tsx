import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router'
import { templateListQuery } from '../api/templates'
import { FIND_ID } from '../listParams'
import styles from './Hero.module.css'
import Thumbnail from './Thumbnail'

export default function Hero() {
  return (
    <section className={styles.hero}>
      <div className={`container ${styles.row}`}>
        <div className={styles.copy}>
          <p className={styles.eyebrow}>공부·취업·업무·생활에 바로 쓰는 템플릿</p>
          <h1 className={styles.title}>
            필요한 템플릿을
            <br />
            골라 담아 가세요
          </h1>
          <p className={styles.lead}>
            템플릿마다 바로 쓸 수 있는 형식으로 만들어 두었어요. 열어 보고 마음에 들면 그대로 가져가세요.
          </p>
          <Link to={`/#${FIND_ID}`} className={styles.button}>
            템플릿 둘러보기
          </Link>
        </div>
        <Collage />
      </div>
    </section>
  )
}

// 거르지 않은 목록 첫 쪽의 앞 3개. 가장 새 것이 맨 앞(아래쪽)에 온다.
function Collage() {
  const { data, error } = useQuery(templateListQuery({ page: 0 }))
  const newest = data?.content.slice(0, 3) ?? []

  if (error) {
    return (
      <p className={styles.collage} role="alert">
        {error.message}
      </p>
    )
  }
  // 불러오는 중에는 자리만 둔다(아래 내용이 밀리지 않게).
  if (data && newest.length === 0) return null

  const label = (
    <>
      <div className={styles.label}>
        <span className={styles.new}>NEW</span>새로 담은 템플릿
      </div>
      <div className={styles.stack} aria-hidden="true">
        {/* 뒤에 놓을 것부터 그린다. */}
        {newest
          .map((template, index) => (
            <div key={template.id} className={`${styles.sheet} ${styles[`sheet${index}`]}`}>
              <Thumbnail
                variant="hero"
                thumbnailUrl={template.thumbnailUrl}
                category={template.category}
                title={template.title}
              />
            </div>
          ))
          .reverse()}
      </div>
    </>
  )

  return newest.length > 0 ? (
    <Link to={`/templates/${newest[0].id}`} className={styles.collage} aria-label="새로 담은 템플릿 보기">
      {label}
    </Link>
  ) : (
    <div className={styles.collage}>{label}</div>
  )
}
