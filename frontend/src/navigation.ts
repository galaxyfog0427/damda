import type { TemplateSummary } from './api/templates'
import { isCategory } from './labels'

// 카드를 눌러 상세로 갈 때 브라우저 방문 기록에 함께 넣는 값(history state).
// 상세를 불러오는 동안 같은 그림을 먼저 보여 줘서 썸네일이 이어지게 한다.
export type Preview = Pick<TemplateSummary, 'thumbnailUrl' | 'category' | 'title'>

export const previewState = ({ thumbnailUrl, category, title }: Preview) => ({
  preview: { thumbnailUrl, category, title },
})

/** 방문 기록의 값은 타입이 없으므로 하나씩 확인한다. */
export function readPreview(state: unknown): Preview | null {
  if (!isObject(state) || !isObject(state.preview)) return null
  const { thumbnailUrl, category, title } = state.preview
  if (thumbnailUrl !== null && typeof thumbnailUrl !== 'string') return null
  if (!isCategory(category) || typeof title !== 'string') return null
  return { thumbnailUrl, category, title }
}

function isObject(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null
}
