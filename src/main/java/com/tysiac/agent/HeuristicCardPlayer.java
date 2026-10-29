package com.tysiac.agent;

import com.tysiac.engine.Card;
import com.tysiac.engine.Rank;
import com.tysiac.engine.Rules;
import com.tysiac.engine.ThousandRound;

import java.util.Comparator;
import java.util.List;

//Agent referencyjny regułowy
public class HeuristicCardPlayer implements CardPlayer {

    @Override
    public Card chooseCard(ThousandRound round, int player) {
        List<Card> hand = round.getHand(player);
        List<Card> legal = round.legalMoves(player);
        if (legal.size() == 1) {
            return legal.getFirst();
        }

        Comparator<Card> cheap = Comparator.<Card, Boolean>comparing(c -> isMeldPart(c, hand))
                .thenComparingInt(Card::points)
                .thenComparingInt(Card::strength);

        if (round.getCurrentTrick().isEmpty()) {
            List<Card> meldCards = legal.stream()
                    .filter(c -> c.rank() == Rank.QUEEN && round.canMeld(player, c))
                    .toList();
            if (!meldCards.isEmpty()) {
                return meldCards.stream().max(Comparator.comparingInt(c -> c.suit().getMeldPoints())).orElseThrow();
            }

            List<Card> unseen = round.unseenCards(player);
            List<Card> sureWinners = legal.stream()
                    .filter(c -> c.rank() == Rank.ACE || c.rank() == Rank.TEN)
                    .filter(c -> unseen.stream().noneMatch(u -> u.suit() == c.suit() && u.strength() > c.strength()))
                    .sorted(Comparator.<Card, Boolean>comparing(c -> c.suit() == round.getTrump())
                            .thenComparing(Comparator.comparingInt(Card::points).reversed()))
                    .toList();
            if (!sureWinners.isEmpty()) {
                return sureWinners.getFirst();
            }

            return legal.stream().min(Comparator.<Card, Boolean>comparing(c -> isMeldPart(c, hand))
                    .thenComparing(c -> c.rank() == Rank.TEN)
                    .thenComparingInt(Card::points)
                    .thenComparingInt(Card::strength)).orElseThrow();
        }

        Card leadCard = round.getCurrentTrick().getFirst().card();
        List<Card> winning = legal.stream().filter(c -> round.beats(leadCard, c)).toList();
        if (!winning.isEmpty()) {
            List<Card> notMeld = winning.stream().filter(c -> !isMeldPart(c, hand)).toList();
            if (!notMeld.isEmpty()) {
                return notMeld.stream().min(cheap).orElseThrow();
            }
            if (leadCard.points() >= 10) {
                return winning.stream().min(cheap).orElseThrow();
            }
        }
        return legal.stream().min(cheap).orElseThrow();
    }

    static boolean isMeldPart(Card card, List<Card> hand) {
        return card.isMeldRank() && Rules.meldsInHand(hand).contains(card.suit());
    }

    @Override
    public String name() {
        return "Heuristic";
    }
}
