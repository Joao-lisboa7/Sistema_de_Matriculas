import { useCallback, useEffect, useMemo, useState } from 'react'
import type { ReactNode } from 'react'
import { api, subscribeToUnauthorized } from '../../lib/api'
import { useAsync } from '../../hooks/useAsync'
import type { AuthUser } from '../../types/auth'
import { AuthContext } from './context'

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<AuthUser | null>(null)
  const { run, loading, error: sessionError } = useAsync()

  useEffect(() => {
    const unsubscribe = subscribeToUnauthorized(() => setUser(null))
    return () => {
      unsubscribe()
    }
  }, [])

  useEffect(() => {
    let active = true
    void run(() => api.get<AuthUser>('/auth/me')).then((currentUser) => {
      if (active) setUser(currentUser ?? null)
    })
    return () => {
      active = false
    }
  }, [run])

  const signIn = useCallback(async (login: string, senha: string) => {
    const authenticated = await api.post<AuthUser>('/auth/login', { login, senha })
    setUser(authenticated)
    return authenticated
  }, [])

  const signOut = useCallback(async () => {
    await api.post<void>('/auth/logout')
    setUser(null)
  }, [])

  const updateUser = useCallback((updatedUser: AuthUser) => {
    setUser(updatedUser)
  }, [])

  const value = useMemo(
    () => ({
      user,
      loading,
      error: sessionError?.status === 401 ? null : sessionError,
      signIn,
      signOut,
      updateUser,
    }),
    [user, loading, sessionError, signIn, signOut, updateUser],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
