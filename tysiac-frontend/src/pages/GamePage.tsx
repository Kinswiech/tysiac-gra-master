import { useCallback, useState } from 'react'
import { Hand } from '../components/cards/Hand'
import { ErrorBanner } from '../components/layout/ErrorBanner'
import { GameOverlay, OVERLAY_TABS, type OverlayTab } from '../components/overlay/GameOverlay'
import { ActionPanel } from '../components/table/ActionPanel'
import { MusikArea } from '../components/table/MusikArea'
import { OpponentArea } from '../components/table/OpponentArea'
import { StatusBar } from '../components/table/StatusBar'
import { TrickArea } from '../components/table/TrickArea'
import type { MatchControls } from '../hooks/useMatch'
import { useTrickLinger } from '../hooks/useTrickLinger'
import type { Card, GameState } from '../types/game'

interface GamePageProps {
  match: MatchControls
  state: GameState
}

// Ekran gry: stół w centrum, wyniki i lewy w nakładce otwieranej z paska nad stołem.
export function GamePage({ match, state }: GamePageProps) {
  const [discardSelection, setDiscardSelection] = useState<number[]>([])
  const [overlayTab, setOverlayTab] = useState<OverlayTab | null>(null)
  const closeOverlay = useCallback(() => setOverlayTab(null), [])
  // zebrana lewa chwilę zostaje na środku stołu; w tym czasie ręka czeka
  const lingering = useTrickLinger(state)

  const discarding = state.phase === 'DISCARDING' && state.turn === 'HUMAN'
  const playing = state.phase === 'PLAYING' && state.turn === 'HUMAN'
  const myTurn = state.turn === 'HUMAN' && state.phase !== 'FINISHED'

  // zaznaczenie ma sens tylko w fazie odkładania - poza nią traktujemy je jako puste
  const selected = discarding ? discardSelection : []

  const onCardClick = (card: Card) => {
    if (match.pending || lingering) return
    if (discarding) {
      setDiscardSelection(
        selected.includes(card.id)
          ? selected.filter((id) => id !== card.id)
          : selected.length < 2
            ? [...selected, card.id]
            : selected,
      )
    } else if (playing) {
      void match.play(card.id)
    }
  }

  const playableIds = discarding ? state.hand.map((c) => c.id) : playing && !lingering ? state.legalCardIds : null

  return (
    <main className="game">
      <div className="game__bar">
        <StatusBar state={state} />
        <nav className="game__tools" aria-label="Panel gry">
          {OVERLAY_TABS.map((t) => (
            <button
              key={t.id}
              type="button"
              className="tool-btn"
              aria-pressed={overlayTab === t.id}
              onClick={() => setOverlayTab(overlayTab === t.id ? null : t.id)}
            >
              {t.label}
            </button>
          ))}
          {state.status === 'IN_PROGRESS' && (
            <button
              type="button"
              className="tool-btn tool-btn--quiet"
              onClick={() => {
                if (window.confirm('Przerwać partię? Wynik zostanie zapisany jako przerwany.')) void match.abandon()
              }}
            >
              Przerwij
            </button>
          )}
        </nav>
      </div>

      <section className="table" aria-label="Stół">
        <OpponentArea state={state} />

        <div className="table__center">
          <MusikArea state={state} onChoose={(i) => void match.chooseMusik(i)} disabled={match.pending} />
          <TrickArea state={state} lingering={lingering} />
          {!lingering && (
            <ActionPanel
              state={state}
              pending={match.pending}
              selectedForDiscard={selected}
              onBid={(amount) => void match.bid(amount)}
              onDiscard={() => {
                void match.discard(selected)
                setDiscardSelection([])
              }}
              onDeclare={(amount) => void match.declare(amount)}
              onNextRound={() => void match.nextRound()}
              onNewMatch={match.leave}
            />
          )}
          <ErrorBanner message={match.error} onClose={match.clearError} />
        </div>

        <div className={`seat seat--me ${myTurn ? 'seat--turn' : ''}`}>
          <div className="seat__info">
            <span className="seat__name">
              {state.playerNickname}
              {myTurn && <span className="turn-dot" aria-label="Twój ruch" />}
            </span>
            <span className="seat__score">
              {state.humanScore}
              {state.humanOnBarrel && ' · na beczce'}
            </span>
          </div>
          <Hand cards={state.hand} playableIds={playableIds} selectedIds={selected} onCardClick={onCardClick} label="Twoje karty" />
        </div>
      </section>

      <GameOverlay state={state} tab={overlayTab} onTabChange={setOverlayTab} onClose={closeOverlay} />
    </main>
  )
}
