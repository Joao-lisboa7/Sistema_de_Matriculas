import { fireEvent, render, screen, within } from '@testing-library/react'
import { MemoryRouter } from 'react-router'
import { http, HttpResponse } from 'msw'
import { describe, expect, it } from 'vitest'
import { server } from '../../test/setup'
import { AtribuicoesDocentesPage } from './AtribuicoesDocentesPage'

const semesters = [
  { id: 'sem-1', ano: 2027, periodo: 1, disciplinaIds: ['disc-1', 'disc-2'] },
  { id: 'sem-2', ano: 2027, periodo: 2, disciplinaIds: ['disc-3'] },
]

const disciplines = [
  { id: 'disc-1', codigo: 'MAT101', nome: 'Cálculo', creditos: 4, cursoId: 'curso', situacao: 'ATIVA' },
  { id: 'disc-2', codigo: 'FIS101', nome: 'Física', creditos: 4, cursoId: 'curso', situacao: 'ATIVA' },
  { id: 'disc-3', codigo: 'QUI101', nome: 'Química', creditos: 4, cursoId: 'curso', situacao: 'ATIVA' },
  { id: 'fora', codigo: 'OUT999', nome: 'Fora do currículo', creditos: 4, cursoId: 'curso', situacao: 'ATIVA' },
]

const users = [
  { id: 'prof-1', login: 'p1', nome: 'Ana Docente', email: 'ana@example.test', papel: 'PROFESSOR', ativo: true },
  { id: 'prof-2', login: 'p2', nome: 'Bruno Docente', email: 'bruno@example.test', papel: 'PROFESSOR', ativo: true },
  { id: 'prof-inactive', login: 'p3', nome: 'Docente inativo', email: 'inativo@example.test', papel: 'PROFESSOR', ativo: false },
  { id: 'aluno', login: 'a1', nome: 'Pessoa aluna', email: 'aluno@example.test', papel: 'ALUNO', ativo: true },
]

function renderPage() {
  return render(
    <MemoryRouter>
      <AtribuicoesDocentesPage />
    </MemoryRouter>,
  )
}

describe('atribuições docentes por semestre', () => {
  it('carrega o currículo e docentes ativos, salva substituindo o conjunto e troca de semestre', async () => {
    document.cookie = 'XSRF-TOKEN=csrf-token; Path=/'
    let submittedBody: unknown
    server.use(
      http.get('/api/semestres', () => HttpResponse.json(semesters)),
      http.get('/api/disciplinas', () => HttpResponse.json(disciplines)),
      http.get('/api/usuarios', () => HttpResponse.json(users)),
      http.get('/api/semestres/:semesterId/atribuicoes-docentes', ({ params }) =>
        HttpResponse.json(params.semesterId === 'sem-1'
          ? [{ disciplinaId: 'disc-1', professorId: 'prof-1', professorNome: 'Ana Docente' }]
          : []),
      ),
      http.put('/api/semestres/sem-1/atribuicoes-docentes', async ({ request }) => {
        expect(request.headers.get('X-XSRF-TOKEN')).toBe('csrf-token')
        submittedBody = await request.json()
        return HttpResponse.json([
          { disciplinaId: 'disc-1', professorId: 'prof-2', professorNome: 'Bruno Docente' },
          { disciplinaId: 'disc-2', professorId: 'prof-1', professorNome: 'Ana Docente' },
        ])
      }),
    )
    renderPage()

    const calculation = await screen.findByLabelText('MAT101 — Cálculo')
    const physics = screen.getByLabelText('FIS101 — Física')
    expect(within(calculation).getByRole('option', { name: 'Ana Docente' })).toBeInTheDocument()
    expect(within(calculation).queryByRole('option', { name: 'Docente inativo' })).not.toBeInTheDocument()
    expect(within(calculation).queryByRole('option', { name: 'Pessoa aluna' })).not.toBeInTheDocument()

    fireEvent.change(calculation, { target: { value: 'prof-2' } })
    fireEvent.change(physics, { target: { value: 'prof-1' } })
    fireEvent.click(await screen.findByRole('button', { name: 'Salvar atribuições' }))

    expect(await screen.findByRole('status')).toHaveTextContent('Atribuições docentes atualizadas.')
    expect(submittedBody).toEqual({
      atribuicoes: [
        { disciplinaId: 'disc-1', professorId: 'prof-2' },
        { disciplinaId: 'disc-2', professorId: 'prof-1' },
      ],
    })

    fireEvent.change(screen.getByLabelText('Semestre'), { target: { value: 'sem-2' } })
    expect(await screen.findByLabelText('QUI101 — Química')).toHaveValue('')
    expect(screen.queryByLabelText('MAT101 — Cálculo')).not.toBeInTheDocument()
  })

  it('exibe o erro do backend ao rejeitar a substituição', async () => {
    document.cookie = 'XSRF-TOKEN=csrf-token; Path=/'
    server.use(
      http.get('/api/semestres', () => HttpResponse.json(semesters.slice(0, 1))),
      http.get('/api/disciplinas', () => HttpResponse.json(disciplines)),
      http.get('/api/usuarios', () => HttpResponse.json(users)),
      http.get('/api/semestres/:semesterId/atribuicoes-docentes', () => HttpResponse.json([])),
      http.put('/api/semestres/sem-1/atribuicoes-docentes', () =>
        HttpResponse.json({ mensagem: 'O professor não está ativo.' }, { status: 409 }),
      ),
    )
    renderPage()

    await screen.findByLabelText('MAT101 — Cálculo')
    fireEvent.click(screen.getByRole('button', { name: 'Salvar atribuições' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('O professor não está ativo.')
  })
})
