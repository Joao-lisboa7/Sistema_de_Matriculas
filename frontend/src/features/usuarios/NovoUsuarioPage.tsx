import { useCallback, useState } from 'react'
import type { FormEvent } from 'react'
import { Link } from 'react-router'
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
  curso: string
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
  curso: '',
  departamento: '',
  cargo: '',
}

const fields: { name: FieldName; label: string; required?: boolean }[] = [
  { name: 'login', label: 'Login', required: true },
  { name: 'nome', label: 'Nome', required: true },
  { name: 'email', label: 'E-mail', required: true },
  { name: 'matricula', label: 'Matrícula' },
  { name: 'curso', label: 'Curso' },
  { name: 'departamento', label: 'Departamento' },
  { name: 'cargo', label: 'Cargo' },
]

const roles: Papel[] = ['SECRETARIA', 'PROFESSOR', 'ALUNO']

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
    if (form.cursoId) payload.cursoId = form.cursoId

    for (const name of ['matricula', 'curso', 'departamento', 'cargo'] as const) {
      if (name === 'curso' && form.papel === 'ALUNO') continue
      const value = form[name].trim()
      if (value) payload[name] = value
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
        <Link className={styles.back} to="/secretaria">← Área da secretaria</Link>
        <p className={styles.eyebrow}>SECRETARIA</p>
        <h1 id="create-user-title">Cadastrar usuário</h1>
        <p className={styles.intro}>Preencha os dados e as credenciais do novo usuário.</p>

        {created && (
          <p className={styles.success} role="status">
            Usuário {created.nome} cadastrado com sucesso.
          </p>
        )}
        {request.error && (
          <p className={styles.error} role="alert">{request.error.message}</p>
        )}
        {cursosRequest.error && (
          <p className={styles.error} role="alert">{cursosRequest.error.message}</p>
        )}

        <form className={styles.form} onSubmit={handleSubmit}>
          <div className={styles.grid}>
            {fields.filter(({ name }) => name !== 'curso' || form.papel !== 'ALUNO').map(({ name, label, required }) => (
              <div className={styles.field} key={name}>
                <label htmlFor={name}>{label}{required ? ' *' : ''}</label>
                <input
                  id={name}
                  name={name}
                  type={name === 'email' ? 'email' : 'text'}
                  autoComplete={name === 'senha' ? 'new-password' : undefined}
                  required={required}
                  aria-invalid={Boolean(validationErrors?.[name])}
                  aria-describedby={validationErrors?.[name] ? `${name}-error` : undefined}
                  value={form[name]}
                  onChange={(event) => updateField(name, event.target.value)}
                />
                {validationErrors?.[name] && (
                  <span className={styles.fieldError} id={`${name}-error`}>
                    {validationErrors[name]}
                  </span>
                )}
              </div>
            ))}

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
                  updateField('papel', event.target.value)
                  if (
                    event.target.value === 'ALUNO' &&
                    !cursosLoaded &&
                    !cursosRequest.loading
                  ) {
                    void loadCursos()
                  }
                }}
              >
                <option value="" disabled>Selecione um papel</option>
                {roles.map((role) => <option key={role} value={role}>{role}</option>)}
              </select>
              {validationErrors?.papel && (
                <span className={styles.fieldError} id="papel-error">
                  {validationErrors.papel}
                </span>
              )}
            </div>

            {form.papel === 'ALUNO' && (
              <div className={styles.field}>
                <label htmlFor="cursoId">Curso *</label>
                <select
                  id="cursoId"
                  name="cursoId"
                  required
                  aria-invalid={Boolean(validationErrors?.cursoId)}
                  aria-describedby={validationErrors?.cursoId ? 'cursoId-error' : undefined}
                  value={form.cursoId}
                  onChange={(event) => {
                    setForm((current) => ({
                      ...current,
                      cursoId: event.target.value,
                    }))
                  }}
                >
                  <option value="" disabled>Selecione um curso</option>
                  {cursos.map((curso) => (
                    <option key={curso.id} value={curso.id}>{curso.nome}</option>
                  ))}
                </select>
                {cursosRequest.loading && <span role="status">Carregando cursos...</span>}
                {validationErrors?.cursoId && (
                  <span className={styles.fieldError} id="cursoId-error">
                    {validationErrors.cursoId}
                  </span>
                )}
              </div>
            )}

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
                <span className={styles.fieldError} id="senha-error">
                  {validationErrors.senha}
                </span>
              )}
            </div>
          </div>

          <p className={styles.requiredNote}>* Campos obrigatórios</p>
          <button type="submit" disabled={request.loading}>
            {request.loading ? 'Salvando...' : 'Cadastrar usuário'}
          </button>
        </form>
      </section>
    </main>
  )
}
