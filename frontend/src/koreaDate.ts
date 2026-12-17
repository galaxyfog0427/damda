// API의 시각(UTC ISO-8601)을 한국 날짜로 바꾼다.
const formatter = new Intl.DateTimeFormat('en-US', {
  timeZone: 'Asia/Seoul',
  year: 'numeric',
  month: 'numeric',
  day: 'numeric',
})

function koreaParts(date: Date) {
  const parts = formatter.formatToParts(date)
  const read = (type: 'year' | 'month' | 'day') => Number(parts.find((part) => part.type === type)?.value)
  return { year: read('year'), month: read('month'), day: read('day') }
}

/** 두 시각이 한국 날짜로 같은 날인지 */
export function isSameKoreaDay(a: string, b: string): boolean {
  const left = koreaParts(new Date(a))
  const right = koreaParts(new Date(b))
  return left.year === right.year && left.month === right.month && left.day === right.day
}

/** 한국 날짜로 "2026년 12월 17일" */
export function formatKoreaDate(value: string): string {
  const { year, month, day } = koreaParts(new Date(value))
  return `${year}년 ${month}월 ${day}일`
}
