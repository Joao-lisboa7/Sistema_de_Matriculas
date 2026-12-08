import { useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router'
import { useAsync } from '../../hooks/useAsync'
import { api } from '../../lib/api'
import type { DisciplinaOfertada } from '../../types/academico'
import styles from './DisciplinasOfertadasPage.module.css'

interface SemesterOffers {
  id: string
  ano: number
  periodo: number
  disciplinas: DisciplinaOfertada[]
}

export function DisciplinasOfertadasPage() {
  const [ofertas, setOfertas] = useState<DisciplinaOfertada[]>([])
  const request = useAsync()
  const { run } = request

  useEffect(() => {
    void run(async () => {
      const result = await api.get<DisciplinaOfertada[]>('/aluno/disciplinas-ofertadas')
      setOfertas(result)
    })
  }, [run])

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

  return (
    <main className={styles.page}>
      <section className={styles.content} aria-labelledby="offers-title">
        <Link className={styles.back} to="/aluno">← Área do aluno</Link>
        <p className={styles.kicker}>OFERTAS ATIVAS</p>
        <h1 id="offers-title">Disciplinas ofertadas</h1>
        <p className={styles.intro}>
          Consulte as disciplinas disponíveis nos períodos de matrícula abertos.
        </p>

        {request.loading && (
          <p className={styles.state} role="status">Carregando disciplinas ofertadas...</p>
        )}
        {request.error && (
          <p className={styles.error} role="alert">{request.error.message}</p>
        )}
        {!request.loading && !request.error && ofertas.length === 0 && (
          <p className={styles.state}>Não há disciplinas ofertadas no momento.</p>
        )}

        {semesters.map((semester) => (
          <section className={styles.semester} key={semester.id}>
            <h2>
              Semestre {semester.ano} · {semester.periodo}
            </h2>
            <div className={styles.offerList}>
              {semester.disciplinas.map((offer) => {
                const closed = offer.inscricoesEncerradas || offer.vagasRestantes === 0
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
                      {closed ? 'Inscrições encerradas' : 'Inscrições abertas'}
                    </p>
                  </article>
                )
              })}
            </div>
          </section>
        ))}
      </section>
    </main>
  )
}
