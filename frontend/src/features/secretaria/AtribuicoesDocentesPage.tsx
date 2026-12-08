import { useCallback, useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router'
import { StatusNotice } from '../../components/ui/StatusNotice'
import { useAsync } from '../../hooks/useAsync'
import { api } from '../../lib/api'
import type {
  AtribuicaoDocente,
  AtribuicaoDocenteRequest,
  Disciplina,
  Semestre,
} from '../../types/academico'
import type { Usuario } from '../../types/usuario'
import styles from './ManagementPage.module.css'

export function AtribuicoesDocentesPage() {
  const [semestres, setSemestres] = useState<Semestre[]>([])
  const [disciplinas, setDisciplinas] = useState<Disciplina[]>([])
  const [professores, setProfessores] = useState<Usuario[]>([])
  const [selectedId, setSelectedId] = useState('')
  const [assignmentsBySemester, setAssignmentsBySemester] = useState<
    Record<string, Record<string, string>>
  >({})
  const [notice, setNotice] = useState('')
  const listRequest = useAsync()
  const assignmentsRequest = useAsync()
  const saveRequest = useAsync()
  const { run: runList } = listRequest
  const { run: runAssignments } = assignmentsRequest

  const loadOptions = useCallback(
    () => runList(async () => {
      const [semesterList, disciplineList, users] = await Promise.all([
        api.get<Semestre[]>('/semestres'),
        api.get<Disciplina[]>('/disciplinas'),
        api.get<Usuario[]>('/usuarios'),
      ])
      setSemestres(semesterList)
      setDisciplinas(disciplineList)
      setProfessores(users.filter((user) => user.papel === 'PROFESSOR' && user.ativo))
      if (semesterList.length > 0) {
        setSelectedId((current) =>
          semesterList.some((semester) => semester.id === current)
            ? current
            : semesterList[0].id,
        )
      }
    }),
    [runList],
  )

  useEffect(() => {
    void loadOptions()
  }, [loadOptions])

  useEffect(() => {
    if (!selectedId) return

    let active = true
    void runAssignments(() =>
      api.get<AtribuicaoDocente[]>(
        `/semestres/${encodeURIComponent(selectedId)}/atribuicoes-docentes`,
      ),
    ).then((assignments) => {
      if (active && assignments) {
        setAssignmentsBySemester((current) => ({
          ...current,
          [selectedId]: Object.fromEntries(
            assignments.map((assignment) => [assignment.disciplinaId, assignment.professorId]),
          ),
        }))
      }
    })

    return () => {
      active = false
    }
  }, [selectedId, runAssignments])

  const selected = semestres.find((semester) => semester.id === selectedId)
  const professorIds = assignmentsBySemester[selectedId] ?? {}
  const assignmentsLoaded = Object.prototype.hasOwnProperty.call(
    assignmentsBySemester,
    selectedId,
  )
  const curriculumDisciplines = useMemo(() => {
    if (!selected) return []
    const byId = new Map(disciplinas.map((discipline) => [discipline.id, discipline]))
    return selected.disciplinaIds.flatMap((id) => {
      const discipline = byId.get(id)
      return discipline ? [discipline] : []
    })
  }, [disciplinas, selected])
  const error =
    listRequest.error ?? assignmentsRequest.error ?? saveRequest.error

  async function saveAssignments() {
    if (!selected) return
    setNotice('')
    const body: AtribuicaoDocenteRequest = {
      atribuicoes: curriculumDisciplines.flatMap((discipline) => {
        const professorId = professorIds[discipline.id]
        return professorId ? [{ disciplinaId: discipline.id, professorId }] : []
      }),
    }
    const updated = await saveRequest.run(() =>
      api.put<AtribuicaoDocente[]>(
        `/semestres/${encodeURIComponent(selected.id)}/atribuicoes-docentes`,
        body,
      ),
    )
    if (updated) {
      setAssignmentsBySemester((current) => ({
        ...current,
        [selected.id]: Object.fromEntries(
          updated.map((assignment) => [assignment.disciplinaId, assignment.professorId]),
        ),
      }))
      setNotice('Atribuições docentes atualizadas.')
    }
  }

  return (
    <main className={styles.page}>
      <section className={styles.panel} aria-labelledby="assignments-title">
        <Link className={styles.back} to="/secretaria">← Área da secretaria</Link>
        <p className={styles.eyebrow}>GESTÃO ACADÊMICA</p>
        <h1 className={styles.title} id="assignments-title">Atribuições docentes</h1>
        <p className={styles.intro}>
          Selecione um semestre e atribua professores ativos às disciplinas do currículo.
          Salvar substitui as atribuições atuais desse semestre.
        </p>

        {error && <StatusNotice tone="error">{error.message}</StatusNotice>}
        {notice && <StatusNotice tone="success">{notice}</StatusNotice>}
        {listRequest.loading && semestres.length === 0 && (
          <p role="status">Carregando semestres e professores...</p>
        )}
        {!listRequest.loading && !listRequest.error && semestres.length === 0 && (
          <p className={styles.muted}>Nenhum semestre cadastrado.</p>
        )}

        {semestres.length > 0 && (
          <>
            <div className={styles.field}>
              <label htmlFor="assignment-semester">Semestre</label>
              <select
                id="assignment-semester"
                value={selectedId}
                onChange={(event) => {
                  setSelectedId(event.target.value)
                  setNotice('')
                }}
              >
                {semestres.map((semester) => (
                  <option value={semester.id} key={semester.id}>
                    {semester.ano} · {String(semester.periodo)}
                  </option>
                ))}
              </select>
            </div>

            {(assignmentsRequest.loading || !assignmentsLoaded) && !assignmentsRequest.error && (
              <p role="status">Carregando atribuições...</p>
            )}
            {!assignmentsRequest.loading && assignmentsLoaded &&
              !assignmentsRequest.error && selected && (
              curriculumDisciplines.length === 0 ? (
                <p className={styles.muted}>Este semestre não possui disciplinas no currículo.</p>
              ) : (
                <form
                  className={styles.form}
                  onSubmit={(event) => {
                    event.preventDefault()
                    void saveAssignments()
                  }}
                >
                  {curriculumDisciplines.map((discipline) => (
                    <div className={styles.field} key={discipline.id}>
                      <label htmlFor={`teacher-${discipline.id}`}>
                        {discipline.codigo} — {discipline.nome}
                      </label>
                      <select
                        id={`teacher-${discipline.id}`}
                        value={professorIds[discipline.id] ?? ''}
                        onChange={(event) => {
                          const professorId = event.target.value
                          setAssignmentsBySemester((current) => {
                            const next = { ...(current[selectedId] ?? {}) }
                            if (professorId) next[discipline.id] = professorId
                            else delete next[discipline.id]
                            return { ...current, [selectedId]: next }
                          })
                        }}
                      >
                        <option value="">Não atribuído</option>
                        {professores.map((professor) => (
                          <option value={professor.id} key={professor.id}>
                            {professor.nome}
                          </option>
                        ))}
                      </select>
                    </div>
                  ))}
                  {professores.length === 0 && (
                    <p className={styles.muted}>
                      Nenhum professor ativo disponível. Atribuições em branco serão removidas ao salvar.
                    </p>
                  )}
                  <button
                    className={styles.button}
                    disabled={saveRequest.loading || assignmentsRequest.loading}
                    type="submit"
                  >
                    {saveRequest.loading ? 'Salvando...' : 'Salvar atribuições'}
                  </button>
                </form>
              )
            )}
          </>
        )}
      </section>
    </main>
  )
}
