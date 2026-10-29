package com.tysiac.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

//Partia do 1000 punktów: kolejne rozdania z naprzemiennym rozdającym, sumowanie wyniku i zasada "beczki"
public class ThousandMatch {

    public static final int MAX_ROUNDS = 300;

    private final Random random;
    private final boolean barrel;
    private final int[] scores = new int[Rules.PLAYERS];
    private final List<RoundSummary> history = new ArrayList<>();
    private int dealer;
    private ThousandRound currentRound;
    private ThousandRound settledRound;

    //Podsumowanie rozliczonego rozdania
    public record RoundSummary(int number, int dealer, int bidder, int contract, boolean contractMade,
                               int[] cardPoints, int[] meldPoints, int[] deltas, int[] scoresAfter) {
    }

    public ThousandMatch(Random random, int firstDealer, boolean barrel) {
        this.random = random;
        this.dealer = firstDealer;
        this.barrel = barrel;
    }

    //Partia z losowym pierwszym rozdającym i beczką
    public ThousandMatch(Random random) {
        this(random, random.nextInt(Rules.PLAYERS), true);
    }

    //Rozdaje nowe rozdanie
    public ThousandRound startRound() {
        if (isOver()) {
            throw new GameRuleException("Partia jest zakończona");
        }
        if (currentRound != null && !currentRoundSettled()) {
            throw new GameRuleException("Najpierw trzeba rozliczyć bieżące rozdanie");
        }
        currentRound = ThousandRound.deal(random, dealer);
        return currentRound;
    }

    //Rozlicza zakończone rozdanie, dopisuje punkty i zmienia rozdającego
    public RoundSummary settleRound() {
        if (currentRound == null || !currentRound.isDone()) {
            throw new GameRuleException("Rozdanie jeszcze trwa");
        }
        if (currentRoundSettled()) {
            return history.getLast();
        }
        int[] deltas = currentRound.scoreDeltas(scores.clone(), barrel);
        for (int p = 0; p < Rules.PLAYERS; p++) {
            scores[p] += deltas[p];
        }
        RoundSummary summary = new RoundSummary(history.size() + 1, currentRound.getDealer(),
                currentRound.getBidder(), currentRound.getContract(), currentRound.contractMade(),
                new int[]{currentRound.getCardPoints(0), currentRound.getCardPoints(1)},
                new int[]{currentRound.getMeldPoints(0), currentRound.getMeldPoints(1)},
                deltas, scores.clone());
        history.add(summary);
        settledRound = currentRound;
        dealer = 1 - dealer;
        return summary;
    }

    private boolean currentRoundSettled() {
        return currentRound != null && settledRound == currentRound;
    }

    public boolean isOver() {
        return Math.max(scores[0], scores[1]) >= Rules.TARGET_SCORE || history.size() >= MAX_ROUNDS;
    }

    //Zwycięzca partii albo null
    public Integer winner() {
        if (!isOver() || scores[0] == scores[1]) {
            return null;
        }
        return scores[0] > scores[1] ? 0 : 1;
    }

    public int[] getScores() {
        return scores.clone();
    }

    public int getScore(int player) {
        return scores[player];
    }

    public boolean isOnBarrel(int player) {
        return barrel && scores[player] >= Rules.BARREL_SCORE;
    }

    public ThousandRound getCurrentRound() {
        return currentRound;
    }

    public List<RoundSummary> getHistory() {
        return Collections.unmodifiableList(history);
    }

    public int getDealer() {
        return dealer;
    }
}
