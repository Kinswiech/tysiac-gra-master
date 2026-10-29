import type { Card } from '../../types/game'
import { cardAccessibleName } from '../../utils/cards'

interface PlayingCardProps {
  card: Card
  size?: 'sm' | 'md' | 'lg'
  playable?: boolean
  dimmed?: boolean
  selected?: boolean
  onClick?: (card: Card) => void
}

export function PlayingCard({ card, size = 'md', playable = false, dimmed = false, selected = false, onClick }: PlayingCardProps) {
  const className = [
    'card',
    `card--${size}`,
    card.red ? 'card--red' : 'card--black',
    playable ? 'card--playable' : '',
    dimmed ? 'card--dimmed' : '',
    selected ? 'card--selected' : '',
  ]
    .filter(Boolean)
    .join(' ')

  const face = (
    <>
      <span className="card__corner">
        <span className="card__rank">{card.rank}</span>
        <span className="card__suit">{card.symbol}</span>
      </span>
      <span className="card__pip" aria-hidden="true">
        {card.symbol}
      </span>
      <span className="card__corner card__corner--bottom" aria-hidden="true">
        <span className="card__rank">{card.rank}</span>
        <span className="card__suit">{card.symbol}</span>
      </span>
    </>
  )

  if (onClick && playable) {
    return (
      <button
        type="button"
        className={className}
        aria-label={cardAccessibleName(card)}
        aria-pressed={selected || undefined}
        onClick={() => onClick(card)}
      >
        {face}
      </button>
    )
  }
  return (
    <div className={className} role="img" aria-label={cardAccessibleName(card)}>
      {face}
    </div>
  )
}

export function CardBack({ size = 'md' }: { size?: 'sm' | 'md' | 'lg' }) {
  return <div className={`card card--${size} card--back`} aria-hidden="true" />
}
