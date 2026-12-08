import styles from './Brand.module.css'

export function Brand({ inverse = false }: { inverse?: boolean }) {
  return (
    <div className={`${styles.brand} ${inverse ? styles.inverse : ''}`}>
      <svg className={styles.mark} viewBox="0 0 40 40" aria-hidden="true">
        <rect x="1" y="1" width="38" height="38" rx="6" fill="none" stroke="currentColor" />
        <text x="20" y="25" textAnchor="middle">SM</text>
      </svg>
      <span>Sistema de Matrículas</span>
    </div>
  )
}
