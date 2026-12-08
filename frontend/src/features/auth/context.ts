import { createContext } from 'react'
import type { AuthUser } from '../../types/auth'
import type { ApiError } from '../../lib/api'

export interface AuthContextValue {
  user: AuthUser | null
  loading: boolean
  error: ApiError | null
  signIn: (login: string, senha: string) => Promise<AuthUser>
  signOut: () => Promise<void>
  updateUser: (user: AuthUser) => void
}

export const AuthContext = createContext<AuthContextValue | null>(null)
