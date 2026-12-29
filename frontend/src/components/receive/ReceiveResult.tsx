import { useEffect, useRef } from 'react'
import type { ApiProblem } from '../../api/problem'
import styles from './Receive.module.css'

export type Notice =
  | { kind: 'file'; times: number }
  | { kind: 'link' | 'blocked'; url: string; times: number }
  | { kind: 'fail'; problem: ApiProblem }

function NotionLink({ url }: { url: string }) {
  return (
    <a href={url} target="_blank" rel="noreferrer">
      노션 페이지 열기
    </a>
  )
}

function Message({ notice }: { notice: Notice }) {
  switch (notice.kind) {
    case 'file':
      return (
        <>
          <strong>내려받기를 시작했어요.</strong>
          <p>시작되지 않으면 버튼을 한 번 더 누르면 돼요.</p>
        </>
      )
    case 'link':
      return (
        <>
          <strong>새 창에 노션 페이지를 열었어요.</strong>
          <p>
            오른쪽 위 "복제"를 누르면 내 노션에 담겨요. 창이 안 보이면 <NotionLink url={notice.url} />
          </p>
        </>
      )
    case 'blocked':
      return (
        <>
          <strong>새 창이 막혔어요.</strong>
          <p>
            여기서 바로 열 수 있어요. <NotionLink url={notice.url} />
          </p>
        </>
      )
    case 'fail':
      return (
        <>
          <strong>{notice.problem.message}</strong>
          {notice.problem.traceId && <p className={styles.trace}>{notice.problem.traceId}</p>}
        </>
      )
  }
}

/** 버튼 바로 아래의 안내 한 칸. 화면 낭독기가 읽도록 role="status"인 칸은 늘 둔다. */
export default function ReceiveResult({ notice }: { notice: Notice | null }) {
  const slot = useRef<HTMLDivElement>(null)

  useEffect(() => {
    if (!notice) return
    // 자리가 다 열린(220ms) 뒤에, 화면 밖이면 보일 만큼만 스크롤한다.
    const timer = setTimeout(() => slot.current?.scrollIntoView({ block: 'nearest' }), 240)
    return () => clearTimeout(timer)
  }, [notice])

  const failed = notice?.kind === 'fail'
  return (
    <div ref={slot} role="status" className={`${styles.slot} ${notice ? styles.open : ''}`}>
      <div>
        {notice && (
          <div className={`${styles.result} ${failed ? styles.fail : ''}`}>
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.4" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
              {failed ? (
                <>
                  <circle cx="12" cy="12" r="9.5" />
                  <path d="M12 7.5v5.5M12 16.5h.01" />
                </>
              ) : (
                // 다시 받으면 times가 늘어 체크만 다시 그려진다.
                <path key={notice.times} className={styles.draw} pathLength="1" d="M4 12.5l5 5L20 6.5" />
              )}
            </svg>
            <Message notice={notice} />
          </div>
        )}
      </div>
    </div>
  )
}
