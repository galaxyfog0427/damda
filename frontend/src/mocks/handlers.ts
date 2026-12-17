import { delay } from 'msw'
import { createOpenApiHttp } from 'openapi-msw'
import type { paths } from '../api/schema'
import { templates } from './fixtures'

const http = createOpenApiHttp<paths>()

const PAGE_SIZE = 20
const PROBLEM = { 'Content-Type': 'application/problem+json' }

// 본문 모양은 계약 타입으로 검사된다. 계약에 없는 동작은 지어내지 않는다.
export const handlers = [
  http.get('/api/v1/templates', async ({ query, response }) => {
    await delay(400) // 불러오는 중 화면 확인용
    const number = Number(query.get('page') ?? 0)
    const category = query.get('category')
    const format = query.get('format')
    const q = query.get('q')?.toLowerCase()
    const found = templates.filter(
      (template) =>
        (category === null || template.category === category) &&
        (format === null || template.format === format) &&
        (q === undefined || template.title.toLowerCase().includes(q)),
    )
    const content = found
      .slice(number * PAGE_SIZE, (number + 1) * PAGE_SIZE)
      .map(({ id, title, format, category, accessType, downloadCount, thumbnailUrl, creator, firstPublishedAt }) => ({
        id,
        title,
        format,
        category,
        accessType,
        downloadCount,
        thumbnailUrl,
        creator,
        firstPublishedAt,
      }))
    return response(200).json({
      content,
      page: {
        number,
        size: PAGE_SIZE,
        totalElements: found.length,
        totalPages: Math.ceil(found.length / PAGE_SIZE),
      },
    })
  }),

  http.get('/api/v1/templates/{id}', async ({ params, response }) => {
    await delay(400)
    const instance = `/api/v1/templates/${params.id}`
    // 500 화면 확인용: /templates/500
    if (params.id === '500') {
      return response('default').json(
        {
          instance,
          title: 'Internal Server Error',
          status: 500,
          detail: '잠시 후 다시 시도해 주세요.',
          code: 'INTERNAL_ERROR',
          traceId: 'mock0123456789abcdef',
        },
        { status: 500, headers: PROBLEM },
      )
    }
    const template = templates.find(({ id }) => String(id) === params.id)
    if (!template) {
      return response('default').json(
        {
          instance,
          title: 'Not Found',
          status: 404,
          detail: '템플릿을 찾을 수 없어요.',
          code: 'TEMPLATE_NOT_FOUND',
          traceId: 'mockfedcba9876543210',
        },
        { status: 404, headers: PROBLEM },
      )
    }
    return response(200).json(template)
  }),
]
