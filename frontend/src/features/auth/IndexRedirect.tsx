import { Navigate } from 'react-router'
import { useAuth } from './useAuth'

export function IndexRedirect() {
  const { user, loading, error } = useAuth()

  if (loading) return <p role="status">Carregando sessão...</p>
  if (error) return <p role="alert">{error.message}</p>
  return <Navigate to={user ? `/${user.papel.toLowerCase()}` : '/login'} replace />
}
