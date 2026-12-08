import { createElement } from 'react'
import { createBrowserRouter } from 'react-router'
import type { RouteObject } from 'react-router'
import { AppShell } from '../components/layout/AppShell'
import { ProtectedRoute } from './ProtectedRoute'
import { RouteError } from './RouteError'

const allRoles = ['ALUNO', 'PROFESSOR', 'SECRETARIA'] as const

export function createAppRoutes(): RouteObject[] {
  return [
    {
      path: '/',
      errorElement: createElement(RouteError),
      children: [
        {
          index: true,
          lazy: async () => ({
            Component: (await import('../features/auth/IndexRedirect')).IndexRedirect,
          }),
        },
        {
          path: 'login',
          lazy: async () => ({
            Component: (await import('../features/auth/LoginPage')).LoginPage,
          }),
        },
        {
          element: createElement(ProtectedRoute, { roles: [...allRoles] }),
          children: [
            {
              element: createElement(AppShell),
              children: [
                {
                  path: 'perfil',
                  lazy: async () => ({
                    Component: (await import('../features/perfil/PerfilPage')).PerfilPage,
                  }),
                },
                {
                  path: 'secretaria',
                  element: createElement(ProtectedRoute, { roles: ['SECRETARIA'] }),
                  children: [
                    {
                      index: true,
                      lazy: async () => {
                        const { RoleHome } = await import('../components/layout/RoleHome')
                        return { Component: () => createElement(RoleHome, { papel: 'SECRETARIA' }) }
                      },
                    },
                    {
                      path: 'atribuicoes-docentes',
                      lazy: async () => ({
                        Component: (
                          await import('../features/secretaria/AtribuicoesDocentesPage')
                        ).AtribuicoesDocentesPage,
                      }),
                    },
                    {
                      path: 'cursos',
                      lazy: async () => ({
                        Component: (await import('../features/cursos/CursosPage')).CursosPage,
                      }),
                    },
                    {
                      path: 'disciplinas',
                      lazy: async () => ({
                        Component: (await import('../features/disciplinas/DisciplinasPage'))
                          .DisciplinasPage,
                      }),
                    },
                    {
                      path: 'usuarios',
                      lazy: async () => ({
                        Component: (await import('../features/usuarios/UsuariosPage')).UsuariosPage,
                      }),
                    },
                    {
                      path: 'usuarios/novo',
                      lazy: async () => ({
                        Component: (await import('../features/usuarios/NovoUsuarioPage'))
                          .NovoUsuarioPage,
                      }),
                    },
                    {
                      path: 'semestres',
                      lazy: async () => ({
                        Component: (await import('../features/semestres/SemestresPage'))
                          .SemestresPage,
                      }),
                    },
                    {
                      path: 'periodos',
                      lazy: async () => ({
                        Component: (await import('../features/periodos/PeriodosPage')).PeriodosPage,
                      }),
                    },
                  ],
                },
                {
                  path: 'professor',
                  element: createElement(ProtectedRoute, { roles: ['PROFESSOR'] }),
                  children: [
                    {
                      index: true,
                      lazy: async () => {
                        const { RoleHome } = await import('../components/layout/RoleHome')
                        return { Component: () => createElement(RoleHome, { papel: 'PROFESSOR' }) }
                      },
                    },
                    {
                      path: 'disciplinas',
                      lazy: async () => ({
                        Component: (
                          await import('../features/professor/DisciplinasProfessorPage')
                        ).DisciplinasProfessorPage,
                      }),
                    },
                  ],
                },
                {
                  path: 'aluno',
                  element: createElement(ProtectedRoute, { roles: ['ALUNO'] }),
                  children: [
                    {
                      index: true,
                      lazy: async () => {
                        const { RoleHome } = await import('../components/layout/RoleHome')
                        return { Component: () => createElement(RoleHome, { papel: 'ALUNO' }) }
                      },
                    },
                    {
                      path: 'notificacoes',
                      lazy: async () => ({
                        Component: (await import('../features/aluno/NotificacoesPage'))
                          .NotificacoesPage,
                      }),
                    },
                    {
                      path: 'disciplinas-ofertadas',
                      lazy: async () => ({
                        Component: (await import('../features/aluno/DisciplinasOfertadasPage'))
                          .DisciplinasOfertadasPage,
                      }),
                    },
                    {
                      path: 'matriculas',
                      lazy: async () => ({
                        Component: (await import('../features/aluno/DisciplinasOfertadasPage'))
                          .DisciplinasOfertadasPage,
                      }),
                    },
                  ],
                },
              ],
            },
          ],
        },
      ],
    },
  ]
}

export function createAppRouter() {
  return createBrowserRouter(createAppRoutes())
}
