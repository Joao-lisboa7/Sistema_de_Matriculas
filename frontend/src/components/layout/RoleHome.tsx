import type { Papel } from '../../types/auth'
import { Link } from 'react-router'
import styles from './RoleHome.module.css'

const areaNames: Record<Papel, string> = {
  ALUNO: 'Área do aluno',
  PROFESSOR: 'Área do professor',
  SECRETARIA: 'Área da secretaria',
}

export function RoleHome({ papel }: { papel: Papel }) {
  return (
    <main className={styles.page}>
      <section className={styles.content}>
        <span className={styles.kicker}>SISTEMA DE MATRÍCULAS</span>
        <h1>{areaNames[papel]}</h1>
        <p>Bem-vindo ao portal. As funcionalidades desta área serão disponibilizadas aqui.</p>
        {papel === 'SECRETARIA' && (
          <nav className={styles.actions} aria-label="Gestão da secretaria">
            <Link className={styles.action} to="/secretaria/atribuicoes-docentes">
              Atribuições docentes
            </Link>
            <Link className={styles.action} to="/secretaria/cursos">Cursos</Link>
            <Link className={styles.action} to="/secretaria/disciplinas">Disciplinas</Link>
            <Link className={styles.action} to="/secretaria/semestres">Semestres e currículo</Link>
            <Link className={styles.action} to="/secretaria/periodos">Períodos de matrícula</Link>
            <Link className={styles.action} to="/secretaria/usuarios">Usuários</Link>
          </nav>
        )}
        {papel === 'PROFESSOR' && (
          <nav className={styles.actions} aria-label="Funcionalidades do professor">
            <Link className={styles.action} to="/professor/disciplinas">
              Disciplinas e alunos
            </Link>
          </nav>
        )}
        {papel === 'ALUNO' && (
          <nav className={styles.actions} aria-label="Funcionalidades do aluno">
            <Link className={styles.action} to="/aluno/notificacoes">
              Notificações
            </Link>
            <Link className={styles.action} to="/aluno/disciplinas-ofertadas">
              Disciplinas ofertadas
            </Link>
          </nav>
        )}
      </section>
    </main>
  )
}
