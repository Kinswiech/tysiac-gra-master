import { render, screen, within } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { makeRound, makeState } from '../../test/fixtures'
import { contractLabel, ScorePad } from './ScorePad'

describe('ScorePad', () => {
  it('pokazuje kto grał, punkty za rozdanie i sumę', () => {
    const rounds = [
      makeRound(),
      makeRound({ roundNumber: 2, bidder: 'AGENT', contract: 140, contractMade: false, humanDelta: 30, agentDelta: -140, humanScoreAfter: 150, agentScoreAfter: -120 }),
    ]
    render(<ScorePad state={makeState({ scoreTable: rounds, humanScore: 150, agentScore: -120 })} />)

    const table = screen.getByRole('table', { name: 'Do tysiąca' })
    expect(within(table).getAllByRole('row')).toHaveLength(4) // nagłówek + 2 rozdania + suma
    expect(within(table).getByText('Ty 120 ✓')).toBeInTheDocument()
    expect(within(table).getByText('Przeciwnik 140 ✗')).toHaveClass('scores__failed')
    expect(within(table).getByText('-140')).toBeInTheDocument()
  })

  it('zaznacza gracza na beczce', () => {
    render(<ScorePad state={makeState({ humanOnBarrel: true })} />)

    expect(screen.getByTitle(/Na beczce/)).toBeInTheDocument()
  })

  it('opisuje kontrakt rozdania', () => {
    expect(contractLabel(makeRound({ bidder: 'AGENT', contract: 110, contractMade: true }))).toBe('Przeciwnik 110 ✓')
  })
})
