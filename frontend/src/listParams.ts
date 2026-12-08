import { isCategory, isFormat, type Category, type Format } from './labels'

/** 목록 주소 `/?category=&format=&q=&page=`의 값. page는 화면 기준(1부터). */
export interface ListParams {
  category?: Category
  format?: Format
  q?: string
  page: number
}

/** 목록 영역(카테고리 타일부터)의 id. 주소 끝에 붙이면 그곳으로 스크롤한다. */
export const FIND_ID = 'find'

// 모르는 값은 없는 것으로 본다. page가 숫자가 아니거나 1보다 작으면 1쪽.
export function readListParams(search: URLSearchParams): ListParams {
  const category = search.get('category')
  const format = search.get('format')
  const page = search.get('page')
  return {
    category: isCategory(category) ? category : undefined,
    format: isFormat(format) ? format : undefined,
    q: search.get('q')?.trim() || undefined,
    page: page !== null && /^\d+$/.test(page) ? Math.max(1, Number(page)) : 1,
  }
}

export function listPath({ category, format, q, page }: ListParams): string {
  const search = new URLSearchParams()
  if (category) search.set('category', category)
  if (format) search.set('format', format)
  if (q) search.set('q', q)
  if (page > 1) search.set('page', String(page))
  const query = search.toString()
  return query ? `/?${query}` : '/'
}
