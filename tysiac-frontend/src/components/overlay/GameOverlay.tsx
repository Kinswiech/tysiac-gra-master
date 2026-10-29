import { useEffect, useRef } from 'react'
import type { GameState } from '../../types/game'
import { ScorePad } from '../side/ScorePad'
import { TrickHistory } from '../side/TrickHistory'

// Zakładki nakładki: tabela wyników albo lewy rozdania.
export type OverlayTab = 'score' | 'tricks'

// Kolejność i nazwy zakładek (te same przyciski są nad stołem).
export const OVERLAY_TABS: { id: OverlayTab; label: string }[] = [
  { id: 'score', label: 'Wyniki' },
  { id: 'tricks', label: 'Lewy' },
]

interface GameOverlayProps {
  state: GameState
  tab: OverlayTab | null
  onTabChange: (tab: OverlayTab) => void
  onClose: () => void
}

// Nakładka nad stołem: tabela wyników i lewy rozdania. Stół zostaje w centrum uwagi (Esc zamyka).
export function GameOverlay({ state, tab, onTabChange, onClose }: GameOverlayProps) {
  const panelRef = useRef<HTMLElement>(null)

  useEffect(() => {
    if (!tab) return
    panelRef.current?.focus()
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose()
    }
    window.addEventListener('keydown', onKey)
    return () => window.removeEventListener('keydown', onKey)
  }, [tab, onClose])

  if (!tab) return null

  return (
    <div className="overlay">
      <button type="button" className="overlay__backdrop" aria-label="Zamknij panel" tabIndex={-1} onClick={onClose} />
      <aside ref={panelRef} className="overlay__panel" role="dialog" aria-modal="true" aria-label="Panel gry" tabIndex={-1}>
        <header className="overlay__header">
          <div className="overlay__tabs" role="tablist" aria-label="Sekcje panelu">
            {OVERLAY_TABS.map((t) => (
              <button
                key={t.id}
                type="button"
                role="tab"
                aria-selected={tab === t.id}
                className="overlay__tab"
                onClick={() => onTabChange(t.id)}
              >
                {t.label}
              </button>
            ))}
          </div>
          <button type="button" className="overlay__close" aria-label="Zamknij" onClick={onClose}>
            ×
          </button>
        </header>
        <div className="overlay__body" role="tabpanel">
          {tab === 'score' ? <ScorePad state={state} /> : <TrickHistory state={state} />}
        </div>
      </aside>
    </div>
  )
}
