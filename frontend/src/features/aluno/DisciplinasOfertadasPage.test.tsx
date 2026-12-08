import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router'
import { http, HttpResponse } from 'msw'
import { describe, expect, it } from 'vitest'
import { server } from '../../test/setup'
import type { DisciplinaOfertada } from '../../types/academico'
import type { MatriculaAluno } from '../../types/academico'
import { DisciplinasOfertadasPage } from './DisciplinasOfertadasPage'

const offers: DisciplinaOfertada[] = [
  {
    semestreId: 'semester-2027-1',
    semestreAno: 2027,
    semestrePeriodo: 1,
    id: 'course-math',
    codigo: 'MAT101',
    nome: 'Cálculo I',
    creditos: 4,
    vagasRestantes: 3,
    tipo: 'OBRIGATORIA',
    inscricoesEncerradas: false,
  },
  {
    semestreId: 'semester-2027-1',
    semestreAno: 2027,
    semestrePeriodo: 1,
    id: 'course-physics',
    codigo: 'FIS101',
    nome: 'Física I',
    creditos: 4,
    vagasRestantes: 0,
    tipo: 'OPTATIVA',
    inscricoesEncerradas: true,
  },
  {
    semestreId: 'semester-2027-2',
    semestreAno: 2027,
    semestrePeriodo: 2,
    id: 'course-history',
    codigo: 'HIS101',
    nome: 'História da Ciência',
    creditos: 2,
    vagasRestantes: 12,
    tipo: 'OPTATIVA',
    inscricoesEncerradas: false,
  },
]

function renderPage() {
  return render(
    <MemoryRouter>
      <DisciplinasOfertadasPage />
    </MemoryRouter>,
  )
}

describe('consulta de disciplinas ofertadas', () => {
  it('agrupa por semestre e mostra tipo, créditos, vagas e estado de encerramento', async () => {
    server.use(
      http.get('/api/aluno/disciplinas-ofertadas', () => HttpResponse.json(offers)),
    )
    renderPage()

    expect(await screen.findByRole('heading', { name: 'Semestre 2027 · 1' })).toBeInTheDocument()
    expect(screen.getByRole('heading', { name: 'Semestre 2027 · 2' })).toBeInTheDocument()
    expect(screen.getByText('OBRIGATORIA')).toBeInTheDocument()
    expect(screen.getAllByText('OPTATIVA')).toHaveLength(2)
    expect(screen.getByText('3 vagas restantes')).toBeInTheDocument()
    expect(screen.getByText('0 vagas restantes')).toBeInTheDocument()
    expect(screen.getByText('Inscrições encerradas')).toBeInTheDocument()
    expect(screen.getAllByText('Inscrições abertas')).toHaveLength(2)
    expect(screen.getAllByText('4 créditos')).toHaveLength(2)
  })

  it('mostra estado vazio quando o endpoint não retorna ofertas', async () => {
    server.use(
      http.get('/api/aluno/disciplinas-ofertadas', () => HttpResponse.json([])),
    )
    renderPage()

    expect(await screen.findByText('Não há disciplinas ofertadas no momento.')).toBeInTheDocument()
  })

  it('mostra a mensagem da API quando a consulta falha', async () => {
    server.use(
      http.get('/api/aluno/disciplinas-ofertadas', () =>
        HttpResponse.json({ mensagem: 'Aluno sem curso associado.' }, { status: 409 }),
      ),
    )
    renderPage()

    expect(await screen.findByRole('alert')).toHaveTextContent('Aluno sem curso associado.')
  })

  it('aplica limites por categoria considerando matrículas ativas existentes', async () => {
    const capOffers = [
      ...Array.from({ length: 5 }, (_, index) => ({
        ...offers[0],
        id: `required-${index + 1}`,
        codigo: `REQ${index + 1}`,
        nome: `Obrigatória ${index + 1}`,
        tipo: 'OBRIGATORIA' as const,
      })),
      ...Array.from({ length: 3 }, (_, index) => ({
        ...offers[1],
        id: `optional-${index + 1}`,
        codigo: `OPT${index + 1}`,
        nome: `Optativa ${index + 1}`,
        vagasRestantes: 10,
        inscricoesEncerradas: false,
        tipo: 'OPTATIVA' as const,
      })),
    ]
    const active: MatriculaAluno[] = [
      { id: 'existing-required-1', disciplinaId: 'old-1', nome: 'Obrigatória prévia 1', tipo: 'OBRIGATORIA', situacao: 'ATIVA' },
      { id: 'existing-required-2', disciplinaId: 'old-2', nome: 'Obrigatória prévia 2', tipo: 'OBRIGATORIA', situacao: 'ATIVA' },
      { id: 'existing-optional', disciplinaId: 'old-3', nome: 'Optativa prévia', tipo: 'OPTATIVA', situacao: 'ATIVA' },
    ]
    server.use(
      http.get('/api/aluno/disciplinas-ofertadas', () => HttpResponse.json(capOffers)),
      http.get('/api/aluno/semestres/:semesterId/matriculas', () => HttpResponse.json(active)),
    )
    renderPage()

    await screen.findByRole('heading', { name: 'Semestre 2027 · 1' })
    fireEvent.click(screen.getByRole('checkbox', { name: 'Selecionar REQ1 — Obrigatória 1' }))
    fireEvent.click(screen.getByRole('checkbox', { name: 'Selecionar REQ2 — Obrigatória 2' }))
    fireEvent.click(screen.getByRole('checkbox', { name: 'Selecionar OPT1 — Optativa 1' }))

    expect(screen.getByText('Obrigatórias: 4/4 · Optativas: 2/2')).toBeInTheDocument()
    expect(screen.getByRole('checkbox', { name: 'Selecionar REQ3 — Obrigatória 3' })).toBeDisabled()
    expect(screen.getByRole('checkbox', { name: 'Selecionar OPT2 — Optativa 2' })).toBeDisabled()
  })

  it('envia matrículas selecionadas em lote e recarrega vagas após sucesso', async () => {
    document.cookie = 'XSRF-TOKEN=csrf-token; Path=/'
    let remainingSeats = 12
    let registrations: MatriculaAluno[] = []
    let submittedBody: unknown
    server.use(
      http.get('/api/aluno/disciplinas-ofertadas', () =>
        HttpResponse.json([
          { ...offers[0], vagasRestantes: remainingSeats },
          { ...offers[2], semestreId: offers[0].semestreId, vagasRestantes: remainingSeats },
        ]),
      ),
      http.get('/api/aluno/semestres/:semesterId/matriculas', () =>
        HttpResponse.json(registrations),
      ),
      http.post('/api/aluno/semestres/semester-2027-1/matriculas', async ({ request }) => {
        expect(request.headers.get('X-XSRF-TOKEN')).toBe('csrf-token')
        submittedBody = await request.json()
        const ids = (submittedBody as { disciplinaIds: string[] }).disciplinaIds
        remainingSeats -= ids.length
        registrations = ids.map((id) => ({
          id: `registration-${id}`,
          disciplinaId: id,
          nome: id === 'course-math' ? 'Cálculo I' : 'História da Ciência',
          tipo: id === 'course-math' ? 'OBRIGATORIA' : 'OPTATIVA',
          situacao: 'ATIVA',
        }))
        return HttpResponse.json(registrations, { status: 201 })
      }),
    )
    renderPage()

    fireEvent.click(await screen.findByRole('checkbox', { name: 'Selecionar MAT101 — Cálculo I' }))
    fireEvent.click(screen.getByRole('checkbox', { name: 'Selecionar HIS101 — História da Ciência' }))
    fireEvent.click(screen.getByRole('button', { name: 'Matricular disciplinas selecionadas' }))

    expect(await screen.findByRole('status')).toHaveTextContent('Matrículas realizadas.')
    await screen.findAllByText('10 vagas restantes')
    expect(submittedBody).toEqual({ disciplinaIds: ['course-math', 'course-history'] })
    expect(screen.getAllByText('Cálculo I')).toHaveLength(2)
    expect(screen.getByText('Obrigatórias: 1/4 · Optativas: 1/2')).toBeInTheDocument()
  })

  it('apresenta mensagem de erro do backend ao rejeitar o lote', async () => {
    document.cookie = 'XSRF-TOKEN=csrf-token; Path=/'
    server.use(
      http.get('/api/aluno/disciplinas-ofertadas', () => HttpResponse.json([offers[0]])),
      http.post('/api/aluno/semestres/semester-2027-1/matriculas', () =>
        HttpResponse.json({ mensagem: 'O período de matrícula foi encerrado.' }, { status: 409 }),
      ),
    )
    renderPage()

    fireEvent.click(await screen.findByRole('checkbox', { name: 'Selecionar MAT101 — Cálculo I' }))
    fireEvent.click(screen.getByRole('button', { name: 'Matricular disciplinas selecionadas' }))

    expect(await screen.findByRole('alert')).toHaveTextContent(
      'O período de matrícula foi encerrado.',
    )
    expect(screen.getByRole('checkbox', { name: 'Selecionar MAT101 — Cálculo I' })).toBeChecked()
  })

  it('lista apenas matrículas ativas do semestre e cancela a própria linha', async () => {
    document.cookie = 'XSRF-TOKEN=csrf-token; Path=/'
    let cancelled = false
    let seatRequests = 0
    const activeRegistration: MatriculaAluno = {
      id: 'registration-1',
      disciplinaId: 'course-math',
      nome: 'Cálculo I',
      tipo: 'OBRIGATORIA',
      situacao: 'ATIVA',
    }
    server.use(
      http.get('/api/aluno/disciplinas-ofertadas', () => {
        seatRequests += 1
        return HttpResponse.json([
          { ...offers[0], vagasRestantes: cancelled ? 4 : 3 },
          { ...offers[1], semestreId: offers[0].semestreId },
        ])
      }),
      http.get('/api/aluno/semestres/:semesterId/matriculas', () =>
        HttpResponse.json(cancelled ? [] : [activeRegistration]),
      ),
      http.delete('/api/aluno/matriculas/registration-1', ({ request }) => {
        expect(request.headers.get('X-XSRF-TOKEN')).toBe('csrf-token')
        cancelled = true
        return HttpResponse.json({ ...activeRegistration, situacao: 'CANCELADA' })
      }),
    )
    renderPage()

    expect(await screen.findAllByText('Cálculo I')).toHaveLength(2)
    expect(screen.getByText('(OBRIGATORIA)')).toBeInTheDocument()
    fireEvent.click(screen.getByRole('button', { name: 'Cancelar matrícula de Cálculo I' }))

    expect(await screen.findByRole('status')).toHaveTextContent('Matrícula cancelada.')
    await screen.findByText('4 vagas restantes')
    expect(screen.queryByRole('button', { name: 'Cancelar matrícula de Cálculo I' })).not.toBeInTheDocument()
    expect(seatRequests).toBeGreaterThanOrEqual(2)
    await waitFor(() => {
      expect(screen.getByText('Obrigatórias: 0/4 · Optativas: 0/2')).toBeInTheDocument()
    })
  })
})
