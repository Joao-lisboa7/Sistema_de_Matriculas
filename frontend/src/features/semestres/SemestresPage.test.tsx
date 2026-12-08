import { fireEvent, render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router'
import { http, HttpResponse } from 'msw'
import { describe, expect, it } from 'vitest'
import { server } from '../../test/setup'
import { SemestresPage } from './SemestresPage'

describe('currículo por semestre', () => {
  it('cadastra semestre com ano e período inteiros sem impor uma faixa de período', async () => {
    document.cookie = 'XSRF-TOKEN=csrf-token; Path=/'
    let submittedBody: unknown
    server.use(
      http.get('/api/semestres', () => HttpResponse.json([])),
      http.get('/api/disciplinas', () => HttpResponse.json([])),
      http.post('/api/semestres', async ({ request }) => {
        expect(request.headers.get('X-XSRF-TOKEN')).toBe('csrf-token')
        submittedBody = await request.json()
        return HttpResponse.json(
          { id: 'semestre-1', ano: 2027, periodo: 0, disciplinaIds: [] },
          { status: 201 },
        )
      }),
    )
    render(
      <MemoryRouter>
        <SemestresPage />
      </MemoryRouter>,
    )

    fireEvent.change(await screen.findByLabelText('Ano *'), { target: { value: '2027' } })
    fireEvent.change(screen.getByLabelText('Período *'), { target: { value: '0' } })
    fireEvent.click(screen.getByRole('button', { name: 'Cadastrar semestre' }))

    expect(await screen.findByRole('status')).toHaveTextContent('Semestre cadastrado.')
    expect(submittedBody).toEqual({ ano: 2027, periodo: 0 })
  })

  it('apresenta o conflito informado pela API para semestre já cadastrado', async () => {
    document.cookie = 'XSRF-TOKEN=csrf-token; Path=/'
    server.use(
      http.get('/api/semestres', () => HttpResponse.json([])),
      http.get('/api/disciplinas', () => HttpResponse.json([])),
      http.post('/api/semestres', () =>
        HttpResponse.json({ mensagem: 'Semestre já cadastrado.' }, { status: 409 }),
      ),
    )
    render(
      <MemoryRouter>
        <SemestresPage />
      </MemoryRouter>,
    )

    fireEvent.change(await screen.findByLabelText('Ano *'), { target: { value: '2027' } })
    fireEvent.change(screen.getByLabelText('Período *'), { target: { value: '-3' } })
    fireEvent.click(screen.getByRole('button', { name: 'Cadastrar semestre' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('Semestre já cadastrado.')
  })

  it('substitui o currículo pelo conjunto de disciplinas selecionado', async () => {
    document.cookie = 'XSRF-TOKEN=csrf-token; Path=/'
    let submittedBody: unknown
    server.use(
      http.get('/api/semestres', () =>
        HttpResponse.json([
          { id: 'semestre-1', ano: 2027, periodo: 1, disciplinaIds: ['disciplina-1'] },
        ]),
      ),
      http.get('/api/disciplinas', () =>
        HttpResponse.json([
          {
            id: 'disciplina-1',
            codigo: 'MAT101',
            nome: 'Cálculo I',
            creditos: 4,
            cursoId: 'curso-1',
            situacao: 'ATIVA',
          },
          {
            id: 'disciplina-2',
            codigo: 'FIS101',
            nome: 'Física I',
            creditos: 4,
            cursoId: 'curso-1',
            situacao: 'ATIVA',
          },
        ]),
      ),
      http.put('/api/semestres/semestre-1/curriculo', async ({ request }) => {
        expect(request.headers.get('X-XSRF-TOKEN')).toBe('csrf-token')
        submittedBody = await request.json()
        return HttpResponse.json({
          id: 'semestre-1',
          ano: 2027,
          periodo: 1,
          disciplinaIds: ['disciplina-1', 'disciplina-2'],
        })
      }),
    )
    render(
      <MemoryRouter>
        <SemestresPage />
      </MemoryRouter>,
    )

    fireEvent.click(await screen.findByLabelText('FIS101 — Física I'))
    fireEvent.click(screen.getByRole('button', { name: 'Salvar currículo' }))

    expect(await screen.findByRole('status')).toHaveTextContent('Currículo atualizado.')
    expect(submittedBody).toEqual({ disciplinaIds: ['disciplina-1', 'disciplina-2'] })
  })
})
