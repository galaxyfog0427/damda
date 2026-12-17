import { useQuery } from '@tanstack/react-query'
import { templateListQuery } from './api/templates'
import { isSameKoreaDay } from './koreaDate'

// NEW 배지 규칙(#118): 거르지 않은 목록 첫 쪽에서 가장 새 템플릿과 한국 날짜가 같은 것,
// 앞에서부터 최대 7개. 다른 이용자가 템플릿을 올리는 기능(v2)이 생기면 "7일"로 바꾼다.
const MAX_NEW = 7

/** NEW를 붙일 템플릿 id. 목록을 아직 못 받았거나 실패하면 비어 있다. */
export function useNewTemplateIds(): ReadonlySet<number> {
  // 히어로와 같은 쿼리라서 요청이 늘지 않는다. 히어로와 함께 화면에 붙는 곳에서 부른다.
  const { data, error } = useQuery(templateListQuery({ page: 0 }))
  if (error || !data || data.content.length === 0) return new Set()

  // 서버가 최신순으로 준다.
  const newest = data.content[0].firstPublishedAt
  return new Set(
    data.content
      .filter((template) => isSameKoreaDay(template.firstPublishedAt, newest))
      .slice(0, MAX_NEW)
      .map((template) => template.id),
  )
}
