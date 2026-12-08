import { fireEvent, render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router'
import { http, HttpResponse } from 'msw'
import { describe, expect, it } from 'vitest'
import { server } from '../../test/setup'
import { CursosPage } from './CursosPage'

function renderPage() {
  return render(
    <MemoryRouter>
      <CursosPage />
    </MemoryRouter>,
  )
}

describe('gestão de cursos', () => {
  it('cadastra curso com os campos e tipos previstos no contrato', async () => {
    document.cookie = 'XSRF-TOKEN=csrf-token; Path=/'
    let submittedBody: unknown
    server.use(
      http.get('/api/cursos', () => HttpResponse.json([])),
      http.post('/api/cursos', async ({ request }) => {
        expect(request.headers.get('X-XSRF-TOKEN')).toBe('csrf-token')
        submittedBody = await request.json()
        return HttpResponse.json(
          { id: 'curso-1', nome: 'Engenharia', numeroCreditos: 180 },
          { status: 201 },
        )
      }),
    )
    renderPage()

    fireEvent.change(await screen.findByLabelText('Nome *'), {
      target: { value: 'Engenharia' },
    })
    fireEvent.change(screen.getByLabelText('Número de créditos *'), {
      target: { value: '180' },
    })
    fireEvent.click(screen.getByRole('button', { name: 'Cadastrar curso' }))

    expect(await screen.findByRole('status')).toHaveTextContent('Curso cadastrado.')
    expect(submittedBody).toEqual({ nome: 'Engenharia', numeroCreditos: 180 })
  })

  it('apresenta a mensagem da API quando o curso não pode ser excluído', async () => {
    document.cookie = 'XSRF-TOKEN=csrf-token; Path=/'
    server.use(
      http.get('/api/cursos', () =>
        HttpResponse.json([{ id: 'curso-1', nome: 'Engenharia', numeroCreditos: 180 }]),
      ),
      http.delete('/api/cursos/curso-1', () =>
        HttpResponse.json({ mensagem: 'Há disciplinas vinculadas ao curso.' }, { status: 409 }),
      ),
    )
    renderPage()

    fireEvent.click(await screen.findByRole('button', { name: 'Excluir' }))

    expect(await screen.findByRole('alert')).toHaveTextContent(
      'Há disciplinas vinculadas ao curso.',
    )
  })

  it('atualiza curso pela rota PUT e substitui o item na lista', async () => {
    document.cookie = 'XSRF-TOKEN=csrf-token; Path=/'
    let submittedBody: unknown
    server.use(
      http.get('/api/cursos', () =>
        HttpResponse.json([{ id: 'curso-1', nome: 'Engenharia', numeroCreditos: 180 }]),
      ),
      http.put('/api/cursos/curso-1', async ({ request }) => {
        expect(request.headers.get('X-XSRF-TOKEN')).toBe('csrf-token')
        submittedBody = await request.json()
        return HttpResponse.json({
          id: 'curso-1',
          nome: 'Engenharia Civil',
          numeroCreditos: 200,
        })
      }),
    )
    renderPage()

    fireEvent.click(await screen.findByRole('button', { name: 'Editar' }))
    fireEvent.change(screen.getByLabelText('Nome *'), {
      target: { value: 'Engenharia Civil' },
    })
    fireEvent.change(screen.getByLabelText('Número de créditos *'), {
      target: { value: '200' },
    })
    fireEvent.click(screen.getByRole('button', { name: 'Salvar curso' }))

    expect(await screen.findByRole('status')).toHaveTextContent('Curso atualizado.')
    expect(screen.getByText('Engenharia Civil')).toBeInTheDocument()
    expect(submittedBody).toEqual({ nome: 'Engenharia Civil', numeroCreditos: 200 })
  })
})
