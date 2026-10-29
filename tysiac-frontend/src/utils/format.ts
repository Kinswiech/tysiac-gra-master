import type { GamePhase, Seat } from '../types/game'

// Polskie nazwy faz rozdania.
export const PHASE_LABELS: Record<GamePhase, string> = {
  BIDDING: 'Licytacja',
  MUSIK_CHOICE: 'Wybór musiku',
  DISCARDING: 'Odkładanie kart',
  DECLARING: 'Deklaracja',
  PLAYING: 'Rozgrywka',
  FINISHED: 'Koniec rozdania',
}

// "Ty" albo "Przeciwnik".
export function seatName(seat: Seat | null | undefined): string {
  if (seat === 'HUMAN') return 'Ty'
  if (seat === 'AGENT') return 'Przeciwnik'
  return '–'
}

// Liczba ze znakiem: +120, -110, 0.
export function signed(value: number): string {
  return value > 0 ? `+${value}` : String(value)
}

// Ułamek jako procent: 0.75 -> "75%".
export function percent(value: number): string {
  return `${Math.round(value * 100)}%`
}
