import styles from './ChangeTable.module.css'

// 바뀌기 전과 후 표(이슈 #134 문구 8). "바뀔 예정" 상자와 "바뀐 기록"이 함께 쓴다.
// 처리방침 11번이 "바뀌는 곳을 바뀌기 전과 후로 나란히" 보여 준다고 약속해서, 좁은 화면(1039px 이하)에서도
// LegalTable처럼 열마다 카드를 만들지 않고 "바뀐 곳" 한 줄마다 카드 한 장(그 안에 전·후를 위아래로)으로 바꾼다.
// 안 보이는 쪽은 display: none이라 화면 낭독기가 같은 내용을 두 번 읽지 않는다.
const BEFORE = '바뀌기 전 (2026. 12. 16. 판)'
const AFTER = '바뀐 뒤 (2026. 12. 25. 판)'

const rows = [
  {
    label: '한눈에 보기',
    before: '광고·분석용 쿠키나 방문자를 따라다니는 도구를 쓰지 않아요.',
    after: '보안용 쿠키 하나만 쓰고, 광고·분석용 쿠키나 방문자를 따라다니는 도구는 쓰지 않아요.',
  },
  {
    label: '6. 쿠키',
    before:
      '화면을 쓰는 동안 쿠키를 만들지 않아요. 로그인이 필요한 주소를 직접 열거나 특정 요청을 보내면 세션 쿠키(JSESSIONID)가 생길 수 있어요(서버 쪽 기록은 30분 동안 쓰이지 않으면 지워져요). 쿠키를 막아도 damda를 쓰는 데 지장이 없어요.',
    after:
      '화면이 서버에서 정보를 처음 받아 올 때 보안용 쿠키(XSRF-TOKEN)가 생겨요. 무작위 값 하나만 들어 있고, 서버는 이 값을 저장하거나 기록하지 않아요. 세션 쿠키(JSESSIONID)는 더 생기지 않아요. 쿠키를 막아도 둘러보기에는 지장이 없지만, 템플릿 받기처럼 요청을 보내는 기능은 쓸 수 없어요. 브라우저별로 막는 방법을 더했어요.',
  },
  {
    label: '11. 변경',
    before: '적용하기 전에 이 페이지에 알려요. 처리하는 항목이나 목적이 바뀌는 큰 변경은 바뀌기 전과 후를 비교한 표도 함께 보여 드려요.',
    after:
      '적용하기 전에 이 페이지 맨 위에 알리고, 바뀌는 곳을 바뀌기 전과 후로 나란히 보여 드려요. 항목·목적이 늘거나 바뀌는 변경, 보관 기간이 늘어나는 변경, 맡기거나 넘기는 곳이 새로 생기는 변경은 7일 전부터 알려요.',
  },
  { label: '시행일', before: '2026. 12. 16.', after: '2026. 12. 25.' },
]

export default function ChangeTable() {
  return (
    <>
      <table className={styles.table}>
        <thead>
          <tr>
            <th scope="col">바뀐 곳</th>
            <th scope="col">{BEFORE}</th>
            <th scope="col">{AFTER}</th>
          </tr>
        </thead>
        <tbody>
          {rows.map((row) => (
            <tr key={row.label}>
              <th scope="row">{row.label}</th>
              <td>{row.before}</td>
              <td>{row.after}</td>
            </tr>
          ))}
        </tbody>
      </table>

      <div className={styles.cards}>
        {rows.map((row) => (
          <div key={row.label} className={styles.card}>
            <h3>{row.label}</h3>
            <dl>
              <div>
                <dt>{BEFORE}</dt>
                <dd>{row.before}</dd>
              </div>
              <div>
                <dt>{AFTER}</dt>
                <dd>{row.after}</dd>
              </div>
            </dl>
          </div>
        ))}
      </div>
    </>
  )
}
