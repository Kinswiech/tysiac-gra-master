import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { makeState } from '../../test/fixtures'
import { BiddingPanel } from './BiddingPanel'

describe('BiddingPanel', () => {
  it('pierwsza odzywka to obowiązkowe 100', async () => {
    const onBid = vi.fn()
    render(<BiddingPanel state={makeState({ legalBids: [100] })} onBid={onBid} disabled={false} />)

    expect(screen.queryByRole('button', { name: 'Pas' })).not.toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Licytuj 100' }))

    expect(onBid).toHaveBeenCalledWith(100)
  })

  it('pozwala podbić o kolejne 10 albo spasować', async () => {
    const onBid = vi.fn()
    const state = makeState({
      currentBid: 100,
      legalBids: [0, 110, 120],
      bidHistory: [{ seat: 'AGENT', amount: 100 }],
    })
    render(<BiddingPanel state={state} onBid={onBid} disabled={false} />)

    expect(screen.queryByRole('list')).not.toBeInTheDocument() // bez listy odzywek - tylko aktualna stawka
    expect(screen.getByText('100')).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Więcej o 10' }))
    await userEvent.click(screen.getByRole('button', { name: 'Licytuj 120' }))
    await userEvent.click(screen.getByRole('button', { name: 'Pas' }))

    expect(onBid).toHaveBeenNthCalledWith(1, 120)
    expect(onBid).toHaveBeenNthCalledWith(2, 0)
  })

  it('nie pozwala przekroczyć limitu ręki', () => {
    render(<BiddingPanel state={makeState({ currentBid: 110, legalBids: [0, 120] })} onBid={vi.fn()} disabled={false} />)

    expect(screen.getByRole('button', { name: 'Więcej o 10' })).toBeDisabled()
    expect(screen.getByRole('button', { name: 'Mniej o 10' })).toBeDisabled()
  })
})
