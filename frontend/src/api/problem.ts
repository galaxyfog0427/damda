import type { components } from './schema'

export type ErrorResponse = components['schemas']['ErrorResponse']

const UNREACHABLE = '서버에 연결하지 못했어요.'
export const SERVER_FAULT = '서버에 문제가 생겼어요. 잠시 뒤 다시 시도해 주세요.'

/** 화면에 보여 줄 실패. message는 그대로 화면 문장이다. */
export class ApiProblem extends Error {
  readonly status?: number
  readonly code?: ErrorResponse['code']
  /** 일반 문장을 보여 주는 5xx에서만 담는다. */
  readonly traceId?: string

  constructor(message: string, info: { status?: number; code?: ErrorResponse['code']; traceId?: string } = {}) {
    super(message)
    this.status = info.status
    this.code = info.code
    this.traceId = info.traceId
  }
}

interface ApiResult<T> {
  data?: T
  error?: ErrorResponse
  response: Response
}

export async function unwrap<T>(call: () => Promise<ApiResult<T>>): Promise<T> {
  let result: ApiResult<T>
  try {
    result = await call()
  } catch {
    throw new ApiProblem(UNREACHABLE)
  }
  const { data, error, response } = result
  if (error !== undefined) {
    // 서버가 준 실패는 ProblemDetail(application/problem+json)이다.
    // 그 밖의 응답(예: Spring이 꺼져 Vite 프록시가 돌려준 502 text/plain)에는 detail이 없으므로
    // 상태 코드와 상관없이 "서버에 연결하지 못했어요."를 보여 준다.
    const isProblem = response.headers.get('content-type')?.includes('application/problem+json')
    if (!isProblem || typeof error.detail !== 'string') {
      throw new ApiProblem(UNREACHABLE)
    }
    const { status } = response
    // problem+json인 5xx(501 제외)는 일반 문장 + traceId, 나머지는 detail을 그대로 쓴다.
    if (status >= 500 && status !== 501) {
      throw new ApiProblem(SERVER_FAULT, { status, code: error.code, traceId: error.traceId })
    }
    throw new ApiProblem(error.detail, { status, code: error.code })
  }
  if (data === undefined) {
    throw new ApiProblem(UNREACHABLE)
  }
  return data
}
