import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router'
import { http, HttpResponse } from 'msw'
import { describe, expect, it } from 'vitest'
import { server } from '../../test/setup'
import type { DisciplinaOfertada } from '../../types/academico'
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
})
