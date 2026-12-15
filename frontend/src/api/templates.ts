import { queryOptions } from '@tanstack/react-query'
import { api } from './client'
import { unwrap } from './problem'
import type { components, paths } from './schema'

export type TemplateSummary = components['schemas']['TemplateSummaryResponse']
export type TemplateDetail = components['schemas']['TemplateDetailResponse']
type ListQuery = NonNullable<paths['/api/v1/templates']['get']['parameters']['query']>

/** query의 page는 API 기준(0부터)이다. 거르기와 검색은 서버가 한다. */
export const templateListQuery = (query: ListQuery) =>
  queryOptions({
    queryKey: ['templates', 'list', query],
    queryFn: () => unwrap(() => api.GET('/api/v1/templates', { params: { query } })),
  })

export const templateDetailQuery = (id: number) =>
  queryOptions({
    queryKey: ['templates', 'detail', id],
    queryFn: () => unwrap(() => api.GET('/api/v1/templates/{id}', { params: { path: { id } } })),
  })
