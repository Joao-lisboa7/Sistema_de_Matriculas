import { http, HttpResponse } from 'msw'
import type { AuthUser, Papel } from '../../types/auth'
import type { UsuarioCreateRequest } from '../../types/usuario'

const testAccounts: Record<string, Papel> = {
  aluno: 'ALUNO',
  professor: 'PROFESSOR',
  secretaria: 'SECRETARIA',
}

let currentUser: AuthUser | null = null
let currentProfile:
  | (AuthUser & {
      email: string
      matricula?: string
      curso?: string
      departamento?: string
      cargo?: string
    })
  | null = null

export function resetMockSession() {
  currentUser = null
  currentProfile = null
}

export const handlers = [
  http.get('/api/auth/me', () => {
    const csrfCookie = 'XSRF-TOKEN=mock-csrf-token; Path=/; SameSite=Lax'
    if (currentUser) {
      return HttpResponse.json(currentUser, {
        headers: { 'Set-Cookie': csrfCookie },
      })
    }

    return HttpResponse.json(
      { mensagem: 'Autenticação necessária.' },
      { status: 401, headers: { 'Set-Cookie': csrfCookie } },
    )
  }),

  http.get('/api/aluno/semestres/:semestreId/matriculas', () => HttpResponse.json([])),

  http.get('/api/usuarios/me', () => {
    if (!currentUser) {
      return HttpResponse.json({ mensagem: 'Autenticação necessária.' }, { status: 401 })
    }

    currentProfile ??= {
      ...currentUser,
      email: `${currentUser.login ?? 'usuario'}@example.edu`,
      ...(currentUser.papel === 'ALUNO'
        ? { matricula: '2026001', cursoId: 'curso-1', curso: 'Engenharia' }
        : {}),
      ...(currentUser.papel === 'PROFESSOR' ? { departamento: 'Ciências' } : {}),
      ...(currentUser.papel === 'SECRETARIA' ? { cargo: 'Secretária acadêmica' } : {}),
    }
    return HttpResponse.json(currentProfile)
  }),

  http.put('/api/usuarios/me', async ({ request }) => {
    if (
      !currentUser ||
      request.headers.get('X-XSRF-TOKEN') !== 'mock-csrf-token'
    ) {
      return HttpResponse.json({ mensagem: 'Sessão inválida.' }, { status: 401 })
    }

    const body = (await request.json()) as Partial<UsuarioCreateRequest> & {
      senhaAtual?: string
      novaSenha?: string
    }
    if (body.novaSenha && body.senhaAtual !== 'senha') {
      return HttpResponse.json(
        { mensagem: 'Dados inválidos.', campos: { senhaAtual: 'Senha atual incorreta.' } },
        { status: 400 },
      )
    }

    currentProfile ??= {
      ...currentUser,
      email: `${currentUser.login ?? 'usuario'}@example.edu`,
    }
    currentProfile = {
      ...currentProfile,
      nome: body.nome ?? currentProfile.nome,
      email: body.email ?? currentProfile.email,
    }
    currentUser = {
      ...currentUser,
      nome: currentProfile.nome,
    }
    return HttpResponse.json(currentProfile)
  }),

  http.post('/api/auth/login', async ({ request }) => {
    const body = (await request.json()) as { login?: string; senha?: string }
    if (
      request.headers.get('X-XSRF-TOKEN') !== 'mock-csrf-token' ||
      !body.login ||
      body.senha !== 'senha' ||
      !testAccounts[body.login]
    ) {
      return HttpResponse.json({ mensagem: 'Usuário ou senha inválidos.' }, { status: 401 })
    }

    currentUser = {
      id: `mock-${body.login}`,
      nome: body.login[0].toUpperCase() + body.login.slice(1),
      login: body.login,
      papel: testAccounts[body.login],
    }
    currentProfile = null

    return HttpResponse.json(currentUser)
  }),

  http.post('/api/auth/logout', () => {
    currentUser = null
    return new HttpResponse(null, { status: 204 })
  }),
]
