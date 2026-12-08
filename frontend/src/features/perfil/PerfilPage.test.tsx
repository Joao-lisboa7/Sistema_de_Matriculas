import { fireEvent, render, screen, waitFor, within } from '@testing-library/react'
import { createMemoryRouter, RouterProvider } from 'react-router'
import { http, HttpResponse } from 'msw'
import { describe, expect, it } from 'vitest'
import { AuthProvider } from '../auth/AuthContext'
import { createAppRoutes } from '../../app/router'
import { server } from '../../test/setup'
import type { UsuarioCreated } from '../../types/usuario'

const profile = {
  id: 'aluno-1',
  login: 'aluno',
  nome: 'Ana Aluna',
  email: 'ana@example.edu',
  papel: 'ALUNO' as const,
  matricula: '2026001',
  curso: 'Engenharia',
}

function openProfile() {
  document.cookie = 'XSRF-TOKEN=mock-csrf-token; Path=/'
  server.use(
    http.get('/api/auth/me', () => HttpResponse.json(profile)),
    http.get('/api/usuarios/me', () => HttpResponse.json(profile)),
  )
  const router = createMemoryRouter(createAppRoutes(), {
    initialEntries: ['/perfil'],
  })
  render(
    <AuthProvider>
      <RouterProvider router={router} />
    </AuthProvider>,
  )
  return router
}

describe('perfil próprio', () => {
  it('mantém os dados administrativos somente leitura e atualiza o nome de sessão', async () => {
    let submitted: Record<string, unknown> | undefined
    server.use(
      http.put('/api/usuarios/me', async ({ request }) => {
        expect(request.headers.get('X-XSRF-TOKEN')).toBe('mock-csrf-token')
        submitted = (await request.json()) as Record<string, unknown>
        return HttpResponse.json({
          ...profile,
          nome: 'Ana Atualizada',
          email: 'ana.atualizada@example.edu',
        } satisfies UsuarioCreated & typeof profile)
      }),
    )
    openProfile()

    expect(await screen.findByText('2026001')).toBeInTheDocument()
    expect(screen.getByText('Engenharia')).toBeInTheDocument()
    expect(screen.getByText('Esses dados são alterados pela Secretaria.')).toBeInTheDocument()
    expect(screen.getByText('aluno')).toBeInTheDocument()
    expect(
      within(screen.getByRole('region', { name: 'Dados da conta' })).getByText('Aluno'),
    ).toBeInTheDocument()

    fireEvent.change(screen.getByLabelText('Nome *'), {
      target: { value: 'Ana Atualizada' },
    })
    fireEvent.change(screen.getByLabelText('E-mail *'), {
      target: { value: 'ana.atualizada@example.edu' },
    })
    fireEvent.click(screen.getByRole('button', { name: 'Salvar alterações' }))

    expect(await screen.findByText('Perfil atualizado.')).toBeInTheDocument()
    await waitFor(() => {
      expect(screen.getByText('Ana Atualizada')).toBeInTheDocument()
    })
    expect(submitted).toEqual({
      nome: 'Ana Atualizada',
      email: 'ana.atualizada@example.edu',
    })
    expect(screen.getByLabelText('Senha atual')).toHaveValue('')
  })

  it('exige senha atual para trocar senha e mostra erro de campo do servidor', async () => {
    server.use(
      http.put('/api/usuarios/me', () =>
        HttpResponse.json(
          {
            mensagem: 'Dados inválidos.',
            campos: { senhaAtual: 'Senha atual incorreta.' },
          },
          { status: 400 },
        ),
      ),
    )
    openProfile()

    fireEvent.change(await screen.findByLabelText('Nova senha'), {
      target: { value: 'nova' },
    })
    expect(screen.getByLabelText('Senha atual')).toBeRequired()
    fireEvent.change(screen.getByLabelText('Senha atual'), {
      target: { value: 'errada' },
    })
    fireEvent.click(screen.getByRole('button', { name: 'Salvar alterações' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('Dados inválidos.')
    expect(screen.getByText('Senha atual incorreta.')).toBeInTheDocument()
  })
})
