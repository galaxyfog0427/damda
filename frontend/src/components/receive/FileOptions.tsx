import type { TemplateDetail } from '../../api/templates'
import { choices, choose, ORIENTATION_NAMES, PAINTS, SIZE_HINTS, SIZE_NAMES, type TemplateFile } from './files'
import styles from './Receive.module.css'

function Shape({ w, h, paper }: { w: number; h: number; paper?: boolean }) {
  const x = (36 - w) / 2
  const y = (32 - h) / 2
  const f = 6
  return (
    <svg width="36" height="32" viewBox="0 0 36 32" fill="#fff" stroke="currentColor" strokeWidth="1.6" strokeLinejoin="round" aria-hidden="true">
      {paper ? (
        <path d={`M${x} ${y}h${w - f}l${f} ${f}v${h - f}h${-w}zM${x + w - f} ${y}v${f}h${f}`} />
      ) : (
        <rect x={x} y={y} width={w} height={h} rx="2.6" />
      )}
    </svg>
  )
}

const SHAPES = { RATIO_16_10: [32, 20], RATIO_4_3: [28, 21], A4: [29.7, 21], NONE: [0, 0] } as const

interface Props {
  files: TemplateFile[]
  tone: TemplateDetail['tone']
  /** 색마다 그림이 없어 큰 그림이 바뀌지 않는다 */
  onePicture: boolean
  selected: TemplateFile
  onSelect: (file: TemplateFile) => void
}

export default function FileOptions({ files, tone, onePicture, selected, onSelect }: Props) {
  const { orientations, sizes, colors } = choices(files)
  const first = files[0]
  const upright = selected.orientation === 'PORTRAIT'
  const set = (change: Parameters<typeof choose>[2]) => onSelect(choose(files, selected, change))
  if (orientations.length < 2 && sizes.length < 2 && colors.length < 2) return null

  return (
    <div className={styles.options}>
      {orientations.length > 1 && (
        <fieldset>
          <legend>
            방향 <b>{ORIENTATION_NAMES[selected.orientation]}</b>
          </legend>
          <div className={styles.two}>
            {orientations.map((value) => (
              <label key={value}>
                <input type="radio" name="orientation" checked={value === selected.orientation} onChange={() => set({ orientation: value })} />
                <span className={styles.opt}>
                  <Shape w={value === 'PORTRAIT' ? 20 : 30} h={value === 'PORTRAIT' ? 30 : 20} />
                  {ORIENTATION_NAMES[value]}
                </span>
              </label>
            ))}
          </div>
        </fieldset>
      )}
      {sizes.length > 1 && (
        <fieldset>
          <legend>
            크기 <b>{SIZE_NAMES[selected.pageSize]}</b>
          </legend>
          <div className={styles.three}>
            {sizes.map((value) => {
              const [a, b] = SHAPES[value]
              return (
                <label key={value}>
                  <input type="radio" name="pageSize" checked={value === selected.pageSize} onChange={() => set({ pageSize: value })} />
                  <span className={styles.opt}>
                    <Shape w={upright ? b : a} h={upright ? a : b} paper={value === 'A4'} />
                    {SIZE_NAMES[value]}
                  </span>
                </label>
              )
            })}
          </div>
          <p className={styles.hint} aria-live="polite">
            {SIZE_HINTS[selected.pageSize]}
          </p>
        </fieldset>
      )}
      {colors.length > 1 && (
        <fieldset>
          <legend>
            색 <b>{selected.colorName}</b>
          </legend>
          <div className={styles.swatches}>
            {colors.map((value) => {
              const paint = PAINTS[tone ?? 'DEEP'][value]
              return (
                <label key={value}>
                  <input type="radio" name="color" checked={value === selected.color} onChange={() => set({ color: value })} />
                  <span className={styles.swatch}>
                    <svg width="44" height="44" viewBox="0 0 44 44" fill="none" aria-hidden="true">
                      <circle cx="22" cy="22" r="21.5" fill={paint?.main} stroke="#000" strokeOpacity="0.1" />
                      <path className={styles.check} d="M15 22.5l5 5 9-11" stroke={paint?.on} strokeWidth="3" strokeLinecap="round" strokeLinejoin="round" />
                    </svg>
                    {files.find((f) => f.color === value)?.colorName}
                  </span>
                </label>
              )
            })}
          </div>
          {onePicture && <p className={styles.hint}>그림은 {first.colorName} 파일이에요. 받는 파일은 고른 색으로 나와요.</p>}
        </fieldset>
      )}
    </div>
  )
}
