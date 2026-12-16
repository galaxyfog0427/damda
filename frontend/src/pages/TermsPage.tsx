import { Link } from 'react-router'
import LegalLayout, { type LegalSection } from '../components/LegalLayout'
import { LegalTable, Mail } from '../components/LegalParts'

// 문구의 원본은 이 파일 한 곳이다. 이슈 #105 "문구 2. 이용약관"을 그대로 옮겼다.
const EFFECTIVE_DATE = '2026. 12. 16.'

const sections: LegalSection[] = [
  {
    id: 's1',
    title: '1. damda는 어떤 곳인가요',
    body: (
      <ul>
        <li>damda는 개인이 운영하는 템플릿 사이트예요. 노션 템플릿과 PPT 같은 파일 템플릿을 둘러보고 받아 갈 수 있어요.</li>
        <li>회원 가입 없이 쓸 수 있어요.</li>
        <li>지금은 damda를 쓰는 데 돈을 받지 않아요. 돈을 받는 기능이 생기면 미리 알리고 이 약관을 바꿔요.</li>
      </ul>
    ),
  },
  {
    id: 's2',
    title: '2. 템플릿 이용 조건',
    body: (
      <>
        <p>
          <strong>자유롭게 쓰고 고쳐도 돼요. 템플릿 자체를 팔거나 다른 곳에 다시 올리는 건 안 돼요.</strong>
        </p>
        <LegalTable
          widths="half"
          head={['돼요', '안 돼요']}
          rows={[
            { cells: ['개인·학교·회사 일에 쓰기', '템플릿 파일이나 복제 링크를 팔거나, 돈을 받는 묶음에 넣기'] },
            { cells: ['내용·색·구성을 내게 맞게 고치기', '다른 사이트·마켓·공유 폴더에 템플릿을 다시 올리기'] },
            {
              cells: [
                '템플릿으로 만든 결과물(채운 플래너, 만든 발표 자료)을 쓰고 나누기',
                '조금 고쳐서 내가 만든 템플릿처럼 나눠 주거나 팔기',
              ],
            },
            { cells: ['damda 페이지 링크를 나누기', null] },
          ]}
        />
        <ul>
          <li>템플릿은 운영자가 만들어 나누는 것이고, 운영자는 위 조건 안에서 템플릿을 쓸 수 있게 허락해요.</li>
          <li>노션 템플릿은 노션(Notion) 서비스에서 동작해서, 쓰려면 노션 계정이 필요하고 노션의 약관도 따라야 해요. damda는 Notion Labs, Inc.와 관계없어요. Notion은 Notion Labs, Inc.의 상표예요.</li>
        </ul>
      </>
    ),
  },
  {
    id: 's3',
    title: '3. 하지 말아 주세요',
    body: (
      <>
        <ul>
          <li>자동 프로그램으로 지나치게 많이 요청하거나, 사이트가 제대로 동작하지 못하게 하는 일</li>
          <li>다른 사람의 권리를 침해하거나 법을 어기는 일</li>
        </ul>
        <p>이를 어기면 damda를 쓰지 못하게 막을 수 있어요.</p>
      </>
    ),
  },
  {
    id: 's4',
    title: '4. 서비스의 변경과 중단',
    body: (
      <ul>
        <li>템플릿과 기능은 더해지거나 바뀌거나 빠질 수 있어요.</li>
        <li>점검이나 장애로 잠시 멈출 수 있어요.</li>
        <li>damda 운영을 끝낼 때는 적어도 30일 전에 사이트에 알려요.</li>
      </ul>
    ),
  },
  {
    id: 's5',
    title: '5. 책임의 한계',
    body: (
      <ul>
        <li>damda는 템플릿을 있는 그대로 제공해요. 템플릿이 모든 상황에 맞는다고 보장하지 않아요.</li>
        <li>운영자의 고의나 중대한 과실로 생긴 손해는 운영자가 책임져요. 그 밖에 템플릿을 쓰거나 쓰지 못해서 생긴 손해, 노션 같은 다른 회사 서비스의 장애나 변경으로 생긴 손해는 책임지지 않아요.</li>
      </ul>
    ),
  },
  {
    id: 's6',
    title: '6. 약관의 변경',
    body: (
      <ul>
        <li>약관을 바꿀 때는 적용하기 7일 전부터 사이트에 알려요. 이용자에게 불리하게 바뀌면 30일 전부터 알려요.</li>
        <li>바뀐 약관을 원하지 않으면 damda를 그만 쓰면 돼요.</li>
      </ul>
    ),
  },
  {
    id: 's7',
    title: '7. 운영자와 문의',
    body: (
      <ul>
        <li>
          운영자: <Link to="/privacy#s9">개인정보 처리방침 9번</Link>의 개인정보 보호책임자
        </li>
        <li>
          문의: <Mail address="support@damda.dev" />
        </li>
        <li>
          개인정보 관련 문의: <Mail address="privacy@damda.dev" />
        </li>
      </ul>
    ),
  },
  {
    id: 's8',
    title: '8. 준거법과 관할',
    body: <p>이 약관은 대한민국 법을 따라요. 분쟁이 생기면 민사소송법이 정한 관할 법원에서 해결해요.</p>,
  },
  {
    id: 's9',
    title: '부칙',
    body: <p>이 약관은 {EFFECTIVE_DATE}부터 적용돼요.</p>,
  },
]

export default function TermsPage() {
  return (
    <LegalLayout
      title="이용약관"
      effectiveDate={EFFECTIVE_DATE}
      intro="이 약관은 damda(damda.dev)를 쓰는 데 필요한 약속을 정해요. damda를 쓰면 이 약관에 동의한 것으로 봐요. 회원 가입이 생기면 가입할 때 따로 동의를 받아요."
      sections={sections}
    />
  )
}
