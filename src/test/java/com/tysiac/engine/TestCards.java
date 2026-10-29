package com.tysiac.engine;

import java.util.Arrays;
import java.util.List;

// Pomocnik do testów: karty zapisane tekstem, np. "AH 10C QS" (figura + kolor C/D/H/S).
public final class TestCards {

    private TestCards() {
    }

    public static List<Card> cards(String text) {
        return Arrays.stream(text.trim().split("\\s+")).map(TestCards::card).toList();
    }

    public static Card card(String code) {
        String rankPart = code.substring(0, code.length() - 1);
        Suit suit = switch (code.charAt(code.length() - 1)) {
            case 'C' -> Suit.CLUBS;
            case 'D' -> Suit.DIAMONDS;
            case 'H' -> Suit.HEARTS;
            case 'S' -> Suit.SPADES;
            default -> throw new IllegalArgumentException("Nieznany kolor: " + code);
        };
        Rank rank = Arrays.stream(Rank.values()).filter(r -> r.getLabel().equals(rankPart)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Nieznana figura: " + code));
        return Card.of(rank, suit);
    }

    // Rozdanie testowe (rozdaje gracz 1, więc licytację zaczyna gracz 0): gracz 0 ma meldunki kier (100) i trefl
    // (60), gracz 1 meldunek karo (80).
    public static ThousandRound sampleRound() {
        return ThousandRound.fromHands(
                cards("AH KH QH 10H JH AC 10C KC QC 9D"),
                cards("9H 9C JC AD 10D KD QD JD AS 10S"),
                cards("KS QS"),
                cards("JS 9S"),
                1);
    }

    // Rozdanie testowe po licytacji: gracz 0 gra 120, wziął musik nr 1 i odłożył JS 9S.
    public static ThousandRound sampleRoundInPlay() {
        ThousandRound round = sampleRound();
        round.bid(0, 100);
        round.bid(1, Rules.PASS);
        round.chooseMusik(0, 1);
        round.discard(0, cards("JS 9S"));
        round.declare(0, 120);
        return round;
    }
}
