import type { ReactNode } from 'react'
import { Link } from 'react-router'
import LegalHistory from '../../components/LegalHistory'
import LegalLayout, { type LegalSection } from '../../components/LegalLayout'
import { Ext, LegalTable, Mail, Summary } from '../../components/LegalParts'
import { change20261225 } from './change2026-12-25'
import ChangeTable from './ChangeTable'

// 2026. 12. 25. 판. 문구의 원본은 이슈 #134의 "문구 1~4, 6"과 #105의 문구다.
// 이전 판(v2026-12-16.tsx)과 글을 함께 쓰지 않는다. 다음에 고칠 때는 이 파일을 복사해 새 판으로 두고 이 파일은 고정한다.
// (맨 앞의 "목차" 목록은 화면의 목차가 대신한다.)
const EFFECTIVE_DATE = '2026. 12. 25.'

const sectionsWith = (historyLink: ReactNode): LegalSection[] => [
  {
    id: 's1',
    title: '1. 처리하는 개인정보와 목적·근거·보관 기간',
    body: (
      <>
        <p>damda는 아래 두 가지 개인정보만 처리해요. 둘 다 「개인정보 보호법」이 정한 근거에 따라 정보주체의 동의 없이 처리하는 개인정보예요. 동의를 받아 처리하는 개인정보는 없어요.</p>
        <LegalTable
          widths="label"
          head={['구분', '접속 기록', '문의 메일']}
          rows={[
            {
              label: '처리 목적',
              cells: [
                '사이트 장애를 찾아 고치고, 비정상적인 접근(지나치게 많은 요청, 공격 시도)을 막기 위해',
                '문의와 개인정보 관련 요청에 답하기 위해',
              ],
            },
            {
              label: '처리 항목',
              cells: [
                'IP 주소, 접속 일시, 요청한 주소(물음표(?) 뒤는 남기지 않아요), 요청 방식, 응답 상태·크기·처리 시간, 브라우저 정보(User-Agent). 오류가 나면 오류 내용(요청한 주소 전체를 포함할 수 있어요)과 IP 주소',
                '보낸 사람의 메일 주소, 이름(메일에 적힌 경우), 메일 제목·내용·첨부 파일',
              ],
            },
            {
              label: '처리 근거',
              cells: [
                '「개인정보 보호법」 제15조제1항제6호(개인정보처리자의 정당한 이익)',
                '문의: 같은 법 제15조제1항제4호(계약을 체결하거나 이행하는 과정에서 정보주체의 요청에 따른 조치) / 개인정보 관련 요청: 같은 항 제2호(법령상 의무의 준수)',
              ],
            },
            {
              label: '보관 기간',
              cells: [
                '기록된 날부터 3개월(「통신비밀보호법」 제15조의2제2항, 같은 법 시행령 제41조제2항제2호). 서버가 하루 단위로 지워서 늦어도 95일 안에 지워져요',
                '받은 날부터 1년. 매주 정리해서 늦어도 1년 7일 안에 지워져요',
              ],
            },
          ]}
        />
        <ul>
          <li>접속 기록은 사이트에 접속하면 자동으로 남아요. 이름이나 연락처가 아니라 IP 주소로 남아요.</li>
          <li>문의 메일은 정보주체가 직접 보낸 메일만 처리해요.</li>
        </ul>
      </>
    ),
  },
  {
    id: 's2',
    title: '2. 개인정보의 파기',
    body: (
      <ul>
        <li>보관 기간이 지나거나 처리 목적을 이룬 개인정보는 지체 없이 지워요.</li>
        <li>접속 기록은 서버가 날마다 자동으로 지워요.</li>
        <li>문의 메일은 운영자가 매주 보관 기간이 지난 메일을 찾아 지우고, 휴지통에서도 지워요.</li>
        <li>전자 파일로 된 개인정보는 다시 볼 수 없게 지워요. 개인정보를 종이로 남기지 않아요.</li>
      </ul>
    ),
  },
  {
    id: 's3',
    title: '3. 개인정보 처리의 위탁',
    body: (
      <>
        <p>damda는 사이트를 운영하려고 아래 회사에 개인정보 처리 업무를 맡겨요.</p>
        <LegalTable
          widths="split"
          head={['맡는 곳(수탁자)', '맡기는 일']}
          rows={[{ cells: ['네이버클라우드 주식회사', '서버와 파일 저장소 운영(접속 기록 보관, 템플릿 썸네일 그림 전송)'] }]}
        />
        <ul>
          <li>나라 밖 회사에 맡기는 일은 4번에 따로 적었어요.</li>
          <li>맡는 곳이나 맡기는 일이 바뀌면 이 처리방침에 지체 없이 반영해요.</li>
        </ul>
      </>
    ),
  },
  {
    id: 's4',
    title: '4. 개인정보의 국외 이전',
    body: (
      <>
        <p>문의 메일은 나라 밖 회사 두 곳을 거쳐 운영자 메일함에 보관돼요.</p>
        <ul>
          <li>이전 근거: 「개인정보 보호법」 제28조의8제1항제3호(정보주체와의 계약 이행을 위한 국외 처리위탁·보관, 이 처리방침에 공개)</li>
        </ul>
        <LegalTable
          widths="label"
          head={['', 'Cloudflare', 'Google']}
          rows={[
            {
              label: '이전받는 자(연락처)',
              cells: [
                <>
                  Cloudflare, Inc. (<Mail address="privacyquestions@cloudflare.com" />)
                </>,
                <>
                  Google LLC (<Mail address="googlekrsupport@google.com" />)
                </>,
              ],
            },
            {
              label: '이전되는 나라',
              cells: [
                '미국 등 Cloudflare가 서버를 둔 나라. 메일을 처리하는 서버의 위치는 정해져 있지 않아요',
                <>
                  미국 등 Google 데이터 센터가 있는 나라(목록:{' '}
                  <Ext href="https://datacenters.google/locations/">https://datacenters.google/locations/</Ext>)
                </>,
              ],
            },
            {
              label: '이전 일시·방법',
              cells: ['damda 주소로 메일을 보낼 때, 네트워크로 전송', 'Cloudflare가 메일을 넘길 때, 네트워크로 전송'],
            },
            {
              label: '이전 항목',
              cells: [
                '보낸 사람과 받는 사람의 메일 주소, 제목, 메일 내용·첨부 파일',
                '메일 전체(보낸 사람의 메일 주소·이름, 제목, 내용, 첨부 파일)',
              ],
            },
            {
              label: '이용 목적',
              cells: [
                <>
                  damda 주소(<Mail address="privacy@damda.dev" />, <Mail address="support@damda.dev" />)로 온 메일을 받아 운영자 메일함으로
                  넘기기(처리위탁)
                </>,
                '운영자 메일함(Gmail)에 메일 보관(보관)',
              ],
            },
            {
              label: '보유·이용 기간',
              cells: [
                '메일 내용은 저장하지 않고 넘겨요. 전달 기록(보낸 사람·받는 사람·제목·처리 결과)은 31일 동안 남아요',
                '받은 날부터 1년',
              ],
            },
          ]}
        />
        <ul>
          <li>거부 방법과 효과: 국외 이전을 원하지 않으면 damda 주소로 메일을 보내지 않으면 돼요. 다만 지금은 메일 말고 문의를 받는 길이 없어서, 메일로 문의나 개인정보 관련 요청을 할 수 없게 돼요.</li>
        </ul>
      </>
    ),
  },
  {
    id: 's5',
    title: '5. 개인정보의 제3자 제공',
    body: (
      <p>damda는 개인정보를 제3자에게 제공하지 않아요. 다만 법률에 특별한 규정이 있어 따라야 하는 경우에는 그 법이 정한 범위에서만 제공해요.</p>
    ),
  },
  {
    id: 's6',
    title: '6. 쿠키(자동 수집 장치)',
    body: (
      <>
        <ul>
          <li>쿠키는 웹사이트가 브라우저에 저장해 두는 작은 정보예요. 브라우저는 그 사이트에 요청을 보낼 때마다 쿠키를 함께 보내요.</li>
          <li>damda는 보안용 쿠키 하나만 써요. 이 쿠키로 개인정보를 모으지는 않지만, 어떤 쿠키가 생기는지 알려 드리려고 아래에 적어요. 광고·분석용 쿠키나 방문자를 알아보는 쿠키는 쓰지 않아요.</li>
        </ul>
        <LegalTable
          widths="split"
          head={['구분', 'XSRF-TOKEN']}
          rows={[
            {
              label: '쓰는 목적',
              cells: [
                '다른 사이트가 방문자 몰래 damda에 요청을 보내게 하는 공격(CSRF)을 막아요. damda 화면은 템플릿 받기처럼 요청을 보낼 때 이 쿠키의 값을 요청에 한 번 더 적어 보내요. 다른 사이트는 이 값을 읽을 수 없어서 같은 요청을 만들지 못해요.',
              ],
            },
            {
              label: '생기는 때',
              cells: ['damda 화면이 서버에서 정보를 처음 받아 올 때(예: 템플릿 목록을 열 때)'],
            },
            {
              label: '담기는 것',
              cells: ['무작위로 만든 값 하나. 이름이나 연락처 같은 정보는 들어 있지 않고, damda 서버는 이 값을 저장하거나 기록하지 않아요.'],
            },
            {
              label: '남는 기간',
              cells: [
                '만료 날짜가 없는 쿠키라서 브라우저를 닫으면 지워져요. 다만 브라우저를 닫을 때 열려 있던 탭을 다시 여는 설정을 켜 두면, 브라우저를 다시 열 때 함께 돌아올 수 있어요.',
              ],
            },
          ]}
        />
        <ul>
          <li>
            쿠키를 원하지 않으면 브라우저 설정에서 막을 수 있어요. 메뉴 이름은 브라우저와 판에 따라 조금씩 달라요.
            <ul>
              <li>
                크롬(컴퓨터): 설정 &gt; 개인 정보 보호 및 보안 &gt; 사이트 설정 &gt; 추가 콘텐츠 설정 &gt; 기기 내 사이트 데이터 (
                <Ext href="https://support.google.com/chrome/answer/14114868?hl=ko">크롬 도움말</Ext>)
              </li>
              <li>
                사파리(아이폰): 설정 &gt; 앱 &gt; Safari &gt; 고급 &gt; 모든 쿠키 차단 (
                <Ext href="https://support.apple.com/ko-kr/105082">사파리 도움말</Ext>)
              </li>
              <li>다른 브라우저도 설정의 쿠키(사이트 데이터) 메뉴에서 막을 수 있어요.</li>
            </ul>
          </li>
          <li>쿠키를 막아도 템플릿을 둘러보는 데는 지장이 없어요. 다만 템플릿 받기처럼 damda에 요청을 보내는 기능은 이 쿠키가 있어야 동작해서, 쿠키를 막으면 그 기능을 쓸 수 없어요.</li>
        </ul>
      </>
    ),
  },
  {
    id: 's7',
    title: '7. 개인정보의 안전성 확보 조치',
    body: (
      <>
        <p>damda는 개인정보를 지키려고 이런 조치를 해요.</p>
        <ul>
          <li>접근 제한: 운영자 한 명만 서버와 기록에 접근해요. 서버 관리 접속은 허용된 기기에서만, 비밀번호가 아닌 열쇠 방식으로 받아요.</li>
          <li>암호화: 사이트와 주고받는 내용은 HTTPS로 암호화해요.</li>
          <li>최소 기록: 접속 기록에 주소의 물음표(?) 뒤와 이전 페이지 주소(Referer)를 남기지 않아요.</li>
          <li>자동 삭제: 보관 기간이 지난 접속 기록은 자동으로 지워요.</li>
          <li>보안 업데이트: 서버의 보안 업데이트를 자동으로 받고, 매주 점검해요.</li>
          <li>계정 보호: 운영에 쓰는 계정은 모두 2단계 인증을 써요.</li>
          <li>물리적 보호: 서버는 네이버클라우드 데이터 센터에 있어요.</li>
        </ul>
      </>
    ),
  },
  {
    id: 's8',
    title: '8. 정보주체의 권리와 행사 방법',
    body: (
      <ul>
        <li>정보주체는 언제든지 자신의 개인정보를 열람하거나, 고치거나 지우라고, 또는 처리를 멈추라고 요구할 수 있어요(「개인정보 보호법」 제35조~제37조).</li>
        <li>
          <Mail address="privacy@damda.dev" />로 메일을 보내 요구하면, 받은 날부터 10일 안에 조치 결과를 알려 드려요.
        </li>
        <li>접속 기록은 이름이 아니라 IP 주소로 남아서, 찾으려면 접속한 날짜·시간과 그때의 IP 주소를 함께 알려 주세요. 같은 IP 주소를 다른 사람과 함께 쓰는 경우처럼 다른 사람의 정보가 섞일 수 있으면 열람을 제한할 수 있어요(같은 법 제35조제4항).</li>
        <li>요구하는 사람이 본인이나 정당한 대리인인지 확인할 수 있어요. 대리인은 위임장을 함께 보내 주세요. 만 14세 미만 아동의 권리는 법정대리인이 행사할 수 있어요.</li>
        <li>다른 법령에서 수집 대상으로 정한 개인정보는 삭제를 요구할 수 없어요(같은 법 제36조제1항).</li>
      </ul>
    ),
  },
  {
    id: 's9',
    title: '9. 개인정보 보호책임자',
    body: (
      <>
        <ul>
          <li>성명: 박정현 (운영자)</li>
          <li>
            연락처: <Mail address="privacy@damda.dev" />
          </li>
        </ul>
        <p>개인정보와 관련한 문의, 불만, 피해 구제 요청은 위 연락처로 보내 주세요. 빠른 시일 내에 답해 드려요.</p>
      </>
    ),
  },
  {
    id: 's10',
    title: '10. 권익침해 구제 방법',
    body: (
      <>
        <p>개인정보 침해로 도움이 필요하면 아래 기관에 상담하거나 신고할 수 있어요.</p>
        <ul>
          <li>
            개인정보 분쟁조정위원회: (국번 없이) 1833-6972, <Ext href="https://www.kopico.go.kr">www.kopico.go.kr</Ext>
          </li>
          <li>
            개인정보침해 신고센터: (국번 없이) 118, <Ext href="https://privacy.kisa.or.kr">privacy.kisa.or.kr</Ext>
          </li>
          <li>
            경찰청: (국번 없이) 182, <Ext href="https://ecrm.police.go.kr">ecrm.police.go.kr</Ext>
          </li>
        </ul>
      </>
    ),
  },
  {
    id: 's11',
    title: '11. 개인정보 처리방침의 변경',
    body: (
      <ul>
        <li>이 개인정보 처리방침은 {EFFECTIVE_DATE}부터 적용돼요.</li>
        <li>바꿀 때는 적용하기 전에 이 페이지 맨 위에 알리고, 바뀌는 곳을 바뀌기 전과 후로 나란히 보여 드려요.</li>
        <li>처리하는 개인정보의 항목이나 목적이 늘거나 바뀌는 변경, 보관 기간이 늘어나는 변경, 개인정보를 맡기거나 넘기는 곳(나라 밖 포함)이 새로 생기는 변경은 적용하기 7일 전부터 알려요.</li>
        <li>
          이 페이지 아래 {historyLink}에서 바뀐 날짜와 내용을 보고, 이전 판을 적용 기간과 함께 볼 수 있어요.
        </li>
      </ul>
    ),
  },
]

type Props = {
  title: string
  dateText?: string
  notice?: ReactNode
  // 이전 판으로 보여 줄 때는 false. 11번의 '바뀐 기록' 링크는 지금 판의 기록으로 간다.
  showHistory: boolean
}

export default function Privacy20261225({ title, dateText, notice, showHistory }: Props) {
  const historyLink = showHistory ? (
    <a href="#history">'바뀐 기록'</a>
  ) : (
    <Link to="/privacy#history">'바뀐 기록'</Link>
  )

  return (
    <LegalLayout
      title={title}
      effectiveDate={EFFECTIVE_DATE}
      dateText={dateText}
      notice={notice}
      intro="damda(damda.dev)는 개인이 운영하는 템플릿 사이트예요. damda는 「개인정보 보호법」에 따라 방문자의 개인정보를 지키고 관련 문의를 빠르게 처리하려고 이 개인정보 처리방침을 정해 공개해요."
      summary={
        <Summary title="한눈에 보기">
          <ul>
            <li>이름이나 연락처를 묻지 않고, 회원 가입도 없어요.</li>
            <li>사이트에 접속하면 서버에 접속 기록(IP 주소 등)이 남고, 3개월이 지나면 저절로 지워져요.</li>
            <li>문의 메일을 보내면 그 메일을 받은 날부터 1년 동안 보관해요.</li>
            <li>보안용 쿠키 하나만 쓰고, 광고·분석용 쿠키나 방문자를 따라다니는 도구는 쓰지 않아요.</li>
          </ul>
        </Summary>
      }
      sections={sectionsWith(historyLink)}
      history={
        showHistory && (
          <LegalHistory
            title="바뀐 기록"
            entries={[
              {
                period: '2026. 12. 25. (지금 판)',
                body: (
                  <>
                    <p>
                      6번 쿠키 칸을 고쳤어요. damda가 다른 사이트의 몰래 요청(CSRF)을 막는 방식을 바꿔서, damda 화면을 열면 보안용 쿠키(XSRF-TOKEN)가 생기고, 일부 요청에서 생길 수 있던 세션 쿠키(JSESSIONID)와 서버 쪽 세션 기록은 더 생기지 않아요. 새로 모으는 개인정보는 없어요. 한눈에 보기의 쿠키 줄과 11번(바꿀 때 알리는 방법)도 함께 고쳤어요.
                    </p>
                    <ChangeTable {...change20261225} />
                  </>
                ),
              },
              {
                period: '2026. 12. 16. ~ 2026. 12. 24.',
                body: (
                  <p>
                    처음 만든 판이에요. <Link to="/privacy/2026-12-16">이전 판 보기</Link>
                  </p>
                ),
              },
            ]}
          />
        )
      }
    />
  )
}
