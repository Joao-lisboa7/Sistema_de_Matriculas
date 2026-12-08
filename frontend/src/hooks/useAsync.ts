import { useCallback, useRef, useState } from 'react'
import { ApiError } from '../lib/api'

export function useAsync() {
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<ApiError | null>(null)
  const activeRequests = useRef(0)

  const run = useCallback(async <T,>(operation: () => Promise<T>): Promise<T | undefined> => {
    activeRequests.current += 1
    setLoading(true)
    setError(null)
    try {
      return await operation()
    } catch (caught) {
      const failure =
        caught instanceof ApiError
          ? caught
          : new ApiError(0, { mensagem: 'Não foi possível concluir a solicitação.' })
      setError(failure)
      return undefined
    } finally {
      activeRequests.current -= 1
      if (activeRequests.current === 0) setLoading(false)
    }
  }, [])

  const clearError = useCallback(() => setError(null), [])

  return { loading, error, run, clearError }
}
