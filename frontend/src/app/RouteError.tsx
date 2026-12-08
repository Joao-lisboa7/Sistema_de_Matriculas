import { isRouteErrorResponse, useRouteError } from 'react-router'
import { StatusNotice } from '../components/ui/StatusNotice'

export function RouteError() {
  const error = useRouteError()
  const message = isRouteErrorResponse(error)
    ? error.statusText || 'Não foi possível abrir esta página.'
    : 'Não foi possível abrir esta página.'

  return (
    <main>
      <h1>Algo deu errado</h1>
      <StatusNotice tone="error">{message}</StatusNotice>
    </main>
  )
}
