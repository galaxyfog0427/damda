import { delay } from 'msw'
import { createOpenApiHttp } from 'openapi-msw'
import type { ErrorResponse } from '../api/problem'
import type { paths } from '../api/schema'
import { templates } from './fixtures'

const http = createOpenApiHttp<paths>()

const PAGE_SIZE = 24
const PROBLEM = { 'Content-Type': 'application/problem+json' }

// 가짜 CSRF 쿠키. 가짜 응답에는 서버가 없어서 여기서 심는다.
const setToken = (value: string) => {
  document.cookie = `XSRF-TOKEN=${value}; path=/`
}
const RENEWED = 'mock-token-renewed'
const CSRF_MESSAGE = '요청이 만료됐어요. 다시 시도해 주세요.'

const problem = <Status extends number, Code extends ErrorResponse['code']>(
  id: string,
  status: Status,
  code: Code,
  detail: string,
) => ({ instance: `/api/v1/templates/${id}/downloads`, title: code, status, detail, code, traceId: 'mock-download-trace' })

// 본문 모양은 계약 타입으로 검사된다. 계약에 없는 동작은 지어내지 않는다.
export const handlers = [
  http.get('/api/v1/templates', async ({ query, response }) => {
    await delay(400) // 불러오는 중 화면 확인용
    const number = Number(query.get('page') ?? 0)
    const category = query.get('category')
    const format = query.get('format')
    const tone = query.get('tone')
    const q = query.get('q')?.toLowerCase()
    const found = templates.filter(
      (template) =>
        (category === null || template.category === category) &&
        (format === null || template.format === format) &&
        (tone === null || template.tone === tone) &&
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
    setToken('mock-token')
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

  // 번호별로 계약에 있는 실패를 낸다. 나머지 번호는 성공한다.
  http.post('/api/v1/templates/{id}/downloads', async ({ params, request, response }) => {
    const id = String(params.id)
    await delay(id === '16' ? 2000 : 100)

    switch (id) {
      case '5':
        return response(403).json(problem(id, 403, 'PRELAUNCH_LOCKED', '지금은 템플릿을 받을 수 없어요. 조금 뒤에 다시 시도해 주세요.'), { headers: PROBLEM })
      case '6':
        return response(404).json(problem(id, 404, 'TEMPLATE_NOT_FOUND', '템플릿을 찾을 수 없어요.'), { headers: PROBLEM })
      case '8':
        return response(409).json(problem(id, 409, 'TEMPLATE_NOT_DOWNLOADABLE', '아직 받을 수 없는 템플릿이에요.'), { headers: PROBLEM })
      case '10':
        return response(409).json(problem(id, 409, 'DROP_ONLY_TEMPLATE', '드롭으로만 받을 수 있는 템플릿이에요.'), { headers: PROBLEM })
      case '12':
        return response('default').json(problem(id, 500, 'INTERNAL_ERROR', '잠시 후 다시 시도해 주세요.'), { status: 500, headers: PROBLEM })
      case '13':
        // 새 토큰을 심고 거절한다. 다시 보낼 때 쿠키를 새로 읽어야 성공한다.
        if (request.headers.get('X-XSRF-TOKEN') !== RENEWED) {
          setToken(RENEWED)
          return response(403).json(problem(id, 403, 'CSRF_TOKEN_INVALID', CSRF_MESSAGE), { headers: PROBLEM })
        }
        break
      case '15':
        return response(403).json(problem(id, 403, 'CSRF_TOKEN_INVALID', CSRF_MESSAGE), { headers: PROBLEM })
      case '22':
        return response(404).json(problem(id, 404, 'TEMPLATE_FILE_NOT_FOUND', '고른 파일을 찾을 수 없어요. 새로 고침한 뒤 다시 골라 주세요.'), { headers: PROBLEM })
    }

    const link = templates.find((template) => String(template.id) === id)?.deliveryType === 'LINK'
    return response(200).json({
      deliveryType: link ? 'LINK' : 'FILE',
      // data: 주소는 화면을 바꾸지 않고 내려받기만 된다.
      url: link ? 'https://www.notion.so/' : 'data:application/octet-stream,mock',
      expiresAt: link ? null : new Date(Date.now() + 300_000).toISOString(),
      addedToLibrary: false,
    })
  }),
]
