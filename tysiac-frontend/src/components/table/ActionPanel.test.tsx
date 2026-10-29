import { render, screen } from '@testing-library/react'
import { describe, expect, it, vi } from 'vitest'
import { makeRound, makeState } from '../../test/fixtures'
import { ActionPanel, contractOutcome } from './ActionPanel'

const handlers = {
  onBid: vi.fn(),
  onDiscard: vi.fn(),
  onDeclare: vi.fn(),
  onNextRound: vi.fn(),
  onNewMatch: vi.fn(),
}

describe('ActionPanel', () => {
  it('opisuje wynik kontraktu po polsku', () => {
    expect(contractOutcome('HUMAN', true, 120)).toBe('Ugrywasz 120')
    expect(contractOutcome('HUMAN', false, 110)).toBe('Nie ugrywasz 110')
    expect(contractOutcome('AGENT', true, 150)).toBe('Przeciwnik ugrywa 150')
  })

  it('odkładanie wymaga zaznaczenia dokładnie 2 kart', () => {
    const state = makeState({ phase: 'DISCARDING' })
    const { rerender } = render(<ActionPanel state={state} selectedForDiscard={[1]} pending={false} {...handlers} />)
    expect(screen.getByRole('button', { name: 'Odłóż wybrane karty' })).toBeDisabled()

    rerender(<ActionPanel state={state} selectedForDiscard={[1, 2]} pending={false} {...handlers} />)
    expect(screen.getByRole('button', { name: 'Odłóż wybrane karty' })).toBeEnabled()
  })

  it('w czasie ruchu przeciwnika nie pokazuje przycisków', () => {
    render(<ActionPanel state={makeState({ turn: 'AGENT' })} selectedForDiscard={[]} pending={false} {...handlers} />)

    expect(screen.getByText('Ruch przeciwnika…')).toBeInTheDocument()
    expect(screen.queryByRole('button')).not.toBeInTheDocument()
  })

  it('po rozdaniu pokazuje rozliczenie i przycisk następnego rozdania', () => {
    const state = makeState({ phase: 'FINISHED', turn: null, lastRound: makeRound(), scoreTable: [makeRound()] })
    render(<ActionPanel state={state} selectedForDiscard={[]} pending={false} {...handlers} />)

    expect(screen.getByRole('heading', { name: 'Ugrywasz 120' })).toBeInTheDocument()
    expect(screen.getByText('+120')).toBeInTheDocument()
    expect(screen.queryByText('Meldunki')).not.toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Rozdaj następne' })).toBeInTheDocument()
  })

  it('koniec partii ogłasza zwycięzcę', () => {
    const state = makeState({ status: 'FINISHED', matchWinner: 'HUMAN', humanScore: 1010, agentScore: 640 })
    render(<ActionPanel state={state} selectedForDiscard={[]} pending={false} {...handlers} />)

    expect(screen.getByRole('heading', { name: 'Wygrywasz partię!' })).toBeInTheDocument()
  })
})
