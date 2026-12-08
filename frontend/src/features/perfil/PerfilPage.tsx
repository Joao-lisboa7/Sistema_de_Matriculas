import { useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import { useAsync } from '../../hooks/useAsync'
import { FieldError } from '../../components/ui/FieldError'
import { StatusNotice } from '../../components/ui/StatusNotice'
import { useAuth } from '../auth/useAuth'
import { api } from '../../lib/api'
import type { AuthUser, Papel } from '../../types/auth'
import styles from './PerfilPage.module.css'

interface PerfilUsuario extends AuthUser {
  email: string
  matricula?: string
  curso?: string
  departamento?: string
  cargo?: string
}

interface AtualizarPerfilRequest {
  nome: string
  email: string
  senhaAtual?: string
  novaSenha?: string
}

const roleLabels: Record<Papel, string> = {
  ALUNO: 'Aluno',
  PROFESSOR: 'Professor',
  SECRETARIA: 'Secretaria',
}

export function PerfilPage() {
  const { updateUser } = useAuth()
  const [profile, setProfile] = useState<PerfilUsuario | null>(null)
  const [nome, setNome] = useState('')
  const [email, setEmail] = useState('')
  const [senhaAtual, setSenhaAtual] = useState('')
  const [novaSenha, setNovaSenha] = useState('')
  const [notice, setNotice] = useState('')
  const profileRequest = useAsync()
  const saveRequest = useAsync()
  const fieldErrors = saveRequest.error?.campos

  const { run: runProfile } = profileRequest
  useEffect(() => {
    let active = true
    void runProfile(() => api.get<PerfilUsuario>('/usuarios/me')).then((result) => {
      if (!active || !result) return
      setProfile(result)
      setNome(result.nome)
      setEmail(result.email)
    })
    return () => {
      active = false
    }
  }, [runProfile])

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setNotice('')
    const payload: AtualizarPerfilRequest = { nome: nome.trim(), email: email.trim() }
    if (novaSenha) {
      payload.senhaAtual = senhaAtual
      payload.novaSenha = novaSenha
    }

    const updated = await saveRequest.run(() =>
      api.put<PerfilUsuario>('/usuarios/me', payload),
    )
    if (!updated) return

    setProfile((current) => current ? { ...current, ...updated } : updated)
    updateUser({
      id: updated.id,
      login: updated.login,
      nome: updated.nome,
      papel: updated.papel,
    })
    setSenhaAtual('')
    setNovaSenha('')
    setNotice('Perfil atualizado.')
  }

  if (profileRequest.loading && !profile) {
    return <main className={styles.page}><p role="status">Carregando perfil...</p></main>
  }

  if (profileRequest.error && !profile) {
    return (
      <main className={styles.page}>
        <StatusNotice tone="error">{profileRequest.error.message}</StatusNotice>
      </main>
    )
  }

  if (!profile) return null

  return (
    <main className={styles.page}>
      <section className={styles.panel} aria-labelledby="profile-title">
        <p className={styles.eyebrow}>CONTA / PERFIL</p>
        <h1 id="profile-title">Meu perfil</h1>
        <p className={styles.intro}>Atualize seus dados de contato e credenciais.</p>

        {notice && (
          <StatusNotice tone="success">{notice}</StatusNotice>
        )}
        {saveRequest.error && (
          <StatusNotice tone="error">{saveRequest.error.message}</StatusNotice>
        )}

        <form className={styles.form} onSubmit={submit}>
          <div className={styles.grid}>
            <div className={styles.field}>
              <label htmlFor="profile-name">Nome *</label>
              <input
                id="profile-name"
                autoComplete="name"
                required
                value={nome}
                aria-invalid={Boolean(fieldErrors?.nome)}
                aria-describedby={fieldErrors?.nome ? 'profile-name-error' : undefined}
                onChange={(event) => setNome(event.target.value)}
              />
              {fieldErrors?.nome && (
                <FieldError id="profile-name-error">
                  {fieldErrors.nome}
                </FieldError>
              )}
            </div>
            <div className={styles.field}>
              <label htmlFor="profile-email">E-mail *</label>
              <input
                id="profile-email"
                type="email"
                autoComplete="email"
                required
                value={email}
                aria-invalid={Boolean(fieldErrors?.email)}
                aria-describedby={fieldErrors?.email ? 'profile-email-error' : undefined}
                onChange={(event) => setEmail(event.target.value)}
              />
              {fieldErrors?.email && (
                <FieldError id="profile-email-error">
                  {fieldErrors.email}
                </FieldError>
              )}
            </div>
          </div>

          <fieldset className={styles.passwordFields}>
            <legend>Alterar senha (opcional)</legend>
            <div className={styles.grid}>
              <div className={styles.field}>
                <label htmlFor="current-password">Senha atual</label>
                <input
                  id="current-password"
                  type="password"
                  autoComplete="current-password"
                  required={Boolean(novaSenha)}
                  value={senhaAtual}
                  aria-invalid={Boolean(fieldErrors?.senhaAtual)}
                  aria-describedby={fieldErrors?.senhaAtual ? 'current-password-error' : undefined}
                  onChange={(event) => setSenhaAtual(event.target.value)}
                />
                {fieldErrors?.senhaAtual && (
                  <FieldError id="current-password-error">
                    {fieldErrors.senhaAtual}
                  </FieldError>
                )}
              </div>
              <div className={styles.field}>
                <label htmlFor="new-password">Nova senha</label>
                <input
                  id="new-password"
                  type="password"
                  autoComplete="new-password"
                  value={novaSenha}
                  aria-invalid={Boolean(fieldErrors?.novaSenha)}
                  aria-describedby={fieldErrors?.novaSenha ? 'new-password-error' : undefined}
                  onChange={(event) => setNovaSenha(event.target.value)}
                />
                {fieldErrors?.novaSenha && (
                  <FieldError id="new-password-error">
                    {fieldErrors.novaSenha}
                  </FieldError>
                )}
              </div>
            </div>
          </fieldset>

          <button className={styles.submit} type="submit" disabled={saveRequest.loading}>
            {saveRequest.loading ? 'Salvando...' : 'Salvar alterações'}
          </button>
        </form>

        <section className={styles.readOnly} aria-labelledby="account-details-title">
          <h2 id="account-details-title">Dados da conta</h2>
          <StatusNotice tone="warning">Esses dados são alterados pela Secretaria.</StatusNotice>
          <dl className={styles.details}>
            <div><dt>Login</dt><dd>{profile.login}</dd></div>
            <div><dt>Papel</dt><dd>{roleLabels[profile.papel]}</dd></div>
            <div><dt>Matrícula</dt><dd>{profile.matricula || '—'}</dd></div>
            <div><dt>Curso</dt><dd>{profile.curso || '—'}</dd></div>
            <div><dt>Departamento</dt><dd>{profile.departamento || '—'}</dd></div>
            <div><dt>Cargo</dt><dd>{profile.cargo || '—'}</dd></div>
          </dl>
        </section>
      </section>
    </main>
  )
}
