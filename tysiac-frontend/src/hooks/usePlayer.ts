import { useCallback, useState } from 'react'
import { playersApi } from '../api/players'
import type { Player } from '../types/player'

const STORAGE_KEY = 'tysiac.player'

function readStoredPlayer(): Player | null {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    return raw ? (JSON.parse(raw) as Player) : null
  } catch {
    return null
  }
}

function storePlayer(player: Player | null) {
  try {
    if (player) localStorage.setItem(STORAGE_KEY, JSON.stringify(player))
    else localStorage.removeItem(STORAGE_KEY)
  } catch {
    // przeglądarka bez localStorage - gracz zaloguje się ponownie
  }
}

// Zalogowany gracz (konto z hasłem albo gość), zapamiętany w przeglądarce.
export function usePlayer() {
  const [player, setPlayer] = useState<Player | null>(readStoredPlayer)

  const update = useCallback((next: Player | null) => {
    storePlayer(next)
    setPlayer(next)
  }, [])

  const login = useCallback(
    async (nickname: string, password: string) => update(await playersApi.login(nickname, password)),
    [update],
  )
  const register = useCallback(
    async (nickname: string, password: string) => update(await playersApi.register(nickname, password)),
    [update],
  )
  const loginAsGuest = useCallback(async () => update(await playersApi.guest()), [update])
  const logout = useCallback(() => update(null), [update])

  return { player, login, register, loginAsGuest, logout }
}
