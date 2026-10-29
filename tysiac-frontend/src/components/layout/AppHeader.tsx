import type { Player } from '../../types/player'

// Widoki aplikacji przełączane w nagłówku.
export type View = 'play' | 'stats'

interface AppHeaderProps {
  view: View
  onNavigate: (view: View) => void
  player: Player | null
  onLogout: () => void
}

// Nagłówek: logo, zakładki Gra / Statystyki (po zalogowaniu), nick i wylogowanie.
export function AppHeader({ view, onNavigate, player, onLogout }: AppHeaderProps) {
  return (
    <header className="app-header">
      <span className="app-header__logo">Tysiąc</span>
      {player && (
        <nav aria-label="Główna nawigacja">
          <button type="button" className="nav-link" aria-current={view === 'play' ? 'page' : undefined} onClick={() => onNavigate('play')}>
            Gra
          </button>
          <button type="button" className="nav-link" aria-current={view === 'stats' ? 'page' : undefined} onClick={() => onNavigate('stats')}>
            Statystyki
          </button>
        </nav>
      )}
      {player && (
        <div className="app-header__player">
          <span>{player.nickname}</span>
          <button type="button" className="btn btn--link" onClick={onLogout}>
            Wyloguj
          </button>
        </div>
      )}
    </header>
  )
}
