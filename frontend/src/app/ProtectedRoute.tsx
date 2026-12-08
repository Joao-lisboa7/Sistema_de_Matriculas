import { Navigate, Outlet, useLocation } from 'react-router'
import { StatusNotice } from '../components/ui/StatusNotice'
import { useAuth } from '../features/auth/useAuth'
import type { Papel } from '../types/auth'

export function ProtectedRoute({ roles }: { roles: Papel[] }) {
  const { user, loading, error } = useAuth()
  const location = useLocation()

  if (loading) return <p role="status">Carregando sessão...</p>
  if (error) return <StatusNotice tone="error">{error.message}</StatusNotice>
  if (!user) return <Navigate to="/login" replace state={{ from: location.pathname }} />
  if (!roles.includes(user.papel)) return <Navigate to={`/${user.papel.toLowerCase()}`} replace />

  return <Outlet />
}
