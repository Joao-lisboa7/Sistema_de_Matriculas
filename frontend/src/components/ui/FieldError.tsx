import { AlertCircle } from 'lucide-react'
import type { ReactNode } from 'react'
import styles from './FieldError.module.css'

export function FieldError({ id, children }: { id?: string; children: ReactNode }) {
  return (
    <span className={styles.error} id={id}>
      <AlertCircle size={14} aria-hidden="true" />
      <span>{children}</span>
    </span>
  )
}
