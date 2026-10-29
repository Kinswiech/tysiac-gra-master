import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { ACE_HEARTS, KING_HEARTS, TEN_CLUBS } from '../../test/fixtures'
import { Hand } from './Hand'
import { PlayingCard } from './PlayingCard'

describe('PlayingCard', () => {
  it('ma czytelną nazwę dla czytników ekranu', () => {
    render(<PlayingCard card={ACE_HEARTS} />)

    expect(screen.getByRole('img', { name: 'as kier' })).toBeInTheDocument()
  })

  it('karta grywalna jest przyciskiem i zgłasza kliknięcie', async () => {
    const onClick = vi.fn()
    render(<PlayingCard card={KING_HEARTS} playable onClick={onClick} />)

    await userEvent.click(screen.getByRole('button', { name: 'król kier' }))

    expect(onClick).toHaveBeenCalledWith(KING_HEARTS)
  })
})

describe('Hand', () => {
  it('pozwala kliknąć tylko legalne karty', () => {
    render(
      <Hand cards={[ACE_HEARTS, KING_HEARTS, TEN_CLUBS]} playableIds={[TEN_CLUBS.id]} onCardClick={vi.fn()} label="Twoje karty" />,
    )

    expect(screen.getAllByRole('button')).toHaveLength(1)
    expect(screen.getByRole('button', { name: 'dziesiątka trefl' })).toBeInTheDocument()
    expect(screen.getByRole('img', { name: 'as kier' })).toHaveClass('card--dimmed')
  })

  it('bez interakcji żadna karta nie jest wyszarzona', () => {
    render(<Hand cards={[ACE_HEARTS]} playableIds={null} label="Twoje karty" />)

    expect(screen.getByRole('img', { name: 'as kier' })).not.toHaveClass('card--dimmed')
  })
})
