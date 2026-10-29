import { act, renderHook } from '@testing-library/react'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { matchesApi } from '../api/matches'
import { ApiError } from '../api/client'
import { makeState } from '../test/fixtures'
import { useMatch } from './useMatch'

vi.mock('./useMatchSocket', () => ({ useMatchSocket: vi.fn() }))

describe('useMatch', () => {
  afterEach(() => vi.restoreAllMocks())

  it('po starcie przechowuje stan partii', async () => {
    vi.spyOn(matchesApi, 'create').mockResolvedValue(makeState({ matchId: 42 }))
    const { result } = renderHook(() => useMatch())

    await act(() => result.current.start(7))

    expect(result.current.state?.matchId).toBe(42)
    expect(result.current.error).toBeNull()
  })

  it('akcje trafiają do bieżącej partii', async () => {
    vi.spyOn(matchesApi, 'create').mockResolvedValue(makeState({ matchId: 42 }))
    const bid = vi.spyOn(matchesApi, 'bid').mockResolvedValue(makeState({ matchId: 42, currentBid: 110 }))
    const { result } = renderHook(() => useMatch())

    await act(() => result.current.start(7))
    await act(() => result.current.bid(110))

    expect(bid).toHaveBeenCalledWith(42, 110)
    expect(result.current.state?.currentBid).toBe(110)
  })

  it('błąd z serwera trafia do pola error i nie psuje stanu', async () => {
    vi.spyOn(matchesApi, 'create').mockResolvedValue(makeState({ matchId: 42 }))
    vi.spyOn(matchesApi, 'play').mockRejectedValue(new ApiError(400, 'Nielegalny ruch: A♣'))
    const { result } = renderHook(() => useMatch())

    await act(() => result.current.start(7))
    await act(() => result.current.play(5))

    expect(result.current.error).toBe('Nielegalny ruch: A♣')
    expect(result.current.state?.matchId).toBe(42)
    expect(result.current.pending).toBe(false)
  })
})
