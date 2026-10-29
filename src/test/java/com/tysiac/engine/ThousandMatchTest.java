package com.tysiac.engine;

import com.tysiac.agent.AuctionHeuristic;
import com.tysiac.agent.GameAgent;
import com.tysiac.agent.HeuristicCardPlayer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ThousandMatchTest {

    private final GameAgent bot = new GameAgent(new AuctionHeuristic(), new HeuristicCardPlayer());

    @Test
    @DisplayName("Partia toczy się do 1000 pkt, rozdający zmienia się co rozdanie")
    void playsUntilThousand() {
        ThousandMatch match = new ThousandMatch(new Random(42), 0, true);
        int expectedDealer = 0;

        while (!match.isOver()) {
            ThousandRound round = match.startRound();
            assertEquals(expectedDealer, round.getDealer());
            while (!round.isDone()) {
                bot.act(round, round.getCurrentPlayer());
            }
            ThousandMatch.RoundSummary summary = match.settleRound();
            assertEquals(match.getHistory().size(), summary.number());
            expectedDealer = 1 - expectedDealer;
        }

        assertTrue(Math.max(match.getScore(0), match.getScore(1)) >= Rules.TARGET_SCORE);
        assertNotNull(match.winner());
    }

    @Test
    @DisplayName("Nie można rozdać nowych kart przed rozliczeniem rozdania")
    void cannotStartBeforeSettling() {
        ThousandMatch match = new ThousandMatch(new Random(1), 1, true);
        match.startRound();

        assertThrows(GameRuleException.class, match::startRound);
        assertThrows(GameRuleException.class, match::settleRound);
    }

    @Test
    @DisplayName("Ponowne rozliczenie tego samego rozdania nie dopisuje punktów drugi raz")
    void settleIsIdempotent() {
        ThousandMatch match = new ThousandMatch(new Random(7), 0, true);
        ThousandRound round = match.startRound();
        while (!round.isDone()) {
            bot.act(round, round.getCurrentPlayer());
        }
        match.settleRound();
        int[] scores = match.getScores();

        match.settleRound();

        assertEquals(scores[0], match.getScore(0));
        assertEquals(scores[1], match.getScore(1));
    }
}
