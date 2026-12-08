import { describe, expect, it, vi } from 'vitest'
import { clearMswWorker } from './clearMswWorker'

describe('limpeza de registro antigo do MSW', () => {
  it('desregistra o worker MSW e recarrega a aba que ele ainda controla', async () => {
    const unregister = vi.fn().mockResolvedValue(true)
    const reload = vi.fn()
    const container = {
      controller: { scriptURL: 'http://localhost:5173/mockServiceWorker.js' },
      getRegistrations: vi.fn().mockResolvedValue([
        {
          active: { scriptURL: 'http://localhost:5173/mockServiceWorker.js' },
          installing: null,
          waiting: null,
          unregister,
        },
        {
          active: { scriptURL: 'http://localhost:5173/other-worker.js' },
          installing: null,
          waiting: null,
          unregister: vi.fn(),
        },
      ]),
    }

    const canRender = await clearMswWorker(container, reload)

    expect(unregister).toHaveBeenCalledOnce()
    expect(reload).toHaveBeenCalledOnce()
    expect(canRender).toBe(false)
  })

  it('não recarrega quando o origin não possui worker MSW', async () => {
    const reload = vi.fn()
    const container = {
      controller: { scriptURL: 'http://localhost:5173/other-worker.js' },
      getRegistrations: vi.fn().mockResolvedValue([]),
    }

    const canRender = await clearMswWorker(container, reload)

    expect(reload).not.toHaveBeenCalled()
    expect(canRender).toBe(true)
  })
})
