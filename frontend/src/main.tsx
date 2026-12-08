import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css'
import { App } from './App'
import { AuthProvider } from './features/auth/AuthContext'
import { clearMswWorker } from './app/clearMswWorker'

async function startApplication() {
  const serviceWorkerContainer =
    'serviceWorker' in navigator ? navigator.serviceWorker : undefined
  const canRender = await clearMswWorker(serviceWorkerContainer)
  if (!canRender) return

  createRoot(document.getElementById('root')!).render(
    <StrictMode>
      <AuthProvider>
        <App />
      </AuthProvider>
    </StrictMode>,
  )
}

void startApplication()
