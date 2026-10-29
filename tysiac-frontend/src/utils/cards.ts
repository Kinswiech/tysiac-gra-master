import type { Card, SuitName } from '../types/game'

const SUIT_NAMES: Record<SuitName, string> = {
  CLUBS: 'trefl',
  DIAMONDS: 'karo',
  HEARTS: 'kier',
  SPADES: 'pik',
}

const RANK_NAMES: Record<string, string> = { '9': 'dziewiątka', J: 'walet', Q: 'dama', K: 'król', '10': 'dziesiątka', A: 'as' }

// Pełna nazwa karty dla czytników ekranu, np. "as kier".
export function cardAccessibleName(card: Card): string {
  return `${RANK_NAMES[card.rank] ?? card.rank} ${SUIT_NAMES[card.suit]}`
}
