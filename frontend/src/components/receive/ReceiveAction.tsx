import { useRef, useState } from 'react'
import { requestDownload } from '../../api/downloads'
import { ApiProblem, SERVER_FAULT } from '../../api/problem'
import type { TemplateDetail } from '../../api/templates'
import { RECEIVE_OPEN } from '../../flags'
import { FORMAT_NAMES } from '../../labels'
import { nameOf, sizeText, type TemplateFile } from './files'
import styles from './Receive.module.css'
import ReceiveResult, { type Notice } from './ReceiveResult'

const SPINNER_DELAY = 200
const SPINNER_MINIMUM = 400

/** 버튼을 누를 수 없는 까닭. 겹치면 앞의 것 하나만 보여 준다. */
function closedReason({ accessType, deliveryType, files }: TemplateDetail): string | null {
  if (!RECEIVE_OPEN) return '받기는 곧 열려요'
  if (accessType === 'DROP_ONLY') return '드롭으로만 받을 수 있는 템플릿이에요.'
  if (deliveryType === 'FILE' && files.length === 0) return '아직 받을 수 없는 템플릿이에요.'
  return null
}

interface Props {
  template: TemplateDetail
  selected: TemplateFile | undefined
  picture: string | null
}

export default function ReceiveAction({ template, selected, picture }: Props) {
  const { id, format, deliveryType } = template
  const link = deliveryType === 'LINK'
  const file = link ? undefined : selected
  const closed = closedReason(template)

  const [notice, setNotice] = useState<Notice | null>(null)
  const [spinning, setSpinning] = useState(false)
  // 화면이 다시 그려지기 전에 또 눌러도 요청이 하나이도록 ref에 둔다.
  const busy = useRef(false)
  const [pending, setPending] = useState(false)

  // 고른 파일이 바뀌면 안내를 지운다.
  const [noticeFileId, setNoticeFileId] = useState(file?.id)
  if (noticeFileId !== file?.id) {
    setNoticeFileId(file?.id)
    setNotice(null)
  }

  /** 같은 안내가 이어지면 times만 늘린다. */
  const succeed = (next: { kind: 'file' } | { kind: 'link' | 'blocked'; url: string }) =>
    setNotice((before) => ({ ...next, times: before && before.kind !== 'fail' ? before.times + 1 : 0 }))

  async function receive() {
    if (busy.current) return
    busy.current = true
    setPending(true)

    let popup: Window | null = null
    let shownAt: number | null = null
    const timer = setTimeout(() => {
      shownAt = performance.now()
      setSpinning(true)
    }, SPINNER_DELAY)

    try {
      // 노션: 누른 그 순간(첫 await 전)에 빈 창을 먼저 연다. 응답을 기다린 뒤에 열면 브라우저가 팝업으로 막는다.
      // 여는 것이 예외를 던져도 finally에서 버튼이 풀리도록 try 안에 둔다.
      if (link) popup = window.open('', '_blank')
      if (popup) popup.opener = null

      const { url } = await requestDownload(id, file?.id)
      if (!link) {
        // 같은 창. 응답 머리글 때문에 화면은 그대로고 내려받기만 된다.
        window.location.assign(url)
        succeed({ kind: 'file' })
      } else if (popup) {
        // 기다리는 동안 사용자가 빈 창을 닫았으면 안내의 링크로 연다.
        if (!popup.closed) popup.location.replace(url)
        succeed({ kind: 'link', url })
      } else {
        succeed({ kind: 'blocked', url })
      }
    } catch (error) {
      popup?.close()
      // 예상하지 못한 예외도 안내 칸에 보이고, 원인은 콘솔에 남긴다.
      if (!(error instanceof ApiProblem)) console.error(error)
      setNotice({ kind: 'fail', problem: error instanceof ApiProblem ? error : new ApiProblem(SERVER_FAULT) })
    } finally {
      clearTimeout(timer)
      const rest = shownAt === null ? 0 : SPINNER_MINIMUM - (performance.now() - shownAt)
      if (rest > 0) await new Promise((resolve) => setTimeout(resolve, rest))
      setSpinning(false)
      setPending(false)
      busy.current = false
    }
  }

  return (
    <div className={styles.action}>
      {file && (
        <div className={styles.picked}>
          {picture && <img src={picture} alt="" width="84" height="44" />}
          <p>
            받을 파일 <b>{nameOf(file)}</b>
            <span>
              {FORMAT_NAMES[format]} · {sizeText(file.fileSize)}
            </span>
          </p>
        </div>
      )}
      <button
        type="button"
        className={styles.button}
        disabled={closed !== null}
        // disabled로 바꾸면 키보드 초점이 사라져서 받는 동안에는 aria-disabled만 둔다.
        aria-disabled={pending || undefined}
        onClick={() => void receive()}
      >
        {spinning && (
          <svg className={styles.spinner} width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.6" strokeLinecap="round" aria-hidden="true">
            <path d="M12 3a9 9 0 1 1-9 9" />
          </svg>
        )}
        무료로 받기
      </button>
      {closed !== null && <p className={styles.closed}>{closed}</p>}
      <ReceiveResult notice={notice} />
    </div>
  )
}
