import { FORMAT_ICONS } from '../icons'
import { FORMAT_NAMES, FORMATS, type Format } from '../labels'
import Icon from './Icon'
import styles from './FormatSwitch.module.css'

interface Props {
  selected: Format | undefined
  onSelect: (format: Format | undefined) => void
}

export default function FormatSwitch({ selected, onSelect }: Props) {
  return (
    <div role="group" aria-label="받는 형식" className={styles.switch}>
      {[undefined, ...FORMATS].map((format) => (
        <button
          key={format ?? 'ALL'}
          type="button"
          className={styles.option}
          aria-pressed={format === selected}
          onClick={() => onSelect(format)}
        >
          <Icon d={FORMAT_ICONS[format ?? 'ALL']} size={16} />
          {format ? FORMAT_NAMES[format] : '전체'}
        </button>
      ))}
    </div>
  )
}
