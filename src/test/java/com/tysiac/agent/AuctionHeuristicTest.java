package com.tysiac.agent;

import com.tysiac.engine.Rules;
import com.tysiac.engine.ThousandRound;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.tysiac.engine.TestCards.cards;
import static com.tysiac.engine.TestCards.sampleRound;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuctionHeuristicTest {

    private final AuctionHeuristic auction = new AuctionHeuristic();

    @Test
    @DisplayName("Silna ręka z meldunkami jest wyżej oceniana niż słaba")
    void estimatesStrongHandHigher() {
        double strong = AuctionHeuristic.estimatePoints(cards("AH KH QH 10H AC 10C KC QC"));
        double weak = AuctionHeuristic.estimatePoints(cards("9H JH 9C JC 9D JD 9S JS"));

        assertTrue(strong > 200, "dwa meldunki + asy");
        assertTrue(weak < 5);
    }

    @Test
    @DisplayName("Pierwsza odzywka to zawsze przymusowe 100")
    void forcedOpeningBid() {
        assertEquals(100, auction.chooseBid(sampleRound(), 0));
    }

    @Test
    @DisplayName("Licytuje tylko legalnie i nie przekracza limitu ręki")
    void bidsLegally() {
        ThousandRound round = sampleRound();
        round.bid(0, 100);

        int bid = auction.chooseBid(round, 1);

        assertTrue(round.legalBids(1).contains(bid));
        assertTrue(bid == Rules.PASS || bid <= Rules.bidLimit(round.getHand(1)));
    }

    @Test
    @DisplayName("Nie odkłada kart z meldunku ani asów")
    void keepsMeldsAndAces() {
        List<?> discard = AuctionHeuristic.bestDiscard(cards("AH KH QH 10H AC 9S JD 9D 10D KC QC JS"));

        assertEquals(2, discard.size());
        assertFalse(discard.containsAll(cards("KH QH")));
        assertTrue(cards("9S JD 9D JS 10D").containsAll(discard));
    }

    @Test
    @DisplayName("Wariant w ciemno: wybór musiku nie zależy od jego kart")
    void blindMusikChoice() {
        AuctionHeuristic blind = AuctionHeuristic.withBlindMusik(new java.util.Random(1));
        ThousandRound round = com.tysiac.engine.TestCards.sampleRound();
        round.bid(0, 100);
        round.bid(1, com.tysiac.engine.Rules.PASS);

        java.util.Set<Integer> choices = new java.util.HashSet<>();
        for (int i = 0; i < 50; i++) {
            choices.add(blind.chooseMusik(round, 0));
        }
        assertEquals(java.util.Set.of(0, 1), choices);
    }
}
