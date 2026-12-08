import { useCallback, useState } from 'react'
import type { FormEvent } from 'react'
import { FieldError } from '../../components/ui/FieldError'
import { StatusNotice } from '../../components/ui/StatusNotice'
import { useAsync } from '../../hooks/useAsync'
import { api } from '../../lib/api'
import type { Curso } from '../../types/academico'
import type { Papel } from '../../types/auth'
import type { UsuarioCreateRequest, UsuarioCreated } from '../../types/usuario'
import styles from './NovoUsuarioPage.module.css'

type FormFields = Omit<
  UsuarioCreateRequest,
  'papel' | 'matricula' | 'curso' | 'departamento' | 'cargo'
> & {
  papel: Papel | ''
  cursoId: string
  matricula: string
  departamento: string
  cargo: string
}
type FieldName = keyof UsuarioCreateRequest

const initialForm: FormFields = {
  login: '',
  nome: '',
  email: '',
  papel: '',
  senha: '',
  cursoId: '',
  matricula: '',
  departamento: '',
  cargo: '',
}

const roles: Papel[] = ['ALUNO', 'PROFESSOR', 'SECRETARIA']

export function NovoUsuarioPage() {
  const [form, setForm] = useState(initialForm)
  const [created, setCreated] = useState<UsuarioCreated | null>(null)
  const [cursos, setCursos] = useState<Curso[]>([])
  const [cursosLoaded, setCursosLoaded] = useState(false)
  const request = useAsync()
  const cursosRequest = useAsync()
  const validationErrors = request.error?.status === 400 ? request.error.campos : undefined

  function updateField(name: FieldName, value: string) {
    setForm((current) => ({ ...current, [name]: value }))
    setCreated(null)
  }

  function changeRole(papel: Papel | '') {
    setForm((current) => ({
      ...current,
      papel,
      cursoId: '',
      matricula: '',
      departamento: '',
      cargo: '',
    }))
    setCreated(null)
    request.clearError()
    cursosRequest.clearError()
  }

  const { run: runCursos } = cursosRequest
  const loadCursos = useCallback(async () => {
    const result = await runCursos(() => api.get<Curso[]>('/cursos'))
    if (result) {
      setCursos(result)
      setCursosLoaded(true)
    }
  }, [runCursos])

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!form.papel) return
    setCreated(null)

    const payload: UsuarioCreateRequest = {
      login: form.login.trim(),
      nome: form.nome.trim(),
      email: form.email.trim(),
      papel: form.papel,
      senha: form.senha,
    }
    if (form.papel === 'ALUNO') {
      payload.matricula = form.matricula.trim()
      payload.cursoId = form.cursoId
    } else if (form.papel === 'PROFESSOR') {
      payload.departamento = form.departamento.trim()
    } else if (form.cargo.trim()) {
      payload.cargo = form.cargo.trim()
    }

    const result = await request.run(() => api.post<UsuarioCreated>('/usuarios', payload))
    if (result) {
      setCreated(result)
      setForm(initialForm)
    }
  }

  return (
    <main className={styles.page}>
      <section className={styles.panel} aria-labelledby="create-user-title">
        <p className={styles.eyebrow}>SECRETARIA / USUÁRIOS</p>
        <h1 id="create-user-title">Cadastrar usuário</h1>
        <p className={styles.intro}>Preencha os dados e as credenciais do novo usuário.</p>

        {created && (
          <StatusNotice tone="success">Usuário {created.nome} cadastrado com sucesso.</StatusNotice>
        )}
        {request.error && (
          <StatusNotice tone="error">{request.error.message}</StatusNotice>
        )}
        {cursosRequest.error && (
          <StatusNotice tone="error">{cursosRequest.error.message}</StatusNotice>
        )}

        <form className={styles.form} onSubmit={handleSubmit}>
          <div className={styles.field}>
            <label htmlFor="papel">Papel *</label>
            <select
              id="papel"
              name="papel"
              required
              aria-invalid={Boolean(validationErrors?.papel)}
              aria-describedby={validationErrors?.papel ? 'papel-error' : undefined}
              value={form.papel}
              onChange={(event) => {
                const nextRole = event.target.value as Papel | ''
                changeRole(nextRole)
                if (nextRole === 'ALUNO' && !cursosLoaded && !cursosRequest.loading) {
                  void loadCursos()
                }
              }}
            >
              <option value="" disabled>Selecione um papel</option>
              {roles.map((role) => <option key={role} value={role}>{role}</option>)}
            </select>
            {validationErrors?.papel && (
              <FieldError id="papel-error">
                {validationErrors.papel}
              </FieldError>
            )}
          </div>

          <div className={styles.grid}>
            <div className={styles.field}>
              <label htmlFor="nome">Nome *</label>
              <input
                id="nome"
                name="nome"
                autoComplete="name"
                required
                aria-invalid={Boolean(validationErrors?.nome)}
                aria-describedby={validationErrors?.nome ? 'nome-error' : undefined}
                value={form.nome}
                onChange={(event) => updateField('nome', event.target.value)}
              />
              {validationErrors?.nome && (
                <FieldError id="nome-error">{validationErrors.nome}</FieldError>
              )}
            </div>

            <div className={styles.field}>
              <label htmlFor="login">Login *</label>
              <input
                id="login"
                name="login"
                autoComplete="username"
                required
                aria-invalid={Boolean(validationErrors?.login)}
                aria-describedby={validationErrors?.login ? 'login-error' : undefined}
                value={form.login}
                onChange={(event) => updateField('login', event.target.value)}
              />
              {validationErrors?.login && (
                <FieldError id="login-error">{validationErrors.login}</FieldError>
              )}
            </div>

            <div className={styles.field}>
              <label htmlFor="email">E-mail *</label>
              <input
                id="email"
                name="email"
                type="email"
                autoComplete="email"
                required
                aria-invalid={Boolean(validationErrors?.email)}
                aria-describedby={validationErrors?.email ? 'email-error' : undefined}
                value={form.email}
                onChange={(event) => updateField('email', event.target.value)}
              />
              {validationErrors?.email && (
                <FieldError id="email-error">{validationErrors.email}</FieldError>
              )}
            </div>

            <div className={styles.field}>
              <label htmlFor="senha">Senha *</label>
              <input
                id="senha"
                name="senha"
                type="password"
                autoComplete="new-password"
                required
                aria-invalid={Boolean(validationErrors?.senha)}
                aria-describedby={validationErrors?.senha ? 'senha-error' : undefined}
                value={form.senha}
                onChange={(event) => updateField('senha', event.target.value)}
              />
              {validationErrors?.senha && (
                <FieldError id="senha-error">{validationErrors.senha}</FieldError>
              )}
            </div>
          </div>

          {form.papel === 'ALUNO' && (
            <div className={styles.grid}>
              <div className={styles.field}>
                <label htmlFor="matricula">Matrícula *</label>
                <input
                  id="matricula"
                  name="matricula"
                  required
                  aria-invalid={Boolean(validationErrors?.matricula)}
                  aria-describedby={validationErrors?.matricula ? 'matricula-error' : undefined}
                  value={form.matricula}
                  onChange={(event) => updateField('matricula', event.target.value)}
                />
                {validationErrors?.matricula && (
                  <FieldError id="matricula-error">
                    {validationErrors.matricula}
                  </FieldError>
                )}
              </div>

              <div className={styles.field}>
                <label htmlFor="cursoId">Curso *</label>
                <select
                  id="cursoId"
                  name="cursoId"
                  required
                  aria-invalid={Boolean(validationErrors?.cursoId)}
                  aria-describedby={validationErrors?.cursoId ? 'cursoId-error' : undefined}
                  value={form.cursoId}
                  onChange={(event) => updateField('cursoId', event.target.value)}
                >
                  <option value="" disabled>Selecione um curso</option>
                  {cursos.map((curso) => (
                    <option key={curso.id} value={curso.id}>{curso.nome}</option>
                  ))}
                </select>
                {cursosRequest.loading && <span role="status">Carregando cursos...</span>}
                {validationErrors?.cursoId && (
                  <FieldError id="cursoId-error">
                    {validationErrors.cursoId}
                  </FieldError>
                )}
              </div>
            </div>
          )}

          {form.papel === 'PROFESSOR' && (
            <div className={styles.field}>
              <label htmlFor="departamento">Departamento *</label>
              <input
                id="departamento"
                name="departamento"
                required
                aria-invalid={Boolean(validationErrors?.departamento)}
                aria-describedby={
                  validationErrors?.departamento ? 'departamento-error' : undefined
                }
                value={form.departamento}
                onChange={(event) => updateField('departamento', event.target.value)}
              />
              {validationErrors?.departamento && (
                <FieldError id="departamento-error">
                  {validationErrors.departamento}
                </FieldError>
              )}
            </div>
          )}

          {form.papel === 'SECRETARIA' && (
            <div className={styles.field}>
              <label htmlFor="cargo">Cargo</label>
              <input
                id="cargo"
                name="cargo"
                value={form.cargo}
                onChange={(event) => updateField('cargo', event.target.value)}
              />
            </div>
          )}

          <p className={styles.requiredNote}>* Campos obrigatórios</p>
          <button type="submit" disabled={request.loading}>
            {request.loading ? 'Salvando...' : 'Cadastrar usuário'}
          </button>
        </form>
      </section>
    </main>
  )
}
