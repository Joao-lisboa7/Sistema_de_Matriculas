import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router'
import { http, HttpResponse } from 'msw'
import { describe, expect, it } from 'vitest'
import { server } from '../../test/setup'
import { NotificacoesPage } from './NotificacoesPage'

const notifications = [
  {
    id: 'notice-1',
    titulo: 'Disciplina cancelada',
    mensagem: 'Cálculo I foi cancelada por não atingir o mínimo de alunos.',
    criadaEm: '2026-12-07T12:30:00.000Z',
    lida: false,
    semestreId: 'semester-1',
    disciplinaId: 'discipline-1',
  },
  {
    id: 'notice-2',
    titulo: 'Aviso anterior',
    mensagem: 'Esta notificação já foi consultada.',
    criadaEm: '2026-12-06T09:00:00.000Z',
    lida: true,
  },
]

function renderPage() {
  return render(
    <MemoryRouter>
      <NotificacoesPage />
    </MemoryRouter>,
  )
}

describe('notificações do aluno', () => {
  it('lista título, mensagem, data e estado; marca como lida sem remover o aviso', async () => {
    document.cookie = 'XSRF-TOKEN=csrf-token; Path=/'
    let submittedBody: unknown
    server.use(
      http.get('/api/aluno/notificacoes', () => HttpResponse.json(notifications)),
      http.patch('/api/aluno/notificacoes/notice-1/lida', async ({ request }) => {
        expect(request.headers.get('X-XSRF-TOKEN')).toBe('csrf-token')
        submittedBody = await request.json()
        return HttpResponse.json({ ...notifications[0], lida: true })
      }),
    )
    renderPage()

    expect(await screen.findByRole('heading', { name: 'Disciplina cancelada' })).toBeInTheDocument()
    expect(screen.getByText('Cálculo I foi cancelada por não atingir o mínimo de alunos.')).toBeInTheDocument()
    expect(screen.getByText('Não lida')).toBeInTheDocument()
    expect(screen.getByText('Lida')).toBeInTheDocument()
    expect(document.querySelector('time')).toHaveAttribute(
      'dateTime',
      '2026-12-07T12:30:00.000Z',
    )

    fireEvent.click(screen.getByRole('button', { name: 'Marcar como lida' }))

    await waitFor(() => expect(screen.getAllByText('Lida')).toHaveLength(2))
    expect(screen.getByRole('heading', { name: 'Disciplina cancelada' })).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Marcar como lida' })).not.toBeInTheDocument()
    expect(submittedBody).toEqual({ lida: true })
  })

  it('exibe estado vazio quando não há notificações', async () => {
    server.use(
      http.get('/api/aluno/notificacoes', () => HttpResponse.json([])),
    )
    renderPage()

    expect(await screen.findByText('Você não tem notificações.')).toBeInTheDocument()
  })

  it('mostra erro da API e mantém estado de carregamento enquanto consulta', async () => {
    let resolveResponse!: () => void
    const responsePending = new Promise<void>((resolve) => {
      resolveResponse = resolve
    })
    server.use(
      http.get('/api/aluno/notificacoes', async () => {
        await responsePending
        return HttpResponse.json({ mensagem: 'Notificações indisponíveis.' }, { status: 503 })
      }),
    )
    renderPage()

    expect(screen.getByRole('status')).toHaveTextContent('Carregando notificações...')
    resolveResponse()
    expect(await screen.findByRole('alert')).toHaveTextContent('Notificações indisponíveis.')
  })
})
