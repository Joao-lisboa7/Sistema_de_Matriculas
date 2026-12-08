import { useCallback, useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import { Link } from 'react-router'
import { useAsync } from '../../hooks/useAsync'
import { api } from '../../lib/api'
import type { Curso } from '../../types/academico'
import type { Papel } from '../../types/auth'
import type { Usuario, UsuarioUpdateRequest } from '../../types/usuario'
import styles from '../secretaria/ManagementPage.module.css'

type UserForm = Omit<UsuarioUpdateRequest, 'papel' | 'matricula' | 'curso' | 'departamento' | 'cargo'> & {
  papel: Papel | ''
  cursoId: string
  matricula: string
  curso: string
  departamento: string
  cargo: string
}

const emptyForm: UserForm = {
  login: '',
  nome: '',
  email: '',
  papel: '',
  cursoId: '',
  matricula: '',
  curso: '',
  departamento: '',
  cargo: '',
}
const roles: Papel[] = ['SECRETARIA', 'PROFESSOR', 'ALUNO']

export function UsuariosPage() {
  const [usuarios, setUsuarios] = useState<Usuario[]>([])
  const [cursos, setCursos] = useState<Curso[]>([])
  const [selected, setSelected] = useState<Usuario | null>(null)
  const [form, setForm] = useState<UserForm>(emptyForm)
  const [senha, setSenha] = useState('')
  const [notice, setNotice] = useState('')
  const request = useAsync()
  const listRequest = useAsync()
  const cursosRequest = useAsync()
  const { run: runList } = listRequest
  const { run: runCursos } = cursosRequest

  const loadUsuarios = useCallback(
    () => runList(() => api.get<Usuario[]>('/usuarios')).then((result) => {
      if (result) setUsuarios(result)
    }),
    [runList],
  )

  useEffect(() => {
    void loadUsuarios()
  }, [loadUsuarios])

  useEffect(() => {
    void runCursos(() => api.get<Curso[]>('/cursos')).then((result) => {
      if (result) setCursos(result)
    })
  }, [runCursos])

  function beginEdit(usuario: Usuario) {
    setSelected(usuario)
    setForm({
      login: usuario.login,
      nome: usuario.nome,
      email: usuario.email,
      papel: usuario.papel,
      cursoId: usuario.cursoId ?? '',
      matricula: usuario.matricula ?? '',
      curso: usuario.curso ?? '',
      departamento: usuario.departamento ?? '',
      cargo: usuario.cargo ?? '',
    })
    setSenha('')
    setNotice('')
  }

  function cancelEdit() {
    setSelected(null)
    setForm(emptyForm)
    setSenha('')
  }

  async function saveUser(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!selected || !form.papel) return
    setNotice('')
    const body: UsuarioUpdateRequest = {
      login: form.login.trim(),
      nome: form.nome.trim(),
      email: form.email.trim(),
      papel: form.papel,
    }
    if (form.cursoId) body.cursoId = form.cursoId
    for (const name of ['matricula', 'curso', 'departamento', 'cargo'] as const) {
      if (name === 'curso' && form.papel === 'ALUNO' && form.cursoId) continue
      const value = form[name].trim()
      if (value) body[name] = value
    }

    const updated = await request.run(() =>
      api.put<Usuario>(`/usuarios/${encodeURIComponent(selected.id)}`, body),
    )
    if (updated) {
      setUsuarios((current) => current.map((user) => (user.id === updated.id ? updated : user)))
      setSelected(updated)
      setNotice('Usuário atualizado.')
    }
  }

  async function changeStatus(usuario: Usuario) {
    setNotice('')
    const updated = await request.run(() =>
      api.patch<Usuario>(`/usuarios/${encodeURIComponent(usuario.id)}/status`, {
        ativo: !usuario.ativo,
      }),
    )
    if (updated) {
      setUsuarios((current) => current.map((user) => (user.id === updated.id ? updated : user)))
      if (selected?.id === updated.id) setSelected(updated)
      setNotice('Status do usuário atualizado.')
    }
  }

  async function savePassword(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!selected) return
    setNotice('')
    const updated = await request.run(async () => {
      await api.put<void>(`/usuarios/${encodeURIComponent(selected.id)}/senha`, { senha })
      return true
    })
    if (updated) {
      setSenha('')
      setNotice('Senha atualizada.')
    }
  }

  const error = request.error ?? listRequest.error

  return (
    <main className={styles.page}>
      <section className={styles.panel} aria-labelledby="users-title">
        <Link className={styles.back} to="/secretaria">← Área da secretaria</Link>
        <p className={styles.eyebrow}>GESTÃO DE ACESSO</p>
        <h1 className={styles.title} id="users-title">Usuários</h1>
        <p className={styles.intro}>Consulte, edite e ative ou desative usuários cadastrados.</p>
        <p><Link className={styles.back} to="/secretaria/usuarios/novo">Cadastrar novo usuário</Link></p>

        {error && <p className={styles.error} role="alert">{error.message}</p>}
        {cursosRequest.error && <p className={styles.error} role="alert">{cursosRequest.error.message}</p>}
        {notice && <p className={styles.success} role="status">{notice}</p>}

        {listRequest.loading && usuarios.length === 0 && <p role="status">Carregando usuários...</p>}
        {usuarios.length === 0 && !listRequest.loading && !listRequest.error && (
          <p className={styles.muted}>Nenhum usuário cadastrado.</p>
        )}
        {usuarios.length > 0 && (
          <div className={styles.tableWrap}>
            <table className={styles.table}>
              <thead>
                <tr><th>Nome</th><th>Login</th><th>E-mail</th><th>Papel</th><th>Curso</th><th>Status</th><th>Ações</th></tr>
              </thead>
              <tbody>
                {usuarios.map((usuario) => (
                  <tr key={usuario.id}>
                    <td>{usuario.nome}</td>
                    <td>{usuario.login}</td>
                    <td>{usuario.email}</td>
                    <td>{usuario.papel}</td>
                    <td>{usuario.curso ?? cursos.find((course) => course.id === usuario.cursoId)?.nome ?? '—'}</td>
                    <td>
                      <span className={usuario.ativo ? styles.statusActive : styles.statusInactive}>
                        {usuario.ativo ? 'Ativo' : 'Inativo'}
                      </span>
                    </td>
                    <td>
                      <div className={styles.actions}>
                        <button className={styles.secondaryButton} onClick={() => beginEdit(usuario)} type="button">
                          Editar
                        </button>
                        <button
                          className={usuario.ativo ? styles.dangerButton : styles.button}
                          disabled={request.loading}
                          onClick={() => void changeStatus(usuario)}
                          type="button"
                        >
                          {usuario.ativo ? 'Desativar' : 'Ativar'}
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {selected && (
          <>
            <h2 className={styles.sectionTitle}>Editar {selected.nome}</h2>
            <form className={styles.form} onSubmit={saveUser}>
              <div className={styles.grid}>
                <div className={styles.field}>
                  <label htmlFor="user-login">Login *</label>
                  <input id="user-login" required value={form.login} onChange={(event) => setForm({ ...form, login: event.target.value })} />
                  {request.error?.campos?.login && <span className={styles.fieldError}>{request.error.campos.login}</span>}
                </div>
                <div className={styles.field}>
                  <label htmlFor="user-nome">Nome *</label>
                  <input id="user-nome" required value={form.nome} onChange={(event) => setForm({ ...form, nome: event.target.value })} />
                  {request.error?.campos?.nome && <span className={styles.fieldError}>{request.error.campos.nome}</span>}
                </div>
                <div className={styles.field}>
                  <label htmlFor="user-email">E-mail *</label>
                  <input id="user-email" type="email" required value={form.email} onChange={(event) => setForm({ ...form, email: event.target.value })} />
                  {request.error?.campos?.email && <span className={styles.fieldError}>{request.error.campos.email}</span>}
                </div>
                <div className={styles.field}>
                  <label htmlFor="user-papel">Papel *</label>
                  <select id="user-papel" required value={form.papel} onChange={(event) => setForm({ ...form, papel: event.target.value as Papel })}>
                    {roles.map((papel) => <option value={papel} key={papel}>{papel}</option>)}
                  </select>
                  {request.error?.campos?.papel && <span className={styles.fieldError}>{request.error.campos.papel}</span>}
                </div>
                {(['matricula', 'curso', 'departamento', 'cargo'] as const).map((field) => (
                  field === 'curso' && form.papel === 'ALUNO'
                    ? null
                    :
                  <div className={styles.field} key={field}>
                    <label htmlFor={`user-${field}`}>{field[0].toUpperCase() + field.slice(1)}</label>
                    <input
                      id={`user-${field}`}
                      value={form[field]}
                      onChange={(event) => setForm({ ...form, [field]: event.target.value })}
                    />
                    {request.error?.campos?.[field] && (
                      <span className={styles.fieldError}>{request.error.campos[field]}</span>
                    )}
                  </div>
                ))}
                {form.papel === 'ALUNO' && (
                  <div className={styles.field}>
                    <label htmlFor="user-cursoId">Curso associado</label>
                    <select
                      id="user-cursoId"
                      value={form.cursoId}
                      disabled={cursosRequest.loading}
                      onChange={(event) => {
                        const selectedCourse = cursos.find((course) => course.id === event.target.value)
                        setForm((current) => ({
                          ...current,
                          cursoId: event.target.value,
                          curso: selectedCourse?.nome ?? current.curso,
                        }))
                      }}
                    >
                      <option value="">Sem associação</option>
                      {cursos.map((curso) => (
                        <option value={curso.id} key={curso.id}>{curso.nome}</option>
                      ))}
                    </select>
                    {request.error?.campos?.cursoId && (
                      <span className={styles.fieldError}>{request.error.campos.cursoId}</span>
                    )}
                    {!form.cursoId && form.curso && (
                      <span className={styles.muted}>Curso legado: {form.curso}. Associe-o selecionando um curso.</span>
                    )}
                    {cursosRequest.loading && <span role="status">Carregando cursos...</span>}
                  </div>
                )}
              </div>
              <div className={styles.actions}>
                <button className={styles.button} disabled={request.loading} type="submit">
                  Salvar alterações
                </button>
                <button className={styles.secondaryButton} onClick={cancelEdit} type="button">
                  Fechar edição
                </button>
              </div>
            </form>

            <h2 className={styles.sectionTitle}>Alterar senha</h2>
            <form className={styles.form} onSubmit={savePassword}>
              <div className={styles.field}>
                <label htmlFor="user-senha">Nova senha *</label>
                <input
                  id="user-senha"
                  type="password"
                  autoComplete="new-password"
                  required
                  value={senha}
                  onChange={(event) => setSenha(event.target.value)}
                />
                {request.error?.campos?.senha && (
                  <span className={styles.fieldError}>{request.error.campos.senha}</span>
                )}
              </div>
              <button className={styles.button} disabled={request.loading} type="submit">
                Atualizar senha
              </button>
            </form>
          </>
        )}
      </section>
    </main>
  )
}
