import type { GameState } from '../../types/game'
import { PHASE_LABELS, seatName } from '../../utils/format'

// Jedna linijka nad stołem: rozdanie, faza, kto ile gra, atut i meldunki.
export function StatusBar({ state }: { state: GameState }) {
  const red = state.trump === 'HEARTS' || state.trump === 'DIAMONDS'
  return (
    <dl className="status">
      <div>
        <dt>Rozdanie</dt>
        <dd>{state.roundNumber}</dd>
      </div>
      <div>
        <dt>Faza</dt>
        <dd>{PHASE_LABELS[state.phase]}</dd>
      </div>
      <div>
        <dt>Gra</dt>
        <dd>
          {state.contract > 0
            ? `${seatName(state.bidder)} ${state.contract}`
            : state.currentBid > 0
              ? `licytacja ${state.currentBid}`
              : '–'}
        </dd>
      </div>
      <div>
        <dt>Atut</dt>
        <dd className={red ? 'status__trump--red' : undefined}>{state.trumpSymbol ?? '–'}</dd>
      </div>
      {state.melds.length > 0 && (
        <div>
          <dt>Meldunki</dt>
          <dd>
            {state.melds.map((m, i) => (
              <span key={i} className={m.suit === 'HEARTS' || m.suit === 'DIAMONDS' ? 'status__trump--red' : undefined}>
                {i > 0 && ', '}
                {m.symbol} {m.points} ({seatName(m.seat).toLowerCase()})
              </span>
            ))}
          </dd>
        </div>
      )}
    </dl>
  )
}
