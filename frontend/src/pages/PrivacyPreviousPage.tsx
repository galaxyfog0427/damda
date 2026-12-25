import { Link } from 'react-router'
import LegalNotice from '../components/LegalNotice'
import Privacy20261216 from './privacy/v2026-12-16'

// `/privacy/2026-12-16`: 2026. 12. 16. 판을 적용 기간과 함께 보여 준다.
export default function PrivacyPreviousPage() {
  return (
    <Privacy20261216
      title="개인정보 처리방침 (이전 판)"
      dateText="적용 기간 2026. 12. 16. ~ 2026. 12. 24."
      notice={
        <LegalNotice>
          이 판은 지금 적용되지 않아요. <Link to="/privacy">지금 적용되는 처리방침 보기</Link>
        </LegalNotice>
      }
    />
  )
}
