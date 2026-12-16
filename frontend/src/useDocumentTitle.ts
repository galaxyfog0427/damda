import { useEffect } from 'react'

// 첫 화면 제목의 원본은 index.html이다. 화면이 제목을 바꾸기 전, 처음 불러올 때 읽어 둔다.
const SITE_TITLE = document.title

// 탭 제목을 `<title> - damda`로 바꾸고, 화면을 떠나면 index.html의 제목으로 되돌린다.
// 제목을 아직 모르면(불러오는 중, 오류) 바꾸지 않는다.
export function useDocumentTitle(title: string | undefined) {
  useEffect(() => {
    if (title === undefined) return
    document.title = `${title} - damda`
    return () => {
      document.title = SITE_TITLE
    }
  }, [title])
}
