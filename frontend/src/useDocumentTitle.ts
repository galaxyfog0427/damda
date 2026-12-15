import { useEffect } from 'react'

// 탭 제목을 `<title> - damda`로 바꾸고, 화면을 떠나면 `damda`로 되돌린다(상세 화면과 같은 방식).
export function useDocumentTitle(title: string) {
  useEffect(() => {
    document.title = `${title} - damda`
    return () => {
      document.title = 'damda'
    }
  }, [title])
}
