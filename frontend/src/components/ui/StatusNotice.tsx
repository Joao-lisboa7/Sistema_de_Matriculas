import { AlertCircle, CheckCircle2, Info } from 'lucide-react'
import type { ReactNode } from 'react'
import styles from './StatusNotice.module.css'

type Tone = 'error' | 'success' | 'warning'

const icons = {
  error: AlertCircle,
  success: CheckCircle2,
  warning: Info,
}

export function StatusNotice({ tone, children }: { tone: Tone; children: ReactNode }) {
  const Icon = icons[tone]
  return (
    <p className={styles[tone]} role={tone === 'error' ? 'alert' : 'status'}>
      <Icon size={18} aria-hidden="true" />
      <span>{children}</span>
    </p>
  )
}
