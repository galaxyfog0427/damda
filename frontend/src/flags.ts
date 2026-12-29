// 아직 없는 기능의 화면 조각을 켜고 끄는 곳.

/** 헤더의 "드롭" 메뉴와 첫 화면 위 드롭 띠. 드롭 기능이 생기면 켠다. */
export const SHOW_DROP: boolean = false

/** 운영에서 받기를 여는 날 true로 바꾼다. */
const OPEN_IN_PRODUCTION = false

/** "무료로 받기" 버튼. 개발 화면에서는 늘 켠다. */
export const RECEIVE_OPEN: boolean = import.meta.env.DEV || OPEN_IN_PRODUCTION
