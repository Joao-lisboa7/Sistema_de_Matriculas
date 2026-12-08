import { fireEvent, render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router'
import { http, HttpResponse } from 'msw'
import { describe, expect, it } from 'vitest'
import { server } from '../../test/setup'
import { PeriodosPage } from './PeriodosPage'

const semester = {
  id: 'semestre-1',
  ano: 2027,
  periodo: 0,
  disciplinaIds: [],
}

const closedPeriod = {
  id: 'periodo-1',
  semestreId: 'semestre-1',
  dataInicio: '2027-01-10',
  dataFim: '2027-01-20',
  aberto: false,
}

function renderPage() {
  return render(
    <MemoryRouter>
      <PeriodosPage />
    </MemoryRouter>,
  )
}

describe('gestão de períodos de matrícula', () => {
  it('cadastra período fechado com datas ISO e semestre selecionado', async () => {
    document.cookie = 'XSRF-TOKEN=csrf-token; Path=/'
    let submittedBody: unknown
    server.use(
      http.get('/api/periodos-matricula', () => HttpResponse.json([])),
      http.get('/api/semestres', () => HttpResponse.json([semester])),
      http.post('/api/periodos-matricula', async ({ request }) => {
        expect(request.headers.get('X-XSRF-TOKEN')).toBe('csrf-token')
        submittedBody = await request.json()
        return HttpResponse.json(
          { ...closedPeriod },
          { status: 201 },
        )
      }),
    )
    renderPage()

    fireEvent.change(await screen.findByLabelText('Data de início *'), {
      target: { value: '2027-01-10' },
    })
    fireEvent.change(screen.getByLabelText('Data de fim *'), {
      target: { value: '2027-01-20' },
    })
    fireEvent.click(screen.getByRole('button', { name: 'Cadastrar período' }))

    expect(await screen.findByRole('status')).toHaveTextContent('Período cadastrado fechado.')
    expect(submittedBody).toEqual({
      semestreId: 'semestre-1',
      dataInicio: '2027-01-10',
      dataFim: '2027-01-20',
    })
    expect(screen.getByText('Fechado')).toBeInTheDocument()
  })

  it('atualiza datas de um período fechado sem permitir edição de aberto', async () => {
    document.cookie = 'XSRF-TOKEN=csrf-token; Path=/'
    let submittedBody: unknown
    server.use(
      http.get('/api/periodos-matricula', () => HttpResponse.json([closedPeriod])),
      http.get('/api/semestres', () => HttpResponse.json([semester])),
      http.put('/api/periodos-matricula/periodo-1', async ({ request }) => {
        expect(request.headers.get('X-XSRF-TOKEN')).toBe('csrf-token')
        submittedBody = await request.json()
        return HttpResponse.json({ ...closedPeriod, dataFim: '2027-01-25' })
      }),
    )
    renderPage()

    fireEvent.click(await screen.findByRole('button', { name: 'Editar datas' }))
    fireEvent.change(screen.getByLabelText('Data de fim *', { selector: '#edit-period-end' }), {
      target: { value: '2027-01-25' },
    })
    fireEvent.click(screen.getByRole('button', { name: 'Salvar datas' }))

    expect(await screen.findByRole('status')).toHaveTextContent('Datas do período atualizadas.')
    expect(submittedBody).toEqual({
      dataInicio: '2027-01-10',
      dataFim: '2027-01-25',
    })
  })

  it('abre e encerra período nas rotas contratuais', async () => {
    document.cookie = 'XSRF-TOKEN=csrf-token; Path=/'
    const actions: string[] = []
    let open = false
    server.use(
      http.get('/api/periodos-matricula', () =>
        HttpResponse.json([{ ...closedPeriod, aberto: open }]),
      ),
      http.get('/api/semestres', () => HttpResponse.json([semester])),
      http.post('/api/periodos-matricula/periodo-1/abrir', ({ request }) => {
        expect(request.headers.get('X-XSRF-TOKEN')).toBe('csrf-token')
        actions.push('abrir')
        open = true
        return HttpResponse.json({ ...closedPeriod, aberto: true })
      }),
      http.post('/api/periodos-matricula/periodo-1/encerrar', ({ request }) => {
        expect(request.headers.get('X-XSRF-TOKEN')).toBe('csrf-token')
        actions.push('encerrar')
        open = false
        return HttpResponse.json({ ...closedPeriod, aberto: false })
      }),
    )
    renderPage()

    fireEvent.click(await screen.findByRole('button', { name: 'Abrir' }))
    expect(await screen.findByRole('status')).toHaveTextContent('Período aberto.')
    expect(await screen.findByRole('button', { name: 'Encerrar' })).toBeInTheDocument()

    fireEvent.click(screen.getByRole('button', { name: 'Encerrar' }))
    expect(await screen.findByRole('status')).toHaveTextContent('Período encerrado.')
    expect(actions).toEqual(['abrir', 'encerrar'])
  })

  it('exibe mensagem do backend quando a abertura conflita com o estado do período', async () => {
    document.cookie = 'XSRF-TOKEN=csrf-token; Path=/'
    server.use(
      http.get('/api/periodos-matricula', () => HttpResponse.json([closedPeriod])),
      http.get('/api/semestres', () => HttpResponse.json([semester])),
      http.post('/api/periodos-matricula/periodo-1/abrir', () =>
        HttpResponse.json({ mensagem: 'Período já aberto.' }, { status: 409 }),
      ),
    )
    renderPage()

    fireEvent.click(await screen.findByRole('button', { name: 'Abrir' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('Período já aberto.')
  })
})
