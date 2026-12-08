import type { Papel } from '../../types/auth'
import styles from './RoleHome.module.css'

const areaNames: Record<Papel, string> = {
  ALUNO: 'Área do aluno',
  PROFESSOR: 'Área do professor',
  SECRETARIA: 'Área da secretaria',
}

const introductions: Record<Papel, string> = {
  ALUNO: 'Consulte as ofertas do semestre e acompanhe suas matrículas.',
  PROFESSOR: 'Acesse suas disciplinas e acompanhe as turmas.',
  SECRETARIA: 'Gerencie os cadastros e a organização acadêmica.',
}

export function RoleHome({ papel }: { papel: Papel }) {
  return (
    <main className={styles.page}>
      <section className={styles.content}>
        <p className={styles.kicker}>SISTEMA DE MATRÍCULAS</p>
        <h1>{areaNames[papel]}</h1>
        <p className={styles.intro}>{introductions[papel]}</p>
      </section>
    </main>
  )
}
