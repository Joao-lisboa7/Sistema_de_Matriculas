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
                    path: 'secretaria/usuarios/novo',
                    lazy: async () => ({
                      Component: (
                        await import('../features/usuarios/NovoUsuarioPage')
                      ).NovoUsuarioPage,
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
