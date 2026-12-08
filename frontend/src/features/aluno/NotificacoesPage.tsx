import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router'
import { StatusNotice } from '../../components/ui/StatusNotice'
import { useAsync } from '../../hooks/useAsync'
import { api } from '../../lib/api'
import type { NotificacaoAluno, NotificacaoLidaRequest } from '../../types/academico'
import styles from './NotificacoesPage.module.css'

function formatDate(value: string) {
  const date = new Date(value)
  return Number.isNaN(date.getTime())
    ? value
    : new Intl.DateTimeFormat('pt-BR', { dateStyle: 'medium', timeStyle: 'short' }).format(date)
}

export function NotificacoesPage() {
  const [notifications, setNotifications] = useState<NotificacaoAluno[]>([])
  const listRequest = useAsync()
  const actionRequest = useAsync()
  const { run: runList } = listRequest

  const loadNotifications = useCallback(
    () => runList(async () => {
      const result = await api.get<NotificacaoAluno[]>('/aluno/notificacoes')
      setNotifications(result)
    }),
    [runList],
  )

  useEffect(() => {
    void loadNotifications()
  }, [loadNotifications])

  async function markAsRead(notification: NotificacaoAluno) {
    const body: NotificacaoLidaRequest = { lida: true }
    const updated = await actionRequest.run(() =>
      api.patch<NotificacaoAluno>(
        `/aluno/notificacoes/${encodeURIComponent(notification.id)}/lida`,
        body,
      ),
    )
    if (updated) {
      setNotifications((current) =>
        current.map((item) => item.id === updated.id ? updated : item),
      )
    }
  }

  return (
    <main className={styles.page}>
      <section className={styles.content} aria-labelledby="notifications-title">
        <Link className={styles.back} to="/aluno">← Área do aluno</Link>
        <p className={styles.kicker}>AVISOS PERSISTENTES</p>
        <h1 id="notifications-title">Notificações</h1>
        <p className={styles.intro}>
          Consulte avisos sobre o processamento das disciplinas. Notificações lidas continuam disponíveis aqui.
        </p>

        {listRequest.loading && notifications.length === 0 && (
          <p className={styles.state} role="status">Carregando notificações...</p>
        )}
        {listRequest.error && (
          <StatusNotice tone="error">{listRequest.error.message}</StatusNotice>
        )}
        {actionRequest.error && (
          <StatusNotice tone="error">{actionRequest.error.message}</StatusNotice>
        )}
        {!listRequest.loading && !listRequest.error && notifications.length === 0 && (
          <p className={styles.state}>Você não tem notificações.</p>
        )}

        {notifications.length > 0 && (
          <ul className={styles.list} aria-label="Notificações recebidas">
            {notifications.map((notification) => (
              <li
                className={notification.lida ? styles.read : styles.unread}
                key={notification.id}
              >
                <div className={styles.heading}>
                  <h2>{notification.titulo}</h2>
                  <span className={notification.lida ? styles.readState : styles.unreadState}>
                    {notification.lida ? 'Lida' : 'Não lida'}
                  </span>
                </div>
                <p className={styles.message}>{notification.mensagem}</p>
                <time className={styles.date} dateTime={notification.criadaEm}>
                  {formatDate(notification.criadaEm)}
                </time>
                {!notification.lida && (
                  <button
                    className={styles.button}
                    type="button"
                    disabled={actionRequest.loading}
                    onClick={() => void markAsRead(notification)}
                  >
                    {actionRequest.loading ? 'Atualizando...' : 'Marcar como lida'}
                  </button>
                )}
              </li>
            ))}
          </ul>
        )}
      </section>
    </main>
  )
}
