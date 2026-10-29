import type { GameState, Trick } from '../../types/game'
import { seatName } from '../../utils/format'
import { PlayingCard } from '../cards/PlayingCard'

// Wszystkie zebrane lewy bieżącego rozdania - można przejrzeć je wstecz, jedna po drugiej.
export function TrickHistory({ state }: { state: GameState }) {
  if (state.tricks.length === 0) {
    return <p className="empty">W tym rozdaniu nie zebrano jeszcze żadnej lewy.</p>
  }
  // najnowsza lewa na górze
  const tricks = [...state.tricks].reverse()
  return (
    <ol className="tricks" aria-label="Lewy w rozdaniu">
      {tricks.map((trick) => (
        <TrickRow key={trick.number} trick={trick} />
      ))}
    </ol>
  )
}

function TrickRow({ trick }: { trick: Trick }) {
  return (
    <li className="tricks__row">
      <span className="tricks__number">{trick.number}.</span>
      {[trick.lead, trick.response].map((tc) => (
        <figure key={tc.card.id} className="tricks__card">
          <PlayingCard card={tc.card} size="sm" />
          <figcaption>{seatName(tc.seat)}</figcaption>
        </figure>
      ))}
      <span className="tricks__result">
        bierze <strong>{seatName(trick.winner).toLowerCase()}</strong>
        <span className="tricks__points">+{trick.points}</span>
        {trick.meld && (
          <span className={`tricks__meld ${trick.meld.suit === 'HEARTS' || trick.meld.suit === 'DIAMONDS' ? 'red' : ''}`}>
            meldunek {trick.meld.symbol} {trick.meld.points}
          </span>
        )}
      </span>
    </li>
  )
}
