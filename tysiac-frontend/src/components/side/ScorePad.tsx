import type { GameState, RoundSummary } from '../../types/game'
import { signed } from '../../utils/format'

// Tabela wyników jak na kurniku: w każdym rozdaniu kto grał i za ile, ile punktów dostał każdy z graczy i stan
// po rozdaniu.
export function ScorePad({ state }: { state: GameState }) {
  return (
    <table className="scores">
      <caption>Do tysiąca</caption>
      <thead>
        <tr>
          <th scope="col">#</th>
          <th scope="col">Gra</th>
          <th scope="col">Ty{state.humanOnBarrel && <Barrel />}</th>
          <th scope="col">Przeciwnik{state.agentOnBarrel && <Barrel />}</th>
        </tr>
      </thead>
      <tbody>
        {state.scoreTable.length === 0 && (
          <tr>
            <td colSpan={4} className="scores__empty">
              Pierwsze rozdanie w toku
            </td>
          </tr>
        )}
        {state.scoreTable.map((round) => (
          <tr key={round.roundNumber}>
            <th scope="row">{round.roundNumber}</th>
            <td className={round.contractMade ? 'scores__made' : 'scores__failed'}>{contractLabel(round)}</td>
            <ScoreCell delta={round.humanDelta} total={round.humanScoreAfter} />
            <ScoreCell delta={round.agentDelta} total={round.agentScoreAfter} />
          </tr>
        ))}
      </tbody>
      <tfoot>
        <tr>
          <th scope="row" colSpan={2}>
            Razem
          </th>
          <td>{state.humanScore}</td>
          <td>{state.agentScore}</td>
        </tr>
      </tfoot>
    </table>
  )
}

// "Ty 120 ✓" / "Przeciwnik 110 ✗" - kto grał, za ile i czy ugrał.
export function contractLabel(round: RoundSummary): string {
  const who = round.bidder === 'HUMAN' ? 'Ty' : 'Przeciwnik'
  return `${who} ${round.contract} ${round.contractMade ? '✓' : '✗'}`
}

function ScoreCell({ delta, total }: { delta: number; total: number }) {
  return (
    <td>
      <span className="scores__delta">{signed(delta)}</span>
      <span className="scores__total">{total}</span>
    </td>
  )
}

function Barrel() {
  return (
    <span className="scores__barrel" title="Na beczce: punkty tylko z ugranego kontraktu">
      {' '}
      ●
    </span>
  )
}
