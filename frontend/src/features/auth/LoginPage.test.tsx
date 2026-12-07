import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import { createMemoryRouter, RouterProvider } from 'react-router'
import { describe, expect, it } from 'vitest'
import { AuthProvider } from './AuthContext'
import { createAppRoutes } from '../../app/router'
import { server } from '../../test/setup'
import { http, HttpResponse } from 'msw'

describe('autenticação e proteção de rotas', () => {
  it('autentica e direciona o usuário para a área correspondente ao papel', async () => {
    document.cookie = 'XSRF-TOKEN=mock-csrf-token; Path=/'
    const router = createMemoryRouter(createAppRoutes(), { initialEntries: ['/login'] })

    render(
      <AuthProvider>
        <RouterProvider router={router} />
      </AuthProvider>,
    )

    fireEvent.change(await screen.findByLabelText('Usuário'), { target: { value: 'aluno' } })
    fireEvent.change(screen.getByLabelText('Senha'), { target: { value: 'senha' } })
    fireEvent.click(screen.getByRole('button', { name: 'Entrar' }))

    expect(await screen.findByRole('heading', { name: 'Área do aluno' })).toBeInTheDocument()
    expect(router.state.location.pathname).toBe('/aluno')
  })

  it('redireciona para a área autorizada quando o papel não corresponde à rota', async () => {
    server.use(
      http.get('/api/auth/me', () =>
        HttpResponse.json({ id: 'aluno-id', login: 'aluno', nome: 'Aluno', papel: 'ALUNO' }),
      ),
    )
    const router = createMemoryRouter(createAppRoutes(), {
      initialEntries: ['/secretaria'],
    })

    render(
      <AuthProvider>
        <RouterProvider router={router} />
      </AuthProvider>,
    )

    expect(await screen.findByRole('heading', { name: 'Área do aluno' })).toBeInTheDocument()
    await waitFor(() => expect(router.state.location.pathname).toBe('/aluno'))
  })
})
