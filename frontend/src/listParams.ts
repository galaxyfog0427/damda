import type { Tone } from './components/receive/files'
import { isCategory, isFormat, isTone, type Category, type Format } from './labels'

/** 목록 주소 `/?category=&format=&tone=&q=&page=`의 값. tone은 PDF에서만 쓴다. page는 화면 기준(1부터). */
export interface ListParams {
  category?: Category
  format?: Format
  tone?: Tone
  q?: string
  page: number
}

/** 목록 영역(카테고리 타일부터)의 id. 주소 끝에 붙이면 그곳으로 스크롤한다. */
export const FIND_ID = 'find'

// 모르는 값과 PDF가 아닌 형식의 tone은 없는 것으로 본다. page가 숫자가 아니거나 1보다 작으면 1쪽.
export function readListParams(search: URLSearchParams): ListParams {
  const category = search.get('category')
  const format = search.get('format')
  const tone = search.get('tone')
  const page = search.get('page')
  return {
    category: isCategory(category) ? category : undefined,
    format: isFormat(format) ? format : undefined,
    tone: format === 'PDF' && isTone(tone) ? tone : undefined,
    q: search.get('q')?.trim() || undefined,
    page: page !== null && /^\d+$/.test(page) ? Math.max(1, Number(page)) : 1,
  }
}

export function listPath({ category, format, tone, q, page }: ListParams): string {
  const search = new URLSearchParams()
  if (category) search.set('category', category)
  if (format) search.set('format', format)
  // 형식을 PDF에서 바꾸면 여기서 톤이 함께 풀린다.
  if (format === 'PDF' && tone) search.set('tone', tone)
  if (q) search.set('q', q)
  if (page > 1) search.set('page', String(page))
  const query = search.toString()
  return query ? `/?${query}` : '/'
}
