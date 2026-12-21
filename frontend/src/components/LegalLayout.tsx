import { useEffect, useRef, useState, type ReactNode } from 'react'
import styles from './LegalLayout.module.css'
import { useDocumentTitle } from '../useDocumentTitle'

export type LegalSection = {
  id: string
  // 목차 글자이자 `h2` 글자다. 한 곳에서만 쓰니 서로 어긋나지 않는다.
  title: string
  body: ReactNode
}

type Props = {
  title: string
  effectiveDate: string
  // 날짜 줄을 "시행일 …" 대신 다른 글자로 쓸 때(이전 판의 "적용 기간 …")
  dateText?: string
  intro: ReactNode
  // 머리 바로 뒤, 한눈에 보기 앞의 알림(처리방침의 "바뀔 예정" 상자, 이전 판 안내)
  notice?: ReactNode
  // 목차에 들어가지 않는 맨 앞 상자(처리방침의 "한눈에 보기")
  summary?: ReactNode
  sections: LegalSection[]
  // 본문 항목 뒤의 "바뀐 기록"
  history?: ReactNode
}

// 처리방침·이용약관이 함께 쓰는 틀. 넓은 화면은 왼쪽에 따라오는 목차, 좁은 화면은 접힌 "목차" 버튼.
// "바뀔 예정" 상자(notice)는 머리와 summary 사이에, "바뀐 기록"(history)은 sections 뒤에 들어간다.
export default function LegalLayout({ title, effectiveDate, dateText, intro, notice, summary, sections, history }: Props) {
  useDocumentTitle(title)
  const activeId = useActiveSection(sections.map((section) => section.id))

  return (
    <div className={styles.page}>
      <aside className={styles.side}>
        <nav aria-label="목차" className={styles.sideNav}>
          <div className={styles.sideTitle}>목차</div>
          <TocLinks sections={sections} activeId={activeId} linkClass={styles.sideLink} />
        </nav>
      </aside>

      <div className={styles.content}>
        <header className={styles.head}>
          <h1>{title}</h1>
          <p className={styles.date}>{dateText ?? `시행일 ${effectiveDate}`}</p>
          <p className={styles.intro}>{intro}</p>
        </header>

        {notice}

        {summary}

        <MobileToc sections={sections} />

        {sections.map((section) => (
          <section key={section.id} id={section.id} className={styles.section}>
            <h2>{section.title}</h2>
            {section.body}
          </section>
        ))}

        {history}
      </div>
    </div>
  )
}

function TocLinks({
  sections,
  activeId,
  linkClass,
  onPick,
}: {
  sections: LegalSection[]
  activeId?: string
  linkClass: string
  onPick?: () => void
}) {
  return (
    <>
      {sections.map((section) => (
        <a
          key={section.id}
          href={`#${section.id}`}
          className={linkClass}
          aria-current={section.id === activeId ? 'location' : undefined}
          onClick={onPick}
        >
          {section.title}
        </a>
      ))}
    </>
  )
}

// 좁은 화면의 목차. 항목을 누르면 닫히고 그 자리로 간다.
// 닫는 일은 링크의 기본 동작(이동)보다 먼저 일어나서, 닫힌 뒤의 높이로 이동한다.
function MobileToc({ sections }: { sections: LegalSection[] }) {
  const ref = useRef<HTMLDetailsElement>(null)
  return (
    <details ref={ref} className={styles.mobileToc}>
      <summary>
        <span>목차</span>
        <svg
          width="20"
          height="20"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          strokeWidth="2"
          strokeLinecap="round"
          strokeLinejoin="round"
          aria-hidden="true"
        >
          <path d="M6 9l6 6 6-6" />
        </svg>
      </summary>
      <nav aria-label="목차" className={styles.mobileList}>
        <TocLinks
          sections={sections}
          linkClass={styles.mobileLink}
          onPick={() => {
            if (ref.current) ref.current.open = false
          }}
        />
      </nav>
    </details>
  )
}

// 지금 읽는 항목: 제목 줄(화면 위에서 120px)을 지난 마지막 항목. 맨 아래까지 내리면 마지막 항목.
function useActiveSection(ids: string[]) {
  const [activeId, setActiveId] = useState(ids[0])
  const key = ids.join(',')

  useEffect(() => {
    const list = key.split(',')
    let frame = 0

    const update = () => {
      frame = 0
      let current = list[0]
      for (const id of list) {
        const el = document.getElementById(id)
        if (el && el.getBoundingClientRect().top <= 120) current = id
      }
      const atBottom = window.innerHeight + window.scrollY >= document.documentElement.scrollHeight - 2
      if (atBottom) current = list[list.length - 1]
      setActiveId(current)
    }
    const schedule = () => {
      if (frame === 0) frame = requestAnimationFrame(update)
    }

    schedule()
    window.addEventListener('scroll', schedule, { passive: true })
    window.addEventListener('resize', schedule)
    return () => {
      window.removeEventListener('scroll', schedule)
      window.removeEventListener('resize', schedule)
      if (frame !== 0) cancelAnimationFrame(frame)
    }
  }, [key])

  return activeId
}
