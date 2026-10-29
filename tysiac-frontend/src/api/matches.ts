import type { GameState } from '../types/game'
import { request } from './client'

// Adres partii w REST API.
const base = (id: number) => `/api/matches/${id}`

// Wywołania REST partii. Każda akcja zwraca pełny nowy stan gry (już po ruchu przeciwnika), więc frontend nie
// liczy niczego sam - tylko wyświetla stan z serwera.
export const matchesApi = {
  create: (playerId: number) => request<GameState>('POST', '/api/matches', { playerId }),
  state: (id: number) => request<GameState>('GET', base(id)),
  bid: (id: number, amount: number) => request<GameState>('POST', `${base(id)}/bid`, { amount }),
  chooseMusik: (id: number, index: number) => request<GameState>('POST', `${base(id)}/musik`, { index }),
  discard: (id: number, cardIds: number[]) => request<GameState>('POST', `${base(id)}/discard`, { cardIds }),
  declare: (id: number, amount: number) => request<GameState>('POST', `${base(id)}/declare`, { amount }),
  play: (id: number, cardId: number) => request<GameState>('POST', `${base(id)}/play`, { cardId }),
  nextRound: (id: number) => request<GameState>('POST', `${base(id)}/next-round`),
  abandon: (id: number) => request<GameState>('POST', `${base(id)}/abandon`),
}
