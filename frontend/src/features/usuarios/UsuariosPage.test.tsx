import { fireEvent, render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router'
import { http, HttpResponse } from 'msw'
import { describe, expect, it } from 'vitest'
import { server } from '../../test/setup'
import { UsuariosPage } from './UsuariosPage'

const user = {
  id: 'usuario-1',
  login: 'joana',
  nome: 'Joana',
  email: 'joana@example.edu',
  papel: 'ALUNO',
  ativo: true,
  matricula: '2026001',
  curso: 'Engenharia legado',
}
const courses = [{ id: 'curso-1', nome: 'Engenharia', numeroCreditos: 180 }]

describe('gestão de usuários', () => {
  it('envia PATCH de status usando o contrato e atualiza o usuário', async () => {
    document.cookie = 'XSRF-TOKEN=csrf-token; Path=/'
    let submittedBody: unknown
    server.use(
      http.get('/api/usuarios', () => HttpResponse.json([user])),
      http.get('/api/cursos', () => HttpResponse.json(courses)),
      http.patch('/api/usuarios/usuario-1/status', async ({ request }) => {
        expect(request.headers.get('X-XSRF-TOKEN')).toBe('csrf-token')
        submittedBody = await request.json()
        return HttpResponse.json({ ...user, ativo: false })
      }),
    )
    render(
      <MemoryRouter>
        <UsuariosPage />
      </MemoryRouter>,
    )

    fireEvent.click(await screen.findByRole('button', { name: 'Desativar' }))

    expect(await screen.findByRole('status')).toHaveTextContent('Status do usuário atualizado.')
    expect(submittedBody).toEqual({ ativo: false })
    expect(screen.getByText('Inativo')).toBeInTheDocument()
  })

  it('mostra o erro da API quando o login atualizado já está em uso', async () => {
    document.cookie = 'XSRF-TOKEN=csrf-token; Path=/'
    server.use(
      http.get('/api/usuarios', () => HttpResponse.json([user])),
      http.get('/api/cursos', () => HttpResponse.json(courses)),
      http.put('/api/usuarios/usuario-1', () =>
        HttpResponse.json({ mensagem: 'Login em uso.' }, { status: 409 }),
      ),
    )
    render(
      <MemoryRouter>
        <UsuariosPage />
      </MemoryRouter>,
    )

    fireEvent.click(await screen.findByRole('button', { name: 'Editar' }))
    fireEvent.click(screen.getByRole('button', { name: 'Salvar alterações' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('Login em uso.')
  })

  it('substitui a senha pela rota contratada sem incluir credenciais no retorno', async () => {
    document.cookie = 'XSRF-TOKEN=csrf-token; Path=/'
    let submittedBody: unknown
    server.use(
      http.get('/api/usuarios', () => HttpResponse.json([user])),
      http.get('/api/cursos', () => HttpResponse.json(courses)),
      http.put('/api/usuarios/usuario-1/senha', async ({ request }) => {
        expect(request.headers.get('X-XSRF-TOKEN')).toBe('csrf-token')
        submittedBody = await request.json()
        return new HttpResponse(null, { status: 204 })
      }),
    )
    render(
      <MemoryRouter>
        <UsuariosPage />
      </MemoryRouter>,
    )

    fireEvent.click(await screen.findByRole('button', { name: 'Editar' }))
    fireEvent.change(screen.getByLabelText('Nova senha *'), {
      target: { value: 'nova-senha' },
    })
    fireEvent.click(screen.getByRole('button', { name: 'Atualizar senha' }))

    expect(await screen.findByRole('status')).toHaveTextContent('Senha atualizada.')
    expect(submittedBody).toEqual({ senha: 'nova-senha' })
    expect(screen.queryByText('nova-senha')).not.toBeInTheDocument()
  })

  it('associa aluno legado a curso pela seleção explícita sem inferir pelo texto legado', async () => {
    document.cookie = 'XSRF-TOKEN=csrf-token; Path=/'
    let submittedBody: unknown
    server.use(
      http.get('/api/usuarios', () => HttpResponse.json([user])),
      http.get('/api/cursos', () => HttpResponse.json(courses)),
      http.put('/api/usuarios/usuario-1', async ({ request }) => {
        expect(request.headers.get('X-XSRF-TOKEN')).toBe('csrf-token')
        submittedBody = await request.json()
        return HttpResponse.json({
          ...user,
          cursoId: 'curso-1',
          curso: 'Engenharia',
        })
      }),
    )
    render(
      <MemoryRouter>
        <UsuariosPage />
      </MemoryRouter>,
    )

    expect(await screen.findByText('Engenharia legado')).toBeInTheDocument()
    fireEvent.click(screen.getByRole('button', { name: 'Editar' }))
    expect(screen.getByText('Curso legado: Engenharia legado. Associe-o selecionando um curso.')).toBeInTheDocument()
    fireEvent.change(screen.getByLabelText('Curso associado'), { target: { value: 'curso-1' } })
    fireEvent.click(screen.getByRole('button', { name: 'Salvar alterações' }))

    expect(await screen.findByRole('status')).toHaveTextContent('Usuário atualizado.')
    expect(submittedBody).toEqual({
      login: 'joana',
      nome: 'Joana',
      email: 'joana@example.edu',
      papel: 'ALUNO',
      cursoId: 'curso-1',
      matricula: '2026001',
    })
  })
})
