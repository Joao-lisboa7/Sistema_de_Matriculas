import { http, HttpResponse } from 'msw'
import type { AuthUser, Papel } from '../../types/auth'

const testAccounts: Record<string, Papel> = {
  aluno: 'ALUNO',
  professor: 'PROFESSOR',
  secretaria: 'SECRETARIA',
}

let currentUser: AuthUser | null = null

export function resetMockSession() {
  currentUser = null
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
      papel: testAccounts[body.login],
    }

    return HttpResponse.json(currentUser)
  }),

  http.post('/api/auth/logout', () => {
    currentUser = null
    return new HttpResponse(null, { status: 204 })
  }),
]
