package com.tysiac.engine;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.tysiac.engine.TestCards.cards;
import static org.junit.jupiter.api.Assertions.assertEquals;

class RulesTest {

    @Test
    @DisplayName("Limit licytacji to 120 + wartość meldunków w ręce")
    void bidLimitIncludesMelds() {
        assertEquals(120, Rules.bidLimit(cards("AH 10H KH JC")));
        assertEquals(220, Rules.bidLimit(cards("KH QH 9C")));
        assertEquals(120 + 100 + 80 + 60 + 40, Rules.bidLimit(cards("KH QH KD QD KC QC KS QS")));
    }

    @Test
    @DisplayName("Meldunki są wykrywane tylko dla pełnej pary K + Q")
    void detectsMelds() {
        assertEquals(List.of(Suit.DIAMONDS), Rules.meldsInHand(cards("KD QD KH QS")));
    }

    @Test
    @DisplayName("Punkty obrońcy zaokrągla się do dziesiątek (5 w górę)")
    void roundsToTen() {
        assertEquals(0, Rules.roundToTen(0));
        assertEquals(0, Rules.roundToTen(4));
        assertEquals(10, Rules.roundToTen(5));
        assertEquals(60, Rules.roundToTen(64));
        assertEquals(70, Rules.roundToTen(65));
    }

    @Test
    @DisplayName("floorToTen działa jak pythonowe value // 10 * 10")
    void floorsToTen() {
        assertEquals(160, Rules.floorToTen(169.99));
        assertEquals(170, Rules.floorToTen(170.0));
        assertEquals(0, Rules.floorToTen(9.5));
    }

    @Test
    @DisplayName("Talia ma 24 karty o łącznej wartości 120 pkt, id zgodne z Pythonem")
    void deckMatchesPython() {
        assertEquals(24, Card.ALL.size());
        assertEquals(120, Card.ALL.stream().mapToInt(Card::points).sum());
        assertEquals(0, Card.of(Rank.NINE, Suit.CLUBS).id());
        assertEquals(17, Card.of(Rank.ACE, Suit.HEARTS).id());
        assertEquals(Card.of(Rank.TEN, Suit.SPADES), Card.fromId(22));
    }
}
