import type { GameState } from '../../types/game'
import { AmountPicker } from './AmountPicker'

interface BiddingPanelProps {
  state: GameState
  onBid: (amount: number) => void
  disabled: boolean
}

// Panel licytacji: przy obowiązkowym wejściu tylko "Licytuj 100"; potem wybór kwoty (co 10, do limitu ręki) albo
// pas. Dozwolone kwoty przychodzą z serwera (legalBids).
export function BiddingPanel({ state, onBid, disabled }: BiddingPanelProps) {
  const forced = state.legalBids.length === 1 && state.legalBids[0] === 100
  const raises = state.legalBids.filter((amount) => amount > 0)
  const canPass = state.legalBids.includes(0)

  return (
    <div className="panel">
      <h2 className="panel__title">Licytacja</h2>
      {forced ? (
        <>
          <p className="panel__hint">Nie rozdajesz, więc zaczynasz licytację od obowiązkowych 100.</p>
          <button type="button" className="btn btn--primary" disabled={disabled} onClick={() => onBid(100)}>
            Licytuj 100
          </button>
        </>
      ) : (
        <>
          <p className="panel__hint">
            Stawka: <strong>{state.currentBid}</strong>. Limit to 120 plus meldunki, które masz w ręce.
          </p>
          <div className="panel__row">
            {raises.length > 0 && (
              <AmountPicker
                key={raises[0]}
                amounts={raises}
                confirmLabel={(amount) => `Licytuj ${amount}`}
                onConfirm={onBid}
                disabled={disabled}
              />
            )}
            {canPass && (
              <button type="button" className="btn btn--ghost" disabled={disabled} onClick={() => onBid(0)}>
                Pas
              </button>
            )}
          </div>
        </>
      )}
    </div>
  )
}
