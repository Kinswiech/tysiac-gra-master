import { fireEvent, render, screen } from '@testing-library/react'
import { describe, expect, it, vi } from 'vitest'
import { ACE_HEARTS, KING_HEARTS, makeState } from '../../test/fixtures'
import type { Trick } from '../../types/game'
import { GameOverlay } from './GameOverlay'

const trick = (number: number, overrides: Partial<Trick> = {}): Trick => ({
  number,
  lead: { seat: 'HUMAN', card: ACE_HEARTS },
  response: { seat: 'AGENT', card: KING_HEARTS },
  winner: 'HUMAN',
  points: 15,
  meld: null,
  ...overrides,
})

function renderOverlay(props: Partial<Parameters<typeof GameOverlay>[0]> = {}) {
  const handlers = { onTabChange: vi.fn(), onClose: vi.fn() }
  render(<GameOverlay state={makeState()} tab="score" {...handlers} {...props} />)
  return handlers
}

describe('GameOverlay', () => {
  it('zamknięta nakładka nic nie renderuje - stół jest w centrum uwagi', () => {
    renderOverlay({ tab: null })
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
  })

  it('pokazuje tabelę wyników i przełącza na lewy', () => {
    const { onTabChange } = renderOverlay()

    expect(screen.getByRole('table', { name: 'Do tysiąca' })).toBeInTheDocument()
    fireEvent.click(screen.getByRole('tab', { name: 'Lewy' }))
    expect(onTabChange).toHaveBeenCalledWith('tricks')
  })

  it('pozwala przejrzeć wstecz każdą lewę rozdania z meldunkiem', () => {
    const meld = { seat: 'HUMAN' as const, suit: 'HEARTS' as const, symbol: '♥', points: 100 }
    renderOverlay({ tab: 'tricks', state: makeState({ tricks: [trick(1), trick(2, { meld, winner: 'AGENT' })] }) })

    const rows = screen.getAllByRole('listitem')
    expect(rows).toHaveLength(2)
    expect(rows[0]).toHaveTextContent('2.') // najnowsza na górze
    expect(rows[0]).toHaveTextContent('bierze przeciwnik')
    expect(rows[0]).toHaveTextContent('meldunek ♥ 100')
  })

  it('Esc i tło zamykają nakładkę', () => {
    const { onClose } = renderOverlay()

    fireEvent.keyDown(window, { key: 'Escape' })
    fireEvent.click(screen.getByRole('button', { name: 'Zamknij panel' }))
    expect(onClose).toHaveBeenCalledTimes(2)
  })
})
