import { api } from './client'
import { unwrap } from './problem'

/** 파일로 받는 템플릿은 fileId를 보내고, 노션은 본문을 보내지 않는다. */
export const requestDownload = (id: number, fileId?: number) =>
  unwrap(() =>
    api.POST('/api/v1/templates/{id}/downloads', {
      params: { path: { id } },
      body: fileId === undefined ? undefined : { fileId },
    }),
  )
