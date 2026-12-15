import type { SubmitEvent } from 'react'
import { Link, useLocation, useNavigate, useSearchParams } from 'react-router'
import { SHOW_DROP } from '../flags'
import { SEARCH_ICON } from '../icons'
import { FIND_ID, listPath, readListParams } from '../listParams'
import Icon from './Icon'
import styles from './SiteHeader.module.css'

export default function SiteHeader() {
  const { pathname } = useLocation()
  const [searchParams] = useSearchParams()
  const navigate = useNavigate()
  const params = readListParams(searchParams)
  const q = pathname === '/' ? params.q : undefined

  // 검색은 첫 화면의 목록에 반영한다. 첫 화면에서는 고른 카테고리·형식을 유지한다.
  function search(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    const value = new FormData(event.currentTarget).get('q')
    const kept = pathname === '/' ? params : { page: 1 }
    const next = { ...kept, q: typeof value === 'string' ? value.trim() : undefined, page: 1 }
    void navigate(`${listPath(next)}#${FIND_ID}`)
  }

  return (
    <header className={styles.header}>
      <div className={`container ${styles.row}`}>
        <Link to="/" className={styles.logo}>
          <img src="/brand/damda-lockup-en.svg" alt="damda" width="128" height="30" />
        </Link>
        <nav className={styles.nav}>
          <Link to={`/#${FIND_ID}`}>템플릿 찾기</Link>
          {SHOW_DROP && <span>드롭</span>}
        </nav>
        <form role="search" className={styles.search} onSubmit={search}>
          <Icon d={SEARCH_ICON} size={16} />
          {/* key: 주소의 검색어가 바뀌면 입력칸도 그 값으로 다시 시작한다. */}
          <input
            key={q ?? ''}
            type="search"
            name="q"
            defaultValue={q}
            placeholder="템플릿 찾기 (예: 플래너)"
            aria-label="템플릿 찾기"
          />
        </form>
        {/* 계정 버튼(로그인 / 내 라이브러리)은 나중에 이 자리에 넣는다. */}
      </div>
    </header>
  )
}
