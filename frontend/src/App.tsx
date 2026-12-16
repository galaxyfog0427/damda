import { ViewTransition } from 'react'
import { Link, Outlet, ScrollRestoration, useLocation, type Location } from 'react-router'
import styles from './App.module.css'
import DropStrip from './components/DropStrip'
import SiteHeader from './components/SiteHeader'
import { SHOW_DROP } from './flags'

// 스크롤 위치를 기억하는 키. 주소로 열었거나 목차 링크로 옮긴 자리는 key가 모두 'default'라서,
// 그대로 쓰면 서로 다른 화면이 위치를 나눠 쓴다. 그때는 주소로 구분한다.
function scrollKey({ key, pathname, search, hash }: Location) {
  return key === 'default' ? pathname + search + hash : key
}

// 모든 화면의 공통 틀(레이아웃 라우트): 머리글, 본문, 고지문.
export default function App() {
  const { pathname } = useLocation()

  return (
    <div className={styles.frame}>
      {SHOW_DROP && pathname === '/' && <DropStrip />}
      <SiteHeader />
      <main className={styles.main}>
        {/* 주소(path)가 바뀔 때만 옅게 바뀐다. 거르기·쪽 번호만 바뀌면 움직이지 않는다. */}
        <ViewTransition key={pathname} default="none" enter="page-fade" exit="page-fade">
          <div>
            <Outlet />
          </div>
        </ViewTransition>
      </main>
      <footer className={styles.footer}>
        <div className={`container ${styles.footerInner}`}>
          <nav aria-label="약관" className={styles.footerLinks}>
            <Link to="/privacy" className={styles.privacyLink}>
              개인정보 처리방침
            </Link>
            <Link to="/terms" className={styles.termsLink}>
              이용약관
            </Link>
          </nav>
          damda는 개인이 운영하는 사이트로 Notion Labs, Inc.와 관계없어요. Notion은 Notion Labs, Inc.의 상표예요.
        </div>
      </footer>
      <ScrollRestoration getKey={scrollKey} />
    </div>
  )
}
