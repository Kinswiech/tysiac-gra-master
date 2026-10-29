import type { Card, GameState, RoundSummary } from '../types/game'

// Karta testowa (id jak na backendzie: kolor * 6 + figura).
export function card(id: number, rank: string, suit: Card['suit']): Card {
  const symbols = { CLUBS: '♣', DIAMONDS: '♦', HEARTS: '♥', SPADES: '♠' } as const
  const points: Record<string, number> = { '9': 0, J: 2, Q: 3, K: 4, '10': 10, A: 11 }
  return { id, rank, suit, symbol: symbols[suit], red: suit === 'HEARTS' || suit === 'DIAMONDS', points: points[rank] }
}

// Kilka gotowych kart do testów.
export const ACE_HEARTS = card(17, 'A', 'HEARTS')
export const KING_HEARTS = card(15, 'K', 'HEARTS')
export const TEN_CLUBS = card(4, '10', 'CLUBS')

// Stan gry w licytacji z możliwością nadpisania pól.
export function makeState(overrides: Partial<GameState> = {}): GameState {
  return {
    matchId: 1,
    playerNickname: 'Kinga',
    status: 'IN_PROGRESS',
    matchWinner: null,
    humanScore: 0,
    agentScore: 0,
    humanOnBarrel: false,
    agentOnBarrel: false,
    roundNumber: 1,
    dealer: 'AGENT',
    phase: 'BIDDING',
    turn: 'HUMAN',
    hand: [ACE_HEARTS, KING_HEARTS, TEN_CLUBS],
    agentHandSize: 10,
    musiki: [null, null],
    chosenMusik: null,
    bidHistory: [],
    currentBid: 0,
    bidder: null,
    contract: 0,
    legalBids: [100],
    legalDeclarations: [],
    legalCardIds: [],
    trump: null,
    trumpSymbol: null,
    melds: [],
    currentTrick: [],
    tricks: [],
    trickNumber: 1,
    lastRound: null,
    scoreTable: [],
    ...overrides,
  }
}

export function makeRound(overrides: Partial<RoundSummary> = {}): RoundSummary {
  return {
    roundNumber: 1,
    dealer: 'AGENT',
    bidder: 'HUMAN',
    contract: 120,
    contractMade: true,
    humanCardPoints: 95,
    humanMeldPoints: 60,
    agentCardPoints: 16,
    agentMeldPoints: 0,
    humanDelta: 120,
    agentDelta: 20,
    humanScoreAfter: 120,
    agentScoreAfter: 20,
    ...overrides,
  }
}
