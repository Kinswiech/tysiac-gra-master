import { afterEach, describe, expect, it, vi } from 'vitest'
import { ApiError, request } from './client'

function mockFetch(status: number, body: unknown) {
  vi.stubGlobal(
    'fetch',
    vi.fn().mockResolvedValue(
      new Response(body === undefined ? null : JSON.stringify(body), {
        status,
        headers: { 'Content-Type': 'application/json' },
      }),
    ),
  )
}

describe('klient API', () => {
  afterEach(() => vi.unstubAllGlobals())

  it('zwraca JSON przy poprawnej odpowiedzi', async () => {
    mockFetch(200, { id: 1, nickname: 'Kinga' })

    await expect(request('GET', '/api/players/1')).resolves.toEqual({ id: 1, nickname: 'Kinga' })
  })

  it('wysyła ciało żądania jako JSON', async () => {
    mockFetch(200, {})

    await request('POST', '/api/matches/1/bid', { amount: 110 })

    expect(fetch).toHaveBeenCalledWith(
      '/api/matches/1/bid',
      expect.objectContaining({ method: 'POST', body: '{"amount":110}' }),
    )
  })

  it('zamienia błąd serwera na ApiError z komunikatem z backendu', async () => {
    mockFetch(400, { status: 400, message: 'Nielegalny ruch: A♣' })

    const error = await request('POST', '/api/matches/1/play', { cardId: 5 }).catch((e: unknown) => e)

    expect(error).toBeInstanceOf(ApiError)
    expect((error as ApiError).status).toBe(400)
    expect((error as ApiError).message).toBe('Nielegalny ruch: A♣')
  })

  it('zgłasza czytelny błąd, gdy serwer nie odpowiada', async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new TypeError('Failed to fetch')))

    await expect(request('GET', '/api/matches/1')).rejects.toThrow(/Brak połączenia z serwerem/)
  })

  it('obsługuje odpowiedź 204 bez treści', async () => {
    mockFetch(204, undefined)

    await expect(request('DELETE', '/api/players/1')).resolves.toBeUndefined()
  })
})
