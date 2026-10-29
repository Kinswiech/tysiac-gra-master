import { describe, expect, it } from 'vitest'
import { cardAccessibleName } from './cards'
import { seatName, signed } from './format'
import { KING_HEARTS } from '../test/fixtures'

describe('formatowanie', () => {
  it('pokazuje znak przy zmianie wyniku', () => {
    expect(signed(120)).toBe('+120')
    expect(signed(-110)).toBe('-110')
    expect(signed(0)).toBe('0')
  })


  it('nazywa miejsca przy stole', () => {
    expect(seatName('HUMAN')).toBe('Ty')
    expect(seatName('AGENT')).toBe('Przeciwnik')
    expect(seatName(null)).toBe('–')
  })
})

describe('karty', () => {
  it('opisuje kartę pełną nazwą', () => {
    expect(cardAccessibleName(KING_HEARTS)).toBe('król kier')
  })
})
