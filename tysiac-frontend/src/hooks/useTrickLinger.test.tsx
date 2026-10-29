import { act, renderHook } from '@testing-library/react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { ACE_HEARTS, KING_HEARTS, makeState } from '../test/fixtures'
import type { GameState, Trick } from '../types/game'
import { TRICK_LINGER_MS, useTrickLinger } from './useTrickLinger'

const trick: Trick = {
  number: 1,
  lead: { seat: 'HUMAN', card: ACE_HEARTS },
  response: { seat: 'AGENT', card: KING_HEARTS },
  winner: 'HUMAN',
  points: 15,
  meld: null,
}

describe('useTrickLinger', () => {
  beforeEach(() => vi.useFakeTimers())
  afterEach(() => vi.useRealTimers())

  it('zebrana lewa zostaje na stole przez chwilę, potem schodzi', () => {
    const { result, rerender } = renderHook((state: GameState) => useTrickLinger(state), {
      initialProps: makeState({ phase: 'PLAYING', tricks: [] }),
    })
    expect(result.current).toBeNull()

    rerender(makeState({ phase: 'PLAYING', tricks: [trick] }))
    expect(result.current).toEqual(trick)

    act(() => vi.advanceTimersByTime(TRICK_LINGER_MS))
    expect(result.current).toBeNull()
  })
})
