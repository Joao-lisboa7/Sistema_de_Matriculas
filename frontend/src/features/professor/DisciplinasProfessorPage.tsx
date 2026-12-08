import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { useAsync } from '../../hooks/useAsync'
import { api } from '../../lib/api'
import { StatusNotice } from '../../components/ui/StatusNotice'
import type { DisciplinaProfessor } from '../../types/academico'
import styles from '../secretaria/ManagementPage.module.css'

interface SemesterGroup {
  id: string
  ano: number
  periodo: number
  disciplinas: DisciplinaProfessor[]
}

function groupBySemester(disciplines: DisciplinaProfessor[]): SemesterGroup[] {
  const groups = new Map<string, SemesterGroup>()
  for (const discipline of disciplines) {
    let group = groups.get(discipline.semestreId)
    if (!group) {
      group = {
        id: discipline.semestreId,
        ano: discipline.semestreAno,
        periodo: discipline.semestrePeriodo,
        disciplinas: [],
      }
      groups.set(discipline.semestreId, group)
    }
    group.disciplinas.push(discipline)
  }
  return [...groups.values()]
}

export function DisciplinasProfessorPage() {
  const [disciplines, setDisciplines] = useState<DisciplinaProfessor[]>([])
  const { run, loading, error } = useAsync()

  useEffect(() => {
    void run(() =>
      api.get<DisciplinaProfessor[]>('/professor/disciplinas'),
    ).then((result) => {
      if (result) setDisciplines(result)
    })
  }, [run])

  const semesters = groupBySemester(disciplines)

  return (
    <main className={styles.page}>
      <section className={styles.panel} aria-labelledby="professor-disciplines-title">
        <Link className={styles.back} to="/professor">← Área do professor</Link>
        <p className={styles.eyebrow}>MINHAS TURMAS</p>
        <h1 className={styles.title} id="professor-disciplines-title">Disciplinas e alunos</h1>
        <p className={styles.intro}>
          Consulte as disciplinas atribuídas a você e os alunos com matrícula ativa.
        </p>

        {loading && disciplines.length === 0 && (
          <p role="status">Carregando disciplinas...</p>
        )}
        {error && <StatusNotice tone="error">{error.message}</StatusNotice>}
        {!loading && !error && disciplines.length === 0 && (
          <p className={styles.muted}>Nenhuma disciplina atribuída.</p>
        )}

        {semesters.map((semester) => (
          <section key={semester.id} aria-labelledby={`semester-${semester.id}`}>
            <h2 className={styles.sectionTitle} id={`semester-${semester.id}`}>
              Semestre {semester.ano} · {semester.periodo}
            </h2>
            {semester.disciplinas.map((discipline) => (
              <article className={styles.form} key={discipline.disciplinaId}>
                <h3 className={styles.sectionTitle}>
                  {discipline.codigo} — {discipline.nome}
                </h3>
                <p className={styles.muted}>
                  Total de alunos: <strong>{discipline.totalAlunos}</strong>
                </p>
                {discipline.alunos.length === 0 ? (
                  <p className={styles.muted}>Nenhum aluno matriculado.</p>
                ) : (
                  <div className={styles.tableWrap}>
                    <table className={styles.table}>
                      <caption>
                        Alunos matriculados em {discipline.codigo} — {discipline.nome}
                      </caption>
                      <thead>
                        <tr>
                          <th scope="col">Nome</th>
                          <th scope="col">Matrícula</th>
                        </tr>
                      </thead>
                      <tbody>
                        {discipline.alunos.map((student) => (
                          <tr key={student.id}>
                            <td>{student.nome}</td>
                            <td>{student.matricula ?? '—'}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </article>
            ))}
          </section>
        ))}
      </section>
    </main>
  )
}
