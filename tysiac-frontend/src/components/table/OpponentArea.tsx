import type { GameState } from '../../types/game'
import { CardBack } from '../cards/PlayingCard'

// Przeciwnik (AI) u góry stołu: wynik i zakryte karty.
export function OpponentArea({ state }: { state: GameState }) {
  const opponentTurn = state.turn === 'AGENT' && state.phase !== 'FINISHED'
  return (
    <section className={`seat seat--opponent ${opponentTurn ? 'seat--turn' : ''}`} aria-label="Przeciwnik">
      <div className="seat__info">
        <span className="seat__name">
          Przeciwnik <span className="badge badge--ai" title="Przeciwnikiem jest program (sztuczna inteligencja)">AI</span>
          {opponentTurn && <span className="turn-dot" aria-label="ruch przeciwnika" />}
        </span>
        <span className="seat__score">
          {state.agentScore}
          {state.agentOnBarrel && ' · na beczce'}
        </span>
      </div>
      <div className="opponent__cards">
        {Array.from({ length: state.agentHandSize }, (_, i) => (
          <CardBack key={i} size="sm" />
        ))}
      </div>
    </section>
  )
}
