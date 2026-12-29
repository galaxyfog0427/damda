import { useEffect, useState } from 'react'

export interface ShownPicture {
  /** 다 받아서 보여 줄 수 있는 그림 */
  now: string | null
  /** 바로 전 그림. 새 그림이 겹쳐 나타나는 동안 밑에 둔다. */
  before: string | null
}

/** 새 그림을 다 받은 뒤에 바꿔서 빈 칸이 보이지 않는다. 못 받으면 보던 그림을 그대로 둔다. */
export function useShownPicture(url: string | null): ShownPicture {
  const [shown, setShown] = useState<ShownPicture>({ now: null, before: null })

  // 보여 줄 것이 없어지면 비운다. 다음 그림이 올 때 옛 그림이 잠깐 비치지 않는다.
  if (url === null && shown.now !== null) setShown({ now: null, before: null })

  useEffect(() => {
    if (url === null) return
    let stale = false
    const image = new Image()
    image.src = url
    image.decode().then(
      () => !stale && setShown((s) => (s.now === url ? s : { now: url, before: s.now })),
      () => {}, // 못 받으면 보던 그림을 그대로 둔다.
    )
    return () => {
      stale = true
    }
  }, [url])

  return shown
}
