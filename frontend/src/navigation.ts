import type { Location } from 'react-router'
import type { TemplateSummary } from './api/templates'
import { CATEGORY_NAMES } from './labels'

// 화면을 옮길 때 브라우저 방문 기록에 함께 넣는 값(history state).

/** 카드를 눌러 상세로 갈 때. */
export interface DetailState {
  /** 돌아갈 목록의 주소(?page=2)와 스크롤 위치 이름 */
  from: { search: string; scrollKey: string }
  /** 상세를 불러오는 동안 같은 그림을 먼저 보여 줘서 썸네일이 이어지게 한다. */
  preview: Pick<TemplateSummary, 'thumbnailUrl' | 'category'>
}

/** "목록으로"를 눌러 돌아올 때. */
export interface ListState {
  scrollKey: string
}

/** 방문 기록의 값은 타입이 없으므로 하나씩 확인한다. */
export function readDetailState(state: unknown): DetailState | null {
  if (!isObject(state) || !isObject(state.from) || !isObject(state.preview)) return null
  const { search, scrollKey } = state.from
  const { thumbnailUrl, category } = state.preview
  if (typeof search !== 'string' || typeof scrollKey !== 'string') return null
  if (thumbnailUrl !== null && typeof thumbnailUrl !== 'string') return null
  if (!isCategory(category)) return null
  return { from: { search, scrollKey }, preview: { thumbnailUrl, category } }
}

function isCategory(value: unknown): value is TemplateSummary['category'] {
  return typeof value === 'string' && Object.hasOwn(CATEGORY_NAMES, value)
}

export function scrollKeyOf(location: Location): string {
  const { state } = location
  return isObject(state) && typeof state.scrollKey === 'string' ? state.scrollKey : location.key
}

function isObject(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null
}
