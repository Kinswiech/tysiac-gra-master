import { useState } from 'react'
import { AppHeader, type View } from './components/layout/AppHeader'
import { useMatch } from './hooks/useMatch'
import { usePlayer } from './hooks/usePlayer'
import { GamePage } from './pages/GamePage'
import { StartPage } from './pages/StartPage'
import { StatsPage } from './pages/StatsPage'

// Główny komponent: nagłówek + jeden z trzech widoków.
export default function App() {
  const [view, setView] = useState<View>('play')
  const { player, login, register, loginAsGuest, logout } = usePlayer()
  const match = useMatch()

  return (
    <div className="app">
      <AppHeader
        view={view}
        onNavigate={setView}
        player={player}
        onLogout={() => {
          match.leave()
          logout()
          setView('play')
        }}
      />
      {view === 'stats' && player ? (
        <StatsPage player={player} />
      ) : match.state && player ? (
        <GamePage match={match} state={match.state} />
      ) : (
        <StartPage
          player={player}
          onLogin={login}
          onRegister={register}
          onGuest={loginAsGuest}
          onStart={() => (player ? match.start(player.id) : Promise.resolve())}
          starting={match.pending}
          error={match.error}
        />
      )}
    </div>
  )
}
