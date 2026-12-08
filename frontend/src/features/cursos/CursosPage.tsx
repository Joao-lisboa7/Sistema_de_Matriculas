import { useCallback, useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import { Link } from 'react-router'
import { FieldError } from '../../components/ui/FieldError'
import { StatusNotice } from '../../components/ui/StatusNotice'
import { useAsync } from '../../hooks/useAsync'
import { api } from '../../lib/api'
import type { Curso, CursoRequest } from '../../types/academico'
import styles from '../secretaria/ManagementPage.module.css'

const emptyForm = { nome: '', numeroCreditos: '' }

export function CursosPage() {
  const [cursos, setCursos] = useState<Curso[]>([])
  const [form, setForm] = useState(emptyForm)
  const [editingId, setEditingId] = useState<string | null>(null)
  const [notice, setNotice] = useState('')
  const request = useAsync()
  const listRequest = useAsync()
  const { run: runList } = listRequest

  const loadCursos = useCallback(
    () => runList(() => api.get<Curso[]>('/cursos')).then((result) => {
      if (result) setCursos(result)
    }),
    [runList],
  )

  useEffect(() => {
    void loadCursos()
  }, [loadCursos])

  function resetForm() {
    setForm(emptyForm)
    setEditingId(null)
  }

  function editCurso(curso: Curso) {
    setForm({ nome: curso.nome, numeroCreditos: String(curso.numeroCreditos) })
    setEditingId(curso.id)
    setNotice('')
  }

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setNotice('')
    const body: CursoRequest = {
      nome: form.nome.trim(),
      numeroCreditos: Number(form.numeroCreditos),
    }
    const saved = await request.run(() =>
      editingId
        ? api.put<Curso>(`/cursos/${encodeURIComponent(editingId)}`, body)
        : api.post<Curso>('/cursos', body),
    )
    if (saved) {
      setCursos((current) =>
        editingId
          ? current.map((curso) => (curso.id === saved.id ? saved : curso))
          : [...current, saved],
      )
      setNotice(editingId ? 'Curso atualizado.' : 'Curso cadastrado.')
      resetForm()
    }
  }

  async function deleteCurso(curso: Curso) {
    const deleted = await request.run(async () => {
      await api.delete(`/cursos/${encodeURIComponent(curso.id)}`)
      return true
    })
    if (deleted) {
      setCursos((current) => current.filter((item) => item.id !== curso.id))
      setNotice('Curso excluído.')
    }
  }

  const error = request.error ?? listRequest.error

  return (
    <main className={styles.page}>
      <section className={styles.panel} aria-labelledby="courses-title">
        <Link className={styles.back} to="/secretaria">← Área da secretaria</Link>
        <p className={styles.eyebrow}>GESTÃO ACADÊMICA</p>
        <h1 className={styles.title} id="courses-title">Cursos</h1>
        <p className={styles.intro}>Cadastre e mantenha os cursos e seus créditos.</p>

        {error && <StatusNotice tone="error">{error.message}</StatusNotice>}
        {notice && <StatusNotice tone="success">{notice}</StatusNotice>}

        <h2 className={styles.sectionTitle}>{editingId ? 'Editar curso' : 'Novo curso'}</h2>
        <form className={styles.form} onSubmit={submit}>
          <div className={styles.grid}>
            <div className={styles.field}>
              <label htmlFor="curso-nome">Nome *</label>
              <input
                id="curso-nome"
                required
                value={form.nome}
                onChange={(event) => setForm({ ...form, nome: event.target.value })}
              />
              {request.error?.campos?.nome && (
                <FieldError>{request.error.campos.nome}</FieldError>
              )}
            </div>
            <div className={styles.field}>
              <label htmlFor="curso-creditos">Número de créditos *</label>
              <input
                id="curso-creditos"
                type="number"
                min="1"
                required
                value={form.numeroCreditos}
                onChange={(event) => setForm({ ...form, numeroCreditos: event.target.value })}
              />
              {request.error?.campos?.numeroCreditos && (
                <FieldError>{request.error.campos.numeroCreditos}</FieldError>
              )}
            </div>
          </div>
          <div className={styles.actions}>
            <button className={styles.button} disabled={request.loading} type="submit">
              {request.loading ? 'Salvando...' : editingId ? 'Salvar curso' : 'Cadastrar curso'}
            </button>
            {editingId && (
              <button className={styles.secondaryButton} type="button" onClick={resetForm}>
                Cancelar edição
              </button>
            )}
          </div>
        </form>

        <h2 className={styles.sectionTitle}>Cursos cadastrados</h2>
        {listRequest.loading && cursos.length === 0 && <p role="status">Carregando cursos...</p>}
        {!listRequest.loading && cursos.length === 0 && !listRequest.error && (
          <p className={styles.muted}>Nenhum curso cadastrado.</p>
        )}
        {cursos.length > 0 && (
          <div className={styles.tableWrap}>
            <table className={styles.table}>
              <thead><tr><th>Nome</th><th>Créditos</th><th>Ações</th></tr></thead>
              <tbody>
                {cursos.map((curso) => (
                  <tr key={curso.id}>
                    <td>{curso.nome}</td>
                    <td>{curso.numeroCreditos}</td>
                    <td>
                      <div className={styles.actions}>
                        <button className={styles.secondaryButton} onClick={() => editCurso(curso)} type="button">
                          Editar
                        </button>
                        <button
                          className={styles.dangerButton}
                          disabled={request.loading}
                          onClick={() => void deleteCurso(curso)}
                          type="button"
                        >
                          Excluir
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </main>
  )
}
