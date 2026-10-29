import type { MatchStatus, Seat } from './game'

// Gracz: konto z hasłem albo gość.
export interface Player {
  id: number
  nickname: string
  guest: boolean
  createdAt: string
}

// Statystyki gracza (StatsService).
export interface PlayerStats {
  playerId: number
  nickname: string
  matchesFinished: number
  matchesWon: number
  matchesLost: number
  matchesAbandoned: number
  winRate: number
  roundsPlayed: number
  contractsPlayed: number
  contractsMade: number
  contractSuccessRate: number
  averageContract: number
  averagePointsPerRound: number
}

// Partia na liście "Ostatnie partie".
export interface MatchSummary {
  id: number
  status: MatchStatus
  humanScore: number
  agentScore: number
  winner: Seat | null
  roundsPlayed: number
  startedAt: string
  finishedAt: string | null
}
