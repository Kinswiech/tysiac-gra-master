import { useEffect } from 'react'
import { webSocketUrl } from '../api/client'
import type { GameState } from '../types/game'

// Subskrypcja stanu partii przez WebSocket (/ws/matches?matchId=...). Serwer wysyła pełny stan po każdej
// zmianie, np. gdy partia jest otwarta w drugiej karcie.
export function useMatchSocket(matchId: number | null, onState: (state: GameState) => void) {
  useEffect(() => {
    if (matchId === null || typeof WebSocket === 'undefined') return
    let socket: WebSocket | null = null
    try {
      socket = new WebSocket(webSocketUrl(`/ws/matches?matchId=${matchId}`))
      socket.onmessage = (event: MessageEvent<string>) => {
        try {
          onState(JSON.parse(event.data) as GameState)
        } catch {
          // ignorujemy uszkodzoną wiadomość - kolejna przyniesie pełny stan
        }
      }
    } catch {
      // bez WebSocketu gra działa dalej na odpowiedziach REST
    }
    return () => socket?.close()
  }, [matchId, onState])
}
