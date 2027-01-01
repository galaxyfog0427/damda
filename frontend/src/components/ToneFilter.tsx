import { TONE_NAMES, TONES } from '../labels'
import { PAINTS, type Tone } from './receive/files'
import styles from './ToneFilter.module.css'

const DOTS = ['BLUE', 'GREEN', 'RED'] as const

interface Props {
  selected: Tone | undefined
  onSelect: (tone: Tone | undefined) => void
}

export default function ToneFilter({ selected, onSelect }: Props) {
  return (
    <div role="group" aria-label="색 느낌" className={styles.row}>
      {[undefined, ...TONES].map((tone) => (
        <button
          key={tone ?? 'ALL'}
          type="button"
          className={styles.chip}
          aria-pressed={tone === selected}
          onClick={() => onSelect(tone)}
        >
          {tone && (
            // 지름 16px(흰 테두리 2px 포함) 셋을 5px씩 겹친다.
            <svg width="38" height="16" viewBox="0 0 38 16" stroke="#fff" strokeWidth="2" aria-hidden="true">
              {DOTS.map((color, index) => (
                <circle key={color} cx={8 + index * 11} cy="8" r="7" fill={PAINTS[tone][color]?.main} />
              ))}
            </svg>
          )}
          {tone ? TONE_NAMES[tone] : '모든 색'}
        </button>
      ))}
    </div>
  )
}
