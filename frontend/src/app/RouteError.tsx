import { isRouteErrorResponse, useRouteError } from 'react-router'

export function RouteError() {
  const error = useRouteError()
  const message = isRouteErrorResponse(error)
    ? error.statusText || 'Não foi possível abrir esta página.'
    : 'Não foi possível abrir esta página.'

  return (
    <main>
      <h1>Algo deu errado</h1>
      <p role="alert">{message}</p>
    </main>
  )
}
