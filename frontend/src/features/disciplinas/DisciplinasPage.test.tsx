import { fireEvent, render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router'
import { http, HttpResponse } from 'msw'
import { describe, expect, it } from 'vitest'
import { server } from '../../test/setup'
import { DisciplinasPage } from './DisciplinasPage'

describe('gestão de disciplinas', () => {
  it('envia código, créditos e curso no cadastro', async () => {
    document.cookie = 'XSRF-TOKEN=csrf-token; Path=/'
    let submittedBody: unknown
    server.use(
      http.get('/api/disciplinas', () => HttpResponse.json([])),
      http.get('/api/cursos', () =>
        HttpResponse.json([{ id: 'curso-1', nome: 'Engenharia', numeroCreditos: 180 }]),
      ),
      http.post('/api/disciplinas', async ({ request }) => {
        expect(request.headers.get('X-XSRF-TOKEN')).toBe('csrf-token')
        submittedBody = await request.json()
        return HttpResponse.json(
          {
            id: 'disciplina-1',
            codigo: 'MAT101',
            nome: 'Cálculo I',
            creditos: 4,
            cursoId: 'curso-1',
            situacao: 'ATIVA',
          },
          { status: 201 },
        )
      }),
    )
    render(
      <MemoryRouter>
        <DisciplinasPage />
      </MemoryRouter>,
    )

    fireEvent.change(await screen.findByLabelText('Código *'), { target: { value: 'MAT101' } })
    fireEvent.change(screen.getByLabelText('Nome *'), { target: { value: 'Cálculo I' } })
    fireEvent.change(screen.getByLabelText('Créditos *'), { target: { value: '4' } })
    fireEvent.change(screen.getByLabelText('Curso *'), { target: { value: 'curso-1' } })
    fireEvent.click(screen.getByRole('button', { name: 'Cadastrar disciplina' }))

    expect(await screen.findByRole('status')).toHaveTextContent('Disciplina cadastrada.')
    expect(submittedBody).toEqual({
      codigo: 'MAT101',
      nome: 'Cálculo I',
      creditos: 4,
      cursoId: 'curso-1',
    })
  })
})
