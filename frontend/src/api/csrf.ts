// 상태를 바꾸는 요청에 CSRF 토큰을 붙인다 (ADR-0007 3-2).

/** 토큰은 바뀔 수 있어서 보낼 때마다 쿠키에서 새로 읽는다. */
function readToken(): string | null {
  const cookie = document.cookie.split('; ').find((c) => c.startsWith('XSRF-TOKEN='))
  return cookie === undefined ? null : decodeURIComponent(cookie.slice('XSRF-TOKEN='.length))
}

function send(request: Request): Promise<Response> {
  const token = readToken()
  if (token !== null) request.headers.set('X-XSRF-TOKEN', token)
  return fetch(request)
}

async function isTokenRejected(response: Response): Promise<boolean> {
  if (response.status !== 403) return false
  // 본문은 부르는 쪽도 읽어야 해서 복사본을 읽는다.
  const body: unknown = await response
    .clone()
    .json()
    .catch(() => null)
  return typeof body === 'object' && body !== null && 'code' in body && body.code === 'CSRF_TOKEN_INVALID'
}

/** CSRF_TOKEN_INVALID면 한 번만 다시 보낸다. 두 번째 응답은 무엇이든 그대로 돌려준다. */
export async function csrfFetch(request: Request): Promise<Response> {
  if (request.method === 'GET' || request.method === 'HEAD') return fetch(request)
  // 본문은 한 번만 읽을 수 있어서 보내기 전에 복사해 둔다.
  const again = request.clone()
  const response = await send(request)
  return (await isTokenRejected(response)) ? send(again) : response
}
