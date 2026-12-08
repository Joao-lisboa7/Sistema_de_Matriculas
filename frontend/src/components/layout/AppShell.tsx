import { useEffect, useState } from 'react'
import {
  AlertCircle,
  Bell,
  BookOpen,
  CalendarDays,
  CalendarRange,
  GraduationCap,
  Library,
  LogOut,
  Menu,
  UserRound,
  UsersRound,
  X,
} from 'lucide-react'
import type { LucideIcon } from 'lucide-react'
import { Link, Outlet, useLocation, useNavigate } from 'react-router'
import { useAsync } from '../../hooks/useAsync'
import { useAuth } from '../../features/auth/useAuth'
import type { Papel } from '../../types/auth'
import { Brand } from './Brand'
import styles from './AppShell.module.css'

interface NavigationItem {
  label: string
  to: string
  icon: LucideIcon
}

const roleLabels: Record<Papel, string> = {
  ALUNO: 'Aluno',
  PROFESSOR: 'Professor',
  SECRETARIA: 'Secretaria',
}

const navigation: Record<Papel, NavigationItem[]> = {
  SECRETARIA: [
    { label: 'Usuários', to: '/secretaria/usuarios', icon: UsersRound },
    { label: 'Cursos', to: '/secretaria/cursos', icon: Library },
    { label: 'Disciplinas', to: '/secretaria/disciplinas', icon: BookOpen },
    { label: 'Semestres e currículo', to: '/secretaria/semestres', icon: CalendarDays },
    { label: 'Períodos de matrícula', to: '/secretaria/periodos', icon: CalendarRange },
    {
      label: 'Atribuições docentes',
      to: '/secretaria/atribuicoes-docentes',
      icon: GraduationCap,
    },
  ],
  PROFESSOR: [
    { label: 'Minhas disciplinas', to: '/professor/disciplinas', icon: BookOpen },
  ],
  ALUNO: [
    { label: 'Disciplinas ofertadas', to: '/aluno/disciplinas-ofertadas', icon: BookOpen },
    { label: 'Minhas matrículas', to: '/aluno/matriculas', icon: CalendarDays },
    { label: 'Notificações', to: '/aluno/notificacoes', icon: Bell },
  ],
}

function isActive(pathname: string, target: string) {
  if (target === '/perfil') return pathname === target
  return pathname === target || pathname.startsWith(`${target}/`)
}

export function AppShell() {
  const { user, signOut } = useAuth()
  const location = useLocation()
  const navigate = useNavigate()
  const [drawerPath, setDrawerPath] = useState<string | null>(null)
  const drawerOpen = drawerPath === location.pathname
  const signOutRequest = useAsync()
  const role = user?.papel

  useEffect(() => {
    if (!drawerOpen) return
    function closeOnEscape(event: KeyboardEvent) {
      if (event.key === 'Escape') setDrawerPath(null)
    }
    window.addEventListener('keydown', closeOnEscape)
    return () => window.removeEventListener('keydown', closeOnEscape)
  }, [drawerOpen])

  async function handleSignOut() {
    const completed = await signOutRequest.run(async () => {
      await signOut()
      return true
    })
    if (completed) navigate('/login', { replace: true })
  }

  return (
    <div className={styles.shell}>
      <header className={styles.mobileHeader}>
        <button
          className={styles.menuButton}
          type="button"
          aria-label={drawerOpen ? 'Fechar navegação' : 'Abrir navegação'}
          aria-expanded={drawerOpen}
          aria-controls="app-sidebar"
          onClick={() => setDrawerPath(drawerOpen ? null : location.pathname)}
        >
          {drawerOpen ? <X size={21} aria-hidden="true" /> : <Menu size={21} aria-hidden="true" />}
        </button>
        <Brand />
      </header>

      {drawerOpen && (
        <button
          className={styles.backdrop}
          type="button"
          aria-label="Fechar navegação"
          onClick={() => setDrawerPath(null)}
        />
      )}

      <aside
        id="app-sidebar"
        className={`${styles.sidebar} ${drawerOpen ? styles.sidebarOpen : ''}`}
        aria-label="Barra lateral"
      >
        <Brand inverse />
        <nav className={styles.navigation} aria-label="Navegação principal">
          {role && (
            <div className={styles.navGroup}>
              <p className={styles.groupLabel}>NAVEGAÇÃO</p>
              {navigation[role].map(({ label, to, icon: Icon }) => {
                const active = isActive(location.pathname, to)
                return (
                  <Link
                    className={`${styles.navLink} ${active ? styles.active : ''}`}
                    key={to}
                    to={to}
                    aria-current={active ? 'page' : undefined}
                    onClick={() => setDrawerPath(null)}
                  >
                    <Icon size={18} strokeWidth={1.8} aria-hidden="true" />
                    <span>{label}</span>
                  </Link>
                )
              })}
            </div>
          )}
        </nav>

        <footer className={styles.userFooter}>
          <div className={styles.userIdentity}>
            <span className={styles.avatar} aria-hidden="true">
              {user?.nome.slice(0, 1).toLocaleUpperCase() ?? 'U'}
            </span>
            <span className={styles.userDetails}>
              <strong>{user?.nome ?? 'Usuário'}</strong>
              <span>{role ? roleLabels[role] : ''}</span>
            </span>
          </div>
          <Link
            className={`${styles.footerLink} ${isActive(location.pathname, '/perfil') ? styles.active : ''}`}
            to="/perfil"
            aria-current={isActive(location.pathname, '/perfil') ? 'page' : undefined}
            onClick={() => setDrawerPath(null)}
          >
            <UserRound size={17} aria-hidden="true" />
            <span>Meu perfil</span>
          </Link>
          {signOutRequest.error && (
            <p className={styles.signOutError} role="alert">
              <AlertCircle size={16} aria-hidden="true" />
              {signOutRequest.error.message}
            </p>
          )}
          <button
            className={styles.footerLink}
            type="button"
            onClick={() => void handleSignOut()}
            disabled={signOutRequest.loading}
          >
            <LogOut size={17} aria-hidden="true" />
            <span>{signOutRequest.loading ? 'Saindo…' : 'Sair'}</span>
          </button>
        </footer>
      </aside>

      <div className={styles.content}>
        <Outlet />
      </div>
    </div>
  )
}
