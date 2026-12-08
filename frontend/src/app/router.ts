import { createElement } from 'react'
import { createBrowserRouter } from 'react-router'
import type { RouteObject } from 'react-router'
import { ProtectedRoute } from './ProtectedRoute'
import { RouteError } from './RouteError'
import type { Papel } from '../types/auth'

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
        ...(['ALUNO', 'PROFESSOR', 'SECRETARIA'] as const).map((papel: Papel) => ({
          element: createElement(ProtectedRoute, { roles: [papel] }),
          children: [
            {
              path: papel.toLowerCase(),
              lazy: async () => {
                const { RoleHome } = await import('../components/layout/RoleHome')
                return { Component: () => createElement(RoleHome, { papel }) }
              },
            },
            ...(papel === 'SECRETARIA'
              ? [
                  {
                    path: 'secretaria/atribuicoes-docentes',
                    lazy: async () => ({
                      Component: (
                        await import('../features/secretaria/AtribuicoesDocentesPage')
                      ).AtribuicoesDocentesPage,
                    }),
                  },
                  {
                    path: 'secretaria/cursos',
                    lazy: async () => ({
                      Component: (await import('../features/cursos/CursosPage')).CursosPage,
                    }),
                  },
                  {
                    path: 'secretaria/disciplinas',
                    lazy: async () => ({
                      Component: (
                        await import('../features/disciplinas/DisciplinasPage')
                      ).DisciplinasPage,
                    }),
                  },
                  {
                    path: 'secretaria/usuarios',
                    lazy: async () => ({
                      Component: (await import('../features/usuarios/UsuariosPage')).UsuariosPage,
                    }),
                  },
                  {
                    path: 'secretaria/semestres',
                    lazy: async () => ({
                      Component: (await import('../features/semestres/SemestresPage')).SemestresPage,
                    }),
                  },
                  {
                    path: 'secretaria/periodos',
                    lazy: async () => ({
                      Component: (await import('../features/periodos/PeriodosPage')).PeriodosPage,
                    }),
                  },
                  {
                    path: 'secretaria/usuarios/novo',
                    lazy: async () => ({
                      Component: (
                        await import('../features/usuarios/NovoUsuarioPage')
                      ).NovoUsuarioPage,
                    }),
                  },
                ]
              : []),
            ...(papel === 'PROFESSOR'
              ? [
                  {
                    path: 'professor/disciplinas',
                    lazy: async () => ({
                      Component: (
                        await import('../features/professor/DisciplinasProfessorPage')
                      ).DisciplinasProfessorPage,
                    }),
                  },
                ]
              : []),
            ...(papel === 'ALUNO'
              ? [
                  {
                    path: 'aluno/notificacoes',
                    lazy: async () => ({
                      Component: (
                        await import('../features/aluno/NotificacoesPage')
                      ).NotificacoesPage,
                    }),
                  },
                  {
                    path: 'aluno/disciplinas-ofertadas',
                    lazy: async () => ({
                      Component: (
                        await import('../features/aluno/DisciplinasOfertadasPage')
                      ).DisciplinasOfertadasPage,
                    }),
                  },
                ]
              : []),
          ],
        })),
      ],
    },
  ]
}

export function createAppRouter() {
  return createBrowserRouter(createAppRoutes())
}
