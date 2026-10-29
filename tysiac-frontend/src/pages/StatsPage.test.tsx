import { render, screen } from '@testing-library/react'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { playersApi } from '../api/players'
import { StatsPage } from './StatsPage'

const player = { id: 7, nickname: 'Gość-1234', guest: true, createdAt: '2026-10-28T20:00:00' }

describe('StatsPage', () => {
  afterEach(() => vi.restoreAllMocks())

  it('pokazuje wygrane, ugrane kontrakty i ostatnie partie', async () => {
    vi.spyOn(playersApi, 'stats').mockResolvedValue({
      playerId: 7, nickname: 'Gość-1234', matchesFinished: 4, matchesWon: 3, matchesLost: 1, matchesAbandoned: 0,
      winRate: 0.75, roundsPlayed: 40, contractsPlayed: 20, contractsMade: 15, contractSuccessRate: 0.75,
      averageContract: 125, averagePointsPerRound: 48.5,
    })
    vi.spyOn(playersApi, 'matches').mockResolvedValue([
      { id: 1, status: 'FINISHED', humanScore: 1020, agentScore: 640, winner: 'HUMAN', roundsPlayed: 12,
        startedAt: '2026-10-28T20:00:00', finishedAt: '2026-10-28T20:30:00' },
    ])

    render(<StatsPage player={player} />)

    expect(await screen.findByText('3 z 4')).toBeInTheDocument()
    expect(screen.getByText('15 z 20')).toBeInTheDocument()
    expect(screen.getByText('1020 : 640')).toBeInTheDocument()
    expect(screen.getByText('Ty')).toBeInTheDocument()
  })
})
