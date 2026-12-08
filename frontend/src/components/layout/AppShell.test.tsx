import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import { createMemoryRouter, RouterProvider } from 'react-router'
import { http, HttpResponse } from 'msw'
import { describe, expect, it } from 'vitest'
import { AuthProvider } from '../../features/auth/AuthContext'
import { createAppRoutes } from '../../app/router'
import { server } from '../../test/setup'

describe('navegação lateral', () => {
  it('marca a rota ativa e fecha a gaveta com Escape ou ao navegar', async () => {
    document.cookie = 'XSRF-TOKEN=mock-csrf-token; Path=/'
    server.use(
      http.get('/api/auth/me', () =>
        HttpResponse.json({
          id: 'secretaria-1',
          login: 'secretaria',
          nome: 'Secretaria',
          papel: 'SECRETARIA',
        }),
      ),
      http.get('/api/cursos', () => HttpResponse.json([])),
      http.get('/api/usuarios', () => HttpResponse.json([])),
    )
    const router = createMemoryRouter(createAppRoutes(), {
      initialEntries: ['/secretaria/cursos'],
    })
    render(
      <AuthProvider>
        <RouterProvider router={router} />
      </AuthProvider>,
    )

    expect(await screen.findByRole('heading', { name: 'Cursos' })).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Cursos' })).toHaveAttribute(
      'aria-current',
      'page',
    )

    const menuButton = screen.getByRole('button', { name: 'Abrir navegação' })
    fireEvent.click(menuButton)
    expect(menuButton).toHaveAttribute('aria-expanded', 'true')
    fireEvent.keyDown(window, { key: 'Escape' })
    expect(menuButton).toHaveAttribute('aria-expanded', 'false')

    fireEvent.click(menuButton)
    fireEvent.click(screen.getByRole('link', { name: 'Usuários' }))
    await waitFor(() => {
      expect(router.state.location.pathname).toBe('/secretaria/usuarios')
      expect(screen.getByRole('button', { name: 'Abrir navegação' })).toHaveAttribute(
        'aria-expanded',
        'false',
      )
    })
    expect(await screen.findByRole('heading', { name: 'Usuários' })).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Usuários' })).toHaveAttribute(
      'aria-current',
      'page',
    )
  })
})
