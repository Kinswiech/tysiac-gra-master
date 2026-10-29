package com.tysiac.agent;

import com.tysiac.engine.ThousandRound;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.tysiac.engine.TestCards.card;
import static com.tysiac.engine.TestCards.sampleRoundInPlay;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HeuristicCardPlayerTest {

    private final HeuristicCardPlayer bot = new HeuristicCardPlayer();

    @Test
    @DisplayName("Wychodząc melduje najwyższy meldunek, gdy to możliwe")
    void meldsWhenLeading() {
        ThousandRound round = sampleRoundInPlay();
        round.playCard(0, card("AC"));
        round.playCard(1, card("9C"));

        assertEquals(card("QH"), bot.chooseCard(round, 0), "kiery 100 > trefle 60");
    }

    @Test
    @DisplayName("Zawsze wybiera legalną kartę")
    void alwaysLegal() {
        ThousandRound round = sampleRoundInPlay();
        while (!round.isDone()) {
            int p = round.getCurrentPlayer();
            var choice = bot.chooseCard(round, p);
            assertTrue(round.legalMoves(p).contains(choice));
            round.playCard(p, choice);
        }
    }
}
