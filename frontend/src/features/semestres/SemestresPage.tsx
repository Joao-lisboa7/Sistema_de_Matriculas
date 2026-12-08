import { useCallback, useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import { Link } from 'react-router'
import { FieldError } from '../../components/ui/FieldError'
import { StatusNotice } from '../../components/ui/StatusNotice'
import { useAsync } from '../../hooks/useAsync'
import { api } from '../../lib/api'
import type { Disciplina, Semestre, SemestreCreateRequest } from '../../types/academico'
import styles from '../secretaria/ManagementPage.module.css'

const emptySemester = { ano: '', periodo: '' }

export function SemestresPage() {
  const [semestres, setSemestres] = useState<Semestre[]>([])
  const [disciplinas, setDisciplinas] = useState<Disciplina[]>([])
  const [selectedId, setSelectedId] = useState('')
  const [disciplinaIds, setDisciplinaIds] = useState<string[]>([])
  const [newSemester, setNewSemester] = useState(emptySemester)
  const [notice, setNotice] = useState('')
  const request = useAsync()
  const listRequest = useAsync()
  const { run: runList } = listRequest

  const loadData = useCallback(
    () => runList(async () => {
      const [semesterList, disciplineList] = await Promise.all([
        api.get<Semestre[]>('/semestres'),
        api.get<Disciplina[]>('/disciplinas'),
      ])
      setSemestres(semesterList)
      setDisciplinas(disciplineList)
      if (semesterList.length > 0) {
        setSelectedId((current) => current || semesterList[0].id)
        setDisciplinaIds((current) =>
          current.length > 0 ? current : semesterList[0].disciplinaIds,
        )
      }
    }),
    [runList],
  )

  useEffect(() => {
    void loadData()
  }, [loadData])

  const selected = semestres.find((semestre) => semestre.id === selectedId)

  async function createSemester(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setNotice('')
    const body: SemestreCreateRequest = {
      ano: Number(newSemester.ano),
      periodo: Number(newSemester.periodo),
    }
    const created = await request.run(() => api.post<Semestre>('/semestres', body))
    if (created) {
      setSemestres((current) => [...current, created])
      setSelectedId(created.id)
      setDisciplinaIds(created.disciplinaIds)
      setNewSemester(emptySemester)
      setNotice('Semestre cadastrado.')
    }
  }

  function chooseSemester(id: string) {
    const semester = semestres.find((item) => item.id === id)
    setSelectedId(id)
    setDisciplinaIds(semester?.disciplinaIds ?? [])
    setNotice('')
  }

  function toggleDisciplina(id: string, checked: boolean) {
    setDisciplinaIds((current) =>
      checked ? [...current, id] : current.filter((value) => value !== id),
    )
  }

  async function saveCurriculum(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!selected) return
    setNotice('')
    const updated = await request.run(() =>
      api.put<Semestre>(
        `/semestres/${encodeURIComponent(selected.id)}/curriculo`,
        { disciplinaIds },
      ),
    )
    if (updated) {
      setSemestres((current) =>
        current.map((semester) => (semester.id === updated.id ? updated : semester)),
      )
      setDisciplinaIds(updated.disciplinaIds)
      setNotice('Currículo atualizado.')
    }
  }

  const error = request.error ?? listRequest.error

  return (
    <main className={styles.page}>
      <section className={styles.panel} aria-labelledby="semesters-title">
        <Link className={styles.back} to="/secretaria">← Área da secretaria</Link>
        <p className={styles.eyebrow}>GESTÃO ACADÊMICA</p>
        <h1 className={styles.title} id="semesters-title">Semestres e currículo</h1>
        <p className={styles.intro}>Associe disciplinas ao currículo de cada semestre cadastrado.</p>

        {error && <StatusNotice tone="error">{error.message}</StatusNotice>}
        {notice && <StatusNotice tone="success">{notice}</StatusNotice>}

        <h2 className={styles.sectionTitle}>Cadastrar semestre</h2>
        <form className={styles.form} onSubmit={createSemester}>
          <div className={styles.grid}>
            <div className={styles.field}>
              <label htmlFor="semester-year">Ano *</label>
              <input
                id="semester-year"
                type="number"
                step="1"
                required
                value={newSemester.ano}
                onChange={(event) =>
                  setNewSemester((current) => ({ ...current, ano: event.target.value }))
                }
              />
              {request.error?.campos?.ano && (
                <FieldError>{request.error.campos.ano}</FieldError>
              )}
            </div>
            <div className={styles.field}>
              <label htmlFor="semester-period">Período *</label>
              <input
                id="semester-period"
                type="number"
                step="1"
                required
                value={newSemester.periodo}
                onChange={(event) =>
                  setNewSemester((current) => ({ ...current, periodo: event.target.value }))
                }
              />
              {request.error?.campos?.periodo && (
                <FieldError>{request.error.campos.periodo}</FieldError>
              )}
            </div>
          </div>
          <button className={styles.button} disabled={request.loading} type="submit">
            {request.loading ? 'Salvando...' : 'Cadastrar semestre'}
          </button>
        </form>

        {listRequest.loading && semestres.length === 0 && (
          <p role="status">Carregando semestres...</p>
        )}
        {semestres.length === 0 && !listRequest.loading && !listRequest.error && (
          <p className={styles.muted}>Nenhum semestre cadastrado.</p>
        )}

        {semestres.length > 0 && (
          <>
            <div className={styles.field}>
              <label htmlFor="semester-select">Semestre</label>
              <select
                id="semester-select"
                value={selectedId}
                onChange={(event) => chooseSemester(event.target.value)}
              >
                {semestres.map((semester) => (
                  <option value={semester.id} key={semester.id}>
                    {semester.ano} · {String(semester.periodo)}
                  </option>
                ))}
              </select>
            </div>

            <h2 className={styles.sectionTitle}>Disciplinas do currículo</h2>
            <form className={styles.form} onSubmit={saveCurriculum}>
              {disciplinas.length === 0 ? (
                <p className={styles.muted}>Nenhuma disciplina cadastrada.</p>
              ) : (
                <div className={styles.checkList}>
                  {disciplinas.map((disciplina) => (
                    <label className={styles.checkItem} key={disciplina.id}>
                      <input
                        type="checkbox"
                        checked={disciplinaIds.includes(disciplina.id)}
                        onChange={(event) =>
                          toggleDisciplina(disciplina.id, event.target.checked)
                        }
                      />
                      <span>{disciplina.codigo} — {disciplina.nome}</span>
                    </label>
                  ))}
                </div>
              )}
              {request.error?.campos?.disciplinaIds && (
                <FieldError>{request.error.campos.disciplinaIds}</FieldError>
              )}
              <button
                className={styles.button}
                disabled={request.loading || !selected}
                type="submit"
              >
                {request.loading ? 'Salvando...' : 'Salvar currículo'}
              </button>
            </form>
          </>
        )}
      </section>
    </main>
  )
}
