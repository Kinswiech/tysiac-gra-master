import type { GameState, Seat } from '../../types/game'
import { signed } from '../../utils/format'
import { AmountPicker } from './AmountPicker'
import { BiddingPanel } from './BiddingPanel'

interface ActionPanelProps {
  state: GameState
  selectedForDiscard: number[]
  pending: boolean
  onBid: (amount: number) => void
  onDiscard: () => void
  onDeclare: (amount: number) => void
  onNextRound: () => void
  onNewMatch: () => void
}

// Panel decyzji gracza zależny od fazy rozdania.
export function ActionPanel(props: ActionPanelProps) {
  const { state, pending } = props
  const myTurn = state.turn === 'HUMAN'

  if (state.status !== 'IN_PROGRESS') {
    return <MatchResult state={state} onNewMatch={props.onNewMatch} />
  }
  if (state.phase === 'FINISHED') {
    return <RoundResult state={state} onNextRound={props.onNextRound} disabled={pending} />
  }
  if (!myTurn) {
    return <p className="panel panel--quiet">Ruch przeciwnika…</p>
  }

  switch (state.phase) {
    case 'BIDDING':
      return <BiddingPanel state={state} onBid={props.onBid} disabled={pending} />
    case 'MUSIK_CHOICE':
      return (
        <div className="panel">
          <h2 className="panel__title">Licytacja wygrana za {state.currentBid}</h2>
          <p className="panel__hint">Wybierz musik w ciemno – drugi wypada z gry i nikt go nie zobaczy.</p>
        </div>
      )
    case 'DISCARDING':
      return (
        <div className="panel">
          <h2 className="panel__title">Odłóż 2 karty</h2>
          <p className="panel__hint">
            Kliknij dwie karty w ręce ({props.selectedForDiscard.length}/2). Odłożone karty nie liczą się nikomu.
          </p>
          <button
            type="button"
            className="btn btn--primary"
            disabled={pending || props.selectedForDiscard.length !== 2}
            onClick={props.onDiscard}
          >
            Odłóż wybrane karty
          </button>
        </div>
      )
    case 'DECLARING':
      return (
        <div className="panel">
          <h2 className="panel__title">Ile grasz?</h2>
          <p className="panel__hint">Możesz zostać przy {state.currentBid} albo podnieść kontrakt.</p>
          <AmountPicker
            amounts={state.legalDeclarations}
            confirmLabel={(amount) => `Graj ${amount}`}
            onConfirm={props.onDeclare}
            disabled={pending}
          />
        </div>
      )
    case 'PLAYING':
      return (
        <p className="panel panel--quiet">
          Twój ruch – zagraj podświetloną kartę.
          {state.currentTrick.length === 0 && state.trickNumber > 1 && ' Wyjście królem lub damą z pary to meldunek.'}
        </p>
      )
    default:
      return null
  }
}

// Opis wyniku kontraktu, np. "Ugrywasz 120" albo "Przeciwnik nie ugrywa 110".
export function contractOutcome(bidder: Seat, made: boolean, contract: number): string {
  if (bidder === 'HUMAN') return `${made ? 'Ugrywasz' : 'Nie ugrywasz'} ${contract}`
  return `Przeciwnik ${made ? 'ugrywa' : 'nie ugrywa'} ${contract}`
}

function RoundResult({ state, onNextRound, disabled }: { state: GameState; onNextRound: () => void; disabled: boolean }) {
  const round = state.lastRound
  if (!round) return null
  return (
    <div className="panel panel--result">
      <h2 className="panel__title">{contractOutcome(round.bidder, round.contractMade, round.contract)}</h2>
      <p className="round-score">
        <span>
          Ty <strong>{signed(round.humanDelta)}</strong>
        </span>
        <span>
          Przeciwnik <strong>{signed(round.agentDelta)}</strong>
        </span>
      </p>
      <button type="button" className="btn btn--primary" disabled={disabled} onClick={onNextRound}>
        Rozdaj następne
      </button>
    </div>
  )
}

function MatchResult({ state, onNewMatch }: { state: GameState; onNewMatch: () => void }) {
  const title =
    state.status === 'ABANDONED'
      ? 'Partia przerwana'
      : state.matchWinner === 'HUMAN'
        ? 'Wygrywasz partię!'
        : state.matchWinner === 'AGENT'
          ? 'Partię wygrywa przeciwnik'
          : 'Remis'
  return (
    <div className="panel panel--result">
      <h2 className="panel__title">{title}</h2>
      <p className="panel__hint">
        Wynik: Ty {state.humanScore} – przeciwnik {state.agentScore}, rozdań: {state.scoreTable.length}.
      </p>
      <button type="button" className="btn btn--primary" onClick={onNewMatch}>
        Nowa partia
      </button>
    </div>
  )
}
