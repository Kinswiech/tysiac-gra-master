import type { GameState, Trick, TrickCard } from '../../types/game'
import { seatName } from '../../utils/format'
import { PlayingCard } from '../cards/PlayingCard'

interface TrickAreaProps {
  state: GameState
  lingering: Trick | null
}

// Środek stołu: karty bieżącej lewy - moja i przeciwnika.
export function TrickArea({ state, lingering }: TrickAreaProps) {
  if (lingering) {
    return (
      <div className="trick trick--done" aria-live="polite" aria-label={`Lewa ${lingering.number} z 10`}>
        <div className="trick__cards">
          {[lingering.lead, lingering.response].map((tc) => (
            <TrickCardView key={tc.card.id} tc={tc} />
          ))}
        </div>
        <p className="trick__winner">
          Bierze {seatName(lingering.winner).toLowerCase()} +{lingering.points}
          {lingering.meld && ` · meldunek ${lingering.meld.symbol} ${lingering.meld.points}`}
        </p>
      </div>
    )
  }
  if (state.phase !== 'PLAYING') return null
  return (
    <div className="trick" aria-live="polite" aria-label={`Lewa ${state.trickNumber} z 10`}>
      {state.currentTrick.length === 0 ? (
        <p className="trick__empty">
          Lewa {state.trickNumber}/10 · wychodzi {seatName(state.turn).toLowerCase()}
        </p>
      ) : (
        <div className="trick__cards">
          {state.currentTrick.map((tc) => (
            <TrickCardView key={tc.card.id} tc={tc} />
          ))}
        </div>
      )}
    </div>
  )
}

function TrickCardView({ tc }: { tc: TrickCard }) {
  return (
    <figure className={`trick__card trick__card--${tc.seat.toLowerCase()}`}>
      <PlayingCard card={tc.card} size="lg" />
      <figcaption>{seatName(tc.seat)}</figcaption>
    </figure>
  )
}
