package com.tysiac.agent;

import com.tysiac.engine.Card;
import com.tysiac.engine.Rank;
import com.tysiac.engine.Rules;
import com.tysiac.engine.Suit;
import com.tysiac.engine.ThousandRound;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

//Heurystyka licytacji, wyboru musiku, odkładania i deklaracji
public class AuctionHeuristic {

    public static final double DEFAULT_BID_FACTOR = 0.95;
    public static final double DEFAULT_DECLARE_FACTOR = 0.9;

    private final double bidFactor;
    private final double declareFactor;
    private final Random blindMusik;

    public AuctionHeuristic() {
        this(DEFAULT_BID_FACTOR, DEFAULT_DECLARE_FACTOR, null);
    }

    public AuctionHeuristic(double bidFactor, double declareFactor) {
        this(bidFactor, declareFactor, null);
    }

    //Heurystyka do gry z musikiem w ciemno
    public static AuctionHeuristic withBlindMusik(Random random) {
        return new AuctionHeuristic(DEFAULT_BID_FACTOR, DEFAULT_DECLARE_FACTOR, random);
    }

    private AuctionHeuristic(double bidFactor, double declareFactor, Random blindMusik) {
        this.bidFactor = bidFactor;
        this.declareFactor = declareFactor;
        this.blindMusik = blindMusik;
    }

    //Szacowana liczba punktów, które ugra ręka
    public static double estimatePoints(List<Card> hand) {
        List<Suit> melds = Rules.meldsInHand(hand);
        double estimate = 0.0;
        for (Suit suit : Suit.values()) {
            List<Card> suitCards = hand.stream().filter(c -> c.suit() == suit).toList();
            boolean hasAce = hand.contains(Card.of(Rank.ACE, suit));
            boolean meld = melds.contains(suit);
            for (Card card : suitCards) {
                estimate += switch (card.rank()) {
                    case ACE -> 13;
                    case TEN -> hasAce ? 12 : 4;
                    case KING -> meld ? 4 : 1.5;
                    case QUEEN -> meld ? 4 : 1.0;
                    case JACK -> 0.5;
                    case NINE -> 0;
                };
            }
            if (meld) {
                estimate += suit.getMeldPoints();
                estimate += 4 * Math.max(0, suitCards.size() - 3);
            }
        }
        return estimate;
    }

    //Jak bardzo opłaca się zatrzymać kartę przy odkładaniu
    static double keepValue(Card card, List<Card> hand) {
        List<Suit> melds = Rules.meldsInHand(hand);
        long suitLength = hand.stream().filter(c -> c.suit() == card.suit()).count();
        if (card.rank() == Rank.ACE) {
            return 20;
        }
        if (card.rank() == Rank.TEN) {
            return hand.contains(Card.of(Rank.ACE, card.suit())) ? 15 : 8;
        }
        if (card.isMeldRank() && melds.contains(card.suit())) {
            return 30;
        }
        double value = switch (card.rank()) {
            case KING -> 3;
            case QUEEN -> 2;
            case JACK -> 1;
            default -> 0;
        };
        if (suitLength == 1) {
            //odłożenie singletonu daje brak koloru
            value -= 1.5;
        }
        return value;
    }

    //Wybiera 2 karty do odłożenia: takie, po których pozostałe karty dają najwięcej szacowanych punktów
    public static List<Card> bestDiscard(List<Card> hand) {
        return hand.stream()
                .sorted(Comparator.<Card>comparingDouble(c -> keepValue(c, hand))
                        .thenComparingInt(Card::points)
                        .thenComparingInt(Card::id))
                .limit(2)
                .toList();
    }

    //Decyzja w licytacji: podbija o 10, dopóki stawka nie przekracza szacunku ręki
    public int chooseBid(ThousandRound round, int player) {
        List<Integer> legal = round.legalBids(player);
        if (legal.equals(List.of(Rules.MIN_BID))) {
            return Rules.MIN_BID; // przymusowe 100
        }
        List<Card> hand = round.getHand(player);
        int target = Math.min(Rules.floorToTen(estimatePoints(hand) * bidFactor), Rules.bidLimit(hand));
        int nextBid = round.getBid() + Rules.BID_STEP;
        return legal.contains(nextBid) && nextBid <= target ? nextBid : Rules.PASS;
    }

    //Wybór musiku
    public int chooseMusik(ThousandRound round, int player) {
        if (blindMusik != null) {
            return blindMusik.nextInt(round.getMusiki().size());
        }
        int bestIndex = 0;
        double bestValue = -1e9;
        for (int index = 0; index < round.getMusiki().size(); index++) {
            List<Card> cards = new ArrayList<>(round.getHand(player));
            cards.addAll(round.getMusiki().get(index));
            List<Card> discard = bestDiscard(cards);
            List<Card> rest = cards.stream().filter(c -> !discard.contains(c)).toList();
            double value = estimatePoints(rest);
            if (value > bestValue) {
                bestIndex = index;
                bestValue = value;
            }
        }
        return bestIndex;
    }

    //Które 2 karty odłożyć po wzięciu musiku
    public List<Card> chooseDiscard(ThousandRound round, int player) {
        return bestDiscard(round.getHand(player));
    }

    //Deklaracja po odłożeniu kart: najwyższa legalna kwota, którą ręka powinna ugrać
    public int chooseDeclaration(ThousandRound round, int player) {
        List<Integer> legal = round.legalDeclarations();
        int target = Rules.floorToTen(estimatePoints(round.getHand(player)) * declareFactor);
        int cap = Math.max(target, round.getBid());
        return legal.stream().filter(d -> d <= cap).max(Integer::compare).orElse(legal.getFirst());
    }
}
