package com.tysiac.engine;

import java.util.ArrayList;
import java.util.List;

//Stałe i funkcje pomocnicze zasad
public final class Rules {

    public static final int PLAYERS = 2;
    public static final int HAND_SIZE = 10;
    public static final int MUSIK_SIZE = 2;
    public static final int MIN_BID = 100;
    public static final int BID_STEP = 10;
    public static final int BASE_BID_LIMIT = 120;
    public static final int TARGET_SCORE = 1000;
    public static final int BARREL_SCORE = 800;
    public static final int PASS = 0;

    private Rules() {
    }

    //Kolory, w których ręka ma parę K + Q
    public static List<Suit> meldsInHand(List<Card> hand) {
        List<Suit> melds = new ArrayList<>();
        for (Suit suit : Suit.values()) {
            if (hand.contains(Card.of(Rank.KING, suit)) && hand.contains(Card.of(Rank.QUEEN, suit))) {
                melds.add(suit);
            }
        }
        return melds;
    }

    //Limit licytacji: 120 + wartość meldunków w ręce
    public static int bidLimit(List<Card> hand) {
        return BASE_BID_LIMIT + meldsInHand(hand).stream().mapToInt(Suit::getMeldPoints).sum();
    }

    //Zaokrąglenie punktów obrońcy do dziesiątek
    public static int roundToTen(int points) {
        if (points <= 0) {
            return 0;
        }
        int remainder = points % 10;
        return points - remainder + (remainder >= 5 ? 10 : 0);
    }

    //Odpowiednik pythonowego int(value // 10 * 10) dla wartości dodatnich
    public static int floorToTen(double value) {
        double floored = Math.floor((value - (value % BID_STEP)) / BID_STEP);
        return (int) (floored * BID_STEP);
    }
}
