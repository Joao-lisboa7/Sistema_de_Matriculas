import { Navigate } from 'react-router'
import { StatusNotice } from '../../components/ui/StatusNotice'
import { useAuth } from './useAuth'

export function IndexRedirect() {
  const { user, loading, error } = useAuth()

  if (loading) return <p role="status">Carregando sessão...</p>
  if (error) return <StatusNotice tone="error">{error.message}</StatusNotice>
  return <Navigate to={user ? `/${user.papel.toLowerCase()}` : '/login'} replace />
}
