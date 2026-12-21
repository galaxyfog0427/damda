import { useState } from 'react'
import { useSearchParams } from 'react-router'
import LegalNotice from '../components/LegalNotice'
import { parseKoreaTime } from '../koreaDate'
import ChangeTable from './privacy/ChangeTable'
import Privacy20261216 from './privacy/v2026-12-16'
import Privacy20261225 from './privacy/v2026-12-25'

// 새 판이 적용되는 때: 한국 시간 2026. 12. 25. 0시. 한국은 서머타임이 없어 +09:00으로 고정해도 같다.
// 백엔드로 치면 서버 시계를 보고 분기하는 일인데, 여기서는 사용자 브라우저 시계를 본다.
const NEW_EDITION_FROM = new Date('2026-12-25T00:00:00+09:00')

// 개발 서버에서만 `?asof=2026-12-25`(한국 시각)로 "지금"을 바꿔 볼 수 있다. 운영 빌드는 이 값을 읽지 않는다.
function useNow(): Date {
  const [params] = useSearchParams()
  const [now] = useState(() => new Date())
  if (import.meta.env.DEV) {
    const asof = params.get('asof')
    const parsed = asof === null ? null : parseKoreaTime(asof)
    if (parsed) return parsed
  }
  return now
}

export default function PrivacyPage() {
  const now = useNow()
  if (now >= NEW_EDITION_FROM) return <Privacy20261225 />

  return (
    <Privacy20261216
      title="개인정보 처리방침"
      notice={
        <LegalNotice
          title="바뀔 예정 · 2026. 12. 25.부터 적용"
          items={[
            { label: '바뀌는 곳', body: '한눈에 보기의 쿠키 줄, 6. 쿠키(자동 수집 장치), 11. 개인정보 처리방침의 변경' },
            {
              label: '까닭',
              body: 'damda가 다른 사이트의 몰래 요청(CSRF)을 막는 방식을 바꿔요. 2026. 12. 25.부터 damda 화면을 열면 보안용 쿠키(XSRF-TOKEN)가 생기고, 지금 일부 요청에서 생길 수 있는 세션 쿠키(JSESSIONID)와 서버 쪽 세션 기록은 더 생기지 않아요. 새로 모으는 개인정보는 없어요.',
            },
          ]}
          footer="2026. 12. 24.까지는 아래의 지금 처리방침이 적용돼요."
        >
          <ChangeTable />
        </LegalNotice>
      }
    />
  )
}
