import { queryOptions } from '@tanstack/react-query'
import { api } from './client'
import { unwrap } from './problem'
import type { components } from './schema'

export type TemplateSummary = components['schemas']['TemplateSummaryResponse']
export type TemplateDetail = components['schemas']['TemplateDetailResponse']

/** page는 API 기준(0부터)이다. */
export const templateListQuery = (page: number) =>
  queryOptions({
    queryKey: ['templates', 'list', page],
    queryFn: () => unwrap(() => api.GET('/api/v1/templates', { params: { query: { page } } })),
  })

export const templateDetailQuery = (id: number) =>
  queryOptions({
    queryKey: ['templates', 'detail', id],
    queryFn: () => unwrap(() => api.GET('/api/v1/templates/{id}', { params: { path: { id } } })),
  })
