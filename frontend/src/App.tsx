import { ViewTransition } from 'react'
import { Link, Outlet, ScrollRestoration, useLocation } from 'react-router'
import styles from './App.module.css'
import { scrollKeyOf } from './navigation'

// 모든 화면의 공통 틀: 머리글, 본문, 고지문.
export default function App() {
  const { pathname } = useLocation()

  return (
    <div className={styles.frame}>
      <header className={styles.header}>
        <div className="container">
          <Link to="/" className={styles.logo}>
            <img src="/brand/damda-lockup-en.svg" alt="damda" width="137" height="32" />
          </Link>
        </div>
      </header>
      <main className={`container ${styles.main}`}>
        {/* 주소(path)가 바뀔 때만 옅게 바뀐다. 쪽 번호(?page)만 바뀌면 움직이지 않는다. */}
        <ViewTransition key={pathname} default="none" enter="page-fade" exit="page-fade">
          <div>
            <Outlet />
          </div>
        </ViewTransition>
      </main>
      <footer className={styles.footer}>
        <p className="container">
          damda는 개인이 운영하는 사이트로 Notion Labs, Inc.와 관계없어요. Notion은 Notion Labs, Inc.의 상표예요.
        </p>
      </footer>
      <ScrollRestoration getKey={scrollKeyOf} />
    </div>
  )
}
