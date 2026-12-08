import { fireEvent, render, screen } from '@testing-library/react'
import { createMemoryRouter, RouterProvider } from 'react-router'
import { http, HttpResponse } from 'msw'
import { describe, expect, it } from 'vitest'
import { AuthProvider } from '../auth/AuthContext'
import { createAppRoutes } from '../../app/router'
import { server } from '../../test/setup'
import type { UsuarioCreateRequest } from '../../types/usuario'

function openRegistrationAs(papel: 'SECRETARIA' | 'ALUNO' = 'SECRETARIA') {
  document.cookie = 'XSRF-TOKEN=mock-csrf-token; Path=/'
  server.use(
    http.get('/api/auth/me', () =>
      HttpResponse.json({
        id: 'usuario-atual',
        login: 'secretaria',
        nome: 'Secretaria',
        papel,
      }),
    ),
    http.get('/api/cursos', () =>
      HttpResponse.json([{ id: 'curso-1', nome: 'Engenharia', numeroCreditos: 180 }]),
    ),
  )

  const router = createMemoryRouter(createAppRoutes(), {
    initialEntries: ['/secretaria/usuarios/novo'],
  })

  render(
    <AuthProvider>
      <RouterProvider router={router} />
    </AuthProvider>,
  )
  return router
}

async function fillRequiredFields() {
  fireEvent.change(await screen.findByLabelText('Login *'), {
    target: { value: 'novo.aluno' },
  })
  fireEvent.change(screen.getByLabelText('Nome *'), { target: { value: 'Novo Aluno' } })
  fireEvent.change(screen.getByLabelText('E-mail *'), {
    target: { value: 'aluno@example.edu' },
  })
  fireEvent.change(screen.getByLabelText('Papel *'), { target: { value: 'ALUNO' } })
  await screen.findByRole('option', { name: 'Engenharia' })
  fireEvent.change(await screen.findByLabelText('Curso *'), { target: { value: 'curso-1' } })
  fireEvent.change(screen.getByLabelText('Senha *'), { target: { value: 'senha-segura' } })
}

describe('cadastro de usuário pela secretaria', () => {
  it('envia os campos do contrato e confirma cadastro com resposta 201', async () => {
    let submitted: UsuarioCreateRequest | undefined
    server.use(
      http.post('/api/usuarios', async ({ request }) => {
        expect(request.headers.get('X-XSRF-TOKEN')).toBe('mock-csrf-token')
        submitted = (await request.json()) as UsuarioCreateRequest
        return HttpResponse.json(
          {
            id: 'novo-id',
            login: 'novo.aluno',
            nome: 'Novo Aluno',
            email: 'aluno@example.edu',
            papel: 'ALUNO',
          },
          { status: 201 },
        )
      }),
    )
    openRegistrationAs()
    await fillRequiredFields()
    fireEvent.change(screen.getByLabelText('Matrícula'), { target: { value: '2026001' } })
    fireEvent.click(screen.getByRole('button', { name: 'Cadastrar usuário' }))

    expect(await screen.findByRole('status')).toHaveTextContent(
      'Usuário Novo Aluno cadastrado com sucesso.',
    )
    expect(submitted).toEqual({
      login: 'novo.aluno',
      nome: 'Novo Aluno',
      email: 'aluno@example.edu',
      papel: 'ALUNO',
      senha: 'senha-segura',
      cursoId: 'curso-1',
      matricula: '2026001',
    })
  })

  it('mostra mensagem e erros de campo enviados pela API em resposta 400', async () => {
    server.use(
      http.post('/api/usuarios', () =>
        HttpResponse.json(
          { mensagem: 'Dados inválidos.', campos: { email: 'E-mail inválido.' } },
          { status: 400 },
        ),
      ),
    )
    openRegistrationAs()
    await fillRequiredFields()
    fireEvent.click(screen.getByRole('button', { name: 'Cadastrar usuário' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('Dados inválidos.')
    expect(screen.getByText('E-mail inválido.')).toBeInTheDocument()
  })

  it('mostra a mensagem da API para login duplicado em resposta 409', async () => {
    server.use(
      http.post('/api/usuarios', () =>
        HttpResponse.json(
          { mensagem: 'Já existe um usuário com este login.' },
          { status: 409 },
        ),
      ),
    )
    openRegistrationAs()
    await fillRequiredFields()
    fireEvent.click(screen.getByRole('button', { name: 'Cadastrar usuário' }))

    expect(await screen.findByRole('alert')).toHaveTextContent(
      'Já existe um usuário com este login.',
    )
  })

  it('impede aluno de acessar a rota de cadastro', async () => {
    const router = openRegistrationAs('ALUNO')

    expect(await screen.findByRole('heading', { name: 'Área do aluno' })).toBeInTheDocument()
    expect(router.state.location.pathname).toBe('/aluno')
  })
})
