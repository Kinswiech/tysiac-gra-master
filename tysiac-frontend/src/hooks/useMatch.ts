import { useCallback, useState } from 'react'
import { ApiError } from '../api/client'
import { matchesApi } from '../api/matches'
import type { GameState } from '../types/game'
import { useMatchSocket } from './useMatchSocket'

// Stan partii i akcje gracza. Każda akcja zwraca nowy stan (już po ruchach przeciwnika).
export function useMatch() {
  const [state, setState] = useState<GameState | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [pending, setPending] = useState(false)

  useMatchSocket(state?.matchId ?? null, setState)

  const run = useCallback(async (action: () => Promise<GameState>) => {
    setPending(true)
    setError(null)
    try {
      setState(await action())
    } catch (e) {
      setError(e instanceof ApiError ? e.message : 'Nieznany błąd')
    } finally {
      setPending(false)
    }
  }, [])

  const id = state?.matchId ?? 0

  return {
    state,
    error,
    pending,
    clearError: () => setError(null),
    start: (playerId: number) => run(() => matchesApi.create(playerId)),
    bid: (amount: number) => run(() => matchesApi.bid(id, amount)),
    chooseMusik: (index: number) => run(() => matchesApi.chooseMusik(id, index)),
    discard: (cardIds: number[]) => run(() => matchesApi.discard(id, cardIds)),
    declare: (amount: number) => run(() => matchesApi.declare(id, amount)),
    play: (cardId: number) => run(() => matchesApi.play(id, cardId)),
    nextRound: () => run(() => matchesApi.nextRound(id)),
    abandon: () => run(() => matchesApi.abandon(id)),
    leave: () => setState(null),
  }
}

// Wszystko, co komponenty gry dostają z useMatch: stan, błąd, flaga oczekiwania i akcje.
export type MatchControls = ReturnType<typeof useMatch>
