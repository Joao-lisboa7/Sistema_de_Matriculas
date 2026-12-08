import { useCallback, useEffect, useMemo, useState } from 'react'
import { AlertCircle, CheckCircle2 } from 'lucide-react'
import { Link } from 'react-router'
import { StatusNotice } from '../../components/ui/StatusNotice'
import { useAsync } from '../../hooks/useAsync'
import { api } from '../../lib/api'
import type {
  DisciplinaOfertada,
  MatriculaAluno,
  MatriculaCreateRequest,
} from '../../types/academico'
import styles from './DisciplinasOfertadasPage.module.css'

interface SemesterOffers {
  id: string
  ano: number
  periodo: number
  disciplinas: DisciplinaOfertada[]
}

export function DisciplinasOfertadasPage() {
  const [ofertas, setOfertas] = useState<DisciplinaOfertada[]>([])
  const [matriculasBySemester, setMatriculasBySemester] = useState<
    Record<string, MatriculaAluno[]>
  >({})
  const [selections, setSelections] = useState<Record<string, string[]>>({})
  const [notice, setNotice] = useState('')
  const dataRequest = useAsync()
  const actionRequest = useAsync()
  const { run: runData } = dataRequest

  const loadData = useCallback(
    () =>
      runData(async () => {
      const result = await api.get<DisciplinaOfertada[]>('/aluno/disciplinas-ofertadas')
      const semesterIds = [...new Set(result.map((offer) => offer.semestreId))]
      const registrations = await Promise.all(
        semesterIds.map(async (semesterId) => ({
          semesterId,
          items: await api.get<MatriculaAluno[]>(
            `/aluno/semestres/${encodeURIComponent(semesterId)}/matriculas`,
          ),
        })),
      )
      setOfertas(result)
      setMatriculasBySemester(
        Object.fromEntries(
          registrations.map(({ semesterId, items }) => [semesterId, items]),
        ),
      )
      }),
    [runData],
  )

  useEffect(() => {
    void loadData()
  }, [loadData])

  const semesters = useMemo(() => {
    const grouped = new Map<string, SemesterOffers>()
    for (const offer of ofertas) {
      let semester = grouped.get(offer.semestreId)
      if (!semester) {
        semester = {
          id: offer.semestreId,
          ano: offer.semestreAno,
          periodo: offer.semestrePeriodo,
          disciplinas: [],
        }
        grouped.set(offer.semestreId, semester)
      }
      semester.disciplinas.push(offer)
    }
    return [...grouped.values()]
  }, [ofertas])

  function selectedFor(semesterId: string) {
    return selections[semesterId] ?? []
  }

  function toggleSelection(semesterId: string, offer: DisciplinaOfertada, checked: boolean) {
    setNotice('')
    setSelections((current) => {
      const selectedIds = current[semesterId] ?? []
      if (!checked) {
        return {
          ...current,
          [semesterId]: selectedIds.filter((id) => id !== offer.id),
        }
      }

      const existing = (matriculasBySemester[semesterId] ?? []).filter(
        (registration) => registration.situacao === 'ATIVA',
      )
      const cap = offer.tipo === 'OBRIGATORIA' ? 4 : 2
      const used = existing.filter((registration) => registration.tipo === offer.tipo).length
        + selectedIds.filter((id) =>
          semesters
            .find((semester) => semester.id === semesterId)
            ?.disciplinas.some((item) => item.id === id && item.tipo === offer.tipo),
        ).length

      if (used >= cap || selectedIds.includes(offer.id)) return current
      return { ...current, [semesterId]: [...selectedIds, offer.id] }
    })
  }

  function countsFor(semester: SemesterOffers) {
    const active = (matriculasBySemester[semester.id] ?? []).filter(
      (registration) => registration.situacao === 'ATIVA',
    )
    const selectedIds = selectedFor(semester.id)
    return {
      required:
        active.filter((registration) => registration.tipo === 'OBRIGATORIA').length
        + selectedIds.filter((id) =>
          semester.disciplinas.some((offer) => offer.id === id && offer.tipo === 'OBRIGATORIA'),
        ).length,
      optional:
        active.filter((registration) => registration.tipo === 'OPTATIVA').length
        + selectedIds.filter((id) =>
          semester.disciplinas.some((offer) => offer.id === id && offer.tipo === 'OPTATIVA'),
        ).length,
    }
  }

  async function submitSelection(semester: SemesterOffers) {
    const disciplinaIds = selectedFor(semester.id)
    if (disciplinaIds.length === 0) return
    setNotice('')
    const body: MatriculaCreateRequest = { disciplinaIds }
    const created = await actionRequest.run(() =>
      api.post<MatriculaAluno[]>(
        `/aluno/semestres/${encodeURIComponent(semester.id)}/matriculas`,
        body,
      ),
    )
    if (created) {
      setSelections((current) => ({ ...current, [semester.id]: [] }))
      setNotice('Matrículas realizadas.')
      await loadData()
    }
  }

  async function cancelRegistration(matriculaId: string) {
    setNotice('')
    const cancelled = await actionRequest.run(() =>
      api.delete<MatriculaAluno>(`/aluno/matriculas/${encodeURIComponent(matriculaId)}`),
    )
    if (cancelled) {
      setNotice('Matrícula cancelada.')
      await loadData()
    }
  }

  const actionError = actionRequest.error

  return (
    <main className={styles.page}>
      <section className={styles.content} aria-labelledby="offers-title">
        <Link className={styles.back} to="/aluno">← Área do aluno</Link>
        <p className={styles.kicker}>OFERTAS ATIVAS</p>
        <h1 id="offers-title">Disciplinas ofertadas</h1>
        <p className={styles.intro}>
          Consulte as disciplinas disponíveis nos períodos de matrícula abertos.
        </p>

        {dataRequest.loading && (
          <p className={styles.state} role="status">Carregando disciplinas ofertadas...</p>
        )}
        {dataRequest.error && (
          <StatusNotice tone="error">{dataRequest.error.message}</StatusNotice>
        )}
        {actionError && (
          <StatusNotice tone="error">{actionError.message}</StatusNotice>
        )}
        {notice && <StatusNotice tone="success">{notice}</StatusNotice>}
        {!dataRequest.loading && !dataRequest.error && ofertas.length === 0 && (
          <p className={styles.state}>Não há disciplinas ofertadas no momento.</p>
        )}

        {semesters.map((semester) => (
          <section className={styles.semester} key={semester.id}>
            <h2>
              Semestre {semester.ano} · {semester.periodo}
            </h2>
            <p className={styles.selectionCounts}>
              Obrigatórias: {countsFor(semester).required}/4 · Optativas: {countsFor(semester).optional}/2
            </p>
            {(matriculasBySemester[semester.id] ?? []).some(
              (registration) => registration.situacao === 'ATIVA',
            ) && (
              <section className={styles.registrations} aria-label="Matrículas ativas">
                <h3>Matrículas ativas</h3>
                <ul>
                  {(matriculasBySemester[semester.id] ?? [])
                    .filter((registration) => registration.situacao === 'ATIVA')
                    .map((registration) => (
                      <li key={registration.id}>
                        <span>
                          {registration.nome} <span className={styles.registrationType}>({registration.tipo})</span>
                        </span>
                        <button
                          className={styles.cancelButton}
                          type="button"
                          disabled={actionRequest.loading}
                          aria-label={`Cancelar matrícula de ${registration.nome}`}
                          onClick={() => void cancelRegistration(registration.id)}
                        >
                          Cancelar
                        </button>
                      </li>
                    ))}
                </ul>
              </section>
            )}
            <div className={styles.offerList}>
              {semester.disciplinas.map((offer) => {
                const closed = offer.inscricoesEncerradas || offer.vagasRestantes <= 0
                const alreadyEnrolled = (matriculasBySemester[semester.id] ?? []).some(
                  (registration) =>
                    registration.disciplinaId === offer.id && registration.situacao === 'ATIVA',
                )
                const selectedIds = selectedFor(semester.id)
                const categoryCount = offer.tipo === 'OBRIGATORIA'
                  ? countsFor(semester).required
                  : countsFor(semester).optional
                const categoryCap = offer.tipo === 'OBRIGATORIA' ? 4 : 2
                const atCap = categoryCount >= categoryCap
                return (
                  <article className={styles.offer} key={`${semester.id}-${offer.id}`}>
                    <div className={styles.offerHeader}>
                      <div>
                        <p className={styles.code}>{offer.codigo}</p>
                        <h3>{offer.nome}</h3>
                      </div>
                      <span className={offer.tipo === 'OBRIGATORIA' ? styles.required : styles.optional}>
                        {offer.tipo}
                      </span>
                    </div>
                    <div className={styles.details}>
                      <span>{offer.creditos} créditos</span>
                      <span>{offer.vagasRestantes} vagas restantes</span>
                    </div>
                    <p className={closed ? styles.closed : styles.open}>
                      {closed ? (
                        <>
                          <AlertCircle size={15} aria-hidden="true" />
                          <span>Inscrições encerradas</span>
                        </>
                      ) : (
                        <>
                          <CheckCircle2 size={15} aria-hidden="true" />
                          <span>Inscrições abertas</span>
                        </>
                      )}
                    </p>
                    {alreadyEnrolled ? (
                      <p className={styles.enrolled}>Já matriculada</p>
                    ) : (
                      <label className={styles.selectOffer}>
                        <input
                          type="checkbox"
                          checked={selectedIds.includes(offer.id)}
                          aria-label={`Selecionar ${offer.codigo} — ${offer.nome}`}
                          disabled={closed || (atCap && !selectedIds.includes(offer.id)) || actionRequest.loading}
                          onChange={(event) =>
                            toggleSelection(semester.id, offer, event.target.checked)
                          }
                        />
                        <span>Selecionar disciplina</span>
                      </label>
                    )}
                  </article>
                )
              })}
            </div>
            <button
              className={styles.submitButton}
              type="button"
              disabled={
                selectedFor(semester.id).length === 0 ||
                actionRequest.loading ||
                dataRequest.loading
              }
              onClick={() => void submitSelection(semester)}
            >
              {actionRequest.loading ? 'Enviando...' : 'Matricular disciplinas selecionadas'}
            </button>
          </section>
        ))}
      </section>
    </main>
  )
}
