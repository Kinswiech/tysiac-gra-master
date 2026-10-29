import type { Card } from '../../types/game'
import { PlayingCard } from './PlayingCard'

interface HandProps {
  cards: Card[]
  playableIds: number[] | null
  selectedIds?: number[]
  onCardClick?: (card: Card) => void
  label: string
}

// Ręka gracza: karty legalne są podniesione, pozostałe wyszarzone.
export function Hand({ cards, playableIds, selectedIds = [], onCardClick, label }: HandProps) {
  const interactive = playableIds !== null
  return (
    <ul className="hand" aria-label={label}>
      {cards.map((card) => {
        const playable = interactive && playableIds.includes(card.id)
        return (
          <li key={card.id} className="hand__slot">
            <PlayingCard
              card={card}
              size="lg"
              playable={playable}
              dimmed={interactive && !playable}
              selected={selectedIds.includes(card.id)}
              onClick={onCardClick}
            />
          </li>
        )
      })}
    </ul>
  )
}
