import { useCallback, useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import { Link } from 'react-router'
import { FieldError } from '../../components/ui/FieldError'
import { StatusNotice } from '../../components/ui/StatusNotice'
import { useAsync } from '../../hooks/useAsync'
import { api } from '../../lib/api'
import type { Curso, Disciplina, DisciplinaRequest } from '../../types/academico'
import styles from '../secretaria/ManagementPage.module.css'

const emptyForm = { codigo: '', nome: '', creditos: '', cursoId: '' }

export function DisciplinasPage() {
  const [disciplinas, setDisciplinas] = useState<Disciplina[]>([])
  const [cursos, setCursos] = useState<Curso[]>([])
  const [form, setForm] = useState(emptyForm)
  const [editingId, setEditingId] = useState<string | null>(null)
  const [notice, setNotice] = useState('')
  const request = useAsync()
  const listRequest = useAsync()
  const { run: runList } = listRequest

  const loadData = useCallback(
    () => runList(async () => {
      const [disciplineList, courseList] = await Promise.all([
        api.get<Disciplina[]>('/disciplinas'),
        api.get<Curso[]>('/cursos'),
      ])
      setDisciplinas(disciplineList)
      setCursos(courseList)
    }),
    [runList],
  )

  useEffect(() => {
    void loadData()
  }, [loadData])

  function resetForm() {
    setForm(emptyForm)
    setEditingId(null)
  }

  function editDisciplina(disciplina: Disciplina) {
    setForm({
      codigo: disciplina.codigo,
      nome: disciplina.nome,
      creditos: String(disciplina.creditos),
      cursoId: disciplina.cursoId,
    })
    setEditingId(disciplina.id)
    setNotice('')
  }

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setNotice('')
    const body: DisciplinaRequest = {
      codigo: form.codigo.trim(),
      nome: form.nome.trim(),
      creditos: Number(form.creditos),
      cursoId: form.cursoId,
    }
    const saved = await request.run(() =>
      editingId
        ? api.put<Disciplina>(`/disciplinas/${encodeURIComponent(editingId)}`, body)
        : api.post<Disciplina>('/disciplinas', body),
    )
    if (saved) {
      setDisciplinas((current) =>
        editingId
          ? current.map((item) => (item.id === saved.id ? saved : item))
          : [...current, saved],
      )
      setNotice(editingId ? 'Disciplina atualizada.' : 'Disciplina cadastrada.')
      resetForm()
    }
  }

  async function deleteDisciplina(disciplina: Disciplina) {
    const deleted = await request.run(async () => {
      await api.delete(`/disciplinas/${encodeURIComponent(disciplina.id)}`)
      return true
    })
    if (deleted) {
      setDisciplinas((current) => current.filter((item) => item.id !== disciplina.id))
      setNotice('Disciplina excluída.')
    }
  }

  const error = request.error ?? listRequest.error

  return (
    <main className={styles.page}>
      <section className={styles.panel} aria-labelledby="disciplines-title">
        <Link className={styles.back} to="/secretaria">← Área da secretaria</Link>
        <p className={styles.eyebrow}>GESTÃO ACADÊMICA</p>
        <h1 className={styles.title} id="disciplines-title">Disciplinas</h1>
        <p className={styles.intro}>Cadastre disciplinas e vincule-as a um curso.</p>

        {error && <StatusNotice tone="error">{error.message}</StatusNotice>}
        {notice && <StatusNotice tone="success">{notice}</StatusNotice>}

        <h2 className={styles.sectionTitle}>{editingId ? 'Editar disciplina' : 'Nova disciplina'}</h2>
        <form className={styles.form} onSubmit={submit}>
          <div className={styles.grid}>
            <div className={styles.field}>
              <label htmlFor="disciplina-codigo">Código *</label>
              <input
                id="disciplina-codigo"
                required
                value={form.codigo}
                onChange={(event) => setForm({ ...form, codigo: event.target.value })}
              />
              {request.error?.campos?.codigo && (
                <FieldError>{request.error.campos.codigo}</FieldError>
              )}
            </div>
            <div className={styles.field}>
              <label htmlFor="disciplina-nome">Nome *</label>
              <input
                id="disciplina-nome"
                required
                value={form.nome}
                onChange={(event) => setForm({ ...form, nome: event.target.value })}
              />
              {request.error?.campos?.nome && (
                <FieldError>{request.error.campos.nome}</FieldError>
              )}
            </div>
            <div className={styles.field}>
              <label htmlFor="disciplina-creditos">Créditos *</label>
              <input
                id="disciplina-creditos"
                type="number"
                min="1"
                required
                value={form.creditos}
                onChange={(event) => setForm({ ...form, creditos: event.target.value })}
              />
              {request.error?.campos?.creditos && (
                <FieldError>{request.error.campos.creditos}</FieldError>
              )}
            </div>
            <div className={styles.field}>
              <label htmlFor="disciplina-curso">Curso *</label>
              <select
                id="disciplina-curso"
                required
                value={form.cursoId}
                onChange={(event) => setForm({ ...form, cursoId: event.target.value })}
              >
                <option value="" disabled>Selecione um curso</option>
                {cursos.map((curso) => (
                  <option value={curso.id} key={curso.id}>{curso.nome}</option>
                ))}
              </select>
              {request.error?.campos?.cursoId && (
                <FieldError>{request.error.campos.cursoId}</FieldError>
              )}
            </div>
          </div>
          <div className={styles.actions}>
            <button className={styles.button} disabled={request.loading} type="submit">
              {request.loading ? 'Salvando...' : editingId ? 'Salvar disciplina' : 'Cadastrar disciplina'}
            </button>
            {editingId && (
              <button className={styles.secondaryButton} type="button" onClick={resetForm}>
                Cancelar edição
              </button>
            )}
          </div>
        </form>

        <h2 className={styles.sectionTitle}>Disciplinas cadastradas</h2>
        {listRequest.loading && disciplinas.length === 0 && (
          <p role="status">Carregando disciplinas...</p>
        )}
        {disciplinas.length === 0 && !listRequest.loading && !listRequest.error && (
          <p className={styles.muted}>Nenhuma disciplina cadastrada.</p>
        )}
        {disciplinas.length > 0 && (
          <div className={styles.tableWrap}>
            <table className={styles.table}>
              <thead>
                <tr><th>Código</th><th>Nome</th><th>Créditos</th><th>Curso</th><th>Situação</th><th>Ações</th></tr>
              </thead>
              <tbody>
                {disciplinas.map((disciplina) => (
                  <tr key={disciplina.id}>
                    <td>{disciplina.codigo}</td>
                    <td>{disciplina.nome}</td>
                    <td>{disciplina.creditos}</td>
                    <td>{cursos.find((curso) => curso.id === disciplina.cursoId)?.nome ?? disciplina.cursoId}</td>
                    <td>{disciplina.situacao}</td>
                    <td>
                      <div className={styles.actions}>
                        <button className={styles.secondaryButton} onClick={() => editDisciplina(disciplina)} type="button">
                          Editar
                        </button>
                        <button
                          className={styles.dangerButton}
                          disabled={request.loading}
                          onClick={() => void deleteDisciplina(disciplina)}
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
