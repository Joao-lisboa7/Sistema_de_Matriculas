import { render, screen, within } from '@testing-library/react'
import { MemoryRouter } from 'react-router'
import { http, HttpResponse } from 'msw'
import { describe, expect, it } from 'vitest'
import { server } from '../../test/setup'
import { DisciplinasProfessorPage } from './DisciplinasProfessorPage'

function renderPage() {
  return render(
    <MemoryRouter>
      <DisciplinasProfessorPage />
    </MemoryRouter>,
  )
}

describe('turmas do professor', () => {
  it('agrupa somente as disciplinas retornadas por semestre e mostra lista e total de alunos', async () => {
    server.use(
      http.get('/api/professor/disciplinas', () => HttpResponse.json([
        {
          semestreId: 'sem-1',
          semestreAno: 2027,
          semestrePeriodo: 1,
          disciplinaId: 'disc-1',
          codigo: 'MAT101',
          nome: 'Cálculo',
          alunos: [
            { id: 'aluno-1', nome: 'Carla Estudante', matricula: 'A100' },
            { id: 'aluno-2', nome: 'Daniel Estudante' },
          ],
          totalAlunos: 2,
        },
        {
          semestreId: 'sem-2',
          semestreAno: 2027,
          semestrePeriodo: 2,
          disciplinaId: 'disc-2',
          codigo: 'FIS101',
          nome: 'Física',
          alunos: [],
          totalAlunos: 0,
        },
      ])),
    )
    renderPage()

    const firstSemester = await screen.findByRole('heading', { name: 'Semestre 2027 · 1' })
    const firstSemesterSection = firstSemester.closest('section')
    expect(firstSemester).toBeInTheDocument()
    expect(screen.getByRole('heading', { name: 'Semestre 2027 · 2' })).toBeInTheDocument()
    expect(screen.getByText(
      (_, element) => element?.tagName === 'P' && element.textContent === 'Total de alunos: 2',
    )).toBeInTheDocument()
    expect(screen.getByText('Carla Estudante')).toBeInTheDocument()
    expect(screen.getByText('A100')).toBeInTheDocument()
    expect(screen.getByText('Daniel Estudante')).toBeInTheDocument()
    expect(screen.getByText('Nenhum aluno matriculado.')).toBeInTheDocument()
    expect(firstSemesterSection).not.toBeNull()
    expect(within(firstSemesterSection ?? document.body).getByText('MAT101 — Cálculo')).toBeInTheDocument()
  })

  it('mostra um estado vazio quando o professor não possui disciplinas', async () => {
    server.use(
      http.get('/api/professor/disciplinas', () => HttpResponse.json([])),
    )
    renderPage()

    expect(await screen.findByText('Nenhuma disciplina atribuída.')).toBeInTheDocument()
  })

  it('mostra erros retornados pela API', async () => {
    server.use(
      http.get('/api/professor/disciplinas', () =>
        HttpResponse.json({ mensagem: 'Sessão sem permissão.' }, { status: 403 }),
      ),
    )
    renderPage()

    expect(await screen.findByRole('alert')).toHaveTextContent('Sessão sem permissão.')
  })
})
