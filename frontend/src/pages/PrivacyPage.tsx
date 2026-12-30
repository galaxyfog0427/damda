import LegalNotice from '../components/LegalNotice'
import { change20270102 } from './privacy/change2027-01-02'
import ChangeTable from './privacy/ChangeTable'
import { EDITION_20270102_FROM, useNow } from './privacy/useNow'
import Privacy20261225 from './privacy/v2026-12-25'
import Privacy20270102 from './privacy/v2027-01-02'

export default function PrivacyPage() {
  const now = useNow()
  if (now >= EDITION_20270102_FROM) return <Privacy20270102 />

  return (
    <Privacy20261225
      title="개인정보 처리방침"
      showHistory
      notice={
        <LegalNotice
          title="바뀔 예정 · 2027. 1. 2.부터 적용"
          items={[
            {
              label: '바뀌는 곳',
              body: '한눈에 보기, 1. 처리하는 개인정보와 목적·근거·보관 기간, 2. 개인정보의 파기, 3. 개인정보 처리의 위탁, 7. 개인정보의 안전성 확보 조치, 8. 정보주체의 권리와 행사 방법',
            },
            {
              label: '바꾸는 이유',
              body: '로그인 없이 템플릿을 받는 기능을 준비하고 있어요. 이 기능을 열면, 같은 IP 주소에서 같은 템플릿을 여러 번 받아도 1시간에 한 번만 세려고 IP 주소를 알아볼 수 없게 바꾼 값을 새로 처리해요. 지나치게 많이 받는 것을 막으려고, 같은 방법으로 바꾼 값으로 10분 동안 받기를 요청한 횟수도 세요(이 내용은 2026. 12. 30.에 더했어요). 2027. 1. 2. 전에는 이 값들을 만들지 않아요. 템플릿 파일은 썸네일 그림처럼 네이버클라우드의 파일 저장소에서 바로 보내서, 맡기는 일에 함께 적었어요.',
            },
          ]}
          footer="2027. 1. 1.까지는 아래의 지금 처리방침이 적용돼요."
        >
          <ChangeTable {...change20270102} />
        </LegalNotice>
      }
    />
  )
}
