// Błąd zwrócony przez API (format ApiError z backendu).
export class ApiError extends Error {
  readonly status: number

  constructor(status: number, message: string) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

// W trybie deweloperskim Vite przekierowuje /api na backend (vite.config.ts),
// w produkcji można podać pełny adres w VITE_API_URL.
const BASE_URL: string = import.meta.env.VITE_API_URL ?? ''

export async function request<T>(method: string, path: string, body?: unknown): Promise<T> {
  let response: Response
  try {
    response = await fetch(`${BASE_URL}${path}`, {
      method,
      headers: body === undefined ? undefined : { 'Content-Type': 'application/json' },
      body: body === undefined ? undefined : JSON.stringify(body),
    })
  } catch {
    throw new ApiError(0, 'Brak połączenia z serwerem gry. Sprawdź, czy backend działa na porcie 8080.')
  }

  if (!response.ok) {
    const error = (await response.json().catch(() => null)) as { message?: string } | null
    throw new ApiError(response.status, error?.message ?? `Serwer zwrócił błąd ${response.status}`)
  }
  if (response.status === 204) {
    return undefined as T
  }
  return (await response.json()) as T
}

export function webSocketUrl(path: string): string {
  const base = BASE_URL || window.location.origin
  return base.replace(/^http/, 'ws') + path
}
