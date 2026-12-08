import { useCallback, useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import { Link } from 'react-router'
import { FieldError } from '../../components/ui/FieldError'
import { StatusNotice } from '../../components/ui/StatusNotice'
import { useAsync } from '../../hooks/useAsync'
import { api } from '../../lib/api'
import type { Semestre } from '../../types/academico'
import type {
  PeriodoMatricula,
  PeriodoMatriculaCreateRequest,
  PeriodoMatriculaUpdateRequest,
} from '../../types/periodoMatricula'
import styles from '../secretaria/ManagementPage.module.css'

const emptyCreate = { semestreId: '', dataInicio: '', dataFim: '' }
const emptyDates = { dataInicio: '', dataFim: '' }

export function PeriodosPage() {
  const [periodos, setPeriodos] = useState<PeriodoMatricula[]>([])
  const [semestres, setSemestres] = useState<Semestre[]>([])
  const [createForm, setCreateForm] = useState(emptyCreate)
  const [editingId, setEditingId] = useState<string | null>(null)
  const [dates, setDates] = useState(emptyDates)
  const [notice, setNotice] = useState('')
  const request = useAsync()
  const listRequest = useAsync()
  const { run: runList } = listRequest

  const loadData = useCallback(
    () =>
      runList(async () => {
        const [periodList, semesterList] = await Promise.all([
          api.get<PeriodoMatricula[]>('/periodos-matricula'),
          api.get<Semestre[]>('/semestres'),
        ])
        setPeriodos(periodList)
        setSemestres(semesterList)
        setCreateForm((current) => ({
          ...current,
          semestreId:
            current.semestreId ||
            semesterList.find(
              (semester) => !periodList.some((period) => period.semestreId === semester.id),
            )?.id ||
            '',
        }))
      }),
    [runList],
  )

  useEffect(() => {
    void loadData()
  }, [loadData])

  function resetEdit() {
    setEditingId(null)
    setDates(emptyDates)
  }

  function beginEdit(periodo: PeriodoMatricula) {
    setEditingId(periodo.id)
    setDates({ dataInicio: periodo.dataInicio, dataFim: periodo.dataFim })
    setNotice('')
  }

  async function createPeriod(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setNotice('')
    const body: PeriodoMatriculaCreateRequest = { ...createForm }
    const created = await request.run(() =>
      api.post<PeriodoMatricula>('/periodos-matricula', body),
    )
    if (created) {
      setPeriodos((current) => [...current, created])
      setCreateForm({ ...emptyCreate, semestreId: '' })
      setNotice('Período cadastrado fechado.')
    }
  }

  async function updateDates(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!editingId) return
    setNotice('')
    const body: PeriodoMatriculaUpdateRequest = { ...dates }
    const updated = await request.run(() =>
      api.put<PeriodoMatricula>(
        `/periodos-matricula/${encodeURIComponent(editingId)}`,
        body,
      ),
    )
    if (updated) {
      setPeriodos((current) =>
        current.map((period) => (period.id === updated.id ? updated : period)),
      )
      resetEdit()
      setNotice('Datas do período atualizadas.')
    }
  }

  async function changeOpenState(periodo: PeriodoMatricula, action: 'abrir' | 'encerrar') {
    setNotice('')
    const updated = await request.run(() =>
      api.post<PeriodoMatricula>(
        `/periodos-matricula/${encodeURIComponent(periodo.id)}/${action}`,
      ),
    )
    if (updated) {
      setPeriodos((current) =>
        current.map((period) => (period.id === updated.id ? updated : period)),
      )
      if (editingId === updated.id && updated.aberto) resetEdit()
      setNotice(action === 'abrir' ? 'Período aberto.' : 'Período encerrado.')
    }
  }

  const error = request.error ?? listRequest.error
  const availableSemesters = semestres.filter(
    (semester) =>
      semester.id === createForm.semestreId ||
      !periodos.some((period) => period.semestreId === semester.id),
  )

  function semesterLabel(semestreId: string) {
    const semester = semestres.find((item) => item.id === semestreId)
    return semester ? `${semester.ano} · ${semester.periodo}` : semestreId
  }

  return (
    <main className={styles.page}>
      <section className={styles.panel} aria-labelledby="periodos-title">
        <Link className={styles.back} to="/secretaria">← Área da secretaria</Link>
        <p className={styles.eyebrow}>GESTÃO DE MATRÍCULAS</p>
        <h1 className={styles.title} id="periodos-title">Períodos de matrícula</h1>
        <p className={styles.intro}>Defina datas e controle a abertura dos períodos por semestre.</p>

        {error && <StatusNotice tone="error">{error.message}</StatusNotice>}
        {notice && <StatusNotice tone="success">{notice}</StatusNotice>}

        <h2 className={styles.sectionTitle}>Cadastrar período</h2>
        {listRequest.loading && semestres.length === 0 && (
          <p role="status">Carregando semestres...</p>
        )}
        {semestres.length === 0 && !listRequest.loading && !listRequest.error && (
          <p className={styles.muted}>Cadastre um semestre antes de criar um período.</p>
        )}
        {semestres.length > 0 && (
          <form className={styles.form} onSubmit={createPeriod}>
            <div className={styles.grid}>
              <div className={styles.field}>
                <label htmlFor="period-semester">Semestre *</label>
                <select
                  id="period-semester"
                  required
                  value={createForm.semestreId}
                  onChange={(event) =>
                    setCreateForm((current) => ({ ...current, semestreId: event.target.value }))
                  }
                >
                  <option value="" disabled>Selecione um semestre</option>
                  {availableSemesters.map((semester) => (
                    <option value={semester.id} key={semester.id}>
                      {semester.ano} · {semester.periodo}
                    </option>
                  ))}
                </select>
                {request.error?.campos?.semestreId && (
                  <FieldError>{request.error.campos.semestreId}</FieldError>
                )}
              </div>
              <div className={styles.field}>
                <label htmlFor="period-start">Data de início *</label>
                <input
                  id="period-start"
                  type="date"
                  required
                  value={createForm.dataInicio}
                  onChange={(event) =>
                    setCreateForm((current) => ({ ...current, dataInicio: event.target.value }))
                  }
                />
                {request.error?.campos?.dataInicio && (
                  <FieldError>{request.error.campos.dataInicio}</FieldError>
                )}
              </div>
              <div className={styles.field}>
                <label htmlFor="period-end">Data de fim *</label>
                <input
                  id="period-end"
                  type="date"
                  min={createForm.dataInicio || undefined}
                  required
                  value={createForm.dataFim}
                  onChange={(event) =>
                    setCreateForm((current) => ({ ...current, dataFim: event.target.value }))
                  }
                />
                {request.error?.campos?.dataFim && (
                  <FieldError>{request.error.campos.dataFim}</FieldError>
                )}
              </div>
            </div>
            <button className={styles.button} disabled={request.loading} type="submit">
              {request.loading ? 'Salvando...' : 'Cadastrar período'}
            </button>
          </form>
        )}

        <h2 className={styles.sectionTitle}>Períodos cadastrados</h2>
        {listRequest.loading && periodos.length === 0 && (
          <p role="status">Carregando períodos...</p>
        )}
        {periodos.length === 0 && !listRequest.loading && !listRequest.error && (
          <p className={styles.muted}>Nenhum período cadastrado.</p>
        )}
        {periodos.length > 0 && (
          <div className={styles.tableWrap}>
            <table className={styles.table}>
              <thead>
                <tr>
                  <th>Semestre</th>
                  <th>Início</th>
                  <th>Fim</th>
                  <th>Status</th>
                  <th>Ações</th>
                </tr>
              </thead>
              <tbody>
                {periodos.map((period) => (
                  <tr key={period.id}>
                    <td>{semesterLabel(period.semestreId)}</td>
                    <td>{period.dataInicio}</td>
                    <td>{period.dataFim}</td>
                    <td>
                      <span className={period.aberto ? styles.statusActive : styles.statusInactive}>
                        {period.aberto ? 'Aberto' : 'Fechado'}
                      </span>
                    </td>
                    <td>
                      <div className={styles.actions}>
                        {!period.aberto && (
                          <>
                            <button
                              className={styles.secondaryButton}
                              type="button"
                              onClick={() => beginEdit(period)}
                            >
                              Editar datas
                            </button>
                            <button
                              className={styles.button}
                              type="button"
                              disabled={request.loading}
                              onClick={() => void changeOpenState(period, 'abrir')}
                            >
                              Abrir
                            </button>
                          </>
                        )}
                        {period.aberto && (
                          <button
                            className={styles.dangerButton}
                            type="button"
                            disabled={request.loading}
                            onClick={() => void changeOpenState(period, 'encerrar')}
                          >
                            Encerrar
                          </button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {editingId && (
          <>
            <h2 className={styles.sectionTitle}>Editar datas do período fechado</h2>
            <form className={styles.form} onSubmit={updateDates}>
              <div className={styles.grid}>
                <div className={styles.field}>
                  <label htmlFor="edit-period-start">Data de início *</label>
                  <input
                    id="edit-period-start"
                    type="date"
                    required
                    value={dates.dataInicio}
                    onChange={(event) =>
                      setDates((current) => ({ ...current, dataInicio: event.target.value }))
                    }
                  />
                  {request.error?.campos?.dataInicio && (
                    <FieldError>{request.error.campos.dataInicio}</FieldError>
                  )}
                </div>
                <div className={styles.field}>
                  <label htmlFor="edit-period-end">Data de fim *</label>
                  <input
                    id="edit-period-end"
                    type="date"
                    min={dates.dataInicio || undefined}
                    required
                    value={dates.dataFim}
                    onChange={(event) =>
                      setDates((current) => ({ ...current, dataFim: event.target.value }))
                    }
                  />
                  {request.error?.campos?.dataFim && (
                    <FieldError>{request.error.campos.dataFim}</FieldError>
                  )}
                </div>
              </div>
              <div className={styles.actions}>
                <button className={styles.button} disabled={request.loading} type="submit">
                  Salvar datas
                </button>
                <button className={styles.secondaryButton} onClick={resetEdit} type="button">
                  Cancelar edição
                </button>
              </div>
            </form>
          </>
        )}
      </section>
    </main>
  )
}
