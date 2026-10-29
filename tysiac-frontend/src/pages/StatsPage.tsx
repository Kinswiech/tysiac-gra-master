import { useEffect, useState } from 'react'
import { ApiError } from '../api/client'
import { playersApi } from '../api/players'
import { ErrorBanner } from '../components/layout/ErrorBanner'
import type { MatchSummary, Player, PlayerStats } from '../types/player'
import { percent, seatName } from '../utils/format'

// Statystyki gracza: wygrane partie, ugrane kontrakty i ostatnie partie.
export function StatsPage({ player }: { player: Player }) {
  const [stats, setStats] = useState<PlayerStats | null>(null)
  const [matches, setMatches] = useState<MatchSummary[]>([])
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    Promise.all([playersApi.stats(player.id), playersApi.matches(player.id)])
      .then(([s, m]) => {
        setStats(s)
        setMatches(m)
      })
      .catch((e: unknown) => setError(e instanceof ApiError ? e.message : 'Nie udało się pobrać statystyk'))
  }, [player])

  return (
    <main className="page">
      <h1>Statystyki</h1>
      <ErrorBanner message={error} />
      {stats && (
        <dl className="stats">
          <Stat label="Wygrane partie" value={`${stats.matchesWon} z ${stats.matchesFinished}`} note={percent(stats.winRate)} />
          <Stat
            label="Ugrane kontrakty"
            value={`${stats.contractsMade} z ${stats.contractsPlayed}`}
            note={percent(stats.contractSuccessRate)}
          />
          <Stat label="Średni kontrakt" value={stats.averageContract.toFixed(0)} />
          <Stat label="Średnio na rozdanie" value={stats.averagePointsPerRound.toFixed(1)} />
          <Stat label="Rozdania" value={String(stats.roundsPlayed)} />
          <Stat label="Przerwane partie" value={String(stats.matchesAbandoned)} />
        </dl>
      )}

      <h2>Ostatnie partie</h2>
      {matches.length === 0 ? (
        <p className="empty">Nie masz jeszcze żadnej partii.</p>
      ) : (
        <table className="scores">
          <thead>
            <tr>
              <th scope="col">Data</th>
              <th scope="col">Wynik (Ty : przeciwnik)</th>
              <th scope="col">Rozdania</th>
              <th scope="col">Zwycięzca</th>
            </tr>
          </thead>
          <tbody>
            {matches.map((m) => (
              <tr key={m.id}>
                <td>{new Date(m.startedAt).toLocaleString('pl-PL', { dateStyle: 'short', timeStyle: 'short' })}</td>
                <td>
                  {m.humanScore} : {m.agentScore}
                </td>
                <td>{m.roundsPlayed}</td>
                <td>{m.status === 'ABANDONED' ? 'przerwana' : m.status === 'IN_PROGRESS' ? 'w toku' : seatName(m.winner)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </main>
  )
}

function Stat({ label, value, note }: { label: string; value: string; note?: string }) {
  return (
    <div className="stat">
      <dt>{label}</dt>
      <dd>
        {value}
        {note && <small>{note}</small>}
      </dd>
    </div>
  )
}
