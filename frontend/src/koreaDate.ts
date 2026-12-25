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

/** 한국 시각으로 쓴 "2026-12-25" 또는 "2026-12-25T00:00"을 시각으로 바꾼다. 모양이 다르면 null */
export function parseKoreaTime(value: string): Date | null {
  if (!/^\d{4}-\d{2}-\d{2}(T\d{2}:\d{2})?$/.test(value)) return null
  const date = new Date(`${value.includes('T') ? value : `${value}T00:00`}:00+09:00`)
  return Number.isNaN(date.getTime()) ? null : date
}
