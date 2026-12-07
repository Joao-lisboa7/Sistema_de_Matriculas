import { RouterProvider } from 'react-router'
import type { DataRouter } from 'react-router'
import { createAppRouter } from './app/router'

export function App({ router = createAppRouter() }: { router?: DataRouter }) {
  return <RouterProvider router={router} />
}
