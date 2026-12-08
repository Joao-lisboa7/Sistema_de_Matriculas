interface WorkerRegistration {
  active: { scriptURL: string } | null
  installing: { scriptURL: string } | null
  waiting: { scriptURL: string } | null
  unregister: () => Promise<boolean>
}

interface WorkerContainer {
  controller: { scriptURL: string } | null
  getRegistrations: () => Promise<readonly WorkerRegistration[]>
}

function isMswScript(scriptURL: string | undefined) {
  return Boolean(scriptURL && new URL(scriptURL).pathname.endsWith('/mockServiceWorker.js'))
}

export async function clearMswWorker(
  container: WorkerContainer | undefined,
  reload: () => void = () => window.location.reload(),
) {
  if (!container) return true

  const registrations = await container.getRegistrations()
  const mswRegistrations = registrations.filter((registration) =>
    [registration.active, registration.installing, registration.waiting].some((worker) =>
      isMswScript(worker?.scriptURL),
    ),
  )

  await Promise.all(mswRegistrations.map((registration) => registration.unregister()))

  if (isMswScript(container.controller?.scriptURL)) {
    reload()
    return false
  }

  return true
}
