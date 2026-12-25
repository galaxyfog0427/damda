import { Link, Navigate } from 'react-router'
import LegalNotice from '../components/LegalNotice'
import { EDITION_20270102_FROM, useNow } from './privacy/useNow'
import Privacy20261225 from './privacy/v2026-12-25'

// `/privacy/2026-12-25`: 2026. 12. 25. 판을 적용 기간과 함께 보여 준다.
// 새 판이 적용되기 전에는 아직 지금 판이라서 `/privacy`로 보낸다.
export default function PrivacyPrevious20261225Page() {
  const now = useNow()
  if (now < EDITION_20270102_FROM) return <Navigate to="/privacy" replace />

  return (
    <Privacy20261225
      title="개인정보 처리방침 (이전 판)"
      dateText="적용 기간 2026. 12. 25. ~ 2027. 1. 1."
      showHistory={false}
      notice={
        <LegalNotice>
          이 판은 지금 적용되지 않아요. <Link to="/privacy">지금 적용되는 처리방침 보기</Link>
        </LegalNotice>
      }
    />
  )
}
