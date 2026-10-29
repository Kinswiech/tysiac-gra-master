package com.tysiac.model.game;

import com.tysiac.engine.Card;
import com.tysiac.engine.Rank;
import com.tysiac.engine.Suit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GameStateMapperTest {

    @Test
    @DisplayName("Ręka na ekranie: kier, trefl, karo, pik - w kolorze od asa do dziewiątki")
    void sortsHandForDisplay() {
        List<Card> hand = List.of(
                new Card(Rank.ACE, Suit.SPADES), new Card(Rank.NINE, Suit.DIAMONDS), new Card(Rank.KING, Suit.HEARTS),
                new Card(Rank.TEN, Suit.CLUBS), new Card(Rank.ACE, Suit.HEARTS), new Card(Rank.TEN, Suit.DIAMONDS),
                new Card(Rank.NINE, Suit.HEARTS), new Card(Rank.JACK, Suit.CLUBS), new Card(Rank.TEN, Suit.HEARTS));

        List<String> shown = GameStateMapper.sortedForDisplay(hand).stream()
                .map(c -> c.rank().getLabel() + c.suit().getSymbol())
                .toList();

        assertThat(shown).containsExactly("A♥", "10♥", "K♥", "9♥", "10♣", "J♣", "10♦", "9♦", "A♠");
    }
}
