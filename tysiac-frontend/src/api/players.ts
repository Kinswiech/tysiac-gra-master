import type { MatchSummary, Player, PlayerStats } from '../types/player'
import { request } from './client'

// Wywołania REST graczy: rejestracja, logowanie, gość, statystyki i ostatnie partie.
export const playersApi = {
  register: (nickname: string, password: string) => request<Player>('POST', '/api/players', { nickname, password }),
  login: (nickname: string, password: string) => request<Player>('POST', '/api/players/login', { nickname, password }),
  guest: () => request<Player>('POST', '/api/players/guest'),
  stats: (id: number) => request<PlayerStats>('GET', `/api/players/${id}/stats`),
  matches: (id: number) => request<MatchSummary[]>('GET', `/api/players/${id}/matches`),
}
