import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router'
import type { FormEvent } from 'react'
import { useAsync } from '../../hooks/useAsync'
import { useAuth } from './useAuth'
import { AlertCircle } from 'lucide-react'
import { Brand } from '../../components/layout/Brand'
import styles from './LoginPage.module.css'

export function LoginPage() {
  const { user, loading: sessionLoading, error: sessionError, signIn } = useAuth()
  const navigate = useNavigate()
  const request = useAsync()
  const [login, setLogin] = useState('')
  const [senha, setSenha] = useState('')
  const error = request.error ?? sessionError
  const errorMessage = error
    ? error.status > 0
      ? `HTTP ${error.status} — ${error.message}`
      : error.message
    : null

  useEffect(() => {
    if (user) navigate(`/${user.papel.toLowerCase()}`, { replace: true })
  }, [navigate, user])

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const authenticated = await request.run(() => signIn(login, senha))
    if (authenticated) navigate(`/${authenticated.papel.toLowerCase()}`, { replace: true })
  }

  return (
    <main className={styles.page}>
      <section className={styles.card} aria-labelledby="login-title">
        <Brand />
        <p className={styles.eyebrow}>ACESSO AO PORTAL</p>
        <h1 id="login-title">Entrar</h1>
        <p className={styles.description}>Use suas credenciais institucionais para continuar.</p>

        <form className={styles.form} onSubmit={handleSubmit}>
          <label htmlFor="login">Usuário</label>
          <input
            id="login"
            name="login"
            autoComplete="username"
            required
            value={login}
            onChange={(event) => setLogin(event.target.value)}
          />

          <label htmlFor="senha">Senha</label>
          <input
            id="senha"
            name="senha"
            type="password"
            autoComplete="current-password"
            required
            value={senha}
            onChange={(event) => setSenha(event.target.value)}
          />

          {errorMessage && (
            <p className={styles.error} role="alert">
              <AlertCircle size={18} aria-hidden="true" />
              <span>{errorMessage}</span>
            </p>
          )}
          <button type="submit" disabled={sessionLoading || request.loading}>
            {request.loading ? 'Entrando...' : 'Entrar'}
          </button>
        </form>

        <p className={styles.footer}>Acesso destinado a alunos, professores e secretaria.</p>
      </section>
    </main>
  )
}
