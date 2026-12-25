import { useState } from 'react'
import { useSearchParams } from 'react-router'
import { parseKoreaTime } from '../../koreaDate'

// 2027. 1. 2. 판이 적용되는 때: 한국 시간 0시. 한국은 서머타임이 없어 +09:00으로 고정해도 같다.
export const EDITION_20270102_FROM = new Date('2027-01-02T00:00:00+09:00')

// 백엔드로 치면 서버 시계를 보고 분기하는 일인데, 여기서는 사용자 브라우저 시계를 본다.
// 개발 서버에서만 `?asof=2027-01-02`(한국 시각)로 "지금"을 바꿔 볼 수 있다. 운영 빌드는 이 값을 읽지 않는다.
export function useNow(): Date {
  const [params] = useSearchParams()
  const [now] = useState(() => new Date())
  if (import.meta.env.DEV) {
    const asof = params.get('asof')
    const parsed = asof === null ? null : parseKoreaTime(asof)
    if (parsed) return parsed
  }
  return now
}
