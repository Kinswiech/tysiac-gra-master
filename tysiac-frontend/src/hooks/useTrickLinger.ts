import { useEffect, useState } from 'react'
import type { GameState, Trick } from '../types/game'

// Jak długo zebrana lewa zostaje na środku stołu, zanim z niego zejdzie.
export const TRICK_LINGER_MS = 1600

// Po zagraniu karty serwer od razu rozlicza lewę (i robi ruch przeciwnika), więc w stanie gry lewa jest już
// zebrana. Ten hook trzyma ostatnią zebraną lewę na stole przez chwilę - gracz widzi, co rzucił on i co
// przeciwnik - a potem lewa schodzi ze stołu.
export function useTrickLinger(state: GameState): Trick | null {
  const completed = state.tricks.length
  const [seen, setSeen] = useState(completed)

  useEffect(() => {
    if (completed === seen) return
    // nowa lewa: pokaż ją przez chwilę; nowe rozdanie (mniej lew): wyzeruj od razu
    const timer = window.setTimeout(() => setSeen(completed), completed > seen ? TRICK_LINGER_MS : 0)
    return () => window.clearTimeout(timer)
  }, [completed, seen])

  return completed > seen ? state.tricks[completed - 1] : null
}
