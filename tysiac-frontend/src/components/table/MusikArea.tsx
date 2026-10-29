import type { GameState } from '../../types/game'
import { CardBack, PlayingCard } from '../cards/PlayingCard'

interface MusikAreaProps {
  state: GameState
  onChoose: (index: number) => void
  disabled: boolean
}

// Dwa musiki wybierane w ciemno: po wyborze odkryty jest tylko wzięty, drugi wypada z gry nieodkryty.
export function MusikArea({ state, onChoose, disabled }: MusikAreaProps) {
  const choosing = state.phase === 'MUSIK_CHOICE' && state.turn === 'HUMAN'
  const visible = state.phase === 'BIDDING' || state.phase === 'MUSIK_CHOICE' || state.phase === 'DISCARDING'
  if (!visible) return null

  return (
    <div className="musiki">
      {[0, 1].map((index) => {
        const cards = state.musiki?.[index]
        const taken = state.chosenMusik === index
        const dead = state.chosenMusik !== null && !taken
        return (
          <div key={index} className={`musik ${taken ? 'musik--taken' : ''} ${dead ? 'musik--dead' : ''}`}>
            <span className="musik__label">
              Musik {index + 1}
              {taken && ' – wzięty'}
              {dead && ' – poza grą (nieodkryty)'}
            </span>
            <div className="musik__cards">
              {cards
                ? cards.map((card) => <PlayingCard key={card.id} card={card} size="sm" />)
                : [0, 1].map((i) => <CardBack key={i} size="sm" />)}
            </div>
            {choosing && (
              <button type="button" className="btn btn--primary" disabled={disabled} onClick={() => onChoose(index)}>
                Weź musik {index + 1}
              </button>
            )}
          </div>
        )
      })}
    </div>
  )
}
