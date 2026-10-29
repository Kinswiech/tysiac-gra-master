package com.tysiac.engine;

import com.tysiac.agent.AuctionHeuristic;
import com.tysiac.agent.GameAgent;
import com.tysiac.agent.HeuristicCardPlayer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static com.tysiac.engine.TestCards.card;
import static com.tysiac.engine.TestCards.cards;
import static com.tysiac.engine.TestCards.sampleRound;
import static com.tysiac.engine.TestCards.sampleRoundInPlay;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ThousandRoundTest {

    @Nested
    @DisplayName("Rozdanie kart")
    class Dealing {

        @Test
        @DisplayName("Każdy gracz dostaje 10 kart, są dwa musiki po 2 karty")
        void dealsTenCardsAndTwoMusiki() {
            ThousandRound round = ThousandRound.deal(new Random(1), 0);

            assertEquals(10, round.getHand(0).size());
            assertEquals(10, round.getHand(1).size());
            assertEquals(2, round.getMusiki().size());
            assertEquals(2, round.getMusiki().get(0).size());
            assertEquals(GamePhase.BIDDING, round.getPhase());
            assertEquals(1, round.getCurrentPlayer(), "licytację zaczyna nierozdający");
        }

        @Test
        @DisplayName("Talia z powtórzoną kartą jest odrzucana")
        void rejectsInvalidDeck() {
            List<Card> deck = new ArrayList<>(Card.ALL);
            deck.set(0, deck.get(1));
            assertThrows(IllegalArgumentException.class, () -> new ThousandRound(deck, 0));
        }
    }

    @Nested
    @DisplayName("Licytacja")
    class Bidding {

        @Test
        @DisplayName("Pierwsza odzywka nierozdającego to przymusowe 100")
        void firstBidIsForced() {
            ThousandRound round = sampleRound();

            assertEquals(List.of(100), round.legalBids(0));
            assertEquals(List.of(), round.legalBids(1), "nie jego kolej");
            assertThrows(GameRuleException.class, () -> round.bid(0, Rules.PASS));
        }

        @Test
        @DisplayName("Podbicie o 10 do limitu ręki albo pas")
        void raisesUpToHandLimit() {
            ThousandRound round = sampleRound();
            round.bid(0, 100);

            List<Integer> legal = round.legalBids(1);
            assertEquals(Rules.PASS, legal.getFirst());
            assertEquals(110, legal.get(1));
            assertEquals(200, legal.getLast(), "120 + meldunek karo 80");
            assertThrows(GameRuleException.class, () -> round.bid(1, 210));
        }

        @Test
        @DisplayName("Pas kończy licytację - wygrywa przeciwnik z ostatnią stawką")
        void passEndsAuction() {
            ThousandRound round = sampleRound();
            round.bid(0, 100);
            round.bid(1, 110);
            round.bid(0, 150);
            round.bid(1, Rules.PASS);

            assertEquals(0, round.getBidder());
            assertEquals(150, round.getBid());
            assertEquals(GamePhase.MUSIK_CHOICE, round.getPhase());
            assertEquals(0, round.getCurrentPlayer());
        }
    }

    @Nested
    @DisplayName("Musik, odkładanie i deklaracja")
    class AfterAuction {

        @Test
        @DisplayName("Wybrany musik trafia do ręki, drugi wypada z gry")
        void takesChosenMusik() {
            ThousandRound round = sampleRound();
            round.bid(0, 100);
            round.bid(1, Rules.PASS);

            round.chooseMusik(0, 1);

            assertEquals(12, round.getHand(0).size());
            assertTrue(round.getHand(0).containsAll(cards("JS 9S")));
            assertEquals(cards("KS QS"), round.getDeadCards());
            assertEquals(GamePhase.DISCARDING, round.getPhase());
        }

        @Test
        @DisplayName("Odłożyć można tylko 2 różne karty z własnej ręki")
        void validatesDiscard() {
            ThousandRound round = sampleRound();
            round.bid(0, 100);
            round.bid(1, Rules.PASS);
            round.chooseMusik(0, 1);

            assertThrows(GameRuleException.class, () -> round.discard(0, cards("JS")));
            assertThrows(GameRuleException.class, () -> round.discard(0, cards("JS JS")));
            assertThrows(GameRuleException.class, () -> round.discard(0, cards("JS AD")), "AD ma przeciwnik");
        }

        @Test
        @DisplayName("Deklaracja od wylicytowanej stawki do limitu ręki")
        void declarationRange() {
            ThousandRound round = sampleRound();
            round.bid(0, 100);
            round.bid(1, Rules.PASS);
            round.chooseMusik(0, 1);
            round.discard(0, cards("JS 9S"));

            List<Integer> legal = round.legalDeclarations();
            assertEquals(100, legal.getFirst());
            assertEquals(280, legal.getLast(), "120 + kiery 100 + trefle 60");
            assertThrows(GameRuleException.class, () -> round.declare(0, 90));

            round.declare(0, 120);
            assertEquals(GamePhase.PLAYING, round.getPhase());
            assertEquals(0, round.getCurrentPlayer(), "rozgrywający wychodzi do pierwszej lewy");
        }
    }

    @Nested
    @DisplayName("Rozgrywka")
    class Playing {

        @Test
        @DisplayName("Trzeba dołożyć do koloru")
        void mustFollowSuit() {
            ThousandRound round = sampleRoundInPlay();
            round.playCard(0, card("KH"));

            assertEquals(cards("9H"), round.legalMoves(1));
            assertThrows(GameRuleException.class, () -> round.playCard(1, card("AD")));
        }

        @Test
        @DisplayName("W pierwszej lewie nie można meldować")
        void noMeldInFirstTrick() {
            ThousandRound round = sampleRoundInPlay();

            PlayResult result = round.playCard(0, card("KH"));

            assertNull(result.meld());
            assertNull(round.getTrump());
        }

        @Test
        @DisplayName("Meldunek dodaje punkty i ustala atut, brak koloru = obowiązek atutu")
        void meldSetsTrumpAndForcesTrumping() {
            ThousandRound round = sampleRoundInPlay();
            round.playCard(0, card("KH"));
            CompletedTrick first = round.playCard(1, card("9H")).completedTrick();
            assertEquals(0, first.winner());
            assertEquals(4, first.points());

            PlayResult meld = round.playCard(0, card("KC"));
            assertEquals(Suit.CLUBS, meld.meld());
            assertEquals(60, round.getMeldPoints(0));
            assertEquals(Suit.CLUBS, round.getTrump());
            assertEquals(cards("9C JC"), round.legalMoves(1));
            round.playCard(1, card("9C"));

            round.playCard(0, card("AH"));
            assertEquals(cards("JC"), round.legalMoves(1), "brak kierów - trzeba dać atut");
            CompletedTrick trumped = round.playCard(1, card("JC")).completedTrick();

            assertEquals(1, trumped.winner(), "atut bije asa");
            assertEquals(13, trumped.points());
            assertTrue(round.getVoidSuits(1).contains(Suit.HEARTS));
            assertEquals(1, round.getCurrentPlayer(), "zwycięzca lewy wychodzi");
        }

        @Test
        @DisplayName("Nie można zagrać poza kolejką ani przed końcem licytacji")
        void rejectsOutOfTurnAndWrongPhase() {
            ThousandRound inPlay = sampleRoundInPlay();
            assertThrows(GameRuleException.class, () -> inPlay.playCard(1, card("AD")));

            ThousandRound bidding = sampleRound();
            assertThrows(GameRuleException.class, () -> bidding.playCard(0, card("AH")));
        }
    }

    @Nested
    @DisplayName("Rozliczenie")
    class Scoring {

        @Test
        @DisplayName("Po 10 lewach suma punktów z kart = 120 minus karty wyłączone z gry")
        void cardPointsAddUp() {
            ThousandRound round = sampleRoundInPlay();
            playOut(round);

            assertTrue(round.isDone());
            int outOfPlay = cards("JS 9S KS QS").stream().mapToInt(Card::points).sum();
            assertEquals(120 - outOfPlay, round.getCardPoints(0) + round.getCardPoints(1));
            assertEquals(10, round.getTricksWon(0) + round.getTricksWon(1));
        }

        @Test
        @DisplayName("Rozgrywający dostaje +/- kontrakt, obrońca punkty zaokrąglone")
        void settlesContract() {
            for (int seed = 0; seed < 200; seed++) {
                ThousandRound round = ThousandRound.deal(new Random(seed), seed % 2);
                autoPlay(round);

                int bidder = round.getBidder();
                int[] deltas = round.scoreDeltas();
                assertEquals(round.contractMade() ? round.getContract() : -round.getContract(), deltas[bidder]);
                assertEquals(Rules.roundToTen(round.roundPoints(1 - bidder)), deltas[1 - bidder]);
            }
        }

        @Test
        @DisplayName("Obrońca na beczce (800+) nie dopisuje punktów")
        void barrelBlocksDefender() {
            ThousandRound round = sampleRoundInPlay();
            playOut(round);

            int[] normal = round.scoreDeltas(new int[]{0, 0}, true);
            int[] barrel = round.scoreDeltas(new int[]{0, 800}, true);

            assertEquals(normal[0], barrel[0]);
            assertEquals(0, barrel[1]);
            assertArrayEquals(normal, round.scoreDeltas(new int[]{0, 800}, false), "bez zasady beczki");
            assertFalse(barrel[1] > 0);
        }
    }

    private static void playOut(ThousandRound round) {
        HeuristicCardPlayer bot = new HeuristicCardPlayer();
        while (!round.isDone()) {
            int p = round.getCurrentPlayer();
            round.playCard(p, bot.chooseCard(round, p));
        }
    }

    private static void autoPlay(ThousandRound round) {
        GameAgent agent = new GameAgent(
                new AuctionHeuristic(), new HeuristicCardPlayer());
        while (!round.isDone()) {
            agent.act(round, round.getCurrentPlayer());
        }
    }
}
