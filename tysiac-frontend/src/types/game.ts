// Typy odpowiadające DTO z backendu (com.tysiac.model.game.dto)

// Miejsce przy stole: człowiek albo przeciwnik AI.
export type Seat = 'HUMAN' | 'AGENT'
// Status partii.
export type MatchStatus = 'IN_PROGRESS' | 'FINISHED' | 'ABANDONED'
// Fazy rozdania - te same co GamePhase w silniku Javy.
export type GamePhase = 'BIDDING' | 'MUSIK_CHOICE' | 'DISCARDING' | 'DECLARING' | 'PLAYING' | 'FINISHED'
// Kolory kart.
export type SuitName = 'CLUBS' | 'DIAMONDS' | 'HEARTS' | 'SPADES'

// Karta: id 0-23 (kolor * 6 + figura), figura, kolor, symbol, czy czerwona, punkty.
export interface Card {
  id: number
  rank: string
  suit: SuitName
  symbol: string
  red: boolean
  points: number
}

// Odzywka w licytacji (0 = pas).
export interface Bid {
  seat: Seat
  amount: number // 0 = pas
}

// Karta zagrana do lewy i kto ją zagrał.
export interface TrickCard {
  seat: Seat
  card: Card
}

// Zebrana lewa: numer, obie karty, kto wziął, punkty i ewentualny meldunek.
export interface Trick {
  number: number
  lead: TrickCard
  response: TrickCard
  winner: Seat
  points: number
  meld: Meld | null
}

// Meldunek: kto, kolor i punkty (♥ 100, ♦ 80, ♣ 60, ♠ 40).
export interface Meld {
  seat: Seat
  suit: SuitName
  symbol: string
  points: number
}

// Wiersz tabeli wyników: kto grał i za ile, czy ugrał, punkty za rozdanie i stan po nim.
export interface RoundSummary {
  roundNumber: number
  dealer: Seat
  bidder: Seat
  contract: number
  contractMade: boolean
  humanCardPoints: number
  humanMeldPoints: number
  agentCardPoints: number
  agentMeldPoints: number
  humanDelta: number
  agentDelta: number
  humanScoreAfter: number
  agentScoreAfter: number
}

// Pełny stan partii z serwera (GameStateDto) - frontend tylko go wyświetla. Bez kart przeciwnika (tylko ich
// liczba) i bez kart niewybranego musiku.
export interface GameState {
  matchId: number
  playerNickname: string
  status: MatchStatus
  matchWinner: Seat | null
  humanScore: number
  agentScore: number
  humanOnBarrel: boolean
  agentOnBarrel: boolean
  roundNumber: number
  dealer: Seat
  phase: GamePhase
  turn: Seat | null
  hand: Card[]
  agentHandSize: number
  musiki: (Card[] | null)[]
  chosenMusik: number | null
  bidHistory: Bid[]
  currentBid: number
  bidder: Seat | null
  contract: number
  legalBids: number[]
  legalDeclarations: number[]
  legalCardIds: number[]
  trump: SuitName | null
  trumpSymbol: string | null
  melds: Meld[]
  currentTrick: TrickCard[]
  tricks: Trick[]
  trickNumber: number
  lastRound: RoundSummary | null
  scoreTable: RoundSummary[]
}
